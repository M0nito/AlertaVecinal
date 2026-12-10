package com.itvo.alertavecinal

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import javax.inject.Inject
import org.osmdroid.config.Configuration as OsmConfiguration

/** Punto de arranque de Hilt, WorkManager con workers inyectables y configuración del mapa. */
@HiltAndroidApp
class AlertaVecinalApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        configureOsmdroid()
    }

    /**
     * OpenStreetMap exige identificar la app (User-Agent).
     * Los mosaicos del mapa se guardan en caché interna: se ven sin conexión si ya se descargaron.
     */
    private fun configureOsmdroid() {
        val config = OsmConfiguration.getInstance()
        config.userAgentValue = packageName
        config.osmdroidBasePath = File(cacheDir, "osmdroid")
        config.osmdroidTileCache = File(config.osmdroidBasePath, "tiles")
    }
}