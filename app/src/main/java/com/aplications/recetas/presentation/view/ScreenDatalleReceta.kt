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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.presentation.util.base64ABitmap

@Composable
fun ScreenDetalleReceta(
    receta: Receta? = null,
    uid: String = "",
    onLikeClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        if (receta == null) {
            CircularProgressIndicator(Modifier.padding(20.dp))
        } else {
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
                Text(receta.titulo, fontSize = 28.sp, fontWeight = FontWeight.Bold)

                if (receta.autorNombre.isNotBlank()) {
                    Text(receta.autorNombre, color = Color.Gray)
                }

                val leGusta = uid in receta.likedBy
                TextButton(onClick = onLikeClick) {
                    Text(
                        (if (leGusta) "♥ " else "♡ ") + receta.likedBy.size,
                        fontSize = 20.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(stringResource(R.string.ingredients_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    receta.ingredientes.joinToString("\n") { "• $it" },
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )

                Text(stringResource(R.string.preparation_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(receta.preparacion, modifier = Modifier.padding(top = 8.dp))
            }
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text(stringResource(R.string.back_home))
            }
        }
    }
}