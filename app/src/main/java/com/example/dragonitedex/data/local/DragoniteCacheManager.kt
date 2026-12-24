package com.example.dragonitedex.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.dragonitedex.data.model.Pokemon
import com.example.dragonitedex.data.model.PokemonStat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DragoniteCacheManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("dragonite_dex_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun savePokemons(list: List<Pokemon>, timestamp: String) {
        prefs.edit()
            .putString(KEY_POKEMONS, gson.toJson(list))
            .putString(KEY_LAST_SYNC, timestamp)
            .apply()
    }

    fun loadPokemons(): List<Pokemon> {
        val json = prefs.getString(KEY_POKEMONS, null) ?: return defaultDragoniteLine()
        val type = object : TypeToken<List<Pokemon>>() {}.type
        val parsed: List<Pokemon> = runCatching { gson.fromJson<List<Pokemon>>(json, type) }
            .getOrDefault(emptyList())
        return if (parsed.isEmpty()) defaultDragoniteLine() else parsed
    }

    fun getLastSync(): String =
        prefs.getString(KEY_LAST_SYNC, "No sincronizado") ?: "No sincronizado"

    fun saveFavorites(ids: Set<Int>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids.map { it.toString() }.toSet()).apply()
    }

    fun loadFavorites(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    private fun defaultDragoniteLine(): List<Pokemon> = listOf(
        Pokemon(
            id = 149,
            name = "Dragonite",
            types = listOf("Dragon", "Flying"),
            weightKg = 210.0,
            heightM = 2.2,
            region = "Kanto",
            spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/149.png",
            stats = listOf(
                PokemonStat("HP", 91),
                PokemonStat("Ataque", 134),
                PokemonStat("Defensa", 95),
                PokemonStat("At. Esp.", 100),
                PokemonStat("Def. Esp.", 100),
                PokemonStat("Velocidad", 80)
            )
        ),
        Pokemon(
            id = 148,
            name = "Dragonair",
            types = listOf("Dragon"),
            weightKg = 16.5,
            heightM = 4.0,
            region = "Kanto",
            spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/148.png",
            stats = listOf(
                PokemonStat("HP", 61),
                PokemonStat("Ataque", 84),
                PokemonStat("Defensa", 65),
                PokemonStat("At. Esp.", 70),
                PokemonStat("Def. Esp.", 70),
                PokemonStat("Velocidad", 70)
            )
        ),
        Pokemon(
            id = 147,
            name = "Dratini",
            types = listOf("Dragon"),
            weightKg = 3.3,
            heightM = 1.8,
            region = "Kanto",
            spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/147.png",
            stats = listOf(
                PokemonStat("HP", 41),
                PokemonStat("Ataque", 64),
                PokemonStat("Defensa", 45),
                PokemonStat("At. Esp.", 50),
                PokemonStat("Def. Esp.", 50),
                PokemonStat("Velocidad", 50)
            )
        )
    )

    companion object {
        private const val KEY_POKEMONS = "cached_pokemons"
        private const val KEY_LAST_SYNC = "last_sync"
        private const val KEY_FAVORITES = "favorite_ids"
    }
}