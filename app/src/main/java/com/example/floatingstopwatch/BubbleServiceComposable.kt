package com.example.floatingstopwatch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.floatingstopwatch.domain.model.BubbleTimerConfiguration

class BubbleServiceComposable: Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "bubble_service_channel"
    }

    private lateinit var timerConfiguration: BubbleTimerConfiguration

    private lateinit var windowManager: WindowManager

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    private var isTimerRunning = false
    private var counter by mutableLongStateOf(0L)
    private var timerCounter = getTimeStringFromMs(counter)

    private var setCounter by mutableLongStateOf(0L)

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private var lastClickTime = 0L
    private val doubleClickInterval = 300

    private lateinit var bubbleView: ComposeView
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private var bubbleViewBackgroundColor by mutableStateOf(Color.LightGray.copy(alpha = 0.5f))
    private var bubbleViewFontColor by mutableStateOf(Color.Black)


    private lateinit var closeView: ImageView
    private lateinit var closeParams: WindowManager.LayoutParams

    private var wakeLock: PowerManager.WakeLock? = null

    private var toneGenerator: ToneGenerator? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        timerConfiguration = intent?.getParcelableExtra("bubble_config") ?: BubbleTimerConfiguration()

        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()

        startForeground(NOTIFICATION_ID, createNotification())
        acquireWakeLock()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        savedStateRegistryController.performRestore(null)

        bubbleView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@BubbleServiceComposable)
            setViewTreeSavedStateRegistryOwner(this@BubbleServiceComposable)

            setContent {
                BubbleContent(counter = counter) { deltaX, deltaY ->
                    updateBubblePosition(deltaX, deltaY)
                }
            }
        }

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
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL // En la parte inferior
            y = 100
        }

        bubbleView.setOnTouchListener(BubbleTouchListener())

        lifecycleRegistry.currentState = Lifecycle.State.STARTED

        windowManager.addView(bubbleView, bubbleParams)
        windowManager.addView(closeView, closeParams)

        runnable = object : Runnable {
            override fun run() {
                counter++
                timerCounter = getTimeStringFromMs(counter)
                handler.postDelayed(this, 100)

                if (timerConfiguration.beepEnabled && (counter % timerConfiguration.beepTime) == 0L) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bubbleView.isInitialized) {
            windowManager.removeView(bubbleView)
        }

        if (::closeView.isInitialized) windowManager.removeView(closeView)


        detenerTimer()
        resetTimer()
        toneGenerator?.release()
        toneGenerator = null

        wakeLock?.release()

        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "BubbleService::Wakelock"
        )
        wakeLock?.acquire(60*60*1000L /*10 minutes*/) // Adquiere el WakeLock
    }

    private fun createNotification(): Notification {
        val channelId =
            createNotificationChannel()

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Burbuja flotante activa")
            .setContentText("Tu burbuja está corriendo en primer plano")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true) // No se puede deslizar para cerrar
            .build()
    }

    private fun createNotificationChannel(): String {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bubble Service Channel",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
        return CHANNEL_ID
    }

    @Composable
    fun BubbleContent(counter: Long, onDrag: (Int, Int) -> Unit) {
        var isDragging by remember { mutableStateOf(false) }

        Column (
            modifier = Modifier
                .background(bubbleViewBackgroundColor, shape = RoundedCornerShape(12.dp))
                .padding(16.dp)
                .width(100.dp)
                .wrapContentHeight(),
        ) {
            if (timerConfiguration.hasSetsCounter) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SetCounter()
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    closeView.visibility = View.VISIBLE
                                    isDragging = true
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount.x.toInt(), dragAmount.y.toInt())
                                },
                                onDragEnd = {
                                    closeView.visibility = View.GONE
                                    if (isOverCloseButton()) {
                                        stopSelf()
                                    }
                                    isDragging = false
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (!isDragging) handleClick()
                                }
                            )
                        }
                ) {
                    Text(
                        text = getTimeStringFromMs(counter),
                        color = bubbleViewFontColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                }
            }
        }
    }

    @Composable
    private fun SetCounter() {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(R.drawable.baseline_substract_circle_24),
                contentDescription = null,
                colorFilter = ColorFilter.tint(bubbleViewFontColor),
                modifier = Modifier
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                setCounter -= 1
                                if (setCounter < 0) setCounter = 0
                            }
                        )
                    }
            )
            Text(
                text = String.format("%d", setCounter),
                color = bubbleViewFontColor,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Image(
                painter = painterResource(R.drawable.baseline_add_circle_24),
                contentDescription = null,
                colorFilter = ColorFilter.tint(bubbleViewFontColor),
                modifier = Modifier
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                setCounter += 1
                            }
                        )
                    }
            )
        }
    }

    private fun updateBubblePosition(deltaX: Int, deltaY: Int) {
        bubbleParams.x += deltaX
        bubbleParams.y += deltaY
        windowManager.updateViewLayout(bubbleView, bubbleParams)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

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
            bubbleViewBackgroundColor = Color.Red.copy(alpha = 0.5F)
        } else {
            iniciarTimer()
            bubbleViewBackgroundColor = Color.Green.copy(alpha = 0.6F)
        }
    }

    private fun iniciarTimer() {
        if (!isTimerRunning) {
            isTimerRunning = true
            handler.post(runnable)
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            }
            Toast.makeText(this, "Timer iniciado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun detenerTimer() {
        if (isTimerRunning) {
            isTimerRunning = false
            handler.removeCallbacks(runnable)

            toneGenerator?.release()
            toneGenerator = null

            Toast.makeText(this, "Timer detenido", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetTimer() {
        bubbleViewBackgroundColor = Color.LightGray.copy(alpha = 0.5F)
        detenerTimer()
        counter = 0
        timerCounter = getTimeStringFromMs(counter)

        toneGenerator?.release()
        toneGenerator = null
        //bubbleBinding.timerCounter = getTimeStringFromMs(counter)
        Toast.makeText(this, "Contador reiniciado", Toast.LENGTH_SHORT).show()
    }

    private fun isOverCloseButton(): Boolean {
        val bubbleLocation = IntArray(2)
        bubbleView.getLocationOnScreen(bubbleLocation) // Obtiene las coordenadas absolutas de la burbuja
        val bubbleCenterX = (bubbleLocation[0] + bubbleView.width / 2)
        val bubbleCenterY = (bubbleLocation[1] + bubbleView.height / 2)

        val closeLocation = IntArray(2)
        closeView.getLocationOnScreen(closeLocation) // Obtiene las coordenadas absolutas del botón de cierre
        val closeCenterX = (closeLocation[0] + closeView.width / 2)
        val closeCenterY = (closeLocation[1] + closeView.height / 2)

        // Calcula la distancia entre las coordenadas de la burbuja y la "X"
        val distance = Math.sqrt(
            Math.pow((bubbleCenterX - closeCenterX).toDouble(), 2.0) +
                    Math.pow((bubbleCenterY - closeCenterY).toDouble(), 2.0)
        )

        Log.d("DISTANCE", "bubbleCenter: ${bubbleCenterX} and closeCenter: ${closeCenterX}. Distance is ${distance}")

        return distance < 150
    }

    inner class BubbleTouchListener : View.OnTouchListener {
        private var initialX = 0
        private var initialY = 0
        private var initialTouchX = 0f
        private var initialTouchY = 0f

        private var startedToDrag: Boolean = false

        override fun onTouch(v: View?, event: MotionEvent): Boolean {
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
                    windowManager.updateViewLayout(bubbleView, bubbleParams)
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
    }
}