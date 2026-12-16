const defaults={earbuds:"boAt Immortal 171",phone:"Samsung Galaxy S9+",target:"Android TV",single:"media",double:"none",long:"preserve"};
const fields=Object.keys(defaults);
const state={...defaults};
try{const saved=JSON.parse(localStorage.getItem("openbud-studio-config")||"{}");for(const key of fields)if(typeof saved[key]==="string")state[key]=saved[key]}catch{}
function apply(){for(const key of fields){const el=document.getElementById(key);if(el)el.value=state[key]}}
function persist(){for(const key of fields){const el=document.getElementById(key);if(el)state[key]=el.value}try{localStorage.setItem("openbud-studio-config",JSON.stringify(state));document.getElementById("save-state").textContent="Saved locally · "+new Date().toLocaleTimeString()}catch{document.getElementById("save-state").textContent="Could not save in this browser"}}
apply();
for(const key of fields){const el=document.getElementById(key);el.addEventListener("input",persist);el.addEventListener("change",persist)}
document.querySelectorAll(".tab").forEach(button=>button.addEventListener("click",()=>{document.querySelectorAll(".tab").forEach(x=>x.classList.toggle("active",x===button));document.querySelectorAll(".tab-panel").forEach(panel=>{const active=panel.id===button.dataset.tab;panel.hidden=!active;panel.classList.toggle("active",active)})}));
document.getElementById("export").addEventListener("click",()=>{persist();const payload={schemaVersion:1,product:"OpenBud",exportedAt:new Date().toISOString(),configuration:state,notice:"Preferences only. This file does not prove hardware compatibility and contains no device credentials."};const blob=new Blob([JSON.stringify(payload,null,2)],{type:"application/json"});const url=URL.createObjectURL(blob);const a=document.createElement("a");a.href=url;a.download="openbud-config.json";a.click();URL.revokeObjectURL(url)});
document.getElementById("clear").addEventListener("click",()=>{if(!confirm("Clear the OpenBud settings saved in this browser?"))return;localStorage.removeItem("openbud-studio-config");Object.assign(state,defaults);apply();document.getElementById("save-state").textContent="Local configuration cleared"});
