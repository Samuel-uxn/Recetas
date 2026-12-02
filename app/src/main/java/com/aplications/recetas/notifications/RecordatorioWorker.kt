package com.aplications.recetas.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aplications.recetas.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

const val CANAL_ID = "recordatorios"

class RecordatorioWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        val c = applicationContext

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        // "Inteligente": sugiere una receta pública al azar; si falla, mensaje genérico
        val titulo = try {
            FirebaseFirestore.getInstance().collection("recetas")
                .whereEqualTo("publica", true).limit(20).get().await()
                .documents.randomOrNull()?.getString("titulo")
        } catch (e: Exception) { null }

        val texto = if (!titulo.isNullOrBlank()) c.getString(R.string.notif_text_recipe, titulo)
        else c.getString(R.string.notif_text_generic)

        val manager = c.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CANAL_ID, c.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT)
        )

        val abrir = PendingIntent.getActivity(
            c, 0, c.packageManager.getLaunchIntentForPackage(c.packageName),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(c, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)   // cámbialo luego por un icono tuyo
            .setContentTitle(c.getString(R.string.notif_title))
            .setContentText(texto)
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(c).notify(1, notif)
        return Result.success()
    }
}