package com.aplications.recetas.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.presentation.util.Traductor
import com.aplications.recetas.presentation.util.base64ABitmap
import com.aplications.recetas.presentation.util.consejosPara
import kotlinx.coroutines.launch

@Composable
fun ScreenDetalleReceta(
    receta: Receta? = null,
    uid: String = "",
    onLikeClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val idiomaApp = LocalConfiguration.current.locales[0].language   // "es" o "en"

    // Los tres llevan la misma clave: se reinician al abrir otra receta
    var traducida by remember(receta?.id) { mutableStateOf<Receta?>(null) }
    var traduciendo by remember(receta?.id) { mutableStateOf(false) }
    var falloTraduccion by remember(receta?.id) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (receta == null) {
            CircularProgressIndicator(Modifier.padding(20.dp))
        } else {
            // Si hay traducción se muestra esa; si no, la receta original
            val mostrar = traducida ?: receta

            val bitmap = remember(receta.imagenBase64) {
                if (receta.imagenBase64.isNotEmpty()) base64ABitmap(receta.imagenBase64) else null
            }

            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = receta.titulo,
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(Modifier.padding(20.dp)) {
                Text(mostrar.titulo, fontSize = 28.sp, fontWeight = FontWeight.Bold)

                if (receta.autorNombre.isNotBlank()) {
                    Text(receta.autorNombre, color = Color.Gray)
                }

                // Like: usa "receta" (no "mostrar") para que el contador esté al día
                val leGusta = uid in receta.likedBy
                TextButton(onClick = onLikeClick) {
                    Text(
                        (if (leGusta) "♥ " else "♡ ") + receta.likedBy.size,
                        fontSize = 20.sp
                    )
                }

                TextButton(
                    enabled = !traduciendo,
                    onClick = {
                        if (traducida != null) {
                            traducida = null   // volver al original
                        } else {
                            scope.launch {
                                traduciendo = true
                                falloTraduccion = false
                                runCatching {
                                    Traductor.traducirReceta(receta, if (idiomaApp == "es") "es" else "en")
                                }
                                    .onSuccess { traducida = it }
                                    .onFailure { falloTraduccion = true }
                                traduciendo = false
                            }
                        }
                    }
                ) {
                    Text(
                        when {
                            traduciendo -> stringResource(R.string.translating)
                            traducida != null -> stringResource(R.string.show_original)
                            else -> stringResource(R.string.translate)
                        }
                    )
                }
                if (falloTraduccion) {
                    Text(stringResource(R.string.translate_error), color = Color.Red)
                }

                Spacer(Modifier.height(16.dp))

                Text(stringResource(R.string.ingredients_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    mostrar.ingredientes.joinToString("\n") { "• $it" },
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )

                Text(stringResource(R.string.preparation_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(mostrar.preparacion, modifier = Modifier.padding(top = 8.dp))

                val tips = remember(receta) { consejosPara(receta) }
                if (tips.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "⚠ " + stringResource(R.string.tips_title),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            tips.forEach { id ->
                                Text("• " + stringResource(id), modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text(stringResource(R.string.back_home))
            }
        }
    }
}