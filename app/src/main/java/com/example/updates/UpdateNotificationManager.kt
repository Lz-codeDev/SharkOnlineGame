package com.example.updates

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object UpdateNotificationManager {
    private const val CHANNEL_ID = "shark_online_updates"
    private const val NOTIFICATION_ID = 202601

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Actualizaciones de Shark Online",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisa cuando hay una nueva versión lista para descargar."
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showUpdateNotification(
        context: Context,
        versionName: String,
        notes: String,
        downloadUrl: String
    ) {
        if (!hasPermission(context)) return
        ensureChannel(context)
        val intent = if (downloadUrl.isNotBlank()) {
            Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))
        } else {
            context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pending = PendingIntent.getActivity(context, 0, intent, flags)

        val bodyText = if (notes.isNotBlank()) {
            "Nueva Actualizacion Disponible Ve y Descargalo · v$versionName: $notes"
        } else {
            "Nueva Actualizacion Disponible Ve y Descargalo"
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Nueva Actualizacion Disponible")
            .setContentText("Nueva Actualizacion Disponible Ve y Descargalo")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently; ignore safely.
        }
    }
}
