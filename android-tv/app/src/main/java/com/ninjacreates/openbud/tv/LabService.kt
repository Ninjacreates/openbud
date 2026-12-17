package com.ninjacreates.openbud.tv

import android.content.ComponentName
import android.content.Intent
import android.content.SharedPreferences
import android.media.*
import android.media.session.*
import android.service.notification.NotificationListenerService
import android.view.KeyEvent

/**
 * Watcher: logs other apps' playback changes.
 * Broker (opt-in): holds a silent media session, logs buttons and forwards them.
 */
class LabService : NotificationListenerService() {
    private var manager: MediaSessionManager? = null
    private val watched = mutableMapOf<MediaController, MediaController.Callback>()
    private var session: MediaSession? = null
    private var silence: AudioTrack? = null

    private val sessionsChanged =
        MediaSessionManager.OnActiveSessionsChangedListener { watch(it ?: emptyList()) }
    private val prefsChanged = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "broker") applyBroker()
    }

    override fun onListenerConnected() {
        LabLog.add(this, "watcher connected")
        val m = getSystemService(MEDIA_SESSION_SERVICE) as MediaSessionManager
        val me = ComponentName(this, LabService::class.java)
        manager = m
        m.addOnActiveSessionsChangedListener(sessionsChanged, me)
        watch(m.getActiveSessions(me))
        LabLog.prefs(this).registerOnSharedPreferenceChangeListener(prefsChanged)
        applyBroker()
    }

    override fun onListenerDisconnected() = shutDown()
    override fun onDestroy() { shutDown(); super.onDestroy() }

    private fun shutDown() {
        manager?.removeOnActiveSessionsChangedListener(sessionsChanged)
        manager = null
        LabLog.prefs(this).unregisterOnSharedPreferenceChangeListener(prefsChanged)
        watch(emptyList())
        stopBroker()
    }

    private fun watch(list: List<MediaController>) {
        watched.forEach { (c, cb) -> c.unregisterCallback(cb) }
        watched.clear()
        for (c in list) {
            if (c.packageName == packageName) continue
            val app = c.packageName.substringAfterLast('.')
            val cb = object : MediaController.Callback() {
                private var last = c.playbackState?.state
                override fun onPlaybackStateChanged(state: PlaybackState?) {
                    val now = state?.state ?: return
                    if (now == last) return
                    last = now
                    LabLog.add(this@LabService, "watch $app: ${name(now)}")
                    // Test whether the broker can win priority back after another app starts.
                    if (now == PlaybackState.STATE_PLAYING && session != null) restartSilence()
                }
                override fun onMetadataChanged(metadata: MediaMetadata?) {
                    LabLog.add(this@LabService, "watch $app: track/info changed")
                }
            }
            c.registerCallback(cb)
            watched[c] = cb
            LabLog.add(this, "watching ${c.packageName}")
        }
    }

    private fun name(s: Int) = when (s) {
        PlaybackState.STATE_PLAYING -> "PLAYING"
        PlaybackState.STATE_PAUSED -> "PAUSED"
        PlaybackState.STATE_BUFFERING -> "BUFFERING"
        PlaybackState.STATE_SKIPPING_TO_NEXT -> "NEXT"
        PlaybackState.STATE_SKIPPING_TO_PREVIOUS -> "PREVIOUS"
        else -> "state $s"
    }

    private fun applyBroker() {
        if (!LabLog.prefs(this).getBoolean("broker", false)) return stopBroker()
        if (session != null) return
        session = MediaSession(this, "OpenBudBroker").apply {
            setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
            setCallback(object : MediaSession.Callback() {
                override fun onMediaButtonEvent(intent: Intent): Boolean {
                    @Suppress("DEPRECATION")
                    val e = intent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT) ?: return false
                    if (e.action == KeyEvent.ACTION_DOWN && e.repeatCount == 0) forward(e.keyCode)
                    return true
                }
            })
            setPlaybackState(PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_PLAY or
                    PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or
                    PlaybackState.ACTION_SKIP_TO_PREVIOUS)
                .setState(PlaybackState.STATE_PLAYING, 0, 1f).build())
            isActive = true
        }
        restartSilence()
        LabLog.add(this, "broker ON")
    }

    private fun forward(code: Int) {
        LabLog.add(this, "BROKER got ${KeyEvent.keyCodeToString(code)}")
        val target = watched.keys.firstOrNull() ?: return LabLog.add(this, "no app to forward to")
        val controls = target.transportControls
        when (code) {
            KeyEvent.KEYCODE_MEDIA_NEXT -> controls.skipToNext()
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> controls.skipToPrevious()
            KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_HEADSETHOOK ->
                if (target.playbackState?.state == PlaybackState.STATE_PLAYING) controls.pause()
                else controls.play()
        }
    }

    private fun restartSilence() {
        silence?.release()
        val rate = 8000
        val data = ShortArray(rate)
        @Suppress("DEPRECATION")
        silence = AudioTrack(AudioManager.STREAM_MUSIC, rate, AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT, data.size * 2, AudioTrack.MODE_STATIC).apply {
            write(data, 0, data.size)
            setLoopPoints(0, data.size, -1)
            play()
        }
    }

    private fun stopBroker() {
        if (session != null) LabLog.add(this, "broker OFF")
        silence?.release(); silence = null
        session?.release(); session = null
    }
}
