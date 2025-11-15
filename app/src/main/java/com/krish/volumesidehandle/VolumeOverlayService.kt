package com.krish.volumesidehandle

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible

class VolumeOverlayService : Service() {

    companion object {
        private const val TAG = "VolumeOverlayService"
        private const val HOLD_DELAY = 200L // Delay before starting rapid changes
        private const val RAPID_INTERVAL = 100L // Interval for rapid changes
    }

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View
    private lateinit var audioManager: AudioManager
    private val handler = Handler(Looper.getMainLooper())
    private var isVisible = true

    // Tap and hold variables
    private var volumeUpRunnable: Runnable? = null
    private var volumeDownRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")

        // Initialize audioManager FIRST
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        setupOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")
        return START_STICKY
    }

    private fun setupOverlay() {
        Log.d(TAG, "Setting up overlay")
        try {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater

            overlayView = inflater.inflate(R.layout.volume_overlay, null)
            Log.d(TAG, "Overlay view inflated")

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                x = 0
                y = 0
            }

            windowManager.addView(overlayView, params)
            Log.d(TAG, "Overlay view added to window manager")

            setupTouchListeners()
            resetAutoHideTimer()

        } catch (e: Exception) {
            Log.e(TAG, "Error setting up overlay: ${e.message}")
        }
    }

    private fun setupTouchListeners() {
        Log.d(TAG, "Setting up touch listeners")
        val volumePanel = overlayView.findViewById<LinearLayout>(R.id.volumePanel)
        val btnVolumeUp = overlayView.findViewById<Button>(R.id.btnVolumeUp)
        val btnVolumeDown = overlayView.findViewById<Button>(R.id.btnVolumeDown)
        val tvVolumeLevel = overlayView.findViewById<TextView>(R.id.tvVolumeLevel)
        val handle = overlayView.findViewById<View>(R.id.sideHandle)

        // Initialize volume display
        updateVolumeDisplay()

        // Volume Up Button - Single Tap and Hold
        btnVolumeUp.setOnClickListener {
            // Single tap
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_RAISE,
                AudioManager.FLAG_SHOW_UI
            )
            updateVolumeDisplay()
            resetAutoHideTimer()
        }

        btnVolumeUp.setOnLongClickListener {
            // Start rapid volume increase when held
            startRapidVolumeUp()
            true // Consume the long click
        }

        btnVolumeUp.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopRapidVolumeChange()
                }
            }
            false
        }

        // Volume Down Button - Single Tap and Hold
        btnVolumeDown.setOnClickListener {
            // Single tap
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI
            )
            updateVolumeDisplay()
            resetAutoHideTimer()
        }

        btnVolumeDown.setOnLongClickListener {
            // Start rapid volume decrease when held
            startRapidVolumeDown()
            true // Consume the long click
        }

        btnVolumeDown.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopRapidVolumeChange()
                }
            }
            false
        }

        // Handle touch for drag AND click
        handle.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialTouchX = 0f
            private var isDragging = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = (overlayView.layoutParams as WindowManager.LayoutParams).x
                        initialTouchX = event.rawX
                        cancelAutoHide()
                        isDragging = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val moveX = Math.abs(event.rawX - initialTouchX)
                        if (moveX > 10) { // Threshold for drag vs tap
                            isDragging = true
                        }
                        val params = overlayView.layoutParams as WindowManager.LayoutParams
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        windowManager.updateViewLayout(overlayView, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!isDragging) {
                            // This was a tap, toggle visibility
                            toggleVisibility()
                        }
                        resetAutoHideTimer()
                    }
                }
                return false
            }
        })

        Log.d(TAG, "Touch listeners setup complete")
    }

    private fun startRapidVolumeUp() {
        stopRapidVolumeChange() // Stop any existing rapid changes

        volumeUpRunnable = object : Runnable {
            override fun run() {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI
                )
                updateVolumeDisplay()
                handler.postDelayed(this, RAPID_INTERVAL)
            }
        }
        handler.postDelayed(volumeUpRunnable!!, HOLD_DELAY)
    }

    private fun startRapidVolumeDown() {
        stopRapidVolumeChange() // Stop any existing rapid changes

        volumeDownRunnable = object : Runnable {
            override fun run() {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI
                )
                updateVolumeDisplay()
                handler.postDelayed(this, RAPID_INTERVAL)
            }
        }
        handler.postDelayed(volumeDownRunnable!!, HOLD_DELAY)
    }

    private fun stopRapidVolumeChange() {
        volumeUpRunnable?.let { handler.removeCallbacks(it) }
        volumeDownRunnable?.let { handler.removeCallbacks(it) }
        volumeUpRunnable = null
        volumeDownRunnable = null
    }

    private fun updateVolumeDisplay() {
        try {
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val volumePercentage = (currentVolume * 100) / maxVolume

            val tvVolumeLevel = overlayView.findViewById<TextView>(R.id.tvVolumeLevel)
            tvVolumeLevel.text = "$volumePercentage%"
            Log.d(TAG, "Volume updated: $currentVolume/$maxVolume ($volumePercentage%)")
        } catch (e: Exception) {
            Log.e(TAG, "Error updating volume display: ${e.message}")
        }
    }

    private fun toggleVisibility() {
        isVisible = !isVisible
        val volumePanel = overlayView.findViewById<LinearLayout>(R.id.volumePanel)
        volumePanel.isVisible = isVisible

        // Update volume display when showing
        if (isVisible) {
            updateVolumeDisplay()
        }

        Log.d(TAG, "Volume panel visibility: $isVisible")
        resetAutoHideTimer()
    }

    private fun resetAutoHideTimer() {
        handler.removeCallbacks(hideRunnable)
        handler.postDelayed(hideRunnable, 3000)
    }

    private fun cancelAutoHide() {
        handler.removeCallbacks(hideRunnable)
    }

    private val hideRunnable = Runnable {
        val volumePanel = overlayView.findViewById<LinearLayout>(R.id.volumePanel)
        volumePanel.isVisible = false
        isVisible = false
        Log.d(TAG, "Auto-hide triggered")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy")
        stopRapidVolumeChange()
        handler.removeCallbacks(hideRunnable)
        if (::overlayView.isInitialized) {
            windowManager.removeView(overlayView)
            Log.d(TAG, "Overlay view removed")
        }
    }
}