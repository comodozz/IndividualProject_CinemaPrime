package com.example.individualproject

import androidx.annotation.DrawableRes

data class Films(
    val title: String,
    val genre: String,
    val rating: String,
    val description: String,
    val showTime: String,
    val price: String,
    @DrawableRes val poster: Int
)
