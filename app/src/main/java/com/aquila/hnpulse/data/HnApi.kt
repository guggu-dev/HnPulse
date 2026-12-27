package com.aquila.hnpulse.data

import retrofit2.http.GET
import retrofit2.http.Path

interface HnApi {
    @GET("topstories.json")
    suspend fun topStories(): List<Int>

    @GET("item/{id}.json")
    suspend fun item(@Path("id") id: Int): Story?
}
