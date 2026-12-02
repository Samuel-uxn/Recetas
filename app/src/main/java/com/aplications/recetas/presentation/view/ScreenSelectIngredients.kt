package com.aplications.recetas.presentation.view


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import com.aplications.recetas.domain.usecase.RecetaCoincidencia
import com.aplications.recetas.domain.usecase.recomendarRecetas

@Preview(showSystemUi = true)
@Composable
fun ScreenSeleccionarIngredientes(
    onBuscarClick: (List<String>) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val sugeridos = listOf(
        stringResource(R.string.ing_potato), stringResource(R.string.ing_rice),
        stringResource(R.string.ing_pasta), stringResource(R.string.ing_chicken)
    )
    val todos = remember { mutableStateListOf<String>().apply { addAll(sugeridos) } }
    val seleccionados = remember { mutableStateListOf<String>() }
    var nuevo by remember { mutableStateOf("") }

    fun agregar() {
        val t = nuevo.trim()
        if (t.isNotEmpty() && t !in todos) todos.add(t)
        if (t.isNotEmpty() && t !in seleccionados) seleccionados.add(t)
        nuevo = ""
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
        Text(stringResource(R.string.select_your), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.ingredients_caps), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nuevo,
                onValueChange = { nuevo = it },
                label = { Text(stringResource(R.string.search_ingredient_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { agregar() }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { agregar() }) { Text("+") }
        }
        Spacer(Modifier.height(16.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            todos.forEach { ing ->
                val activo = ing in seleccionados
                FilterChip(
                    selected = activo,
                    onClick = { if (activo) seleccionados.remove(ing) else seleccionados.add(ing) },
                    label = { Text(ing) }
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onBuscarClick(seleccionados.toList()) },
            enabled = seleccionados.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text(stringResource(R.string.search_recipes), fontSize = 18.sp) }

        TextButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }
    }
}