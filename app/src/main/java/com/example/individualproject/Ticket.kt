package com.example.individualproject

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tickets",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["purchaseId"]),
        // Одно и то же место нельзя продать дважды
        // на один и тот же фильм и один и тот же сеанс.
        Index(
            value = ["filmTitle", "sessionTime", "seat"],
            unique = true
        )
    ]
)
data class Ticket(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val userId: Int = 0,

    // Покупка, в которую входит этот билет.
    @ColumnInfo(defaultValue = "0")
    val purchaseId: Int = 0,

    val filmTitle: String,
    val sessionTime: String,
    val seat: String,
    val price: Int,
    val purchaseDate: String
)
