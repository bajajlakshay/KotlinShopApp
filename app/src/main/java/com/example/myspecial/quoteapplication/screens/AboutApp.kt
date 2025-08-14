package com.example.myspecial.quoteapplication.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myspecial.quoteapplication.BuildConfig
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.components.RobotoMedium

@Composable
fun GetInformation() {
    Surface(modifier = Modifier
        .fillMaxSize()
        .padding(PaddingValues())) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.shopping_cart_svgrepo_com),
                contentDescription = "",
                modifier = Modifier
                    .padding(50.dp)
                    .size(100.dp)
            )
        }
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.padding(vertical = 100.dp)
        ) {
            RobotoMedium("App version: ${BuildConfig.VERSION_NAME}",Modifier,26)
        }

    }

}
