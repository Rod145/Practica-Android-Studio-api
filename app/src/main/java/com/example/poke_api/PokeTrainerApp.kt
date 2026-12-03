package com.example.poke_api

import android.app.Application
package com.example.poketrainer
import com.example.poketrainer.di.AppContainer
class PokeTrainerApp : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {

        super.onCreate()

        container = AppContainer(this)

    }

}