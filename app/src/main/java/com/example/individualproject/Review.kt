package com.example.individualproject

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["userId"])]
)
data class Review(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,
    val filmTitle: String,
    val rating: Int,
    val text: String,
    val date: String
)
