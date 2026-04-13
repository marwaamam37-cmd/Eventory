package com.example.eventory.data.local.room

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.eventory.data.local.entity.EventEntity

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Query("SELECT * FROM events WHERE type = :type")
    fun getEventsByType(type: String): LiveData<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isFavorite = 1")
    fun getFavoriteEvents(): LiveData<List<EventEntity>>

    @Query("SELECT id FROM events WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    @Query("UPDATE events SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    @Query("SELECT EXISTS(SELECT * FROM events WHERE id = :id)")
    suspend fun isEventExist(id: Int): Boolean
}