package com.aplications.recetas.presentation.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import com.aplications.recetas.domain.model.Receta
import com.aplications.recetas.presentation.util.base64ABitmap
import com.aplications.recetas.presentation.util.uriABase64
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Preview(showSystemUi = true)
@Composable
fun ScreenCrearReceta(
    onGuardar: (Receta) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var nuevoIngrediente by remember { mutableStateOf("") }
    val listaIngredientes = remember { mutableStateListOf<String>() }
    var preparacion by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    var publica by remember { mutableStateOf(true) }
    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> imagenUri = uri }


    fun agregarIngrediente() {
        if (nuevoIngrediente.isNotBlank()) {
            listaIngredientes.add(nuevoIngrediente.trim())
            nuevoIngrediente = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            stringResource(R.string.create_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Nombre
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(R.string.recipe_name_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(15.dp))
        OutlinedButton(
            onClick = {
                selector.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (imagenUri == null) "Añadir foto del plato" else "Cambiar foto")
        }

        imagenUri?.let { uri ->
            val vista = remember(uri) { uriABase64(context, uri)?.let { base64ABitmap(it) } }
            vista?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Spacer(modifier = Modifier.height(15.dp))
        // Ingredientes: uno por uno
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nuevoIngrediente,
                onValueChange = { nuevoIngrediente = it },
                label = { Text(stringResource(R.string.recipe_ingredients_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    autoCorrectEnabled = false
                ),
                keyboardActions = KeyboardActions(onDone = { agregarIngrediente() }),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { agregarIngrediente() }) { Text("+") }
        }

        listaIngredientes.forEachIndexed { i, ing ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("• $ing", modifier = Modifier.weight(1f))
                TextButton(onClick = { listaIngredientes.removeAt(i) }) { Text("✕") }
            }
        }
        Spacer(modifier = Modifier.height(15.dp))

        // Preparación: multilínea, sin autocorrección
        OutlinedTextField(
            value = preparacion,
            onValueChange = { preparacion = it },
            label = { Text(stringResource(R.string.recipe_instructions_label)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                autoCorrectEnabled = false
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 5
        )
        Spacer(modifier = Modifier.height(30.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.share_recipe), modifier = Modifier.weight(1f))
            Switch(checked = publica, onCheckedChange = { publica = it })
        }
        Button(
            onClick = {
                agregarIngrediente()
                val user = FirebaseAuth.getInstance().currentUser
                scope.launch {
                    val foto = imagenUri?.let {
                        withContext(Dispatchers.IO) { uriABase64(context, it) }
                    } ?: ""
                    onGuardar(
                        Receta(
                            titulo = nombre.trim(),
                            ingredientes = listaIngredientes.toList(),
                            preparacion = preparacion.trim(),
                            autorId = user?.uid ?: "",
                            autorNombre = user?.displayName ?: "",
                            imagenBase64 = foto
                        )
                    )
                }
            },
            enabled = nombre.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(stringResource(R.string.save), fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.back), fontSize = 16.sp)
        }
    }
}