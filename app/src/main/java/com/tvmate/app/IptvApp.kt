package com.tvmate.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

/** Sets up how every logo and poster in the app is loaded and kept. */
class IptvApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            // logos and posters go over the app's shared HTTP connections
            .okHttpClient { Http.client(10, 20) }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.15)     // of the app's memory: enough for a few screens of logos
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("images"))
                    .maxSizeBytes(150L * 1024 * 1024)
                    .build()
            }
            // half the memory per picture when it has no transparency (Coil checks that itself)
            .allowRgb565(true)
            // many logo servers say "do not cache": logos hardly ever change, keep them anyway
            .respectCacheHeaders(false)
            .crossfade(false)
            .build()
}
