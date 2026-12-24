package com.example.dragonitedex.data.repository

import com.example.dragonitedex.data.local.DragoniteCacheManager
import com.example.dragonitedex.data.model.Pokemon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DragoniteRepository(
    private val cacheManager: DragoniteCacheManager
) {
    fun getCachedOrdered(): Pair<List<Pokemon>, String> {
        val favorites = cacheManager.loadFavorites()
        val ordered = cacheManager.loadPokemons()
            .map { it.copy(isFavorite = favorites.contains(it.id)) }
            .prioritizeDragoniteLine()
        return ordered to cacheManager.getLastSync()
    }

    fun syncAndSave(remoteOrMergedList: List<Pokemon>): Pair<List<Pokemon>, String> {
        val timestamp = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val favorites = cacheManager.loadFavorites()
        val ordered = remoteOrMergedList
            .distinctBy { it.id }
            .map { it.copy(isFavorite = favorites.contains(it.id)) }
            .prioritizeDragoniteLine()
        cacheManager.savePokemons(ordered, timestamp)
        return ordered to timestamp
    }

    fun toggleFavorite(pokemonId: Int): Set<Int> {
        val current = cacheManager.loadFavorites().toMutableSet()
        if (!current.add(pokemonId)) current.remove(pokemonId)
        cacheManager.saveFavorites(current)
        return current
    }

    private fun List<Pokemon>.prioritizeDragoniteLine(): List<Pokemon> {
        val priority = mapOf(149 to 0, 148 to 1, 147 to 2)
        return sortedWith(
            compareBy<Pokemon> { priority[it.id] ?: 10 }
                .thenBy { it.id }
        )
    }
}