package com.rift.engine.demo

import com.rift.engine.graphics.RenderContext
import com.rift.engine.input.EngineKey
import com.rift.engine.scene.Scene
import com.rift.engine.ui.UiButton
import com.rift.engine.ui.UiCanvas
import com.rift.engine.ui.UiLabel
import com.rift.engine.ui.UiPanel

/**
 * Finished, compact campaign wrapper for Echoes of Zero.
 *
 * The campaign deliberately composes existing Rift scenes instead of adding
 * a second runtime or bypassing the engine's scene, input, combat and physics APIs.
 */
class EchoesOfZeroMenuScene : Scene() {
    private val title = UiLabel(170f, 150f, 620f, 58f, "RIFT: ECHOES OF ZERO", 0xFFF6EAF2.toInt(), 34f, true)
    private val subtitle = UiLabel(190f, 215f, 580f, 34f, "A story about the world that forgot how to exist.", 0xFFD4C1D2.toInt(), 16f)
    private val start = UiButton(
        330f, 318f, 300f, 54f, "НОВАЯ ИГРА",
        onClick = { beginCampaign() },
        backgroundColor = 0xFF76263F.toInt()
    )
    private val continueButton = UiButton(
        330f, 382f, 300f, 50f, "ПРОДОЛЖИТЬ",
        onClick = { continueCampaign() },
        backgroundColor = 0xFF353044.toInt()
    )
    private val controls = UiLabel(
        180f, 456f, 600f, 24f,
        "WASD / стик — движение     E — взаимодействие",
        0xFFD6D0DA.toInt(), 14f
    )
    private val combatControls = UiLabel(
        180f, 482f, 600f, 24f,
        "SPACE — атака     SHIFT — уклонение     Q — умение",
        0xFFD6D0DA.toInt(), 14f
    )

    init {
        input.bindKey("start", EngineKey.ENTER)
        input.bindKey("start", EngineKey.SPACE)
        ui.add(title)
        ui.add(subtitle)
        ui.add(start)
        ui.add(continueButton)
        ui.add(controls)
        ui.add(combatControls)
    }

    override fun onEnter() {
        continueButton.visible = loadGameState("echoes-of-zero") &&
            gameState.boolean("campaign.started")
    }

    override fun update(deltaSeconds: Float) {
        if (input.wasPressed("start")) beginCampaign()
    }

    override fun render(context: RenderContext) {
        context.clear(0xFF090A12.toInt())
        val cx = context.width * 0.5f
        val cy = context.height * 0.43f
        context.drawRect(cx - 3f, cy - 122f, cx + 3f, cy + 122f, 0xFF8E173B.toInt())
        context.drawLine(cx - 2f, cy - 118f, cx + 2f, cy + 118f, 0xFFFF426B.toInt(), 2f)
        for (i in 0 until 18) {
            val side = if (i % 2 == 0) -1f else 1f
            val y = cy - 110f + i * 13f
            context.drawLine(cx + side * 8f, y, cx + side * (38f + (i % 4) * 9f), y - 9f, 0xFF63213B.toInt(), 2f)
        }
        super.render(context)
    }

    private fun beginCampaign() {
        gameState.clear()
        gameState.putBoolean("campaign.started", true)
        gameState.putString("campaign.chapter", "prologue")
        saveGameState("echoes-of-zero")
        requestSceneChange(HybridPrologueScene())
    }

    private fun continueCampaign() {
        val nextScene = when (gameState.string("campaign.chapter", "prologue")) {
            "trial" -> CombatTrialScene()
            "dungeon" -> DungeonTrialScene()
            "ending" -> EchoesOfZeroEndingScene()
            else -> HybridPrologueScene()
        }
        requestSceneChange(nextScene)
    }
}

/** Route-specific epilogue. Reaching this scene means the campaign is complete. */
class EchoesOfZeroEndingScene : Scene() {
    private val heading = UiLabel(100f, 118f, 760f, 54f, "", 0xFFFFE7EF.toInt(), 30f, true)
    private val bodyFirst = UiLabel(110f, 205f, 740f, 28f, "", 0xFFE5DCE8.toInt(), 15f)
    private val bodySecond = UiLabel(110f, 238f, 740f, 28f, "", 0xFFE5DCE8.toInt(), 15f)
    private val bodyThird = UiLabel(110f, 271f, 740f, 28f, "", 0xFFE5DCE8.toInt(), 15f)
    private val routeLabel = UiLabel(110f, 350f, 740f, 38f, "", 0xFFFFC0D0.toInt(), 16f, true)
    private val restart = UiButton(
        330f, 430f, 300f, 54f, "НОВАЯ ИГРА",
        onClick = { restartCampaign() },
        backgroundColor = 0xFF76263F.toInt()
    )
    private val menu = UiButton(
        330f, 495f, 300f, 48f, "ГЛАВНОЕ МЕНЮ",
        onClick = { requestSceneChange(EchoesOfZeroMenuScene()) },
        backgroundColor = 0xFF353044.toInt()
    )

    init {
        input.bindKey("restart", EngineKey.ENTER)
        ui.add(heading)
        ui.add(bodyFirst)
        ui.add(bodySecond)
        ui.add(bodyThird)
        ui.add(routeLabel)
        ui.add(restart)
        ui.add(menu)
    }

    override fun onEnter() {
        val relationship = gameState.int("story.relationship")
        val ending = endingForRelationship(relationship)
        heading.text = ending.first
        val wrapped = wrapEnding(ending.second)
        bodyFirst.text = wrapped.getOrElse(0) { "" }
        bodySecond.text = wrapped.getOrElse(1) { "" }
        bodyThird.text = wrapped.getOrElse(2) { "" }
        routeLabel.text = "СВЯЗЬ С МИРОЙ: $relationship   •   КАМПАНИЯ ЗАВЕРШЕНА"
        gameState.putString("campaign.ending", ending.first)
        gameState.putBoolean("campaign.completed", true)
        gameState.putString("campaign.chapter", "ending")
        saveGameState("echoes-of-zero")
    }

    override fun update(deltaSeconds: Float) {
        if (input.wasPressed("restart")) restartCampaign()
    }

    override fun render(context: RenderContext) {
        context.clear(0xFF0B0B14.toInt())
        val center = context.width * 0.5f
        context.drawRoundRect(center - 155f, 30f, center + 155f, 88f, 28f, 0xFF351527.toInt())
        context.drawLine(center - 120f, 58f, center + 120f, 58f, 0xFFFF456D.toInt(), 3f)
        context.drawText("ECHOES OF ZERO", center - 76f, 76f, 0xFFFFC2D1.toInt(), 14f, true)
        super.render(context)
    }

    private fun restartCampaign() {
        gameState.clear()
        gameState.putBoolean("campaign.started", true)
        gameState.putString("campaign.chapter", "prologue")
        saveGameState("echoes-of-zero")
        requestSceneChange(HybridPrologueScene())
    }

    private fun wrapEnding(value: String): List<String> {
        val lines = mutableListOf<String>()
        var line = ""
        value.replace('\n', ' ').split(Regex("\\s+")).forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (candidate.length > 76 && line.isNotEmpty()) {
                lines += line
                line = word
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) lines += line
        return lines.take(3)
    }

    companion object {
        internal fun endingForRelationship(relationship: Int): Pair<String, String> = when {
            relationship >= 2 -> "КОНЦОВКА: ДОВЕРИЕ" to
                "Мира не отступает, когда разлом начинает поглощать руины. Вместе вы закрываете его изнутри.\nВпервые за долгое время Лиза больше не одна."
            relationship <= -1 -> "КОНЦОВКА: ОДИНОЧЕСТВО" to
                "Мира уходит своим путём, а Лиза закрывает разлом сама. Мир спасён, но последнее эхо\nчужого голоса растворяется в тишине."
            else -> "КОНЦОВКА: НЕИЗВЕСТНОСТЬ" to
                "Разлом исчезает, не оставив ответа. Лиза и Мира расходятся, каждая сохранив свою тайну.\nГде-то далеко красная трещина вспыхивает снова."
        }
    }
}


/** Shared pause and settings overlay used by every active gameplay scene. */
internal class GamePauseMenu(
    private val owner: Scene,
    private val onMainMenu: () -> Unit
) {
    var isPaused: Boolean = false
        private set
    private var settingsVisible = false
    private var musicVolume = 0.42f

    private val toggleButton = UiButton(
        884f, 16f, 58f, 42f, "Ⅱ",
        onClick = { toggle() },
        backgroundColor = 0xBB252331.toInt()
    )
    private val pausePanel = UiPanel(250f, 142f, 460f, 316f, 0xEE11131F.toInt(), 18f)
    private val pauseTitle = UiLabel(150f, 28f, 160f, 34f, "ПАУЗА", 0xFFFFE7EF.toInt(), 26f, true)
    private val resumeButton = UiButton(
        100f, 88f, 260f, 48f, "ПРОДОЛЖИТЬ",
        onClick = { resume() },
        backgroundColor = 0xFF315A50.toInt()
    )
    private val settingsButton = UiButton(
        100f, 148f, 260f, 48f, "НАСТРОЙКИ",
        onClick = { openSettings() },
        backgroundColor = 0xFF45405D.toInt()
    )
    private val menuButton = UiButton(
        100f, 208f, 260f, 48f, "ГЛАВНОЕ МЕНЮ",
        onClick = onMainMenu,
        backgroundColor = 0xFF76263F.toInt()
    )

    private val settingsPanel = UiPanel(220f, 122f, 520f, 356f, 0xEE11131F.toInt(), 18f)
    private val settingsTitle = UiLabel(150f, 22f, 220f, 34f, "НАСТРОЙКИ", 0xFFFFE7EF.toInt(), 24f, true)
    private val controlsFirst = UiLabel(48f, 82f, 430f, 26f, "WASD / стрелки / стик — движение", 0xFFE5DCE8.toInt(), 15f)
    private val controlsSecond = UiLabel(48f, 110f, 430f, 26f, "E — взаимодействие • SPACE — атака / прыжок", 0xFFE5DCE8.toInt(), 15f)
    private val controlsThird = UiLabel(48f, 138f, 430f, 26f, "SHIFT — уклонение • Q — умение • ESC — пауза", 0xFFE5DCE8.toInt(), 15f)
    private val volumeLabel = UiLabel(165f, 194f, 220f, 28f, "", 0xFFFFC0D0.toInt(), 17f, true)
    private val volumeDown = UiButton(
        130f, 236f, 76f, 46f, "−",
        onClick = { changeMusicVolume(-0.1f) },
        backgroundColor = 0xFF45405D.toInt()
    )
    private val volumeUp = UiButton(
        314f, 236f, 76f, 46f, "+",
        onClick = { changeMusicVolume(0.1f) },
        backgroundColor = 0xFF45405D.toInt()
    )
    private val backButton = UiButton(
        130f, 294f, 260f, 44f, "НАЗАД",
        onClick = { closeSettings() },
        backgroundColor = 0xFF315A50.toInt()
    )

    init {
        pausePanel.add(pauseTitle)
        pausePanel.add(resumeButton)
        pausePanel.add(settingsButton)
        pausePanel.add(menuButton)
        settingsPanel.add(settingsTitle)
        settingsPanel.add(controlsFirst)
        settingsPanel.add(controlsSecond)
        settingsPanel.add(controlsThird)
        settingsPanel.add(volumeLabel)
        settingsPanel.add(volumeDown)
        settingsPanel.add(volumeUp)
        settingsPanel.add(backButton)
        pausePanel.visible = false
        settingsPanel.visible = false
    }

    fun attach(canvas: UiCanvas) {
        canvas.add(toggleButton)
        canvas.add(pausePanel)
        canvas.add(settingsPanel)
    }

    fun onEnter() {
        isPaused = false
        settingsVisible = false
        pausePanel.visible = false
        settingsPanel.visible = false
        toggleButton.visible = true
        musicVolume = owner.gameState.float("settings.musicVolume", 0.42f).coerceIn(0f, 1f)
        owner.audio?.setMusicVolume(musicVolume)
        updateVolumeLabel()
    }

    fun toggle() {
        isPaused = !isPaused
        settingsVisible = false
        pausePanel.visible = isPaused
        settingsPanel.visible = false
        if (isPaused) owner.audio?.pauseMusic() else owner.audio?.resumeMusic()
    }

    private fun resume() {
        isPaused = false
        settingsVisible = false
        pausePanel.visible = false
        settingsPanel.visible = false
        owner.audio?.resumeMusic()
    }

    private fun openSettings() {
        settingsVisible = true
        pausePanel.visible = false
        settingsPanel.visible = true
    }

    private fun closeSettings() {
        settingsVisible = false
        settingsPanel.visible = false
        pausePanel.visible = isPaused
    }

    private fun changeMusicVolume(delta: Float) {
        musicVolume = (musicVolume + delta).coerceIn(0f, 1f)
        owner.gameState.putFloat("settings.musicVolume", musicVolume)
        owner.audio?.setMusicVolume(musicVolume)
        owner.saveGameState("echoes-of-zero")
        updateVolumeLabel()
    }

    private fun updateVolumeLabel() {
        volumeLabel.text = "ГРОМКОСТЬ МУЗЫКИ: " + (musicVolume * 100f).toInt() + "%"
    }
}
