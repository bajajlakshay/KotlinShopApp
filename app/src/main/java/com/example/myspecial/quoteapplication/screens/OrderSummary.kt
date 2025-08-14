package com.example.myspecial.quoteapplication.screens

import android.os.Environment
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.components.SummaryColumn
import com.example.myspecial.quoteapplication.components.generateInvoicePdf
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.io.File
import java.text.DateFormat.getDateInstance
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSummary(navController: NavController) {
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val cartList by cartDao.getCloth().observeAsState(emptyList())
    val totalQuantity = cartList.groupBy { it.productId }.map { it.value.size }.sum()
    val totalPrice = cartList
        .groupBy { it.productId } // Group by productId
        .values // Get list of cart items for each productId
        .sumOf { items ->
            val itemPrice =
                items.first().price ?: 0.0 // Get the price of the first item in the group
            val quantity = items.size // Get the quantity (number of items with the same productId)
            itemPrice * quantity // Multiply price by quantity for total price of that product
        }
    val username = Firebase.auth.currentUser?.displayName
    val sdf = getDateInstance()
    val currentDate = sdf.format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order Summary") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("ShopListScreen") }) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = ""
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val output  = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"/invoice.pdf")
                        generateInvoicePdf(cartList,totalQuantity,totalPrice, output.toString(),"$username",
                            currentDate
                        )
                        Log.d("invoiceAt","$output")
                    }) {
                        Icon(
                            Icons.Filled.Check,
                            ""
                        )

                    }
                }
            )
        },
    ) { value ->
        Surface(
            Modifier
                .fillMaxSize()
                .padding(value)
        ) {

            Card {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    SummaryColumn(
                        "Items", "", Alignment.End,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryColumn(
                        "Quantity",
                        "",
                        Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryColumn("Total", "", Alignment.Start, modifier = Modifier.weight(1f))
                }

                LazyColumn(
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.padding(vertical = 10.dp).fillMaxHeight(0.9f).wrapContentHeight(Alignment.Top),
                ) {
                    items(cartList.groupBy { it.productId }.keys.toList()) { productId ->

                        val item = cartList.first { it.productId == productId }
                        val quantity = cartList.count { it.productId == productId }
                        val totalItemPrice = (item.price ?: 0.0) * quantity
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SummaryColumn(
                                "${item.name?.replaceFirstChar {
                                    if (it.isLowerCase()) it.titlecase(
                                        Locale.ROOT
                                    ) else it.toString()
                                }} \n $${item.price}",
                                "",
                                Alignment.End,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryColumn(
                                "X $quantity",
                                "",
                                Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryColumn(
                                "= $${totalItemPrice}",
                                "",
                                Alignment.Start,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.inverseSurface
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    SummaryColumn(
                        "Total",
                        "",
                        Alignment.End,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryColumn(
                        "$totalQuantity",
                        "",
                        Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryColumn(
                        "$${totalPrice}",
                        "",
                        Alignment.Start,
                        modifier = Modifier.weight(1f)
                    )
                }

            }

        }
    }
}