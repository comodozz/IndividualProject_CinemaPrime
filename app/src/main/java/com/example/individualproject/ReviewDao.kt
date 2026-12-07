package com.example.individualproject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {

    @Query(
        "select * from reviews " +
        "where userId = :userId " +
        "order by id desc"
    )
    fun getReviewsForUser(userId: Int): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(review: Review): Long

    @Query("select COUNT(*) from reviews")
    suspend fun count(): Int
}
