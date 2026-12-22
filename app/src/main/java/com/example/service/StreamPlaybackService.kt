package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import com.example.GStreamApplication
import com.example.MainActivity
import com.example.R
import com.example.data.model.HlsBufferProfile
import com.example.data.model.StreamViewMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class StreamPlaybackService : Service() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var currentPlaybackUrl: String? = null
    private var currentChannelSlug: String? = null
    private var currentDisplayName: String = ""
    private var currentTitle: String = ""
    private var currentHwDecode: Boolean = true
    private var currentBufferProfile: HlsBufferProfile = HlsBufferProfile.BALANCED
    private var isForeground: Boolean = false

    override fun onCreate() {
        super.onCreate()
        instance = this
        ensureNotificationChannel()
        createPlatformMediaSession()
        val app = application as GStreamApplication
        rebuildPlayer(hwDecode = true, bufferProfile = HlsBufferProfile.BALANCED)

        pendingRequest?.let { req ->
            pendingRequest = null
            playStream(
                channelSlug = req.channelSlug,
                displayName = req.displayName,
                title = req.title,
                playbackUrl = req.playbackUrl,
                mode = req.mode,
                autoPlay = req.autoPlay,
                hwDecode = req.hwDecode,
                bufferProfile = req.bufferProfile
            )
        }

        serviceScope.launch {
            app.chatSessionManager.sleepExpiredEvent.collect { ts ->
                if (ts > 0L) {
                    stopPlaybackAndForeground()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        instance = this
        when (intent?.action) {
            ACTION_TOGGLE_PLAY -> {
                val player = exoPlayer
                if (player != null) {
                    if (player.isPlaying) player.pause() else player.play()
                }
            }
            ACTION_STOP -> {
                stopPlaybackAndForeground()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.app_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun createPlatformMediaSession() {
        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession?.release()
        mediaSession = MediaSession(this, "gStreamPlayback").apply {
            setSessionActivity(sessionActivity)
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    exoPlayer?.play()
                }

                override fun onPause() {
                    exoPlayer?.pause()
                }

                override fun onStop() {
                    stopPlaybackAndForeground()
                    stopSelf()
                }
            })
            isActive = true
        }
    }

    private fun rebuildPlayer(hwDecode: Boolean, bufferProfile: HlsBufferProfile) {
        currentHwDecode = hwDecode
        currentBufferProfile = bufferProfile

        val loadControl = when (bufferProfile) {
            HlsBufferProfile.LOW_LATENCY -> DefaultLoadControl.Builder()
                .setBufferDurationsMs(1500, 5000, 500, 1000).build()
            HlsBufferProfile.BALANCED -> DefaultLoadControl.Builder()
                .setBufferDurationsMs(5000, 15000, 1500, 3000).build()
            HlsBufferProfile.STABLE -> DefaultLoadControl.Builder()
                .setBufferDurationsMs(15000, 45000, 3000, 5000).build()
        }

        val renderersFactory = DefaultRenderersFactory(this).apply {
            setExtensionRendererMode(
                if (hwDecode) DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
                else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
            )
            setEnableDecoderFallback(true)
        }

        exoPlayer?.release()
        val player = ExoPlayer.Builder(this, renderersFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                updateSessionPlaybackState(isPlaying, player.playbackState == Player.STATE_BUFFERING)
                if (currentPlaybackUrl != null) {
                    updateNotification(isPlaying)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                _isBuffering.value = buffering
                updateSessionPlaybackState(player.isPlaying, buffering)
            }

            override fun onPlayerError(error: PlaybackException) {
                _playerError.value = error.localizedMessage ?: "Playback error"
            }
        })

        exoPlayer = player
        _playerFlow.value = player
    }

    fun playStream(
        channelSlug: String,
        displayName: String,
        title: String,
        playbackUrl: String?,
        mode: StreamViewMode,
        autoPlay: Boolean,
        hwDecode: Boolean,
        bufferProfile: HlsBufferProfile
    ) {
        if (hwDecode != currentHwDecode || bufferProfile != currentBufferProfile) {
            rebuildPlayer(hwDecode, bufferProfile)
        }
        val player = exoPlayer ?: return

        if (mode == StreamViewMode.CHAT_ONLY || playbackUrl.isNullOrBlank()) {
            stopPlaybackAndForeground()
            currentChannelSlug = channelSlug
            _playerError.value = null
            return
        }

        // Kytke videoraita pois pelkässä äänitilassa akun ja datan säästämiseksi.
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, mode == StreamViewMode.AUDIO_ONLY)
            .build()

        if (currentPlaybackUrl == playbackUrl && currentChannelSlug == channelSlug) {
            if (autoPlay && !player.isPlaying) player.play()
            return
        }

        currentPlaybackUrl = playbackUrl
        currentChannelSlug = channelSlug
        currentDisplayName = displayName
        currentTitle = title.ifBlank { displayName }
        _playerError.value = null

        updateSessionMetadata(currentDisplayName, currentTitle)

        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) gStream/1.0")
            .setAllowCrossProtocolRedirects(true)

        val mediaItem = MediaItem.Builder()
            .setUri(playbackUrl)
            .build()

        val source = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        player.setMediaSource(source)
        player.prepare()
        player.playWhenReady = autoPlay
        updateNotification(isPlaying = autoPlay)
    }

    private fun stopPlaybackAndForeground() {
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        currentPlaybackUrl = null
        _isPlaying.value = false
        updateSessionPlaybackState(isPlaying = false, isBuffering = false)
        if (isForeground) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForeground = false
        }
    }

    private fun updateSessionMetadata(displayName: String, title: String) {
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title.ifBlank { displayName })
            .putString(MediaMetadata.METADATA_KEY_ARTIST, displayName)
            .build()
        mediaSession?.setMetadata(metadata)
    }

    private fun updateSessionPlaybackState(isPlaying: Boolean, isBuffering: Boolean) {
        val state = when {
            currentPlaybackUrl == null -> PlaybackState.STATE_STOPPED
            isBuffering -> PlaybackState.STATE_BUFFERING
            isPlaying -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP
        mediaSession?.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, if (isPlaying) 1f else 0f)
                .build()
        )
    }

    private fun updateNotification(isPlaying: Boolean) {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, StreamPlaybackService::class.java).setAction(ACTION_TOGGLE_PLAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, StreamPlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIconRes = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val toggleLabel = if (isPlaying) "Pause" else "Play"

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(currentTitle.ifBlank { getString(R.string.app_name) })
            .setContentText(currentDisplayName.ifBlank { getString(R.string.app_name) })
            .setContentIntent(openIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, toggleIconRes),
                    toggleLabel,
                    toggleIntent
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                    "Stop",
                    stopIntent
                ).build()
            )
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession?.sessionToken)
                    .setShowActionsInCompactView(0, 1)
            )

        val notification = builder.build()
        if (!isForeground) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                isForeground = true
            }
        } else {
            runCatching {
                getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, notification)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        if (isForeground) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForeground = false
        }
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        exoPlayer?.release()
        exoPlayer = null
        _playerFlow.value = null
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = exoPlayer
        if (player == null || !player.playWhenReady) {
            stopSelf()
        }
    }

    data class PendingPlayRequest(
        val channelSlug: String,
        val displayName: String,
        val title: String,
        val playbackUrl: String?,
        val mode: StreamViewMode,
        val autoPlay: Boolean,
        val hwDecode: Boolean,
        val bufferProfile: HlsBufferProfile
    )

    companion object {
        private const val CHANNEL_ID = "gstream_playback"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_TOGGLE_PLAY = "com.example.action.TOGGLE_PLAY"
        private const val ACTION_STOP = "com.example.action.STOP"

        private val _playerFlow = MutableStateFlow<ExoPlayer?>(null)
        val playerFlow: StateFlow<ExoPlayer?> = _playerFlow.asStateFlow()

        private val _isPlaying = MutableStateFlow(false)
        val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

        private val _isBuffering = MutableStateFlow(false)
        val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

        private val _playerError = MutableStateFlow<String?>(null)
        val playerError: StateFlow<String?> = _playerError.asStateFlow()

        @Volatile
        var instance: StreamPlaybackService? = null

        @Volatile
        private var pendingRequest: PendingPlayRequest? = null

        fun playOrQueue(
            channelSlug: String,
            displayName: String,
            title: String,
            playbackUrl: String?,
            mode: StreamViewMode,
            autoPlay: Boolean,
            hwDecode: Boolean,
            bufferProfile: HlsBufferProfile
        ) {
            val svc = instance
            if (svc != null) {
                pendingRequest = null
                svc.playStream(channelSlug, displayName, title, playbackUrl, mode, autoPlay, hwDecode, bufferProfile)
            } else if (mode != StreamViewMode.CHAT_ONLY && !playbackUrl.isNullOrBlank()) {
                pendingRequest = PendingPlayRequest(
                    channelSlug, displayName, title, playbackUrl, mode, autoPlay, hwDecode, bufferProfile
                )
            } else {
                pendingRequest = null
            }
        }
    }
}
