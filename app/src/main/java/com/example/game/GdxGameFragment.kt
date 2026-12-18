package com.example.game

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.gdx.backends.android.AndroidFragmentApplication

object GameEngineHolder {
    var gdxGame: BikeRaceGdxGame? = null
}

class GdxGameFragment : AndroidFragmentApplication() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true
            useAccelerometer = true
            useCompass = false
            useGyroscope = false
            numSamples = 2
        }
        val game = GameEngineHolder.gdxGame
            ?: error("BikeRaceGdxGame must be initialized before GdxGameFragment attaches.")
        return initializeForView(game, config)
    }
}
