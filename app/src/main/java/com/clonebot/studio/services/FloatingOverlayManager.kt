package com.clonebot.studio.services

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView

import com.clonebot.studio.R

class FloatingOverlayManager(private val context: Context) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: View? = null

    @SuppressLint("InflateParams")
    fun showOverlay(instanceName: String, statusText: String, onPauseTakeover: () -> Unit, onStop: () -> Unit) {
        if (overlayView != null) return

        try {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 100
            }

            // Create pill view programmatically to guarantee complete self-containment without XML inflation issues
            val container = android.widget.LinearLayout(context).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                setPadding(28, 16, 28, 16)
                setBackgroundColor(android.graphics.Color.parseColor("#CC131C31"))
                elevation = 16f
            }

            val text = TextView(context).apply {
                text = "🤖 $instanceName: $statusText"
                setTextColor(android.graphics.Color.parseColor("#00E5FF"))
                textSize = 13f
                setPadding(0, 0, 24, 0)
            }

            val pauseBtn = Button(context).apply {
                text = "Takeover"
                textSize = 11f
                minWidth = 0
                minimumWidth = 0
                setOnClickListener { onPauseTakeover() }
            }

            val stopBtn = Button(context).apply {
                text = "STOP"
                textSize = 11f
                setTextColor(android.graphics.Color.parseColor("#FF1744"))
                minWidth = 0
                minimumWidth = 0
                setOnClickListener {
                    onStop()
                    hideOverlay()
                }
            }

            container.addView(text)
            container.addView(pauseBtn)
            container.addView(stopBtn)

            overlayView = container
            windowManager.addView(overlayView, params)
        } catch (e: Exception) {
            // Overlay permission might not be granted yet
        }
    }

    fun hideOverlay() {
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView)
            } catch (e: Exception) {}
            overlayView = null
        }
    }
}
