package com.aplications.recetas.notifications

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

fun programarRecordatorio(context: Context, hora: Int = 12) {
    val ahora = Calendar.getInstance()
    val objetivo = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hora); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        if (before(ahora)) add(Calendar.DAY_OF_YEAR, 1)
    }
    val espera = objetivo.timeInMillis - ahora.timeInMillis

    val pedido = PeriodicWorkRequestBuilder<RecordatorioWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(espera, TimeUnit.MILLISECONDS)
        .build()

    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork("recordatorio", ExistingPeriodicWorkPolicy.UPDATE, pedido)
}

fun cancelarRecordatorio(context: Context) =
    WorkManager.getInstance(context).cancelUniqueWork("recordatorio")

fun enviarPrueba(context: Context) =
    WorkManager.getInstance(context)
        .enqueue(OneTimeWorkRequestBuilder<RecordatorioWorker>().build())