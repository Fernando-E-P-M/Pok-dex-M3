package com.example.dragonitedex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dragonitedex.data.model.Pokemon
import com.example.dragonitedex.data.model.PokemonRegion
import com.example.dragonitedex.ui.components.PokemonCard
import com.example.dragonitedex.ui.components.PokemonDetailSheet
import com.example.dragonitedex.viewmodel.DragoniteUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DragoniteHomeScreen(
    uiState: DragoniteUiState,
    onSearchChange: (String) -> Unit,
    onTypeSelected: (String) -> Unit,
    onRegionSelected: (PokemonRegion) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleLayout: () -> Unit,
    onRefresh: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenDetail: (Pokemon) -> Unit,
    onCloseDetail: () -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    var typeMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DragoniteDex M3") },
                actions = {
                    IconButton(onClick = onToggleLayout) {
                        Icon(
                            imageVector = if (uiState.isGridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = "Cambiar vista"
                        )
                    }
                    IconButton(onClick = onToggleFavoritesOnly) {
                        Icon(
                            imageVector = if (uiState.onlyFavorites) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favoritos"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            if (uiState.isOffline) "Caché Local (Offline-First)" else "Servidor en Vivo",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("Última act: ${uiState.lastSync}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sincronizar")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                label = { Text("Buscar por nombre o #ID...") },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = typeMenuExpanded,
                onExpandedChange = { typeMenuExpanded = !typeMenuExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.selectedType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filtrar Tipo (Spinner M3)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeMenuExpanded,
                    onDismissRequest = { typeMenuExpanded = false }
                ) {
                    uiState.availableTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                onTypeSelected(type)
                                typeMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PokemonRegion.entries) { region ->
                    FilterChip(
                        selected = uiState.selectedRegion == region,
                        onClick = { onRegionSelected(region) },
                        label = { Text(region.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${uiState.filteredPokemons.size} Pokémon encontrados", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onClearFilters) { Text("Limpiar Filtros") }
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.filteredPokemons, key = { it.id }) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onClick = { onOpenDetail(pokemon) },
                            onToggleFavorite = { onToggleFavorite(pokemon.id) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.filteredPokemons, key = { it.id }) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onClick = { onOpenDetail(pokemon) },
                            onToggleFavorite = { onToggleFavorite(pokemon.id) }
                        )
                    }
                }
            }
        }

        uiState.selectedPokemon?.let { selected ->
            PokemonDetailSheet(
                pokemon = selected,
                onDismiss = onCloseDetail,
                onToggleFavorite = { onToggleFavorite(selected.id) }
            )
        }
    }
}