package com.example.myspecial.quoteapplication.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import com.example.myspecial.quoteapplication.components.RobotoMedium
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.models.Cloths
import com.example.myspecial.quoteapplication.toCartEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale


@Composable
fun ClothsLisItem(
    cloths: Cloths,
    navController: NavHostController,
    onClick: (pId: Float) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val coroutineScope = rememberCoroutineScope()
    val itemCount by  cartDao.getItemCount(cloths.productId!!).observeAsState(0)
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp
    val width = configuration.screenWidthDp
    Card(
        border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.inversePrimary),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .wrapContentHeight(Alignment.CenterVertically)
            .padding(horizontal = 6.dp, vertical = 5.dp)
            .shadow(ambientColor = MaterialTheme.colorScheme.inverseSurface, elevation = 5.dp),
        onClick = {
             onClick(cloths.productId!!.toFloat())
            Log.d("Sending_ProductId","${cloths.productId}")
        },
    ) {
        Row(
            modifier.padding(1.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {

            Column(
                modifier = modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                AsyncImage(
                    model = cloths.clothUrl,
                    contentDescription = "the cloth name is: ${cloths.name} with price of ${cloths.price}",
                    modifier = modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .background(color = Color.Transparent)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.FillBounds,
                    placeholder = painterResource(R.drawable.shopping_cart_svgrepo_com)

                )

                cloths.name?.let { it ->
                    Text(
                        it.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                        color = MaterialTheme.colorScheme.inverseSurface,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontRoboto
                    )
                }
                Spacer(modifier = modifier.padding(1.dp))
                Text(
                    "$${cloths.price}/- ",
                    color = MaterialTheme.colorScheme.inverseSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontRoboto
                )
                if (itemCount > 0) {
                    FrontQuantityModifier(
                        item = cloths.toCartEntity(),
                        modifier = modifier
                            .size(30.dp)
                            .wrapContentSize(Alignment.Center),
                        onRemove = { cartId -> // Callback for removal
                            coroutineScope.launch(Dispatchers.IO) {
                                cartDao.deleteClothByCartId(cartId)
                            }
                        }
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val cartItem = CartEntity(
                                    uid = Firebase.auth.currentUser?.uid?:"" ,
                                    productId = cloths.productId,
                                    clothUrl = cloths.clothUrl,
                                    price = cloths.price,
                                    name = cloths.name,
                                    rating = cloths.rating
                                )
                                // Perform database insert on a coroutine scope
                                CoroutineScope(Dispatchers.IO).launch {
                                    cartDao.insertCloth(cartItem)
                                }
                            },
                            modifier = modifier.padding(horizontal = 5.dp, vertical = 1.dp).fillMaxWidth()
                        ) {
                            RobotoMedium("Add to Cart ",Modifier,12)
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Add ${cloths.name}"
                            )
                        }
                    }
                }

            }

        }
    }

}





@Composable
fun FrontQuantityModifier(item: CartEntity, modifier: Modifier,onRemove: (cartId: Long) -> Unit) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid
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
                coroutineScope.launch(Dispatchers.IO) {
                    val cartItemToDelete = cartDao.getItemByProductId(item.productId!!) // Get the cartItem to delete
                    if (cartItemToDelete != null) {
                        onRemove(cartItemToDelete.clothId!!) // Call the callback with cartId
                    }
                }
            },
            modifier = modifier.size(50.dp),
            shape = RoundedCornerShape(100),
            contentPadding = PaddingValues(0.dp)
        ) { Icon(Icons.Filled.Remove, contentDescription = "") }

        Text(
//            "${DataManager.cartData.count { cartItem -> cartItem.productId == item.productId }}",
            "$itemCount",
            modifier,
            fontSize = 16.sp,
        )

        Button(
            onClick = {
                coroutineScope.launch {
                    val cartItem =
                        CartEntity(
                            uid = userId?:"",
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