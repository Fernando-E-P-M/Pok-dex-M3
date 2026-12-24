package com.example.dragonitedex.data.remote

import com.example.dragonitedex.data.model.Pokemon
import com.example.dragonitedex.data.model.PokemonStat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface DragoniteApiRawService {
    @GET("pokemon/{id}")
    suspend fun getPokemonRaw(@Path("id") id: Int): String
}

class DragoniteApiService {
    private val api: DragoniteApiRawService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(DragoniteApiRawService::class.java)
    }

    suspend fun fetchPokemonById(id: Int): Pokemon = withContext(Dispatchers.IO) {
        val json = JSONObject(api.getPokemonRaw(id))
        val name = json.getString("name").replaceFirstChar { it.uppercase() }
        val weightKg = json.getDouble("weight") / 10.0
        val heightM = json.getDouble("height") / 10.0

        val typesArray = json.getJSONArray("types")
        val types = (0 until typesArray.length()).map { i ->
            typesArray.getJSONObject(i)
                .getJSONObject("type")
                .getString("name")
                .replaceFirstChar { it.uppercase() }
        }

        val statsArray = json.getJSONArray("stats")
        val stats = (0 until statsArray.length()).map { i ->
            val obj = statsArray.getJSONObject(i)
            val statName = obj.getJSONObject("stat").getString("name")
            val label = when (statName) {
                "hp" -> "HP"
                "attack" -> "Ataque"
                "defense" -> "Defensa"
                "special-attack" -> "At. Esp."
                "special-defense" -> "Def. Esp."
                "speed" -> "Velocidad"
                else -> statName
            }
            PokemonStat(label, obj.getInt("base_stat"))
        }

        val region = when (id) {
            in 1..151 -> "Kanto"
            in 152..251 -> "Johto"
            in 252..386 -> "Hoenn"
            else -> "Otra"
        }

        val spriteUrl =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

        Pokemon(
            id = id,
            name = name,
            types = types,
            weightKg = weightKg,
            heightM = heightM,
            region = region,
            spriteUrl = spriteUrl,
            stats = stats
        )
    }

    suspend fun fetchDragoniteLineFirst(extraIds: List<Int> = listOf(1, 4, 7, 25)): List<Pokemon> {
        val orderedIds = buildList {
            addAll(listOf(149, 148, 147))
            extraIds.filter { it !in setOf(149, 148, 147) }.forEach { add(it) }
        }
        return orderedIds.mapNotNull { id ->
            runCatching { fetchPokemonById(id) }.getOrNull()
        }
    }
}