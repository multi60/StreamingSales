package com.streaming.sales.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

object WhatsAppUtils {

    fun openWhatsApp(context: Context, phoneNumber: String) {
        val number = phoneNumber.replace(Regex("[^\\d]"), "")
        val url = "https://wa.me/$number"
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://api.whatsapp.com/send?phone=$number")
                }
                context.startActivity(intent)
            } catch (ex: Exception) {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("market://details?id=com.whatsapp")
                }
                context.startActivity(intent)
            }
        }
    }

    fun openWhatsAppWithMessage(
        context: Context,
        phoneNumber: String,
        message: String
    ) {
        val number = phoneNumber.replace(Regex("[^\\d]"), "")
        val encodedMessage = URLEncoder.encode(message, "UTF-8")
        val url = "https://wa.me/$number?text=$encodedMessage"
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            openWhatsApp(context, phoneNumber)
        }
    }

    fun buildRenewalMessage(
        clientName: String,
        serviceName: String,
        expirationDate: String
    ): String {
        return """Hola $clientName.
Tu suscripción de $serviceName vence el $expirationDate.
¿Deseas renovarla?
Muchas gracias."""
    }
}
