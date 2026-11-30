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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aplications.recetas.R

@Composable
fun ScreenDetalleReceta(onBackClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        Image(
            painter = painterResource(id = R.drawable.arrozpollo),
            contentDescription = stringResource(R.string.recipe_photo_desc),
            modifier = Modifier.fillMaxWidth().height(250.dp),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.recipe_arroz_pollo), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(R.string.ingredients_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(R.string.arroz_pollo_ingredients),
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                fontSize = 16.sp
            )

            Text(stringResource(R.string.preparation_title), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(R.string.arroz_pollo_steps),
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(stringResource(R.string.back_home), fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}