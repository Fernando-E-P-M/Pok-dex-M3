package com.example.dragonitedex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dragonitedex.data.model.Pokemon
import com.example.dragonitedex.data.model.PokemonRegion
import com.example.dragonitedex.data.repository.DragoniteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DragoniteUiState(
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val lastSync: String = "No sincronizado",
    val allPokemons: List<Pokemon> = emptyList(),
    val filteredPokemons: List<Pokemon> = emptyList(),
    val availableTypes: List<String> = listOf("Todos"),
    val searchQuery: String = "",
    val selectedType: String = "Todos",
    val selectedRegion: PokemonRegion = PokemonRegion.ALL,
    val onlyFavorites: Boolean = false,
    val isGridView: Boolean = true,
    val selectedPokemon: Pokemon? = null,
    val errorMessage: String? = null
)

class DragoniteViewModel(
    private val repository: DragoniteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DragoniteUiState())
    val uiState: StateFlow<DragoniteUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val (cached, lastSync) = repository.getCachedOrdered()
            applyFilters(cached, lastSync, isLoading = false, isOffline = true)
        }
    }

    fun refreshFromServer(fetchRemote: suspend () -> List<Pokemon>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { fetchRemote() }
                .onSuccess { remote ->
                    val (saved, timestamp) = repository.syncAndSave(remote)
                    applyFilters(saved, timestamp, isLoading = false, isOffline = false)
                }
                .onFailure { err ->
                    val (cached, lastSync) = repository.getCachedOrdered()
                    applyFilters(
                        cached,
                        lastSync,
                        isLoading = false,
                        isOffline = true,
                        errorMessage = err.message ?: "Sin conexión; usando caché local"
                    )
                }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query).recomputeFiltered() }
    }

    fun onTypeSelected(type: String) {
        _uiState.update { it.copy(selectedType = type).recomputeFiltered() }
    }

    fun onRegionSelected(region: PokemonRegion) {
        _uiState.update { it.copy(selectedRegion = region).recomputeFiltered() }
    }

    fun toggleFavoritesOnly() {
        _uiState.update { it.copy(onlyFavorites = !it.onlyFavorites).recomputeFiltered() }
    }

    fun toggleLayoutMode() {
        _uiState.update { it.copy(isGridView = !it.isGridView) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedType = "Todos",
                selectedRegion = PokemonRegion.ALL,
                onlyFavorites = false
            ).recomputeFiltered()
        }
    }

    fun openDetail(pokemon: Pokemon) {
        _uiState.update { it.copy(selectedPokemon = pokemon) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(selectedPokemon = null) }
    }

    fun toggleFavorite(pokemonId: Int) {
        val favs = repository.toggleFavorite(pokemonId)
        _uiState.update { state ->
            val updatedAll = state.allPokemons.map { it.copy(isFavorite = favs.contains(it.id)) }
            val updatedSelected = state.selectedPokemon?.let {
                if (it.id == pokemonId) it.copy(isFavorite = favs.contains(it.id)) else it
            }
            state.copy(allPokemons = updatedAll, selectedPokemon = updatedSelected)
                .recomputeFiltered()
        }
    }

    private fun applyFilters(
        source: List<Pokemon>,
        lastSync: String,
        isLoading: Boolean,
        isOffline: Boolean,
        errorMessage: String? = null
    ) {
        val dynamicTypes = buildList {
            add("Todos")
            addAll(source.flatMap { it.types }.distinct().sorted())
        }
        _uiState.update { state ->
            state.copy(
                isLoading = isLoading,
                isOffline = isOffline,
                lastSync = lastSync,
                allPokemons = source,
                availableTypes = dynamicTypes,
                errorMessage = errorMessage
            ).recomputeFiltered()
        }
    }

    private fun DragoniteUiState.recomputeFiltered(): DragoniteUiState {
        val q = searchQuery.trim().lowercase()
        val result = allPokemons.filter { p ->
            val matchesQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.id.toString().contains(q) ||
                String.format("%03d", p.id).contains(q)
            val matchesType = selectedType == "Todos" ||
                p.types.any { it.equals(selectedType, ignoreCase = true) }
            val matchesRegion = selectedRegion == PokemonRegion.ALL ||
                p.id in selectedRegion.range
            val matchesFav = !onlyFavorites || p.isFavorite
            matchesQuery && matchesType && matchesRegion && matchesFav
        }
        return copy(filteredPokemons = result)
    }
}