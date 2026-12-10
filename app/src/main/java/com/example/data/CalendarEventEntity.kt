package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val jdn: Int,
    val title: String,
    val note: String = "",
    val hour: Int = 9,
    val minute: Int = 0,
    val notifyEnabled: Boolean = true,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
