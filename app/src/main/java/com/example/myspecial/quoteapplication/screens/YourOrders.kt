package com.example.myspecial.quoteapplication.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.myspecial.quoteapplication.RoomDatabase.OrderDatabase
import com.example.myspecial.quoteapplication.components.RatingBar
import com.example.myspecial.quoteapplication.components.fontRoboto
import java.text.SimpleDateFormat
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersList(
    navHostController: NavHostController,
    modifier: Modifier,
    onClick: (pId: Double) -> Unit
) {
    val context = LocalContext.current
    val orderdb = OrderDatabase.getDatabase(context)
    val orderDao = orderdb.orderDao()
    val orderList by orderDao.getCloth().observeAsState()

    val groupedOrders = orderList?.groupBy { it.price } // Grouping by purchase date

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Orders") },
                navigationIcon = {
                    IconButton(onClick = { navHostController.navigate("ShopListScreen") }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = ""
                        )
                    }
                },
            )
        },
    ) { values ->
        Box(
            Modifier
                .padding(values)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (orderList?.isNotEmpty() == true) { // Check if the list is not empty
                LazyColumn(
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.padding(10.dp),
                ) {
                    items(orderList!!) { order -> // Iterate directly over orderList
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { order.productId?.let { it1 -> onClick(it1) } }
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = order.clothUrl,
                                    contentDescription = "Image of ${order.name}",
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    order.name?.let { name ->
                                        Text(
                                            name.replaceFirstChar { it.uppercaseChar() },
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = fontRoboto,
                                        )
                                    }

                                    Text(
                                        text = "Price: $${order.price}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // Correctly calculate the quantity for each product
                                    val quantity = orderList!!.count { it.productId == order.productId }
                                    Text(
                                        text = "Qty: $quantity",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    order.rating?.let { rating ->
                                        RatingBar(
                                            modifier = Modifier.size(20.dp),
                                            rating = rating,
                                            starColor = Color.Yellow,
                                        )
                                    }
                                }
                            }
                    }
                }
            } }else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "You have not purchased anything yet",
                        fontFamily = fontRoboto,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.inverseSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
