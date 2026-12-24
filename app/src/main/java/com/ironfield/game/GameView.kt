
package com.ironfield.game

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class GameView(context: Context) : View(context) {

    private val world = GameWorld()
    private val renderer = GameRenderer()

    private var running = true
    private var lastFrame = 0L

    private var zoom = 1f
    private var offsetX = 0f
    private var offsetY = 0f
    private var cameraReady = false

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var lastY = 0f

    private var dragging = false
    private var pinchDistance = 0f

    private val density =
        resources.displayMetrics.density

    init {
        isFocusable = true
        renderer.prepare(world)
    }

    fun pauseGame() {
        running = false
    }

    fun resumeGame() {
        running = true
        lastFrame = 0L
        invalidate()
    }

    private fun worldScale(): Float {
        return min(
            width / world.width,
            height / world.height
        ) * zoom
    }

    private fun initializeCamera() {

        if (width <= 0 || height <= 0) return

        val scale = worldScale()

        offsetX = (width - world.width * scale) / 2f
        offsetY = (height - world.height * scale) / 2f

        cameraReady = true
    }

    override fun onSizeChanged(
        w: Int,
        h: Int,
        oldw: Int,
        oldh: Int
    ) {
        super.onSizeChanged(w, h, oldw, oldh)
        cameraReady = false
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val now = System.nanoTime()

        val dt =
            if (lastFrame == 0L) {
                0f
            } else {
                (now - lastFrame) / 1_000_000_000f
            }

        lastFrame = now

        if (running) {
            world.update(dt)
        }

        canvas.drawColor(
            android.graphics.Color.rgb(20, 29, 31)
        )

        if (!cameraReady) {
            initializeCamera()
        }

        val scale = worldScale()

        val save = canvas.save()

        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        renderer.drawWorld(canvas, world)

        canvas.restoreToCount(save)

        renderer.drawHud(
            canvas,
            width.toFloat(),
            height.toFloat(),
            world,
            density
        )

        if (running) {
            postInvalidateOnAnimation()
        }
    }

    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {

                downX = event.x
                downY = event.y

                lastX = event.x
                lastY = event.y

                dragging = false

                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {

                if (event.pointerCount >= 2) {

                    pinchDistance = hypot(
                        event.getX(0) - event.getX(1),
                        event.getY(0) - event.getY(1)
                    )
                }

                return true
            }

            MotionEvent.ACTION_MOVE -> {

                if (event.pointerCount >= 2) {

                    val newDistance = hypot(
                        event.getX(0) - event.getX(1),
                        event.getY(0) - event.getY(1)
                    )

                    if (pinchDistance > 0f) {

                        zoom = (
                            zoom * newDistance / pinchDistance
                        ).coerceIn(0.42f, 1.5f)
                    }

                    pinchDistance = newDistance

                    invalidate()

                    return true
                }

                val dx = event.x - lastX
                val dy = event.y - lastY

                if (
                    hypot(
                        event.x - downX,
                        event.y - downY
                    ) > 8f * density
                ) {
                    dragging = true
                }

                if (dragging) {

                    offsetX += dx
                    offsetY += dy

                    invalidate()
                }

                lastX = event.x
                lastY = event.y

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {

                pinchDistance = 0f

                if (event.pointerCount > 1) {

                    val index =
                        if (event.actionIndex == 0) 1 else 0

                    lastX = event.getX(index)
                    lastY = event.getY(index)

                    downX = lastX
                    downY = lastY
                }

                return true
            }

            MotionEvent.ACTION_UP -> {

                if (!dragging && event.pointerCount == 1) {

                    handleTap(event.x, event.y)
                }

                dragging = false
                pinchDistance = 0f

                performClick()
                invalidate()

                return true
            }
        }

        return true
    }

    private fun handleTap(x: Float, y: Float) {

        val pad = 14f * density

        // Pause button
        if (
            x < pad + 124f * density &&
            y < pad + 38f * density
        ) {

            world.paused = !world.paused
            return
        }

        // Reset button
        if (
            x > width - pad - 124f * density &&
            y < pad + 38f * density
        ) {

            world.reset()
            renderer.prepare(world)
            return
        }

        // Convert screen coordinates into world coordinates
        val scale = worldScale()

        val worldX = (
            (x - offsetX) / scale
        ).coerceIn(0f, world.width)

        val worldY = (
            (y - offsetY) / scale
        ).coerceIn(0f, world.height)

        world.commandMove(worldX, worldY)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
