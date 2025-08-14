package com.example.myspecial.quoteapplication.navigation

import com.example.myspecial.quoteapplication.screens.CartScreen
import com.example.myspecial.quoteapplication.screens.OrderSummary
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myspecial.quoteapplication.screens.AddProduct

import com.example.myspecial.quoteapplication.screens.ClothDetails
import com.example.myspecial.quoteapplication.screens.GetInformation
import com.example.myspecial.quoteapplication.screens.OrdersList
import com.example.myspecial.quoteapplication.screens.PaymentDone

import com.example.myspecial.quoteapplication.screens.ShopListScreen
import com.example.myspecial.quoteapplication.screens.PaymentSite
import com.example.myspecial.quoteapplication.screens.SignInPage
import com.example.myspecial.quoteapplication.screens.UserProfile


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun MainNavigation(modifier: Modifier) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "ShopListScreen") {
            composable(route = "SignInPage"){
                SignInPage(navController)
                BackHandler(true){
                }
            }

            composable(route = "userProfile"){
                UserProfile(
                    navController = navController
                )
                BackHandler(true){
                    navController.navigate("ShopListScreen")
                }
            }
            composable(route = "ShopListScreen") {
                ShopListScreen(
                    navController = navController,
                    modifier = modifier,
                    onClick = {
                        navController.navigate("ClothDetail/${it}")
                    },

                )
            }

            composable(route = "CartItems")
            {
               CartScreen(navController, modifier = modifier)
            }

            composable(
                route = "ClothDetail/{pId}",
                arguments = listOf(navArgument("pId") {
                    type = NavType.FloatType

                },
                )
            ) {
                val pId = it.arguments?.getFloat("pId") ?: 0f
                ClothDetails(
                    pId = pId,
                    navHostController = navController
                )

            }
            composable(route = "paymentSite") {
                PaymentSite(navController)
            }
            composable(route = "com.example.myspecial.quoteapplication.screens.OrderSummary") {
                OrderSummary(navController)
            }
            composable(route = "PaymentStatus") {
                PaymentDone(navController)
                BackHandler(true){
                    navController.navigate("userProfile")
                }
            }
            composable(route="YourOrders") {
                OrdersList(
                        navController,
                        modifier,
                        onClick = {
                            navController.navigate("ClothDetail/${it}")}
                )
            }

            composable(route = "About") {
                GetInformation()
            }
            composable(route = "AddProduct") {
                AddProduct()
            }

            }

}



