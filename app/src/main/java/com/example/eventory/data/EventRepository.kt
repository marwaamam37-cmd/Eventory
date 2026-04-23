package com.example.eventory.data

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.map
import com.example.eventory.data.local.entity.EventEntity
import com.example.eventory.data.local.room.EventDao
import com.example.eventory.data.retrofit.ApiService
import com.example.eventory.data.local.datastore.SettingPreferences
import com.example.eventory.data.response.ListEventsItem
import kotlinx.coroutines.flow.Flow

class EventRepository private constructor(
    private val apiService: ApiService,
    private val eventDao: EventDao,
    private val preferences: SettingPreferences
) {
    fun getEvents(active: Int): LiveData<Result<List<EventEntity>>> = liveData {
        emit(Result.Loading)
        try {
            val response = apiService.getEvents(active)
            val events = response.listEvents
            val favoriteIds = eventDao.getFavoriteIds()
            val eventList = events.map { event ->
                val isFavorite = favoriteIds.contains(event.id)
                EventEntity(
                    event.id,
                    event.name,
                    event.mediaCover,
                    isFavorite, 
                    if (active == 1) "active" else "finished"
                )
            }
            eventDao.insertEvents(eventList)
        } catch (e: Exception) {
            Log.e("EventRepository", "getEvents: ${e.message.toString()}")
            emit(Result.Error(e.message.toString()))
        }
        val localData: LiveData<Result<List<EventEntity>>> =
            eventDao.getEventsByType(if (active == 1) "active" else "finished").map { Result.Success(it) }
        emitSource(localData)
    }
    fun searchEvents(keyword: String): LiveData<Result<List<EventEntity>>> = liveData {
        emit(Result.Loading)
        try {
            val response = apiService.searchEvents(keyword = keyword)
            val events = response.listEvents
            val favoriteIds = eventDao.getFavoriteIds()
            val eventList = events.map { event ->
                val isFavorite = favoriteIds.contains(event.id)
                EventEntity(
                    event.id,
                    event.name,
                    event.mediaCover,
                    isFavorite,
                    "search"
                )
            }
            emit(Result.Success(eventList))
        } catch (e: Exception) {
            Log.e("EventRepository", "searchEvents: ${e.message.toString()}")
            emit(Result.Error(e.message.toString()))
        }
    }
    fun getEventDetail(id: String): LiveData<Result<ListEventsItem>> = liveData {
        emit(Result.Loading)
        try {
            val response = apiService.getDetailEvent(id)
            emit(Result.Success(response.event))
        } catch (e: Exception) {
            Log.e("EventRepository", "getEventDetail: ${e.message.toString()}")
            emit(Result.Error(e.message.toString()))
        }
    }
    fun getFavoriteEvents(): LiveData<List<EventEntity>> {
        return eventDao.getFavoriteEvents()
    }
    suspend fun setEventFavorite(event: EventEntity, favoriteState: Boolean) {
        val isExist = eventDao.isEventExist(event.id)
        if (isExist) {
            eventDao.setFavorite(event.id, favoriteState)
        } else {
            val eventToInsert = event.copy(isFavorite = favoriteState)
            eventDao.insertEvents(listOf(eventToInsert))
        }
    }
    fun getThemeSetting(): Flow<Boolean> = preferences.getThemeSetting()
    suspend fun saveThemeSetting(isDarkModeActive: Boolean) {
        preferences.saveThemeSetting(isDarkModeActive)
    }
    fun getReminderSetting(): Flow<Boolean> = preferences.getReminderSetting()
    suspend fun saveReminderSetting(isReminderActive: Boolean) {
        preferences.saveReminderSetting(isReminderActive)
    }
    companion object {
        @Volatile
        private var INSTANCE: EventRepository? = null
        fun getInstance(
            apiService: ApiService,
            eventDao: EventDao,
            preferences: SettingPreferences
        ): EventRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: EventRepository(apiService, eventDao, preferences)
            }.also { INSTANCE = it }
    }
}