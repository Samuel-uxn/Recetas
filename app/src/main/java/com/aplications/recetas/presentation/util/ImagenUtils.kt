package com.aplications.recetas.presentation.util
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

fun uriABase64(context: Context, uri: Uri, maxLado: Int = 800, calidad: Int = 70): String? =
    try {
        // 1. Leer solo las medidas, para no cargar la foto completa en memoria
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opciones)
        }
        var muestreo = 1
        while (maxOf(opciones.outWidth, opciones.outHeight) / muestreo > maxLado * 2) muestreo *= 2

        // 2. Cargar reducida
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestreo })
        } ?: return null

        // 3. Ajustar al tamaño máximo
        val escala = minOf(1f, maxLado / maxOf(bitmap.width, bitmap.height).toFloat())
        val final = if (escala < 1f)
            Bitmap.createScaledBitmap(
                bitmap, (bitmap.width * escala).toInt(), (bitmap.height * escala).toInt(), true
            ) else bitmap

        // 4. Comprimir a JPEG y pasar a texto
        val salida = ByteArrayOutputStream()
        final.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
        Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }

fun base64ABitmap(texto: String): Bitmap? =
    try {
        val bytes = Base64.decode(texto, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }