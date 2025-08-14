package com.example.myspecial.quoteapplication.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.example.myspecial.quoteapplication.datamanager.DataManager
import com.example.myspecial.quoteapplication.screens.isUriValid
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch


@Composable
fun HomeBottomBar(photoUri: Uri?, user: FirebaseUser?, navController: NavController) {
    val context = LocalContext.current
    var showDefaultIcon by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf(false) }
    val imageLoader = remember { ImageLoader(context) }

    LaunchedEffect(user?.photoUrl) {
        showDefaultIcon = user?.photoUrl == null // Check if user.photoUrl is null
    }

    val request = ImageRequest.Builder(context)
        .data(photoUri ?: user?.photoUrl) // Use photoUri if available, else user?.photoUrl
        .listener(object : ImageRequest.Listener {
            override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                imageError = false
            }

            override fun onError(request: ImageRequest, result: ErrorResult) {
                imageError = true
                println("Coil error: ${result.throwable.message}")
            }
        })
        .build()
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
        contentPadding = PaddingValues(3.dp)
    ) {
        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    navController.navigate("ShopListScreen")
                },
            ) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = "",
                    modifier = Modifier.size(40.dp)
                )
            }

            if (DataManager.isAdmin.value && user?.isAnonymous?.not() == true) {
                IconButton(
                    onClick = {
                        navController.navigate("AddProduct")
                    },
                    Modifier.border(
                        3.dp,
                        color = MaterialTheme.colorScheme.inversePrimary,
                        shape = CircleShape
                    )
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "",
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            IconButton(
                onClick = {
                    navController.navigate("UserProfile")
                }
            ) {
                if (user?.isAnonymous?.not() == true) {
                    if (!showDefaultIcon && !imageError) { // Show image only if available and no errors
                        AsyncImage(
                            model = request,
                            contentDescription = "",
                            imageLoader = imageLoader,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .size(200.dp)
                                .border(2.dp, Color.Transparent, CircleShape)
                                .clip(CircleShape)
                        )
                    } else { // Show default icon if no image or error
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "Profile Icon",
                            modifier = Modifier
                                .size(200.dp)
                                .border(2.dp, MaterialTheme.colorScheme.inverseSurface, CircleShape)
                                .clip(CircleShape)
                        )
                    }
                } else {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                    )
                }
            }

        }
    }
}
