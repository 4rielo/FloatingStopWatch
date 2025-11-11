package com.ascarafia.floatingstopwatch.ui.presentation.bubbleService

import android.R
import android.app.ActionBar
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
import android.util.DisplayMetrics
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import androidx.core.util.TypedValueCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.ranges.coerceIn

class BubbleServiceComposable: Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "bubble_service_channel"
        private val MIN_BUBBLE_WIDTH_DP = 150.dp
        private val MAX_BUBBLE_WIDTH_DP_INITIAL_GUESS = 400.dp
    }

    private lateinit var timerConfiguration: StopwatchConfig

    private lateinit var windowManager: WindowManager

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    private var isTimerRunning = false
    private var counter by mutableLongStateOf(0L)
    private var setCounter by mutableLongStateOf(0L)

    //private var timerCounter = getTimeStringFromMs(counter)

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private var lastClickTime = 0L
    private val doubleClickInterval = 300

    private lateinit var bubbleView: ComposeView
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private var bubbleViewBackgroundColor by mutableStateOf(Color.LightGray.copy(alpha = 0.5f))
    private var closeBubbleViewBackgroundColor by mutableStateOf(Color.LightGray.copy(alpha = 0.7f))
    private var bubbleViewFontColor by mutableStateOf(Color.Black)


    private lateinit var closeView: ComposeView
    private lateinit var closeParams: WindowManager.LayoutParams

    private var wakeLock: PowerManager.WakeLock? = null

    private var toneGenerator: ToneGenerator? = null

    private var bubbleScale by mutableStateOf(1f)
    private var bubbleWidthDp by mutableStateOf(MIN_BUBBLE_WIDTH_DP)
    private var maxScreenPossibleWidthDp: Dp = MAX_BUBBLE_WIDTH_DP_INITIAL_GUESS

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val config = intent?.getStringExtra("CONFIG")
        timerConfiguration = StopwatchConfig.fromJson(config)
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
        maxScreenPossibleWidthDp = getScreenMaxWidthDp(this)

        savedStateRegistryController.performRestore(null)

        bubbleView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@BubbleServiceComposable)
            setViewTreeSavedStateRegistryOwner(this@BubbleServiceComposable)

            setContent {
                BubbleContent(
                    counter = counter,
                    currentScale = bubbleScale,
                    baseWidth = bubbleWidthDp,
                    onDrag = { deltaX, deltaY ->
                        updateBubblePosition(deltaX, deltaY)
                        if (isOverCloseButton()) {
                            closeBubbleViewBackgroundColor = closeBubbleViewBackgroundColor.copy(alpha = 1f)
                        } else {
                            closeBubbleViewBackgroundColor = closeBubbleViewBackgroundColor.copy(alpha = 0.6f)
                        }
                    },
                    onTap = {
                        handleClick()
                    },
                    onZoom = { zoomFactor ->
                        val newWidth = (bubbleWidthDp * zoomFactor)
                            .coerceIn(MIN_BUBBLE_WIDTH_DP, maxScreenPossibleWidthDp)

                        bubbleWidthDp = newWidth

                        bubbleScale = (bubbleScale * zoomFactor).coerceIn(1f, 2f)

                        updateWindowParamsSize(newWidth)
                    },
                    onDragStart = { closeView.visibility = View.VISIBLE },
                    onDragEnd = {
                        closeView.visibility = View.GONE
                        if (isOverCloseButton()) {
                            stopSelf()
                        }
                    }
                )
            }
        }

        closeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@BubbleServiceComposable)
            setViewTreeSavedStateRegistryOwner(this@BubbleServiceComposable)

            setContent { CloseBubbleImage() }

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

        lifecycleRegistry.currentState = Lifecycle.State.STARTED

        windowManager.addView(bubbleView, bubbleParams)
        windowManager.addView(closeView, closeParams)

        runnable = object : Runnable {
            override fun run() {
                counter++
                handler.postDelayed(this, 100)

                if (timerConfiguration.hasRestAlarm && (counter % (timerConfiguration.restTimeAlarm * 10)) == 0L) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                }
            }
        }
    }

    private fun updateWindowParamsSize(newWidthDp: Dp) { //, newHeightDp: Dp) {
        if (!::bubbleView.isInitialized || !::bubbleParams.isInitialized) return

        val newWidth = newWidthDp.coerceIn(MIN_BUBBLE_WIDTH_DP, maxScreenPossibleWidthDp)
        val deviceMetrics: DisplayMetrics = resources.displayMetrics
        val newWidthPx = TypedValueCompat.dpToPx(newWidth.value, deviceMetrics).roundToInt()

        if (bubbleParams.width != newWidthPx) {
            bubbleParams.width = newWidthPx
            bubbleParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            windowManager.updateViewLayout(bubbleView, bubbleParams)
            Log.d("BubbleZoom", "WindowParams updated: ${bubbleParams.width}px x ${bubbleParams.height}px")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bubbleView.isInitialized) { windowManager.removeView(bubbleView) }

        if (::closeView.isInitialized) { windowManager.removeView(closeView) }

        detenerTimer()
        resetTimer()
        toneGenerator?.release()
        toneGenerator = null

        wakeLock?.release()

        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
    }

    private fun getScreenMaxWidthDp(context: Context): Dp {
        val displayMetrics = DisplayMetrics()
        val windowManagerService = context.getSystemService(WINDOW_SERVICE) as WindowManager
        val defaultDisplay: Display? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            windowManager.defaultDisplay
            //context.display
        } else {
            @Suppress("DEPRECATION")
            windowManagerService.defaultDisplay
        }
        @Suppress("DEPRECATION")
        defaultDisplay?.getRealMetrics(displayMetrics)
        return (displayMetrics.widthPixels / displayMetrics.density).dp
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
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
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setOngoing(true) // No se puede deslizar para cerrar
            .build()
    }

    private fun createNotificationChannel(): String {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Bubble Service Channel",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
        return CHANNEL_ID
    }

    @Composable
    fun BubbleContent(
        counter: Long,
        currentScale: Float,
        baseWidth: Dp,
        onDrag: (Int, Int) -> Unit,
        onTap: () -> Unit,
        onZoom: (zoomFactor: Float) -> Unit,
        onDragStart: () -> Unit,
        onDragEnd: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .background(bubbleViewBackgroundColor, shape = RoundedCornerShape(12.dp))
                .width(baseWidth)
                .wrapContentHeight()
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, rotationChange ->
                        onZoom(zoom)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onTap() }
                    )
                }
//                .pointerInput(Unit) {
//                    detectDragGestures(
//                        onDragStart = {
//                            onDragStart()
//                        },
//                        onDrag = { change, dragAmount ->
//                            //change.consume()
//                            onDrag(dragAmount.x.roundToInt(), dragAmount.y.roundToInt())
//                        },
//                        onDragEnd = {
//                            onDragEnd()
//                        }
//                    )
//                }
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight(),
            ) {
                if (timerConfiguration.hasSetCounter) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SetCounter(
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = {
                                            onDragStart()
                                        },
                                        onDrag = { change, dragAmount ->
                                            //change.consume()
                                            onDrag(
                                                dragAmount.x.roundToInt(),
                                                dragAmount.y.roundToInt()
                                            )
                                        },
                                        onDragEnd = {
                                            onDragEnd()
                                        }
                                    )
                                },
                            currentScale
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        onDragStart()
                                    },
                                    onDrag = { change, dragAmount ->
                                        //change.consume()
                                        onDrag(
                                            dragAmount.x.roundToInt(),
                                            dragAmount.y.roundToInt()
                                        )
                                    },
                                    onDragEnd = {
                                        onDragEnd()
                                    }
                                )
                            },
                        text = getTimeStringFromMs(counter),
                        color = bubbleViewFontColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = (24 * currentScale).coerceIn(12f, 48f).sp
                    )
                }
            }
        }
    }

    @Composable
    private fun SetCounter(modifier: Modifier = Modifier, currentScale: Float) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .scale(currentScale)
                    .clickable(
                        enabled = true,
                        onClick = {
                            setCounter -= 1
                            if (setCounter < 0) setCounter = 0
                        }
                    ),
                imageVector = Icons.Filled.RemoveCircle,
                tint = bubbleViewFontColor,
                contentDescription = "Decrement Set"
            )
            Text(
                modifier = modifier,
                text = String.format("%d", setCounter),
                color = bubbleViewFontColor,
                fontWeight = FontWeight.Bold,
                fontSize = (24 * currentScale).coerceIn(12f, 48f).sp
            )
            Icon(
                modifier = Modifier
                    .scale(currentScale)
                    .clickable(
                        enabled = true,
                        onClick = {
                            setCounter += 1
                        }
                    ),
                imageVector = Icons.Filled.AddCircle,
                tint = bubbleViewFontColor,
                contentDescription = "Increment Set"
            )
        }
    }

    @Composable
    private fun CloseBubbleImage() {
        Row (
            modifier = Modifier
                .background(color = closeBubbleViewBackgroundColor, shape = RoundedCornerShape(50))
                .padding(15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                "Cerrar",
            color = bubbleViewFontColor)
            Icon(
                modifier = Modifier,
                imageVector = Icons.Filled.Close,
                tint = bubbleViewFontColor,
                contentDescription = "Close Bubble"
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

            if (timerConfiguration.autoIncrementSetOnStart) { setCounter += 1 }

            Toast.makeText(this, "Timer iniciado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun detenerTimer() {
        if (isTimerRunning) {
            isTimerRunning = false
            handler.removeCallbacks(runnable)

            toneGenerator?.release()
            toneGenerator = null

            if (timerConfiguration.autoIncrementSetOnReset) { setCounter += 1 }

            Toast.makeText(this, "Timer detenido", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetTimer() {
        bubbleViewBackgroundColor = Color.LightGray.copy(alpha = 0.5F)
        detenerTimer()
        counter = 0

        toneGenerator?.release()
        toneGenerator = null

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
        val distance = sqrt(
            (bubbleCenterX - closeCenterX).toDouble().pow(2.0) +
                    (bubbleCenterY - closeCenterY).toDouble().pow(2.0)
        )

        Log.d("DISTANCE", "bubbleCenter: ${bubbleCenterX} and closeCenter: ${closeCenterX}. Distance is ${distance}")

        return distance < 150
    }

    @Preview
    @Composable
    fun BubblePreview() {
//        BubbleContent(
//            counter,
//            onDrag = { deltaX, deltaY ->
//            },
//            currentScale = TODO(),
//            baseWidth = TODO(),
//            onTap = TODO(),
//            onTransform = TODO(),
//            onDragStart = TODO(),
//            onDragEnd = TODO()
//        )
    }
}

