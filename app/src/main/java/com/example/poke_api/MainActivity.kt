package com.example.poke_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.poke_api.ui.theme.PokeApiTheme
package com.example.poketrainer
import com.example.poketrainer.ui.navigation.PokeTrainerNavigation
import com.example.poketrainer.ui.theme.PokeTrainerTheme
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val container = (application as PokeTrainerApp).container

        setContent {

            PokeTrainerTheme { PokeTrainerNavigation(container) }

        }

    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PokeApiTheme {
        Greeting("Android")
    }
}