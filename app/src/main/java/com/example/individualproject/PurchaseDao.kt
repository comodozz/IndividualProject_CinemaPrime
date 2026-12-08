package com.example.individualproject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Insert
    suspend fun insertPurchase(purchase: Purchase): Long

    @Query(
        "select * from purchases " +
        "where userId = :userId " +
        "order by id desc"
    )
    fun getPurchasesForUser(userId: Int): Flow<List<Purchase>>

    @Query("update purchases set userId = :userId where userId = 0")
    suspend fun assignOrphanPurchases(userId: Int)
}
