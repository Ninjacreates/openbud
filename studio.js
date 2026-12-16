const defaults = {
  earbuds: "boAt Immortal 171",
  target: "HiSmartTV A4 · Android TV 9",
  testSingle: false,
  testRight: false,
  testLeft: false,
  testAssistant: false,
  testBeast: false,
  notes: ""
};
const storageKey = "openbud-studio-tv-profile";
const state = { ...defaults };

try {
  const saved = JSON.parse(localStorage.getItem(storageKey) || "{}");
  for (const key of Object.keys(defaults)) {
    if (typeof saved[key] === typeof defaults[key]) state[key] = saved[key];
  }
} catch {
  // Ignore malformed local configuration and keep safe defaults.
}

function applyState() {
  for (const [key, value] of Object.entries(state)) {
    const element = document.getElementById(key);
    if (!element) continue;
    if (element.type === "checkbox") element.checked = value;
    else element.value = value;
  }
}

function readState() {
  for (const key of Object.keys(defaults)) {
    const element = document.getElementById(key);
    if (!element) continue;
    state[key] = element.type === "checkbox" ? element.checked : element.value;
  }
}

function saveState() {
  readState();
  const label = document.getElementById("save-state");
  try {
    localStorage.setItem(storageKey, JSON.stringify(state));
    label.textContent = "Saved locally · " + new Date().toLocaleTimeString();
  } catch {
    label.textContent = "Browser storage unavailable";
  }
}

applyState();
for (const key of Object.keys(defaults)) {
  const element = document.getElementById(key);
  element.addEventListener("input", saveState);
  element.addEventListener("change", saveState);
}

document.querySelectorAll(".tab").forEach(button => {
  button.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach(tab => tab.classList.toggle("active", tab === button));
    document.querySelectorAll(".tab-panel").forEach(panel => {
      const active = panel.id === button.dataset.tab;
      panel.hidden = !active;
      panel.classList.toggle("active", active);
    });
  });
});

document.getElementById("export").addEventListener("click", () => {
  saveState();
  const payload = {
    schemaVersion: 2,
    product: "OpenBud",
    profile: "tv-direct-bluetooth",
    exportedAt: new Date().toISOString(),
    configuration: state,
    limitations: [
      "This file stores preferences and test notes only.",
      "It does not connect to devices or alter earbud firmware.",
      "TV media-key behaviour is determined by the TV and active app."
    ]
  };
  const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = "openbud-tv-profile.json";
  anchor.click();
  URL.revokeObjectURL(url);
});

