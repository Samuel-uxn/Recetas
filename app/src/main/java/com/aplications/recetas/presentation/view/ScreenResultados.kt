package com.aplications.recetas.presentation.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.domain.usecase.RecetaCoincidencia
import com.aplications.recetas.presentation.view.componente.TarjetaReceta
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items

@Composable
fun ScreenResultados(
    resultados: List<RecetaCoincidencia> = emptyList(),
    onRecetaClick: (Receta) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        Text(stringResource(R.string.results_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        if (resultados.isEmpty()) {
            Text(stringResource(R.string.no_matches), color = Color.Gray)
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(resultados) { r ->
                    TarjetaReceta(
                        titulo = r.receta.titulo,
                        info = stringResource(R.string.match_info, r.porcentaje, r.tiene, r.total),
                        imagenBase64 = r.receta.imagenBase64,
                        onClick = { onRecetaClick(r.receta) }
                    )
                }
            }
        }
        TextButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }
    }
}