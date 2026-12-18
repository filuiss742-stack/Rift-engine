package com.rift.engine.demo

import com.rift.engine.game.RiftGame
import com.rift.engine.scene.Scene

/** Android and Windows entry point for the complete Echoes of Zero campaign. */
class PrologueGame : RiftGame {
    override fun createInitialScene(): Scene = EchoesOfZeroMenuScene()
}