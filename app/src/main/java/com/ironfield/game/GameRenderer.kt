
package com.ironfield.game

import android.graphics.*
import kotlin.random.Random
import kotlin.math.*

class GameRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(
            "sans-serif",
            Typeface.BOLD
        )
    }

    private val random = Random(19)

    private val groundDots = mutableListOf<Decoration>()

    fun prepare(world: GameWorld) {

        groundDots.clear()

        repeat(850) {

            groundDots.add(
                Decoration(
                    x = random.nextFloat() * world.width,
                    y = random.nextFloat() * world.height,
                    type = 0,
                    size = 1.2f + random.nextFloat() * 2.2f,
                    shade = random.nextFloat()
                )
            )
        }
    }

    fun drawWorld(
        canvas: Canvas,
        world: GameWorld
    ) {

        drawGround(canvas, world)
        drawRoads(canvas, world)
        drawDecorations(canvas, world)
        drawObjective(canvas, world)
        drawUnits(canvas, world)
        drawVignette(canvas, world)
    }

    private fun drawGround(
        canvas: Canvas,
        world: GameWorld
    ) {

        paint.shader = LinearGradient(
            0f,
            0f,
            world.width,
            world.height,
            intArrayOf(
                Color.rgb(88, 119, 78),
                Color.rgb(67, 99, 68),
                Color.rgb(83, 108, 72)
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawRect(
            0f,
            0f,
            world.width,
            world.height,
            paint
        )

        paint.shader = null

        groundDots.forEach {

            paint.color =
                if (it.shade > 0.5f) {
                    0x267D9A61
                } else {
                    0x1C263E2D
                }

            canvas.drawCircle(
                it.x,
                it.y,
                it.size,
                paint
            )
        }
    }

    private fun drawRoads(
        canvas: Canvas,
        world: GameWorld
    ) {

        paint.color = Color.rgb(133, 119, 91)

        canvas.drawRect(
            0f, 454f,
            world.width, 546f,
            paint
        )

        canvas.drawRect(
            754f, 0f,
            846f, world.height,
            paint
        )

        paint.color = 0x22F4E2B8

        canvas.drawRect(
            0f, 454f,
            world.width, 460f,
            paint
        )

        canvas.drawRect(
            754f, 0f,
            760f, world.height,
            paint
        )

        paint.color = 0x3043372A

        canvas.drawRect(
            0f, 546f,
            world.width, 553f,
            paint
        )

        canvas.drawRect(
            846f, 0f,
            853f, world.height,
            paint
        )
    }

    private fun drawDecorations(
        canvas: Canvas,
        world: GameWorld
    ) {

        world.decorations.forEach { d ->

            when (d.type) {

                0 -> drawTree(canvas, d)

                1 -> drawRock(canvas, d)

                else -> drawBush(canvas, d)
            }
        }

        drawBuilding(canvas, 340f, 220f, 95f, 65f)
        drawBuilding(canvas, 1190f, 710f, 110f, 72f)
        drawBuilding(canvas, 1080f, 180f, 72f, 58f)
    }

    private fun drawTree(
        canvas: Canvas,
        d: Decoration
    ) {

        paint.color = 0x55302B20

        canvas.drawOval(
            d.x - d.size * 0.65f,
            d.y + d.size * 0.35f,
            d.x + d.size * 0.8f,
            d.y + d.size * 0.9f,
            paint
        )

        paint.color = Color.rgb(78, 70, 49)

        canvas.drawRoundRect(
            d.x - 3f,
            d.y - 2f,
            d.x + 3f,
            d.y + d.size,
            3f,
            3f,
            paint
        )

        paint.color =
            if (d.shade > 0.5f) {
                Color.rgb(48, 91, 56)
            } else {
                Color.rgb(57, 105, 61)
            }

        canvas.drawCircle(
            d.x,
            d.y - d.size * 0.25f,
            d.size,
            paint
        )

        paint.color = 0x553E7847

        canvas.drawCircle(
            d.x - d.size * 0.25f,
            d.y - d.size * 0.5f,
            d.size * 0.58f,
            paint
        )

        paint.color = 0x335E9A61

        canvas.drawCircle(
            d.x + d.size * 0.3f,
            d.y - d.size * 0.3f,
            d.size * 0.4f,
            paint
        )
    }

    private fun drawRock(
        canvas: Canvas,
        d: Decoration
    ) {

        paint.color = 0x55302B20

        canvas.drawOval(
            d.x - d.size,
            d.y,
            d.x + d.size,
            d.y + d.size * 0.5f,
            paint
        )

        paint.shader = LinearGradient(
            d.x,
            d.y - d.size,
            d.x,
            d.y + d.size,
            Color.rgb(142, 145, 127),
            Color.rgb(75, 82, 72),
            Shader.TileMode.CLAMP
        )

        canvas.drawOval(
            d.x - d.size,
            d.y - d.size * 0.5f,
            d.x + d.size,
            d.y + d.size * 0.35f,
            paint
        )

        paint.shader = null
    }

    private fun drawBush(
        canvas: Canvas,
        d: Decoration
    ) {

        paint.color = 0x55302B20

        canvas.drawOval(
            d.x - d.size,
            d.y,
            d.x + d.size,
            d.y + d.size * 0.45f,
            paint
        )

        paint.color = Color.rgb(57, 91, 52)

        canvas.drawCircle(
            d.x,
            d.y,
            d.size * 0.65f,
            paint
        )

        canvas.drawCircle(
            d.x - d.size * 0.35f,
            d.y + 2f,
            d.size * 0.45f,
            paint
        )

        canvas.drawCircle(
            d.x + d.size * 0.35f,
            d.y + 2f,
            d.size * 0.42f,
            paint
        )
    }

    private fun drawBuilding(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {

        paint.color = 0x55302920

        canvas.drawRoundRect(
            x - 5f,
            y + 7f,
            x + width + 5f,
            y + height + 10f,
            8f,
            8f,
            paint
        )

        paint.color = Color.rgb(112, 105, 88)

        canvas.drawRect(
            x,
            y,
            x + width,
            y + height,
            paint
        )

        paint.color = Color.rgb(151, 139, 111)

        canvas.drawRect(
            x + 5f,
            y + 5f,
            x + width - 5f,
            y + 12f,
            paint
        )

        paint.color = Color.rgb(65, 69, 61)

        canvas.drawRect(
            x + width * 0.2f,
            y + height * 0.35f,
            x + width * 0.38f,
            y + height * 0.65f,
            paint
        )

        canvas.drawRect(
            x + width * 0.62f,
            y + height * 0.35f,
            x + width * 0.8f,
            y + height * 0.65f,
            paint
        )
    }

    private fun drawObjective(
        canvas: Canvas,
        world: GameWorld
    ) {

        val x = world.objectiveX
        val y = world.objectiveY

        paint.color = 0x44332A1C

        canvas.drawCircle(x, y + 8f, 91f, paint)

        paint.color = 0x337CE2C0

        canvas.drawCircle(x, y, 82f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = 0xAAE6D8A5

        canvas.drawCircle(x, y, 70f, paint)

        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(223, 210, 166)

        canvas.drawCircle(x, y, 7f, paint)

        paint.color = Color.rgb(241, 230, 194)

        canvas.drawRect(
            x - 2f,
            y - 43f,
            x + 2f,
            y - 4f,
            paint
        )

        paint.color = Color.rgb(87, 139, 178)

        val flag = Path().apply {
            moveTo(x + 2f, y - 43f)
            lineTo(x + 37f, y - 33f)
            lineTo(x + 2f, y - 22f)
            close()
        }

        canvas.drawPath(flag, paint)
    }

    private fun drawUnits(
        canvas: Canvas,
        world: GameWorld
    ) {

        world.units.forEach { unit ->

            val blue = unit.team == Team.BLUE

            val main =
                if (blue) Color.rgb(71, 151, 205)
                else Color.rgb(205, 91, 75)

            val dark =
                if (blue) Color.rgb(34, 79, 111)
                else Color.rgb(112, 48, 43)

            val bob = sin(unit.phase) * 1.5f

            // Ground shadow
            paint.color = 0x66302A20

            canvas.drawOval(
                unit.x - 12f,
                unit.y + 7f,
                unit.x + 13f,
                unit.y + 14f,
                paint
            )

            // Body
            paint.color = dark

            canvas.drawRoundRect(
                unit.x - 9f,
                unit.y - 7f + bob,
                unit.x + 9f,
                unit.y + 9f + bob,
                6f,
                6f,
                paint
            )

            // Main body color
            paint.color = main

            canvas.drawCircle(
                unit.x,
                unit.y - 2f + bob,
                7f,
                paint
            )

            // Helmet highlight
            paint.color =
                if (blue) 0xFFB8DDF0.toInt()
                else 0xFFF0C1A9.toInt()

            canvas.drawCircle(
                unit.x - 2f,
                unit.y - 5f + bob,
                2.5f,
                paint
            )

            paint.color = dark

            canvas.drawRoundRect(
                unit.x - 10f,
                unit.y - 13f + bob,
                unit.x + 10f,
                unit.y - 7f + bob,
                3f,
                3f,
                paint
            )

            // Energy indicator
            paint.color = 0xAA18211D.toInt()

            canvas.drawRoundRect(
                unit.x - 9f,
                unit.y + 16f,
                unit.x + 9f,
                unit.y + 19f,
                2f,
                2f,
                paint
            )

            paint.color =
                if (blue) 0xFF8FD2E9.toInt()
                else 0xFFE9A18B.toInt()

            canvas.drawRoundRect(
                unit.x - 9f,
                unit.y + 16f,
                unit.x - 9f + 18f * unit.energy,
                unit.y + 19f,
                2f,
                2f,
                paint
            )
        }
    }

    private fun drawVignette(
        canvas: Canvas,
        world: GameWorld
    ) {

        paint.shader = RadialGradient(
            world.width / 2f,
            world.height / 2f,
            world.width * 0.72f,
            intArrayOf(
                Color.TRANSPARENT,
                0x330D1716
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawRect(
            0f,
            0f,
            world.width,
            world.height,
            paint
        )

        paint.shader = null
    }

    fun drawHud(
        canvas: Canvas,
        width: Float,
        height: Float,
        world: GameWorld,
        density: Float
    ) {

        val pad = 14f * density

        paint.color = 0xCC17211F.toInt()

        canvas.drawRoundRect(
            pad,
            pad,
            pad + 124f * density,
            pad + 38f * density,
            12f,
            12f,
            paint
        )

        canvas.drawRoundRect(
            width - pad - 124f * density,
            pad,
            width - pad,
            pad + 38f * density,
            12f,
            12f,
            paint
        )

        textPaint.textSize = 12f * density
        textPaint.color = Color.WHITE

        canvas.drawText(
            if (world.paused) "▶  RESUME" else "Ⅱ  PAUSE",
            pad + 13f * density,
            pad + 24f * density,
            textPaint
        )

        canvas.drawText(
            "↻  RESET",
            width - pad - 91f * density,
            pad + 24f * density,
            textPaint
        )

        // Capture progress
        val barW = 180f * density
        val barY = height - 24f * density

        paint.color = 0xAA17211F.toInt()

        canvas.drawRoundRect(
            width / 2f - barW,
            barY - 9f * density,
            width / 2f + barW,
            barY + 9f * density,
            9f,
            9f,
            paint
        )

        paint.color = Color.rgb(77, 155, 204)

        canvas.drawRoundRect(
            width / 2f - barW,
            barY - 9f * density,
            width / 2f - barW +
                barW * 2f * (world.blueScore / 100f),
            barY + 9f * density,
            9f,
            9f,
            paint
        )

        paint.color = Color.rgb(205, 91, 75)

        canvas.drawRoundRect(
            width / 2f + barW -
                barW * (world.redScore / 100f),
            barY - 9f * density,
            width / 2f + barW,
            barY + 9f * density,
            9f,
            9f,
            paint
        )

        textPaint.textSize = 10f * density
        textPaint.color = 0xFFE8E6D9.toInt()
        textPaint.textAlign = Paint.Align.CENTER

        canvas.drawText(
            "CONTROL POINT",
            width / 2f,
            23f * density,
            textPaint
        )

        if (world.winner != null) {

            paint.color = 0xBB101817.toInt()

            canvas.drawRect(
                0f,
                0f,
                width,
                height,
                paint
            )

            textPaint.textSize = 28f * density
            textPaint.color = Color.WHITE

            canvas.drawText(
                if (world.winner == Team.BLUE)
                    "BLUE TEAM WINS"
                else
                    "RED TEAM WINS",
                width / 2f,
                height / 2f,
                textPaint
            )

            textPaint.textSize = 12f * density

            canvas.drawText(
                "Tap RESET to play again",
                width / 2f,
                height / 2f + 28f * density,
                textPaint
            )
        }

        textPaint.textAlign = Paint.Align.LEFT
    }
}
