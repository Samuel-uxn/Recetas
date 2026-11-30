package com.aplications.recetas.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation

@Preview(showSystemUi = true)
@Composable
fun ScreenRegistro(
    onRegisterClick: (nombre: String, email: String, pass: String) -> Unit = { _, _, _ -> },
    onGoogleClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    loading: Boolean = false,
    error: String? = null
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFD1E0D1)).padding(34.dp)) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            Text("ColSoup", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.register_subtitle))
            Spacer(modifier = Modifier.height(25.dp))

            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text(stringResource(R.string.full_name)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text(stringResource(R.string.email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = pass, onValueChange = { pass = it },
                label = { Text(stringResource(R.string.password)) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = pass2, onValueChange = { pass2 = it },
                label = { Text(stringResource(R.string.repeat_password)) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            val mensajeError = errorLocal?.let { stringResource(it) } ?: error
            mensajeError?.let {
                Text(
                    it, color = Color.Red, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    errorLocal = when {
                        nombre.isBlank() || email.isBlank() -> R.string.error_fill_all
                        pass.length < 6 -> R.string.error_password_short
                        pass != pass2 -> R.string.error_password_mismatch
                        else -> null
                    }
                    if (errorLocal == null) onRegisterClick(nombre.trim(), email.trim(), pass)
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                else Text(stringResource(R.string.register_button), textAlign = TextAlign.Center)
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f))
                Text(stringResource(R.string.or_divider), Modifier.padding(horizontal = 15.dp))
                HorizontalDivider(Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onGoogleClick,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.google),
                    contentDescription = stringResource(R.string.google_logo_desc),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(stringResource(R.string.continue_google))
            }
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                stringResource(R.string.have_account),
                modifier = Modifier.fillMaxWidth().clickable { onLoginClick() },
                textAlign = TextAlign.Center
            )
        }
    }
}