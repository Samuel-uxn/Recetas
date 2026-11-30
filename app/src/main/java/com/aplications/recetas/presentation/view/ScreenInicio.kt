package com.aplications.recetas.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.presentation.view.componente.TarjetaReceta

@Composable
fun ScreenInicio(
    recetas: List<Receta> = emptyList(),
    loading: Boolean = false,
    error: String? = null,                 // ← nuevo
    onRecetaClick: (Receta) -> Unit = {},
    onCrearClick: () -> Unit = {},
    onBuscarClick: () -> Unit = {},
    onConfigClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("ColSoup", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = onBuscarClick) { Text(stringResource(R.string.search_ingredients)) }
            Button(onClick = onCrearClick) { Text(stringResource(R.string.create_title)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = onConfigClick) { Text(stringResource(R.string.settings_title)) }
            TextButton(onClick = onLogoutClick) { Text(stringResource(R.string.logout)) }
        }
        Spacer(modifier = Modifier.height(10.dp))
        error?.let { Text(it, color = Color.Red) }
        if (loading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn {
                items(recetas) { receta ->
                    val info = listOf(receta.tiempo, receta.dificultad)
                        .filter { it.isNotBlank() }.joinToString(" - ")
                    TarjetaReceta(
                        titulo = receta.titulo,
                        info = info,
                        imagenBase64 = receta.imagenBase64,
                        onClick = { onRecetaClick(receta) }
                    )
                }
            }
        }
    }
}