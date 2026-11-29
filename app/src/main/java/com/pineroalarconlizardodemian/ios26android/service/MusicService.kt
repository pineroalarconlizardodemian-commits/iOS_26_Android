
package com.pineroalarconlizardodemian.ios26android.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder

class MusicService : Service() {

    companion object {
        const val ACTION_UPDATE =
            "com.pineroalarconlizardodemian.ios26android.MUSIC_UPDATE"

        const val ACTION_STOP =
            "com.pineroalarconlizardodemian.ios26android.MUSIC_STOP"

        const val EXTRA_TITLE = "music_title"
        const val EXTRA_ARTIST = "music_artist"
        const val EXTRA_PLAYING = "music_playing"

        @Volatile
        var currentTitle: String = "Sin reproducción"

        @Volatile
        var currentArtist: String = ""

        @Volatile
        var isPlaying: Boolean = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_UPDATE -> {
                currentTitle =
                    intent.getStringExtra(EXTRA_TITLE) ?: "Sin título"

                currentArtist =
                    intent.getStringExtra(EXTRA_ARTIST) ?: ""

                isPlaying =
                    intent.getBooleanExtra(EXTRA_PLAYING, false)
            }

            ACTION_STOP -> {
                currentTitle = "Sin reproducción"
                currentArtist = ""
                isPlaying = false
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        currentTitle = "Sin reproducción"
        currentArtist = ""
        isPlaying = false
        super.onDestroy()
    }
}
