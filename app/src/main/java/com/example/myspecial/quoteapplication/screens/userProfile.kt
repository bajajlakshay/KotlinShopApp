package com.example.myspecial.quoteapplication.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.media.Image
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoAlbum
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.PermissionChecker.PermissionResult
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.components.CustomBottomSheet
import com.example.myspecial.quoteapplication.components.HomeBottomBar
import com.example.myspecial.quoteapplication.components.NameChangeDailog
import com.example.myspecial.quoteapplication.components.ProfileButton
import com.example.myspecial.quoteapplication.components.RobotoBold
import com.example.myspecial.quoteapplication.components.RobotoMedium
import com.example.myspecial.quoteapplication.components.RobotoRegular
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.models.DrawerDataItem
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.shouldShowRationale
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.annotations.Async
import java.io.File
import java.io.FileOutputStream
import java.io.IOException


fun bitmapToUri(context: Context, bitmap: Bitmap): Uri? {
    try {
        val file = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        if (file.exists()) {
            file.delete()
        } else {
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            }
        }

        return FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    } catch (e: IOException) {
        e.printStackTrace()
        Log.d("bitmaptouri", "${e.message}")
    }
    return null
}


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun UserProfile(navController: NavController) {
    val context = LocalContext.current
    var launchGalleryAfterPermission by remember { mutableStateOf(false) }
    var launchCameraAfterPermission by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val name = user?.displayName.orEmpty()
    val nameModal = remember { mutableStateOf("") }
    val email = user?.email
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var selectedItemIndex by rememberSaveable { mutableIntStateOf(0) }

    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    var isLoading by remember { mutableStateOf(false) }

    var isOpenSheetSettings by remember { mutableStateOf(false) }
    var isOpenDailog by remember { mutableStateOf(false) }

    val permissionState = rememberPermissionState(Manifest.permission.READ_MEDIA_IMAGES)
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)


    val sheetStatePic = rememberModalBottomSheetState()
    val sheetStateName = rememberModalBottomSheetState()
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showConfirmationDialog by remember { mutableStateOf(false) }


    val profileNameupdates = UserProfileChangeRequest.Builder()
        .setDisplayName(nameModal.value)
        .build()


    var showDefaultIcon by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf(false) }
    val imageLoader = remember { ImageLoader(context) }

    LaunchedEffect(user?.photoUrl) {
        showDefaultIcon = user?.photoUrl == null // Check if user.photoUrl is null
    }

    val request = ImageRequest.Builder(context)
        .data(photoUri ?: user?.photoUrl)
        .listener(object : ImageRequest.Listener {
            override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                imageError = false
                isLoading = false // Set loading to false on success
            }

            override fun onError(request: ImageRequest, result: ErrorResult) {
                imageError = true
                isLoading = false // Set loading to false on error
                println("Coil error: ${result.throwable.message}")
            }

            override fun onStart(request: ImageRequest) {
                isLoading = true // Set loading to true when request starts
            }
        })
        .build()

    val pickMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedImageUri = uri // Store the selected URI
                showConfirmationDialog = true // Show the confirmation dialog
                isLoading = true
            } else {
                // ... (Handle no media selected)
                isLoading = false

            }
        }


    val takePicture =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                Log.d("bitmap", "${bitmap.height} ${bitmap.width}")
                val uri = bitmapToUri(context, bitmap) // Function to convert Bitmap to Uri
                photoUri = uri

                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setPhotoUri(photoUri!!)
                    .build()

                user?.updateProfile(profileUpdates)?.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        user.updateProfile(profileUpdates)
                        Toast.makeText(
                            context,
                            "Photo updated (using saved URI)",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Log.e("Firebase", "Photo update failed: ${task.exception}")
                        Toast.makeText(context, "Photo update failed", Toast.LENGTH_SHORT)
                            .show()
                    }
                    isLoading = false
                }
            } else {
                Log.d("bitmap", "No bitmap captured")
                isLoading = false
            }
        }

    val items = listOf(
        DrawerDataItem("About", Icons.Filled.Info),
        if (user != null) {
            DrawerDataItem("Sign Out", Icons.AutoMirrored.Filled.Logout)
        } else {
            DrawerDataItem("Sign In", Icons.AutoMirrored.Filled.Login)

        }
    )
    LaunchedEffect(permissionState.status, cameraPermission.status) {
        if (permissionState.status.isGranted && launchGalleryAfterPermission) {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            launchGalleryAfterPermission = false
        } else if (!permissionState.status.isGranted && launchGalleryAfterPermission) { // Check if permission is NOT granted
            Toast.makeText(context, "Gallery permission not granted", Toast.LENGTH_SHORT).show()
            launchGalleryAfterPermission = false
        }

        if (cameraPermission.status.isGranted && launchCameraAfterPermission) {
            takePicture.launch(null)
            launchCameraAfterPermission = false
        } else if (!cameraPermission.status.isGranted && launchCameraAfterPermission) { // Check if permission is NOT granted
            Toast.makeText(context, "Camera permission not granted", Toast.LENGTH_SHORT).show()
            launchCameraAfterPermission = false
        }
    }
    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                items.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        label = {
                            RobotoMedium(item.text, Modifier.padding(16.dp), 16)
                        },
                        selected = index == selectedItemIndex,
                        icon = {
                            Icon(
                                item.icon, contentDescription = "show ${item.text}",
                                Modifier.padding(16.dp)
                            )
                        },

                        onClick = {
                            selectedItemIndex = index
                            if (item.text != "Sign Out" && item.text != "Sign In") {
                                navController.navigate(item.text)
                            } else if (item.text == "Sign Out") {
                                if (user?.isAnonymous == true)
                                    Toast.makeText(
                                        context,
                                        "You Are already Signed Out Please Sign In First",
                                        Toast.LENGTH_LONG
                                    ).show()

                                scope.launch {
                                    Firebase.auth.signOut()
                                    drawerState.isClosed
                                    navController.navigate("userProfile")
                                }


                            } else {
                                navController.navigate("SignInPage")
                            }
                            scope.launch {
                                drawerState.isClosed
                            }
                        }
                    )
                }

            }
        },
        drawerState = drawerState,
        gesturesEnabled = true,
    )
    {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { RobotoBold("Profile", Modifier.padding(1.dp), 22) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                drawerState.apply {
                                    if (isClosed) open() else close()
                                }
                            }
                        }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "")
                        }
                    },
                )
            },
            bottomBar = {
                HomeBottomBar(photoUri ?: user?.photoUrl, user, navController)
            },
        ) { values ->
            Surface(
                Modifier
                    .background(color = MaterialTheme.colorScheme.background)
                    .fillMaxSize()
                    .padding(values)
            ) {
                if (isLoading) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(Modifier.size(20.dp)) }
                }
                Box(contentAlignment = Alignment.TopCenter) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {

                        if (user?.isAnonymous == false) {

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy((-35).dp)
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
                                                .clip(CircleShape),

                                            )
                                    } else { // Show default icon if no image or error
                                        Icon(
                                            Icons.Filled.Person,
                                            contentDescription = "Profile Icon",
                                            modifier = Modifier
                                                .size(200.dp)
                                                .border(
                                                    2.dp,
                                                    MaterialTheme.colorScheme.inverseSurface,
                                                    CircleShape
                                                )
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

                                Log.d(
                                    "User_Photo",
                                    "photoUri: $photoUri, user.photoUrl: ${user.photoUrl}"
                                )

                                ElevatedButton(
                                    onClick = {
                                        isOpenSheetSettings = true
                                        scope.launch {
                                            sheetStatePic.show()
                                        }
                                    },
                                    Modifier
                                        .padding(vertical = 20.dp)
                                        .clip(CircleShape)
                                        .size(30.dp),
                                    contentPadding = PaddingValues(1.dp),

                                    ) {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = "Edit Profile photo"
                                    )
                                }
                            }




                            Spacer(Modifier.padding(10.dp))

                            Text(
                                name.uppercase(),
                                fontFamily = fontRoboto,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable {
                                    isOpenDailog = true
                                    scope.launch {
                                        sheetStateName.show()
                                    }
                                }
                            )
                            email?.let { Text(it, fontWeight = FontWeight.SemiBold) }
                        } else {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = "",
                                Modifier.size(200.dp)
                            )
                        }
                    }

                }

                Box(contentAlignment = Alignment.BottomCenter) {
                    Card(
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSecondary),
                        border = BorderStroke(
                            1.dp,
                            color = MaterialTheme.colorScheme.inversePrimary
                        ),
                        modifier = Modifier.padding(11.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProfileButton(
                                "Cart",
                                {
                                    Icon(
                                        Icons.Filled.ShoppingCart,
                                        contentDescription = "",
                                        Modifier.size(40.dp)
                                    )
                                }) {
                                navController.navigate("CartItems")
                            }
                            ProfileButton(
                                "Your Orders",
                                {
                                    Icon(
                                        Icons.Filled.BorderColor,
                                        contentDescription = "",
                                        Modifier.size(40.dp)
                                    )
                                }) {
                                navController.navigate("YourOrders")
                            }
                        }
                    }
                }

            }


            if (isOpenSheetSettings && sheetStatePic.isVisible) {
                CustomBottomSheet(
                    sheetState = sheetStatePic,
                    isOpenSheet = isOpenSheetSettings,
                    heading = "Select An Image from gallery or click photo?",
                    optionOneTxt = "Gallery",
                    optionTwoTxt = "Camera",
                    onClickBtn1 = {
                        if (permissionState.status.isGranted) {
                            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } else if (permissionState.status.shouldShowRationale) {
                            Log.d("permisionString", "${permissionState.permission}")
                            launchGalleryAfterPermission = true
                            permissionState.launchPermissionRequest()

                        } else {
                            if (permissionState.status.isGranted.not())
                                launchGalleryAfterPermission = true
                            Toast.makeText(context, "Permission is not granted", Toast.LENGTH_SHORT)
                                .show()
                            permissionState.launchPermissionRequest()
                            isLoading = false
                        }
                        isOpenSheetSettings = false
                        scope.launch { sheetStatePic.hide() }
                    },
                    IconOne = Icons.Filled.PhotoAlbum,
                    IconTwo = Icons.Filled.CameraAlt
                ) {
                    if (cameraPermission.status.isGranted) {
                        takePicture.launch(null)
                    } else if (cameraPermission.status.shouldShowRationale) {
                        launchCameraAfterPermission = true
                        cameraPermission.launchPermissionRequest()
                    } else {
                        launchCameraAfterPermission = true
                        cameraPermission.launchPermissionRequest()
                    }
                    isOpenSheetSettings = false
                    scope.launch { sheetStatePic.hide() }
                }
            }


            if (isOpenDailog && sheetStateName.isVisible) {
                NameChangeDailog(
                    onDismissRequest = { isOpenDailog = false },
                    name = nameModal,
                    sheetState = sheetStateName,
                    isOpenSheet = isOpenDailog,
                    optionOneTxt = "Cancel",
                    optionTwoTxt = "Save",
                    toastMsgOne = "Cancelled",
                    onClickBtn1 = {
                        isOpenDailog = false
                    },
                    toastMsgTwo = "Name Change"
                ) {
                    isOpenDailog = false
                    isLoading = true
                    if (nameModal.value != "") {
                        user?.updateProfile(profileNameupdates)
                            ?.addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    user.updateProfile(profileNameupdates)
                                    Toast.makeText(
                                        context,
                                        "Name updated Successfully",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                } else {
                                    Log.e("Firebase", "Name update failed: ${task.exception}")
                                    Toast.makeText(
                                        context,
                                        "Name update failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                scope.launch {
                                    delay(1000)
                                    isLoading = false
                                    nameModal.value = ""
                                }

                            }

                    }

                }
            }

            if (showConfirmationDialog) {
                AlertDialog(
                    onDismissRequest = { showConfirmationDialog = false },
                    title = { RobotoBold("Update Profile Picture?", Modifier, 18) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { // Center the preview
                            if (selectedImageUri != null) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Image Preview",
                                    modifier = Modifier
                                        .size(200.dp) // Adjust size as needed
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(16.dp)) // Add space between image and text
                            }
                            RobotoMedium(
                                "Do you want to use this image for your profile?",
                                Modifier,
                                16
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val cachedUri = selectedImageUri?.let {
                                copyUriToCache(
                                    context,
                                    it
                                )
                            } // Cache the image

                            if (cachedUri != null) {
                                photoUri = cachedUri

                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setPhotoUri(photoUri!!)
                                    .build()

                                user?.updateProfile(profileUpdates)?.addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        user.updateProfile(profileUpdates)
                                        Toast.makeText(context, "Photo updated", Toast.LENGTH_SHORT)
                                            .show()
                                        navController.navigate("UserProfile")
                                        isLoading = false
                                    } else {
                                        Log.e("Firebase", "Photo update failed: ${task.exception}")
                                        Toast.makeText(
                                            context,
                                            "Photo update failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        isLoading = false
                                    }

                                }
                            } else {
                                Toast.makeText(context, "Error caching image", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            showConfirmationDialog = false // Close the dialog
                            selectedImageUri = null // Reset selected image URI
                        }) {
                            RobotoRegular("Update", Modifier, 12)
                        }
                    },
                    dismissButton = {
                        Button(onClick = {
                            showConfirmationDialog = false // Close the dialog
                            selectedImageUri = null // Reset selected image URI
                            isLoading = false
                            Toast.makeText(
                                context,
                                "You Cancelled, photo is not updated", Toast.LENGTH_SHORT
                            ).show()
                        }) {
                            RobotoRegular("Cancel", Modifier, 12)
                        }
                    }
                )
            }


        }

    }

}

fun isUriValid(uri: Uri?): Boolean {
    return try {
        val file = File(uri?.path ?: return false)
        file.exists() && file.isFile
    } catch (e: Exception) {
        false
    }
}


fun copyUriToCache(context: Context, uri: Uri): Uri? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val cacheFile = File.createTempFile("image", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(cacheFile)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        cacheFile.toUri()
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}