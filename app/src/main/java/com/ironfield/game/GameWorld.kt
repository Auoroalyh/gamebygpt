
package com.ironfield.game

import kotlin.math.*
import kotlin.random.Random

enum class Team {
    BLUE, RED
}

data class Soldier(
    val id: Int,
    val team: Team,
    var x: Float,
    var y: Float,
    var targetX: Float,
    var targetY: Float,
    var energy: Float = 1f,
    var phase: Float = 0f
)

data class Decoration(
    val x: Float,
    val y: Float,
    val type: Int,
    val size: Float,
    val shade: Float
)

class GameWorld {

    val width = 1600f
    val height = 1000f

    val units = mutableListOf<Soldier>()
    val decorations = mutableListOf<Decoration>()

    val objectiveX = 800f
    val objectiveY = 500f

    var blueScore = 0f
    var redScore = 0f

    var paused = false
    var winner: Team? = null

    private var nextId = 0
    private var elapsed = 0f

    init {
        reset()
    }

    fun reset() {
        units.clear()
        decorations.clear()

        blueScore = 0f
        redScore = 0f
        elapsed = 0f
        winner = null
        nextId = 0

        generateMap()
        generateUnits()
    }

    private fun generateMap() {
        val random = Random(42)

        repeat(250) {
            val x = random.nextFloat() * width
            val y = random.nextFloat() * height

            val nearRoad =
                abs(y - 500f) < 75f ||
                abs(x - 800f) < 65f

            if (!nearRoad) {
                decorations.add(
                    Decoration(
                        x = x,
                        y = y,
                        type = random.nextInt(3),
                        size = 8f + random.nextFloat() * 18f,
                        shade = random.nextFloat()
                    )
                )
            }
        }
    }

    private fun generateUnits() {
        repeat(12) { i ->

            val y = 300f + (i % 4) * 125f

            addSoldier(
                Team.BLUE,
                150f + (i / 4) * 45f,
                y
            )

            addSoldier(
                Team.RED,
                1450f - (i / 4) * 45f,
                y + 35f
            )
        }
    }

    private fun addSoldier(
        team: Team,
        x: Float,
        y: Float
    ) {
        units.add(
            Soldier(
                id = nextId++,
                team = team,
                x = x,
                y = y,
                targetX = objectiveX,
                targetY = objectiveY,
                phase = Random.nextFloat() * 6.28f
            )
        )
    }

    // 玩家给蓝队下达移动命令
    fun commandMove(x: Float, y: Float) {

        val blueUnits = units.filter {
            it.team == Team.BLUE
        }

        blueUnits.forEachIndexed { index, unit ->

            val angle = index * 2.399f

            unit.targetX = (
                x + cos(angle) * 55f
            ).coerceIn(30f, width - 30f)

            unit.targetY = (
                y + sin(angle) * 55f
            ).coerceIn(30f, height - 30f)
        }
    }

    private fun distanceSquared(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float
    ): Float {

        val dx = x1 - x2
        val dy = y1 - y2

        return dx * dx + dy * dy
    }

    fun update(deltaTime: Float) {

        if (paused || winner != null) return

        val dt = deltaTime.coerceIn(0f, 0.04f)

        elapsed += dt

        units.forEach { unit ->

            unit.phase += dt * 3f

            val nearestEnemy = units
                .asSequence()
                .filter { it.team != unit.team }
                .minByOrNull {
                    distanceSquared(
                        unit.x,
                        unit.y,
                        it.x,
                        it.y
                    )
                }

            // 红队自动向中央区域移动
            if (unit.team == Team.RED) {

                unit.targetX = objectiveX + 75f

                unit.targetY =
                    objectiveY +
                    sin(unit.id * 1.7f + elapsed * 0.3f) * 145f
            }

            val dx = unit.targetX - unit.x
            val dy = unit.targetY - unit.y

            val distance = sqrt(dx * dx + dy * dy)

            if (distance > 2f) {

                val speed =
                    if (
                        nearestEnemy != null &&
                        distanceSquared(
                            unit.x,
                            unit.y,
                            nearestEnemy.x,
                            nearestEnemy.y
                        ) < 125f * 125f
                    ) 19f else 48f

                unit.x += dx / distance * speed * dt
                unit.y += dy / distance * speed * dt
            }

            // 抽象的战斗状态反馈
            if (
                nearestEnemy != null &&
                distanceSquared(
                    unit.x,
                    unit.y,
                    nearestEnemy.x,
                    nearestEnemy.y
                ) < 95f * 95f
            ) {
                unit.energy =
                    (unit.energy - dt * 0.018f)
                        .coerceAtLeast(0.35f)

            } else {

                unit.energy =
                    (unit.energy + dt * 0.008f)
                        .coerceAtMost(1f)
            }
        }

        updateObjective(dt)
    }

    private fun updateObjective(dt: Float) {

        val blueNear = units.count {
            it.team == Team.BLUE &&
            distanceSquared(
                it.x,
                it.y,
                objectiveX,
                objectiveY
            ) < 180f * 180f
        }

        val redNear = units.count {
            it.team == Team.RED &&
            distanceSquared(
                it.x,
                it.y,
                objectiveX,
                objectiveY
            ) < 180f * 180f
        }

        if (blueNear > redNear) {
            blueScore = (blueScore + dt * 2.2f)
                .coerceAtMost(100f)
        }

        if (redNear > blueNear) {
            redScore = (redScore + dt * 2.2f)
                .coerceAtMost(100f)
        }

        if (blueScore >= 100f) {
            winner = Team.BLUE
        }

        if (redScore >= 100f) {
            winner = Team.RED
        }
    }
}
