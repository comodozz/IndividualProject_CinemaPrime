package com.example.individualproject

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["login"], unique = true),
        Index(value = ["email"], unique = true)
    ]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val login: String,
    val email: String,

    // Учебный проект: пароль храним в открытом виде для простоты.
    // В реальном приложении здесь должен быть хэш (bcrypt/argon2).
    val password: String,

    val nickname: String
)
