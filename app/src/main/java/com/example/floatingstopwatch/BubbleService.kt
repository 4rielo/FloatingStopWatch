package com.example.floatingstopwatch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.floatingstopwatch.databinding.BubbleLayoutBinding

class BubbleService: Service() {

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "bubble_service_channel"
    }

    private lateinit var windowManager: WindowManager

    private var isTimerRunning = false
    private var counter = 0L
    private var timerCounter = getTimeStringFromMs(counter)

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private var lastClickTime = 0L
    private val doubleClickInterval = 300

    private lateinit var bubbleBinding: BubbleLayoutBinding
    private lateinit var bubbleParams: WindowManager.LayoutParams

    private lateinit var closeView: ImageView
    private lateinit var closeParams: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()

//        startForeground(NOTIFICATION_ID, createNotification())

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val inflater = LayoutInflater.from(this)
        bubbleBinding = BubbleLayoutBinding.inflate(inflater)

        closeView = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            visibility = View.GONE
        }

        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        closeParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = 100
        }

        bubbleBinding.apply {
            root.setOnTouchListener(object : View.OnTouchListener {
                private var initialX = 0
                private var initialY = 0
                private var initialTouchX = 0f
                private var initialTouchY = 0f

                private var startedToDrag: Boolean = false

                override fun onTouch(v: View, event: MotionEvent): Boolean {
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            initialX = bubbleParams.x
                            initialY = bubbleParams.y
                            initialTouchX = event.rawX
                            initialTouchY = event.rawY
                            return true
                        }

                        MotionEvent.ACTION_MOVE -> {
                            startedToDrag = true
                            closeView.visibility = View.VISIBLE

                            bubbleParams.x = initialX + (event.rawX - initialTouchX).toInt()
                            bubbleParams.y = initialY + (event.rawY - initialTouchY).toInt()
                            windowManager.updateViewLayout(bubbleBinding.root, bubbleParams)
                            return true
                        }

                        MotionEvent.ACTION_UP -> {
                            if(!startedToDrag) {
                                handleClick()
                            } else {
                                startedToDrag = false
                            }

                            if (isOverCloseButton()) {
                                stopSelf()
                            }

                            closeView.visibility = View.GONE
                            return true
                        }
                    }
                    return false
                }
            })
        }

        windowManager.addView(bubbleBinding.root, bubbleParams)
        windowManager.addView(closeView, closeParams)

        runnable = object : Runnable {
            override fun run() {
                counter++
                timerCounter = getTimeStringFromMs(counter)
                handler.postDelayed(this, 100)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bubbleBinding.isInitialized) {
            windowManager.removeView(bubbleBinding.root) // Limpia la burbuja
        }

        if (::closeView.isInitialized) windowManager.removeView(closeView)
    }

    override fun onBind(intent: Intent?): IBinder? = null

//    private fun createNotification(): Notification {
//        val channelId =
//            createNotificationChannel()
//
//        return NotificationCompat.Builder(this, channelId)
//            .setContentTitle("Burbuja flotante activa")
//            .setContentText("Tu burbuja está corriendo en primer plano")
//            .setSmallIcon(android.R.drawable.ic_dialog_info)
//            .setOngoing(true)
//            .build()
//    }
//
//    private fun createNotificationChannel(): String {
//        val channel = NotificationChannel(
//            CHANNEL_ID,
//            "Bubble Service Channel",
//            NotificationManager.IMPORTANCE_LOW
//        )
//        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        manager.createNotificationChannel(channel)
//        return CHANNEL_ID
//    }

    private fun handleClick() {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastClickTime <= doubleClickInterval) {
            resetTimer()
        } else {
            toggleTimer()
        }
        lastClickTime = currentTime
    }

    private fun getTimeStringFromMs(counter: Long): String {
        val minutes = (counter / 600) % 60
        val seconds = (counter % 600) / 10
        val tenths = counter % 10

        return String.format("%02d:%02d.%d", minutes, seconds, tenths)
    }

    private fun toggleTimer() {
        if (isTimerRunning) {
            detenerTimer()
        } else {
            iniciarTimer()
        }
    }

    private fun iniciarTimer() {
        if (!isTimerRunning) {
            isTimerRunning = true
            handler.post(runnable) // Inicia el Runnable
            Toast.makeText(this, "Timer iniciado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun detenerTimer() {
        if (isTimerRunning) {
            isTimerRunning = false
            handler.removeCallbacks(runnable) // Detiene el Runnable
            Toast.makeText(this, "Timer detenido", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetTimer() {
        detenerTimer()
        counter = 0
        timerCounter = getTimeStringFromMs(counter)
        bubbleBinding.timerCounter = getTimeStringFromMs(counter)
        Toast.makeText(this, "Contador reiniciado", Toast.LENGTH_SHORT).show()
    }

    private fun isOverCloseButton(): Boolean {
        val bubbleCenterX = bubbleParams.x + bubbleBinding.root.width / 2
        val bubbleCenterY = bubbleParams.y + bubbleBinding.root.height / 2

        val closeCenterX = closeParams.x + closeView.width / 2
        val closeCenterY = closeParams.y + closeView.height / 2

        val distance = Math.sqrt(
            Math.pow((bubbleCenterX - closeCenterX).toDouble(), 2.0) +
                    Math.pow((bubbleCenterY - closeCenterY).toDouble(), 2.0)
        )

        return distance < 200
    }
}