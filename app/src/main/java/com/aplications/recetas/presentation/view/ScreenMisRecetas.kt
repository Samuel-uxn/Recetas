package com.aplications.recetas.presentation.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun ScreenMisRecetas(
    recetas: List<Receta> = emptyList(),
    onRecetaClick: (Receta) -> Unit = {},
    onCrearClick: () -> Unit = {},
    onEliminar: (Receta) -> Unit = {},
    onCambiarPrivacidad: (Receta, Boolean) -> Unit = { _, _ -> },
) {
    var porBorrar by remember { mutableStateOf<Receta?>(null) }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.nav_mine),
                fontSize = 28.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onCrearClick) { Text("+ " + stringResource(R.string.create_title)) }
        }
        Spacer(Modifier.height(12.dp))

        if (recetas.isEmpty()) {
            Text(stringResource(R.string.no_my_recipes), color = Color.Gray)
        } else {
            LazyColumn {
                items(recetas, key = { it.id }) { receta ->
                    Column {
                        TarjetaReceta(
                            titulo = receta.titulo,
                            info = "♥ ${receta.likedBy.size}",
                            imagenBase64 = receta.imagenBase64,
                            onClick = { onRecetaClick(receta) }
                        )
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (receta.publica) stringResource(R.string.public_label)
                                else "🔒 " + stringResource(R.string.private_label),
                                color = Color.Gray
                            )
                            Switch(
                                checked = receta.publica,
                                onCheckedChange = { onCambiarPrivacidad(receta, it) },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { porBorrar = receta }) {
                                Text(stringResource(R.string.delete), color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    porBorrar?.let { receta ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_text)) },
            confirmButton = {
                TextButton(onClick = { onEliminar(receta); porBorrar = null }) {
                    Text(stringResource(R.string.delete), color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { porBorrar = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}