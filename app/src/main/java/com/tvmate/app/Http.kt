package com.tvmate.app

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * One HTTP stack for the whole app. Every client made here shares its connection pool, its
 * threads and its DNS lookups, so the playlist, the guide, logos and the video stream reuse
 * open connections to the same server instead of each opening their own.
 */
object Http {
    private val base: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(ConnectionPool(8, 5, TimeUnit.MINUTES))
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    /** A client with its own timeouts that shares everything else with the others. */
    fun client(connectSeconds: Long, readSeconds: Long): OkHttpClient =
        base.newBuilder()
            .connectTimeout(connectSeconds, TimeUnit.SECONDS)
            .readTimeout(readSeconds, TimeUnit.SECONDS)
            .build()
}
