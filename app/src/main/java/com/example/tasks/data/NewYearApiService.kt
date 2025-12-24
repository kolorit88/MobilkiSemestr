// NewYearApiService.kt
package com.example.tasks.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

data class PokemonResponse(
    val id: Int,
    val name: String,
    val sprites: PokemonSprites
)

data class PokemonSprites(
    val front_default: String
)

interface NewYearApiService {
    @GET("api/v2/pokemon/{id}")
    suspend fun getPokemonById(
        @Path("id") pokemonId: Int
    ): Response<PokemonResponse>
}