package com.streaming.sales

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.streaming.sales.data.database.AppDatabase
import com.streaming.sales.data.repository.CategoriaRepository
import com.streaming.sales.data.repository.ClienteRepository
import com.streaming.sales.data.repository.VentaRepository
import com.streaming.sales.receiver.NotificationWorker

class SalesApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val clienteRepository: ClienteRepository by lazy { ClienteRepository(database.clienteDao()) }
    val categoriaRepository: CategoriaRepository by lazy { CategoriaRepository(database.categoriaDao()) }
    val ventaRepository: VentaRepository by lazy { VentaRepository(database.ventaDao()) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        NotificationWorker.schedule(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Vencimientos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de vencimientos de suscripciones"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "vencimientos_channel"
    }
}
