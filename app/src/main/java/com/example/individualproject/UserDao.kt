package com.example.individualproject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {

    @Query(
        "select * from users " +
        "where login = :login and password = :password " +
        "limit 1"
    )
    suspend fun login(login: String, password: String): User?

    @Query("select * from users where id = :id limit 1")
    suspend fun getById(id: Int): User?

    @Query("select * from users where login = :login limit 1")
    suspend fun findByLogin(login: String): User?

    @Query("select * from users where email = :email limit 1")
    suspend fun findByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: User): Long

    @Query("select COUNT(*) from users")
    suspend fun count(): Int

    @Query("update users set nickname = :nickname where id = :id")
    suspend fun updateNickname(id: Int, nickname: String)

    @Query("update users set login = :login where id = :id")
    suspend fun updateLogin(id: Int, login: String)

    @Query("update users set email = :email where id = :id")
    suspend fun updateEmail(id: Int, email: String)

    @Query("update users set password = :password where id = :id")
    suspend fun updatePassword(id: Int, password: String)
}
