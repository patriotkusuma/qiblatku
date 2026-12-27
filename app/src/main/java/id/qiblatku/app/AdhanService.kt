package id.qiblatku.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

/**
 * Layanan latar depan (foreground service, tipe mediaPlayback) yang
 * memutar adzan saat waktunya tiba — termasuk saat aplikasi ditutup.
 *
 * Audio memakai aliran alarm (USAGE_ALARM) agar tetap terdengar
 * meskipun HP dalam mode senyap, seperti jam weker.
 */
class AdhanService : Service() {

    private var player: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var prayerNameForLog: String = "Sholat"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Lang.init(this)
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            return START_NOT_STICKY
        }
        val prayerName = intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "Sholat"
        prayerNameForLog = prayerName
        startForegroundWithNotification(prayerName)
        playAdhan()
        return START_NOT_STICKY
    }

    private fun startForegroundWithNotification(prayerName: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Adzan", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi saat adzan berkumandang"
                setSound(null, null) // suara berasal dari pemutar adzan
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AdhanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION") Notification.Builder(this)
        }
        val notification = builder
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(Lang.tr("Waktu $prayerName telah tiba"))
            .setContentText(Lang.tr("Adzan berkumandang • Qiblatku"))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .addAction(
                Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(
                        this, R.drawable.ic_stop
                    ),
                    "Berhenti", stopIntent
                ).build()
            )
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun playAdhan() {
        stopPlayerOnly()
        val settings = AdhanSettings(this)

        // Minta fokus audio agar musik lain berhenti/lembut sesaat.
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attributes)
                .build()
            audioManager.requestAudioFocus(audioFocusRequest!!)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )
        }

        // Jaga CPU tetap bangun selama adzan diputar (maks 10 menit).
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK, "Qiblatku:Adzan"
        ).apply { acquire(10 * 60 * 1000L) }

        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(attributes)
            val customUri = settings.customAudioUri
            if (settings.voiceId == AdhanSettings.VOICE_CUSTOM && customUri != null) {
                mp.setDataSource(this, Uri.parse(customUri))
            } else {
                val voice = MuadzinVoices.byId(settings.voiceId)
                val afd = resources.openRawResourceFd(voice.rawResId)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            }
            mp.setOnCompletionListener { stopPlayback() }
            mp.setOnErrorListener { _, _, _ -> stopPlayback(); true }
            mp.prepare()
            mp.start()
            player = mp
            AdhanLog.played(this, prayerNameForLog)
        } catch (_: Exception) {
            AdhanLog.failed(this, prayerNameForLog)
            AdhanFallbackNotification.show(this, prayerNameForLog)
            stopPlayback()
        }
    }

    private fun stopPlayerOnly() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        player?.release()
        player = null
    }

    private fun stopPlayback() {
        stopPlayerOnly()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let {
                (getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                    .abandonAudioFocusRequest(it)
            }
        }
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        wakeLock = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopPlayerOnly()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "id.qiblatku.app.PLAY_ADHAN"
        const val ACTION_STOP = "id.qiblatku.app.STOP_ADHAN"
        private const val CHANNEL_ID = "adhan"
        private const val NOTIFICATION_ID = 1001
    }
}
