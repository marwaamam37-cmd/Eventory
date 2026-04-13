package com.example.eventory.di

import android.content.Context
import com.example.eventory.data.EventRepository
import com.example.eventory.data.local.datastore.SettingPreferences
import com.example.eventory.data.local.datastore.dataStore
import com.example.eventory.data.local.room.EventDatabase
import com.example.eventory.data.retrofit.ApiConfig

object Injection {
    fun provideRepository(context: Context): EventRepository {
        val apiService = ApiConfig.getApiService()
        val database = EventDatabase.getInstance(context)
        val dao = database.eventDao()
        val preferences = SettingPreferences.getInstance(context.dataStore)
        return EventRepository.getInstance(apiService, dao, preferences)
    }
}