package com.karasu256.karasulab

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.utils.logging.Log
import com.karasu256.utils.logging.LogSink
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MainApplication : Application(), SingletonImageLoader.Factory {
    @Inject
    lateinit var firebaseRepository: FirebaseRepository

    @Inject
    lateinit var logSink: LogSink

    override fun onCreate() {
        super.onCreate()
        Log.install(logSink)
        firebaseRepository.setCrashlyticsCollectionEnabled(true)
    }

    override fun newImageLoader(context: Context): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
