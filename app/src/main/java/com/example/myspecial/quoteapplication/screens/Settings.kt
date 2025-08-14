package com.example.myspecial.quoteapplication.screens
//
//import android.Manifest
//import android.content.Context
//import android.graphics.Bitmap
//import android.net.Uri
//import android.os.Build
//import android.util.Log
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.PickVisualMediaRequest
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.annotation.RequiresApi
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.outlined.Edit
//import androidx.compose.material3.Button
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.ElevatedButton
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.Icon
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.material3.rememberModalBottomSheetState
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.core.content.FileProvider
//import coil3.compose.AsyncImage
//import com.example.myspecial.quoteapplication.components.CustomBottomSheet
//import com.google.accompanist.permissions.ExperimentalPermissionsApi
//import com.google.accompanist.permissions.rememberPermissionState
//import com.google.firebase.Firebase
//import com.google.firebase.auth.UserProfileChangeRequest
//import com.google.firebase.auth.auth
//import kotlinx.coroutines.launch
//import java.io.File
//import java.io.FileOutputStream
//import java.io.IOException
//
//
//
//@RequiresApi(Build.VERSION_CODES.TIRAMISU)
//@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
//@Composable
//fun UserSettings() {
//    val context = LocalContext.current
//    val name = rememberSaveable { mutableStateOf("") }
//    var photoUri by remember { mutableStateOf<Uri?>(null) }
//    val scope = rememberCoroutineScope()
//    val user = Firebase.auth.currentUser
//    var isLoading by remember { mutableStateOf(false) }
//
//    var isOpenSheetSettings by remember { mutableStateOf(false) }
//    val permissionState =
//        rememberPermissionState(permission = Manifest.permission.READ_MEDIA_IMAGES)
//    val cameraPermission = rememberPermissionState(permission = Manifest.permission.CAMERA)
//    val sheetState = rememberModalBottomSheetState()
//    val profileNameupdates = UserProfileChangeRequest.Builder()
//        .setDisplayName(name.value)
//        .build()
//
//
//    val pickMedia =
//        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
//            if (uri != null) {
//                Log.d("PhotoPicker", "Selected URI: $uri")
//                photoUri = uri
//            } else {
//                Log.d("PhotoPicker", "No media selected")
//            }
//        }
//
//    val takePicture =
//        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
//            if (bitmap != null) {
//                Log.d("bitmap", "${bitmap.height} ${bitmap.width}")
//                val uri = bitmapToUri(context, bitmap) // Function to convert Bitmap to Uri
//                photoUri = uri
//            }
//        }
//
//
//
//    Surface(Modifier.fillMaxSize()) {
//        if (isLoading) {
//            CircularProgressIndicator()
//        }
//
//        Column(
//            modifier = Modifier.fillMaxSize(),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            AsyncImage(
//                model = photoUri ?: user?.photoUrl,
//                contentDescription = "User Image",
//                modifier = Modifier
//                    .size(200.dp)
//                    .border(2.dp,MaterialTheme.colorScheme.inversePrimary, shape = CircleShape)
//                    .clip(CircleShape)
//
//
//                    .clickable {
//                        isOpenSheetSettings = true
//                        scope.launch {
//                            sheetState.show()
//                        }
//                    }
//
//            )
//            Spacer(modifier = Modifier.height(1.dp))
//
//            ElevatedButton(
//                onClick = {
//                    isOpenSheetSettings = true
//                    scope.launch {
//                        sheetState.show()
//                    }
//                },
//                Modifier
//                    .clip(CircleShape)
//                    .size(20.dp)
//                    .background(Color.Transparent),
//                contentPadding = PaddingValues(0.dp)
//            ) {
//                Icon(
//                    Icons.Outlined.Edit,
//                    contentDescription = "Edit Profile photo"
//                )
//            }
//
//            OutlinedTextField(
//                value = name.value,
//                onValueChange = { name.value = it },
//                placeholder = { Text("Edit your name") },
//                modifier = Modifier.padding(40.dp)
//            )
//
//            Button(
//                onClick = {
//                    isLoading = true
//                    if (name.value != "") {
//                        user?.updateProfile(profileNameupdates)
//                            ?.addOnCompleteListener { task ->
//                                if (task.isSuccessful) {
//                                    user.updateProfile(profileNameupdates)
//                                    Toast.makeText(context, "Name updated", Toast.LENGTH_SHORT)
//                                        .show()
//                                } else {
//                                    Log.e("Firebase", "Name update failed: ${task.exception}")
//                                    Toast.makeText(
//                                        context,
//                                        "Name update failed",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                }
//                                isLoading = false
//                            }
//                    }
//
//                    if (photoUri != null) {
//                        val profileUpdates = UserProfileChangeRequest.Builder()
//                            .setPhotoUri(photoUri!!)
//                            .build()
//
//                        user?.updateProfile(profileUpdates)?.addOnCompleteListener { task ->
//                            if (task.isSuccessful) {
//                                user.updateProfile(profileUpdates)
//                                Toast.makeText(
//                                    context,
//                                    "Photo updated (using saved URI)",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            } else {
//                                Log.e("Firebase", "Photo update failed: ${task.exception}")
//                                Toast.makeText(context, "Photo update failed", Toast.LENGTH_SHORT)
//                                    .show()
//                            }
//                            isLoading = false
//                        }
//                    }
//                },
//                Modifier.padding(40.dp)
//            ) { Text("Save Changes", modifier = Modifier.padding(10.dp)) }
//        }
//    }
//
//
//    if (isOpenSheetSettings && sheetState.isVisible) {
//        CustomBottomSheet(
//            sheetState = sheetState,
//            isOpenSheet = isOpenSheetSettings,
//            heading = "Select An Image from gallery or click photo?",
//            optionOneTxt = "Gallery",
//            optionTwoTxt = "Camera",
//            onClickBtn1 = {
//                if (permissionState.hasPermission) {
//                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
//                } else if (permissionState.shouldShowRationale) {
//                    Toast.makeText(
//                        context,
//                        "permission not granted",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    permissionState.launchPermissionRequest()
//
//                } else {
//                    Toast.makeText(
//                        context,
//                        "permission not granted",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    permissionState.launchPermissionRequest()
//                    isLoading = false
//                }
//                isOpenSheetSettings = false
//                scope.launch { sheetStatePic.hide() }
//            },
//            IconOne = Icons.Filled.PhotoAlbum,
//            IconTwo = Icons.Filled.CameraAlt
//        ) {
//            if (cameraPermission.hasPermission) {
//                takePicture.launch(null)
//            } else if (cameraPermission.shouldShowRationale) {
//                Toast.makeText(
//                    context,
//                    "permission not granted",
//                    Toast.LENGTH_SHORT
//                ).show()
//                cameraPermission.launchPermissionRequest()
//            } else {
//                cameraPermission.launchPermissionRequest()
//            }
//            isOpenSheetSettings = false
//            scope.launch { sheetStatePic.hide() }
//        }
//    }
//
//}