package com.example

import android.app.Application
import com.example.data.local.ChronicleDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.WikimediaApiService
import com.example.data.repository.HistoryRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(application: Application) {

    private val database: ChronicleDatabase by lazy {
        ChronicleDatabase.getInstance(application)
    }

    private val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(application)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "ChronicleHistoryApp/1.0 (Android; Educational Daily History App)",
                    )
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val wikimediaApiService: WikimediaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.wikimedia.org/feed/v1/wikipedia/en/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikimediaApiService::class.java)
    }

    val historyRepository: HistoryRepository by lazy {
        HistoryRepository(
            apiService = wikimediaApiService,
            dao = database.historySurpriseDao(),
            prefsRepository = preferencesRepository,
        )
    }
}

class ChronicleApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
