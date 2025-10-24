package br.com.heiderlopes.pokmonstarterselection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PokemonStarterScreen()
                }
            }
        }
    }
}

data class Pokemon(val name: String = "", val imageRes: Int = R.drawable.pokeball_unselected)

val starters = listOf(
    Pokemon("Bulbasaur", R.drawable.bulbassaur),
    Pokemon("Charmander", R.drawable.charmander),
    Pokemon("Squirtle", R.drawable.squirtle)
)

@Composable
fun PokemonStarterScreen() {
    //var selected by remember { mutableStateOf(starters.first()) }

    var selected by rememberSaveable(
        stateSaver = Saver(
            save = {
                listOf(
                    it.name,
                    it.imageRes
                )
            },
            restore = {
                Pokemon(
                    name = it[0] as String,
                    imageRes = it[1] as Int,
                )
            })
    ) { mutableStateOf(Pokemon()) }

    val config = LocalConfiguration.current
    val isPortrait = config.orientation == Configuration.ORIENTATION_PORTRAIT

    if (isPortrait) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader()
            Spacer(modifier = Modifier.weight(1f))
            PokemonCard(pokemon = selected)
            Spacer(modifier = Modifier.weight(1f))
            PokemonOptionsList(
                options = starters,
                pokemonSelected = selected,
                onSelected = { selected = it },
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Esquerda: Pokémon selecionado
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                PokemonCard(pokemon = selected)
            }

            // Direita: opções
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column {
                    ScreenHeader()
                    Spacer(modifier = Modifier.height(32.dp))
                    PokemonOptionsList(
                        options = starters,
                        selected,
                        onSelected = { selected = it },
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenHeader() {
    Text(
        text = "Escolha seu Pokémon inicial",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PokemonCard(pokemon: Pokemon) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = pokemon.imageRes),
            contentDescription = pokemon.name,
            modifier = Modifier.size(250.dp)
        )

        Text(
            text = pokemon.name.uppercase(),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PokemonOption(
    selected: Boolean,
    pokemon: Pokemon,
    onSelected: (Pokemon) -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onSelected(pokemon) }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = if (selected)
                painterResource(id = R.drawable.pokeball_selected) else painterResource(
                id = R.drawable.pokeball_unselected
            ),
            contentDescription = pokemon.name,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = pokemon.name, fontSize = 18.sp)
    }
}

@Composable
fun PokemonOptionsList(
    options: List<Pokemon>,
    pokemonSelected: Pokemon,
    onSelected: (Pokemon) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { pokemon ->
            PokemonOption(
                pokemon = pokemon,
                selected = pokemon == pokemonSelected,
                onSelected = onSelected
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewPortrait() {
    MaterialTheme { PokemonStarterScreen() }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
fun PreviewLandscape() {
    MaterialTheme { PokemonStarterScreen() }
}
