package com.example.myapplication.network

data class Palette(
    val id: Int,
    val title: String,
    val userName: String,
    val numViews: Int,
    val numVotes: Int,
    val colors: List<String>
)
