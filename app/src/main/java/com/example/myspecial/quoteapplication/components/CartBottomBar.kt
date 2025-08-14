package com.example.myspecial.quoteapplication.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.datamanager.DataManager

@Composable
fun CartBottomBar(navHostController: NavHostController) {
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val cartList by cartDao.getCloth().observeAsState(emptyList())
    val totalPrice = cartList
        .groupBy { it.productId } // Group by productId
        .values // Get list of cart items for each productId
        .sumOf { items ->
            val itemPrice = items.first().price ?: 0.0 // Get the price of the first item in the group
            val quantity = items.size // Get the quantity (number of items with the same productId)
            itemPrice * quantity // Multiply price by quantity for total price of that product
        }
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
            Button(onClick = { navHostController.navigate("com.example.myspecial.quoteapplication.screens.OrderSummary") }) {
                Text("$${totalPrice}/- \n View Order summary", fontSize = 12.sp)
            }
            Button(onClick = {
                navHostController.navigate("paymentSite")
                DataManager.TotalOfAll.doubleValue = totalPrice

            }) {
                Text("Proceed to \n checkout ", fontSize = 12.sp)

            }
        }
    }
}