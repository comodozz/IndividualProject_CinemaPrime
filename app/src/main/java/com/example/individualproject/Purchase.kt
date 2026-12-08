package com.example.individualproject

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Одна покупка (заказ) может содержать несколько билетов.
 * Билеты ссылаются на неё через Ticket.purchaseId.
 */
@Entity(
    tableName = "purchases",
    indices = [Index(value = ["userId"])]
)
data class Purchase(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,

    val filmTitle: String,
    val sessionTime: String,
    val purchaseDate: String,
    val totalPrice: Int
)
