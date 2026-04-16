package com.example.experiment4

import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnClick: Button
    private lateinit var btnLongPress: Button
    private lateinit var btnDoubleTap: Button
    private lateinit var btnReset: Button
    private lateinit var gestureArea: TextView

    private lateinit var gestureDetector: GestureDetector

    private lateinit var doubleTapDetector: GestureDetector

    companion object {
        private const val SWIPE_THRESHOLD = 100
        private const val SWIPE_VELOCITY_THRESHOLD = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus     = findViewById(R.id.tvStatus)
        btnClick     = findViewById(R.id.btnClick)
        btnLongPress = findViewById(R.id.btnLongPress)
        btnDoubleTap = findViewById(R.id.btnDoubleTap)
        btnReset     = findViewById(R.id.btnReset)
        gestureArea  = findViewById(R.id.gestureArea)

        btnClick.setOnClickListener {
            updateStatus("✅ Simple Click Detected!")
            showToast("Button Clicked")
        }

        btnLongPress.setOnLongClickListener {
            updateStatus("🖐 Long Press Detected on Button!")
            showToast("Long Press Detected")
            true   // return true to consume the event
        }

        btnReset.setOnClickListener {
            updateStatus("Interact with buttons or gesture area")
            showToast("Status Reset")
        }

        doubleTapDetector = GestureDetector(this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    updateStatus("👆👆 Double Tap Detected on Button!")
                    showToast("Double Tap on Button")
                    return true
                }

                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    updateStatus("☝ Single Tap on Double Tap Button")
                    showToast("Single Tap (try Double Tap)")
                    return true
                }
            })

        btnDoubleTap.setOnTouchListener { _, event ->
            doubleTapDetector.onTouchEvent(event)
            true
        }

        gestureDetector = GestureDetector(this,
            object : GestureDetector.SimpleOnGestureListener() {

                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    updateStatus("☝ Single Tap in Gesture Area")
                    showToast("Single Tap")
                    return true
                }

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    updateStatus("👆👆 Double Tap in Gesture Area")
                    showToast("Double Tap Detected")
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    updateStatus("🖐 Long Press in Gesture Area")
                    showToast("Long Press in Gesture Area")
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    val diffX = e2.x - (e1?.x ?: 0f)
                    val diffY = e2.y - (e1?.y ?: 0f)

                    return if (abs(diffX) > abs(diffY)) {
                        if (abs(diffX) > SWIPE_THRESHOLD &&
                            abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffX > 0) {
                                updateStatus("👉 Swipe Right Detected")
                                showToast("Swipe Right")
                            } else {
                                updateStatus("👈 Swipe Left Detected")
                                showToast("Swipe Left")
                            }
                            true
                        } else false
                    } else {
                        if (abs(diffY) > SWIPE_THRESHOLD &&
                            abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffY > 0) {
                                updateStatus("👇 Swipe Down Detected")
                                showToast("Swipe Down")
                            } else {
                                updateStatus("👆 Swipe Up Detected")
                                showToast("Swipe Up")
                            }
                            true
                        } else false
                    }
                }

                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    distanceX: Float,
                    distanceY: Float
                ): Boolean {
                    updateStatus("↔ Scroll / Drag Detected")
                    return true
                }
            })

        gestureArea.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // finger touches screen
                true
            }
            MotionEvent.ACTION_MOVE -> {
                // finger moves on screen
                true
            }
            MotionEvent.ACTION_UP -> {
                // finger lifts off screen
                true
            }
            else -> super.onTouchEvent(event)
        }
    }

    private fun updateStatus(message: String) {
        tvStatus.text = message
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
