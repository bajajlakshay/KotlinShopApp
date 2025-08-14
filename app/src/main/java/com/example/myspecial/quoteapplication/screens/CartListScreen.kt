package com.example.myspecial.quoteapplication.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import com.example.myspecial.quoteapplication.components.CartBottomBar
import com.example.myspecial.quoteapplication.components.CartItemCard
import com.example.myspecial.quoteapplication.components.CustomBottomSheet
import com.example.myspecial.quoteapplication.components.EmptyCartMessage
import com.example.myspecial.quoteapplication.datamanager.DataManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(navHostController: NavHostController,modifier: Modifier) {
    val sheetState = rememberModalBottomSheetState()
    val isOpenSheet = remember{ mutableStateOf(false) }
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val cartList by cartDao.getCloth().observeAsState(emptyList())
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Cart Items") }, actions = {
                IconButton(onClick = {
                   if(cartList.isNotEmpty()){ isOpenSheet.value = true
                       scope.launch {
                           sheetState.show()}
                    }
                    else{Toast.makeText(context,"Cart is Already empty",Toast.LENGTH_SHORT).show()}
                }) {
                    Icon(
                        Icons.Filled.RemoveShoppingCart,
                        contentDescription = "Clear Cart button"
                    )
                }
                }
            )},

        bottomBar = {
            if (cartList.isNotEmpty()) {
                CartBottomBar(navHostController)
            }
        }
    ) { paddingValues ->
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (isOpenSheet.value && sheetState.isVisible) {
                CustomBottomSheet(

                    sheetState = sheetState,
                    isOpenSheet = true,
                    heading = "Do you want to clear you cart?",
                    optionOneTxt = "No",
                    optionTwoTxt = "Clear Cart",
                    IconOne = Icons.Filled.RemoveShoppingCart,
                    onClickBtn2 = {
                        DataManager.cartData.clear()
                        DataManager.TotalOfAll.doubleValue = 0.0
                        isOpenSheet.value = false
                        CoroutineScope(Dispatchers.IO).launch {
                            db.cartDao().clearCart()
                        }
                    },
                    IconTwo = Icons.Filled.ShoppingCart,
                    onClickBtn1 = {
                        isOpenSheet.value = false

                    }
                )
            }

            if (cartList.isNotEmpty()) {
                ItemList(cartList, paddingValues,modifier)
            } else {
                EmptyCartMessage()
            }
        }
    }
}

@Composable
fun ItemList(cartList: List<CartEntity>, paddingValues: PaddingValues, modifier: Modifier) {
    LazyColumn(modifier = modifier.padding(paddingValues)) {
        items(cartList.distinctBy { it.productId },key = { it.clothId!! }) { item ->
            CartItemCard(item, modifier = modifier)
        }
    }
}

