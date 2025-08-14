package com.example.myspecial.quoteapplication.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun QuantityModifier(item: CartEntity, modifier: Modifier) {
    val userId:String = FirebaseAuth.getInstance().currentUser?.uid?:""
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val coroutineScope = rememberCoroutineScope()

    val itemCount by  cartDao.getItemCount(item.productId!!).observeAsState(0)

    Row(

        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(
            onClick = {
//                item.price.let { it-> DataManager.itemPrices.remove(it!!) }
                Log.d("CartOperation", "Removing item: ${item}")
                coroutineScope.launch {
                    cartDao.deleteCloth(item)
                    Log.d("CartOperation", "Item removed: ${item}")
                }
            },
            modifier = modifier.size(50.dp),
            shape = RoundedCornerShape(100),
            contentPadding = PaddingValues(0.dp)
        ) { Icon(Icons.Filled.Remove, contentDescription = "") }

        Text(
           "${itemCount}",
            modifier,
            fontSize = 16.sp
        )

        Button(
            onClick = {
//                item.price.let { it-> DataManager.itemPrices.add(it!!) }
//                Log.d("datapriceadd","${DataManager.itemPrices.sum()}")
                coroutineScope.launch() {
                    val cartItem =
                        CartEntity(
                            uid = userId,
                            productId = item.productId,
                            clothUrl = item.clothUrl,
                            price = item.price,
                            name = item.name,
                            rating = item.rating
                        )

                    cartDao.insertCloth(cartItem) // Add to the database
                }

            },
            modifier = modifier.size(50.dp),
            shape = RoundedCornerShape(100),
            contentPadding = PaddingValues(0.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Add ${item.name}") }
    }
}