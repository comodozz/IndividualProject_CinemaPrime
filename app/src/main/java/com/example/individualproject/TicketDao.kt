package com.example.individualproject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    @Insert
    suspend fun insertTicket(ticket: Ticket): Long

    @Insert
    suspend fun insertTickets(tickets: List<Ticket>)

    @Query(
        "select * from tickets " +
        "where userId = :userId " +
        "order by purchaseId desc, id asc"
    )
    fun getTicketsForUser(userId: Int): Flow<List<Ticket>>

    /**
     * Занятые места на конкретный фильм и сеанс.
     * Учитываются билеты всех пользователей.
     */
    @Query(
        "select seat from tickets " +
        "where filmTitle = :filmTitle and sessionTime = :sessionTime"
    )
    suspend fun getTakenSeats(
        filmTitle: String,
        sessionTime: String
    ): List<String>

    @Query(
        "select count(*) > 0 from tickets " +
        "where filmTitle = :filmTitle " +
        "and sessionTime = :sessionTime " +
        "and seat = :seat"
    )
    suspend fun isSeatTaken(
        filmTitle: String,
        sessionTime: String,
        seat: String
    ): Boolean

    @Query("delete from tickets where id = :ticketId")
    suspend fun deleteTicket(ticketId: Int)

    @Query("update tickets set userId = :userId where userId = 0")
    suspend fun assignOrphanTickets(userId: Int)
}
