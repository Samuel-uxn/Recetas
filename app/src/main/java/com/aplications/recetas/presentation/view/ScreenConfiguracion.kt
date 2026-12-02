package com.aplications.recetas.presentation.view

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import com.aplications.recetas.R
import com.aplications.recetas.notifications.programarRecordatorio
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.core.content.ContextCompat
import com.aplications.recetas.notifications.cancelarRecordatorio
import com.aplications.recetas.notifications.enviarPrueba
import android.Manifest
import androidx.compose.ui.graphics.Color

private fun cambiarIdioma(codigo: String) {
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(codigo))
}

@Preview(showSystemUi = true)
@Composable
fun ScreenConfiguracion(onLogoutClick: () -> Unit = {}, onBackClick: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ajustes", Context.MODE_PRIVATE) }
    var activadas by remember { mutableStateOf(prefs.getBoolean("notif", false)) }

    fun activar() {
        prefs.edit().putBoolean("notif", true).apply()
        programarRecordatorio(context)
        activadas = true
    }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> if (concedido) activar() else activadas = false }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(stringResource(R.string.settings_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Text(stringResource(R.string.settings_language), fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { cambiarIdioma("es") }) { Text("Español") }
            OutlinedButton(onClick = { cambiarIdioma("en") }) { Text("English") }
        }

        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.logout), color = Color.Red)
        }
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_notifications), modifier = Modifier.weight(1f))
            Switch(
                checked = activadas,
                onCheckedChange = { quiere ->
                    if (quiere) {
                        if (Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED
                        ) pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else activar()
                    } else {
                        prefs.edit().putBoolean("notif", false).apply()
                        cancelarRecordatorio(context)
                        activadas = false
                    }
                }
            )
        }
        TextButton(onClick = { enviarPrueba(context) }) {
            Text(stringResource(R.string.notif_test))
        }
    }
}
