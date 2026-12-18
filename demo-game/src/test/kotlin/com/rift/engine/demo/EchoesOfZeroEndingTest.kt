package com.rift.engine.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EchoesOfZeroEndingTest {
    @Test
    fun relationshipSelectsAllThreeAuthoredEndings() {
        assertEquals("КОНЦОВКА: ДОВЕРИЕ", EchoesOfZeroEndingScene.endingForRelationship(2).first)
        assertEquals("КОНЦОВКА: ОДИНОЧЕСТВО", EchoesOfZeroEndingScene.endingForRelationship(-2).first)
        assertEquals("КОНЦОВКА: НЕИЗВЕСТНОСТЬ", EchoesOfZeroEndingScene.endingForRelationship(0).first)
    }

    @Test
    fun gameStartsAtItsTitleScreen() {
        assertTrue(PrologueGame().createInitialScene() is EchoesOfZeroMenuScene)
    }

    @Test
    fun golemSwitchesToItsEnragedSecondPhaseAtHalfHealth() {
        val scene = CombatTrialScene()
        scene.enemyHealth.applyDamage(31f)
        scene.update(1f / 60f)
        assertTrue(scene.isBossPhaseTwo)
    }

    @Test
    fun sharedPauseMenuCanPauseAndResume() {
        val owner = CombatTrialScene()
        val pause = GamePauseMenu(owner) {}
        pause.attach(owner.ui)

        pause.toggle()
        assertTrue(pause.isPaused)
        pause.toggle()
        assertTrue(!pause.isPaused)
    }

    @Test
    fun endingTextIsPresentForEveryRoute() {
        listOf(-2, 0, 2).forEach { relationship ->
            val ending = EchoesOfZeroEndingScene.endingForRelationship(relationship)
            assertEquals(true, ending.second.isNotBlank())
        }
    }
}
