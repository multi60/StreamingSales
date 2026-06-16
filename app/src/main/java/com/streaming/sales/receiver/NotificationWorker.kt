package com.streaming.sales.receiver

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.entity.CategoriaEntity
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity
import com.streaming.sales.util.DateUtils
import java.util.concurrent.TimeUnit

class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as SalesApp
        val ventas = app.ventaRepository.allVentas
        val clientes = app.clienteRepository.allClientes
        val categorias = app.categoriaRepository.allCategorias

        val ventasList = app.ventaRepository.getVentasByRangoFechasSync(
            System.currentTimeMillis(),
            DateUtils.getDatePlusDays(7)
        )

        ventasList.forEach { venta ->
            val diasRestantes = DateUtils.daysUntil(venta.fechaVencimiento)
            if (diasRestantes in 0..7) {
                val cliente = app.clienteRepository.getClienteById(venta.clienteId)
                val categoria = app.categoriaRepository.getCategoriaById(venta.categoriaId)

                val intent = Intent(applicationContext, NotificationReceiver::class.java).apply {
                    putExtra("clienteId", venta.clienteId)
                    putExtra("clienteNombre", cliente?.nombre ?: "Cliente")
                    putExtra("servicioNombre", categoria?.nombre ?: "Servicio")
                    putExtra("diasRestantes", diasRestantes.toInt())
                }
                applicationContext.sendBroadcast(intent)
            }
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "notification_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<NotificationWorker>(
                12, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
