package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.core.data.SessionManager
import com.example.core.data.Za2zo2aRepository
import com.example.core.network.NetworkModule
import com.example.core.network.TripSocketClient

class AppContainer(application: Application) {
    val sessionManager = SessionManager(application.applicationContext)
    val networkModule = NetworkModule(sessionManager)
    val socketClient = TripSocketClient(networkModule.okHttpClient, sessionManager)
    val repository = Za2zo2aRepository(sessionManager, networkModule, socketClient)
}

class Za2zo2aApp : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient {
                container.networkModule.okHttpClient
            }
            .crossfade(true)
            .build()
    }
}
