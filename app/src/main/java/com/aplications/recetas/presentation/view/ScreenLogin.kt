package com.aplications.recetas.presentation.view

import android.graphics.Color.red
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.aplications.recetas.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Preview(showSystemUi = true)
@Composable
fun ScreenLogin(
    onLoginClick: (email: String, password: String) -> Unit = { _, _ -> },
    onRegistroClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
    loading: Boolean = false,
    error: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<Int?>(null) }   // ← ahora es Int?

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFD1E0D1)).padding(34.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ColSoup", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.login_subtitle))
            Spacer(modifier = Modifier.height(30.dp))

            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.email)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.login_password_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val mensajeError = errorLocal?.let { stringResource(it) } ?: error
                mensajeError?.let {
                    Text(
                        it,
                        color = Color.Red,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }

                Text(
                    stringResource(R.string.forgot_password),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        errorLocal = if (email.isBlank() || password.isBlank())
                            R.string.error_fill_all else null
                        if (errorLocal == null) onLoginClick(email.trim(), password)
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(55.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    else Text(stringResource(R.string.login_button), textAlign = TextAlign.Center)
                }
                Spacer(modifier = Modifier.height(15.dp))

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
            }
        }

        Button(
            onClick = onRegistroClick,
            modifier = Modifier.fillMaxWidth().height(55.dp).align(Alignment.BottomCenter)
        ) {
            Text(stringResource(R.string.create_account))
        }
    }
}