package com.example.eventory.data.retrofit

import com.example.eventory.data.response.EventResponse
import com.example.eventory.data.response.DetailEventResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("events")
    suspend fun getEvents(
        @Query("active") active: Int
    ): EventResponse

    @GET("events")
    suspend fun searchEvents(
        @Query("active") active: Int = -1,
        @Query("q") keyword: String
    ): EventResponse

    @GET("events/{id}")
    suspend fun getDetailEvent(
        @Path("id") id: String
    ): DetailEventResponse

    @GET("events")
    suspend fun getDailyReminderEvent(
        @Query("active") active: Int = -1,
        @Query("limit") limit: Int = 1
    ): EventResponse
}