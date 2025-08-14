package com.example.myspecial.quoteapplication.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.components.RobotoBlack
import com.example.myspecial.quoteapplication.components.RobotoBold
import com.example.myspecial.quoteapplication.components.RobotoSemiBold
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.datamanager.DataManager.isAdmin
import com.example.myspecial.quoteapplication.models.GoogleSignInModel

@Composable
fun SignInPage(navHostController: NavHostController?) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
            if (navHostController != null) {
                GoogleSignInModel.doGoogleSignIn(
                    context = context,
                    scope = coroutineScope,
                    launcher = null,
                    login = {
                        Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                    },
                    navHostController = navHostController
                )
            }
        }


    Surface(Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.TopCenter) {
                Image(
                    painter = painterResource(R.drawable.shopping_cart_svgrepo_com),
                    contentDescription = "",
                    modifier = Modifier.padding(20.dp),
                    contentScale = ContentScale.Fit
                )


            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(vertical = 90.dp)
                    .fillMaxWidth()
            ) {
                RobotoBlack(
                    "Choose an Account to get \n Started and shop with us",
                    Modifier
                        .padding(5.dp)
                        .align(Alignment.Center),
                    22
                )
            }

            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(vertical = 200.dp)
            ) {

                Button(
                    onClick = {

                        if (navHostController != null) {
                            GoogleSignInModel.doGoogleSignIn(
                                context = context,
                                scope = coroutineScope,
                                launcher = launcher,
                                login = {
                                    Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT)
                                        .show()
                                },
                                navHostController = navHostController
                            )
                        }

                    }, Modifier
                        .padding(10.dp)
                        .padding(vertical = 10.dp)
                ) {

                    RobotoSemiBold("Sign In with Google", Modifier.padding(1.dp), 16)
                }

            }
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(vertical = 180.dp)
            ) {
                TextButton(
                    onClick = {
                        navHostController?.navigate("ShopListScreen")
                    }
                ) {
                    RobotoBold("Sign Later and skip", Modifier.padding(1.dp), 16)
                }
            }
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(vertical = 100.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Checkbox(
                        checked = isAdmin.value,
                        onCheckedChange = { isAdmin.value = it },
                    )
                    RobotoBlack("Login as Admin", Modifier.padding(1.dp), 16)
                }

            }

    }
}
