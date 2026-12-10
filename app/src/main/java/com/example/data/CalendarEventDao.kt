package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events WHERE jdn = :jdn ORDER BY hour ASC, minute ASC")
    fun getEventsForJdn(jdn: Int): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events WHERE jdn BETWEEN :startJdn AND :endJdn ORDER BY jdn ASC, hour ASC, minute ASC")
    fun getEventsBetweenJdn(startJdn: Int, endJdn: Int): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events WHERE jdn >= :fromJdn ORDER BY jdn ASC, hour ASC, minute ASC LIMIT 20")
    fun getUpcomingEvents(fromJdn: Int): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events WHERE notifyEnabled = 1 AND jdn >= :fromJdn")
    suspend fun getAllNotifiableEventsOnce(fromJdn: Int): List<CalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEventEntity): Long

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)
}
