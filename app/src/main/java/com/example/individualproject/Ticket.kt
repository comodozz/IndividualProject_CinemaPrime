package com.example.individualproject

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class Ticket(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val userId: Int = 0,

    val filmTitle: String,
    val sessionTime: String,
    val seat: String,
    val price: Int,
    val purchaseDate: String
)
