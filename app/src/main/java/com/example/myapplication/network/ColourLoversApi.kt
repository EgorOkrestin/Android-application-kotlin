package com.example.myapplication.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query
import com.example.myapplication.network.Palette

interface ColourLoversApi {
    @GET("palettes/random?format=json")
    fun getRandomPalette(): Call<List<Palette>>
}
