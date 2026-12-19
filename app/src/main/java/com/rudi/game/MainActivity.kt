package com.rudi.game

import android.app.Activity
import android.os.Bundle
import com.rudi.game.engine.GameView
import com.rudi.game.games.OrbCatcherGame

/**
 * Entry point. To swap in a different game, replace OrbCatcherGame()
 * with any class that implements [com.rudi.game.engine.Game].
 */
class MainActivity : Activity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = GameView(this, OrbCatcherGame())
        setContentView(gameView)
    }

    override fun onResume() {
        super.onResume()
        gameView.resume()
    }

    override fun onPause() {
        gameView.pause()
        super.onPause()
    }
}
