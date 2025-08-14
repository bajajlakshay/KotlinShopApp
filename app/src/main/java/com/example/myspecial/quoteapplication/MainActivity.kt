package com.example.myspecial.quoteapplication

import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.room.Room
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.datamanager.DataManager
import com.example.myspecial.quoteapplication.models.Cloths
import com.example.myspecial.quoteapplication.navigation.MainNavigation
import com.example.myspecial.quoteapplication.ui.theme.QuoteApplicationTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    var isLoaded = MutableStateFlow(false)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen().apply {
            !isLoaded.value
        }
        super.onCreate(savedInstanceState)
//        CoroutineScope(Dispatchers.IO).launch {
//            delay(1000)
//            DataManager.loadAssesFromFile(applicationContext)
//        }

        CoroutineScope(Dispatchers.Main).launch {
            setContent {
                QuoteApplicationTheme {
                    Scaffold(modifier = Modifier.fillMaxSize())
                    {innerPadding ->
                        MainNavigation(
                            modifier = Modifier.background(color = MaterialTheme.colorScheme.background).padding(innerPadding)
                        )
                    }
                }

            }
            isLoaded.value = true
        }

    }


}


