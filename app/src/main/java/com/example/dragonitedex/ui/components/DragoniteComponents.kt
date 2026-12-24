package com.example.dragonitedex.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dragonitedex.data.model.Pokemon
import com.example.dragonitedex.ui.theme.*

fun typeColor(type: String): Color = when (type.lowercase()) {
    "dragon", "dragón" -> DragonColor
    "flying", "volador" -> FlyingColor
    "fire", "fuego" -> FireColor
    "water", "agua" -> WaterColor
    "grass", "planta" -> GrassColor
    "electric", "eléctrico" -> ElectricColor
    else -> DefaultTypeColor
}

@Composable
fun PokemonTypeBadge(type: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(typeColor(type).copy(alpha = 0.88f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = type,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PokemonCard(
    pokemon: Pokemon,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#${String.format("%03d", pokemon.id)}", style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (pokemon.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorito"
                    )
                }
            }
            AsyncImage(model = pokemon.spriteUrl, contentDescription = pokemon.name, modifier = Modifier.size(88.dp))
            Spacer(Modifier.height(6.dp))
            Text(pokemon.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pokemon.types.forEach { PokemonTypeBadge(it) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailSheet(
    pokemon: Pokemon,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#${String.format("%03d", pokemon.id)}", style = MaterialTheme.typography.titleMedium)
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (pokemon.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorito"
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                    }
                }
            }
            AsyncImage(model = pokemon.spriteUrl, contentDescription = pokemon.name, modifier = Modifier.size(140.dp))
            Text(pokemon.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pokemon.types.forEach { PokemonTypeBadge(it) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Peso: ${pokemon.weightKg} kg  |  Altura: ${pokemon.heightM} m  |  Región: ${pokemon.region}")
            Spacer(Modifier.height(14.dp))
            pokemon.stats.forEach { stat ->
                val target = (stat.value / 150f).coerceIn(0f, 1f)
                val progress by animateFloatAsState(targetValue = target, label = "statAnim")
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stat.name, style = MaterialTheme.typography.bodySmall)
                        Text(stat.value.toString(), style = MaterialTheme.typography.bodySmall)
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}