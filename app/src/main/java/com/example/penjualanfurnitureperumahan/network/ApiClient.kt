package com.example.penjualanfurnitureperumahan.network

import android.content.Context
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.NetworkUtils
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.utils.SettingsManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var currentBaseUrl: String = Constants.BASE_URL

    @Volatile
    private var cachedApiService: ApiService? = null

    @Volatile
    private var stickyWorkingBaseUrl: String? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    @Synchronized
    fun reset() {
        cachedApiService = null
        stickyWorkingBaseUrl = null
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val ctx = appContext
        val token = if (ctx != null) SessionManager(ctx).getToken() else ""
        val requestBuilder = original.newBuilder()
        if (token.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
            requestBuilder.header("X-Api-Token", token)
        }
        chain.proceed(requestBuilder.build())
    }

    private val failoverInterceptor = Interceptor { chain ->
        val original = chain.request()
        val configuredUrl = appContext?.let { SettingsManager(it).getBaseUrl() } ?: Constants.BASE_URL
        val candidates = buildCandidateBaseUrls(configuredUrl)

        var lastException: IOException? = null
        for (base in candidates) {
            val targetBase = base.toHttpUrlOrNull() ?: continue
            val newUrl = original.url.newBuilder()
                .scheme(targetBase.scheme)
                .host(targetBase.host)
                .port(targetBase.port)
                .build()
            val attemptReq = original.newBuilder().url(newUrl).build()
            try {
                val response = chain.proceed(attemptReq)
                stickyWorkingBaseUrl = base
                return@Interceptor response
            } catch (e: IOException) {
                lastException = e
                if (stickyWorkingBaseUrl == base) {
                    stickyWorkingBaseUrl = null
                }
            }
        }
        throw (lastException ?: IOException("Tidak dapat terhubung ke server"))
    }

    internal fun buildCandidateBaseUrls(configuredUrl: String): List<String> {
        val list = mutableListOf<String>()
        stickyWorkingBaseUrl?.let { list.add(it) }
        list.add(configuredUrl)
        if (NetworkUtils.isEmulator()) {
            list.add(Constants.BASE_URL)
            list.add(Constants.LAN_BASE_URL)
            list.add(Constants.LOCALHOST_BASE_URL)
        } else {
            list.add(Constants.LAN_BASE_URL)
            list.add(Constants.LOCALHOST_BASE_URL)
            list.add(Constants.BASE_URL)
        }
        return list.distinct()
    }

    private val loggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(failoverInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun getApiService(context: Context? = appContext): ApiService {
        if (context != null && appContext == null) {
            appContext = context.applicationContext
        }
        val targetBaseUrl = appContext?.let { SettingsManager(it).getBaseUrl() }
            ?: if (NetworkUtils.isEmulator()) Constants.BASE_URL else Constants.LAN_BASE_URL
        val existing = cachedApiService
        if (existing != null && currentBaseUrl == targetBaseUrl) {
            return existing
        }
        return synchronized(this) {
            val latestBaseUrl = appContext?.let { SettingsManager(it).getBaseUrl() } ?: targetBaseUrl
            val doubleCheck = cachedApiService
            if (doubleCheck != null && currentBaseUrl == latestBaseUrl) {
                doubleCheck
            } else {
                val safeUrl = try {
                    Retrofit.Builder()
                        .baseUrl(latestBaseUrl)
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                } catch (_: IllegalArgumentException) {
                    Retrofit.Builder()
                        .baseUrl(Constants.LAN_BASE_URL)
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                }
                currentBaseUrl = latestBaseUrl
                safeUrl.create(ApiService::class.java).also { cachedApiService = it }
            }
        }
    }

    val apiService: ApiService
        get() = getApiService(appContext)
}
