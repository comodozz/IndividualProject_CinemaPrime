package com.example.individualproject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    @Insert
    suspend fun insertTicket(ticket: Ticket)

    @Query(
        "select * from tickets " +
        "where userId = :userId " +
        "order by id desc"
    )
    fun getTicketsForUser(userId: Int): Flow<List<Ticket>>

    @Query("delete from tickets where id = :ticketId")
    suspend fun deleteTicket(ticketId: Int)

    @Query("update tickets set userId = :userId where userId = 0")
    suspend fun assignOrphanTickets(userId: Int)
}
