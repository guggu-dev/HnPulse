package com.aquila.hnpulse

import android.app.Application
import android.content.Context
import com.aquila.hnpulse.data.BookmarkStore
import com.aquila.hnpulse.data.DataStoreBookmarkStore
import com.aquila.hnpulse.data.HnApi
import com.aquila.hnpulse.data.HnStoryRepository
import com.aquila.hnpulse.data.StoryRepository
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Manual DI: small app, no framework needed. */
class AppContainer(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val api: HnApi = Retrofit.Builder()
        .baseUrl("https://hacker-news.firebaseio.com/v0/")
        .client(OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(HnApi::class.java)

    val repo: StoryRepository = HnStoryRepository(api)
    val bookmarks: BookmarkStore = DataStoreBookmarkStore(context.applicationContext)
}

class HnApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
