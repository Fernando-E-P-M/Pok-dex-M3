package com.example.dragonitedex.data.model

enum class PokemonRegion(val label: String, val range: IntRange) {
    ALL("Todas las Regiones", 1..1025),
    KANTO("Kanto (Gen 1)", 1..151),
    JOHTO("Johto (Gen 2)", 152..251),
    HOENN("Hoenn (Gen 3)", 252..386)
}

data class PokemonStat(
    val name: String,
    val value: Int
)

data class Pokemon(
    val id: Int,
    val name: String,
    val types: List<String>,
    val weightKg: Double,
    val heightM: Double,
    val region: String,
    val spriteUrl: String,
    val stats: List<PokemonStat>,
    val isFavorite: Boolean = false
)