package com.example.data

import kotlinx.coroutines.flow.Flow

class EventRepository(private val dao: CalendarEventDao) {
    fun getEventsForJdn(jdn: Int): Flow<List<CalendarEventEntity>> = dao.getEventsForJdn(jdn)

    fun getEventsBetweenJdn(startJdn: Int, endJdn: Int): Flow<List<CalendarEventEntity>> =
        dao.getEventsBetweenJdn(startJdn, endJdn)

    fun getUpcomingEvents(fromJdn: Int): Flow<List<CalendarEventEntity>> =
        dao.getUpcomingEvents(fromJdn)

    suspend fun getAllNotifiableEventsOnce(fromJdn: Int): List<CalendarEventEntity> =
        dao.getAllNotifiableEventsOnce(fromJdn)

    suspend fun insert(event: CalendarEventEntity): Long = dao.insertEvent(event)

    suspend fun deleteById(id: Long) = dao.deleteEventById(id)
}
