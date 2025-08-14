package com.example.myspecial.quoteapplication.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pageview
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.RoomDatabase.OrderDatabase
import com.example.myspecial.quoteapplication.components.CustomBottomSheet
import com.example.myspecial.quoteapplication.components.RobotoBlack
import com.example.myspecial.quoteapplication.components.generateInvoicePdf
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.text.DateFormat.getDateInstance
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDone(navController: NavController) {
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val cartList by cartDao.getCloth().observeAsState(emptyList())

    val orderdb = OrderDatabase.getDatabase(context)
    val orderDao = orderdb.orderDao()
    val isOpenSheet = remember { mutableStateOf(true) }
    val output = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "/invoice_${System.currentTimeMillis()}.pdf"
    )

    val coroutineScope = rememberCoroutineScope()
    val username = Firebase.auth.currentUser?.displayName
    val sdf = getDateInstance()
    val currentDate = sdf.format(Date())
    val totalQuantity = cartList.groupBy { it.productId }.map { it.value.size }.sum()
    val totalPrice = cartList
        .groupBy { it.productId } // Group by productId
        .values // Get list of cart items for each productId
        .sumOf { items ->
            val itemPrice =
                items.first().price ?: 0.0 // Get the price of the first item in the group
            val quantity =
                items.size // Get the quantity (number of items with the same productId)
            itemPrice * quantity // Multiply price by quantity for total price of that product
        }
    var pdfBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) } // Loading state
    val tempFile = File.createTempFile("invoice_${System.currentTimeMillis()}", ".pdf", context.cacheDir)

    LaunchedEffect(cartList) {
        Log.d("invoicelist", "cart list val: ${cartList} \n another val: ${cartDao.getCloth()}")
        sheetState.show()
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (isOpenSheet.value && sheetState.isVisible) {
            CustomBottomSheet(
                sheetState = sheetState,
                isOpenSheet = isOpenSheet.value,
                heading = "Do you want to dispaly invoice or download?",
                optionOneTxt = "Show",
                optionTwoTxt = "Download",
                onClickBtn1 = {
                    isLoading = true // Show loading indicator
                    coroutineScope.launch(Dispatchers.IO) {
                        try {
                            generateInvoicePdf(
                                cartList,
                                totalQuantity,
                                totalPrice,
                                tempFile.absolutePath,
                                username!!,
                                currentDate
                            )
                            pdfBitmaps = renderPdfPages(tempFile) // Render after PDF is generated
                            tempFile.delete()
                            cartList.forEach { item ->orderDao.insertCloth(item) }
                            cartDao.clearCart()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            isLoading = false // Hide loading indicator
                        }
                    }
                    Toast.makeText(context,"Downloaded at ${tempFile}",Toast.LENGTH_SHORT).show()
                    isOpenSheet.value = false
                },
                IconOne = Icons.Filled.Pageview,
                IconTwo = Icons.Filled.Download
            ) {
                isLoading = true // Show loading indicator
                coroutineScope.launch(Dispatchers.IO) {
                    try {
                        generateInvoicePdf(
                            cartList,
                            totalQuantity,
                            totalPrice,
                            output.path,
                            username!!,
                            currentDate
                        )
                        cartList.forEach { item ->orderDao.insertCloth(item) }
                        cartDao.clearCart()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        isLoading = false // Hide loading indicator
                    }
                }
                Toast.makeText(
                    context,
                   "Invoice downloaded successfully at ${output}!",
                    Toast.LENGTH_SHORT
                ).show()

                isOpenSheet.value = false

            }
        }

        if (isLoading) {
            CircularProgressIndicator() // Show loading indicator
        } else if (pdfBitmaps.isNotEmpty()) {
            LazyColumn {
                items(pdfBitmaps) { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "PDF Page",
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.White) // Set a fixed height
                    )
                }
            }
        } else{

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Image(
                        painter = painterResource(R.drawable.paymentsuccess),
                        contentDescription = "",
                        modifier = Modifier.size(200.dp)
                    )
                    RobotoBlack( "Your payment has been done",Modifier,24)
                }
            }

        }


    }
}


private fun renderPdfPages(file: File): List<Bitmap> {
    val bitmaps = mutableListOf<Bitmap>()
    try {
        val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fileDescriptor)
        val pageCount = renderer.pageCount  // Get the page count

        for (i in 0 until pageCount) {
            val page = renderer.openPage(i)
            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmaps.add(bitmap)
            page.close()
        }

        renderer.close()
        fileDescriptor.close()
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return bitmaps
}
