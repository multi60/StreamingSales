package com.streaming.sales.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.streaming.sales.MainActivity
import com.streaming.sales.R
import com.streaming.sales.SalesApp

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val clienteId = intent.getLongExtra("clienteId", 0L)
        val clienteNombre = intent.getStringExtra("clienteNombre") ?: "Cliente"
        val servicioNombre = intent.getStringExtra("servicioNombre") ?: "Servicio"
        val diasRestantes = intent.getIntExtra("diasRestantes", 0)

        val title = "Vencimiento Próximo"
        val message = when {
            diasRestantes <= 0 -> "Hoy vence la suscripción de $servicioNombre de $clienteNombre."
            diasRestantes == 1 -> "Mañana vence la suscripción de $servicioNombre de $clienteNombre."
            else -> "Al cliente $clienteNombre le vence $servicioNombre en $diasRestantes días."
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("clienteId", clienteId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, clienteId.toInt(), activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SalesApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(clienteId.toInt(), notification)
    }
}
