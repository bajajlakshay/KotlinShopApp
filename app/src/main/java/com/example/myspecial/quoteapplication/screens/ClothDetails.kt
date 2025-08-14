package com.example.myspecial.quoteapplication.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import com.example.myspecial.quoteapplication.components.RatingBar
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.models.Cloths
import com.example.myspecial.quoteapplication.models.FirebaseConnect
import com.example.myspecial.quoteapplication.toCartEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.reflect.typeOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClothDetails(pId: Float, navHostController: NavHostController) {
    val firebaseData = viewModel<FirebaseConnect>()
    val context = LocalContext.current
    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val coroutineScope = rememberCoroutineScope()
    val cartList by cartDao.getCloth().observeAsState(emptyList())
    val cloth = remember { mutableStateOf<Cloths?>(null) }
    Log.d("getting_Pid: ","${pId}")



    LaunchedEffect(pId) {
        firebaseData.getClothDetails(pId) { fetchedCloth ->
            cloth.value = fetchedCloth
        }
    }

    if (cloth.value == null) {
    CircularProgressIndicator()
        return

    }


    val currentCloth = cloth.value!!

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = {

                        if (currentCloth.productId != null && pId.toDouble() == currentCloth.productId.toDouble()) {
                            Log.d("getting_productId","${currentCloth.productId}")
                            currentCloth.name?.let { name ->
                                Text(
                                    name.replaceFirstChar {
                                        if (it.isLowerCase()) it.titlecase(
                                            Locale.getDefault()
                                        ) else it.toString()
                                    },
                                    fontFamily = fontRoboto,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Log.d("namePid","${currentCloth.name} $pId")
                            }
                        }

                },

                navigationIcon = {
                    IconButton(onClick = { navHostController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = ""
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { navHostController.navigate("CartItems") },
                        modifier = Modifier
                            .width(60.dp)
                            .background(Color.Transparent, shape = RoundedCornerShape(10))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(vertical = 1.dp, horizontal = 5.dp)
                                .fillMaxWidth()
                        ) {
                            if(cartList.isNotEmpty()){
                                BadgedBox(
                                    badge = {Badge(content = {
                                        Text("${cartList.size}", fontWeight = FontWeight.Bold)
                                    }
                                    )}
                                ) { Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "See your cart",
                                    Modifier.size(24.dp)
                                ) }

                            }
                            else{
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "See your cart",
                                    Modifier.size(24.dp)
                                )

                            }
                        }

                    }
                }
            )
        }
    ) { values ->
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inversePrimary),
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(values)
                .fillMaxSize(),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {

                Row(
                    Modifier
                        .padding(12.dp),

                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState(), true)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                            val itemCount by  cartDao.getItemCount(cloth.value!!.productId!!).observeAsState(0)
                        if (currentCloth.productId != null && pId.toDouble() == currentCloth.productId.toDouble()) {
                                AsyncImage(
                                    model = currentCloth.clothUrl,
                                    contentDescription = "",
                                    modifier = Modifier
                                        .padding(bottom = 5.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Color.Transparent
                                        ),
                                    placeholder = painterResource(R.drawable.shopping_cart_svgrepo_com)

                                )

                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),

                                    ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        currentCloth.rating?.let {
                                            RatingBar(
                                                modifier = Modifier.size(25.dp),
                                                rating = it,
                                                starColor = Color.Yellow,
                                            )
                                        }
                                        Text(
                                            "$ ${currentCloth.price}/-",
                                            color = MaterialTheme.colorScheme.inverseSurface,
                                            fontSize = 25.sp,
                                            fontFamily = fontRoboto,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }


                            currentCloth.description?.let {
                                    Text(
                                        it,
                                        color = MaterialTheme.colorScheme.inverseSurface,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = fontRoboto
                                    )
                                }

                                if (itemCount > 0) {
                                        FrontQuantityModifier(
                                            item = currentCloth.toCartEntity(),
                                            modifier = Modifier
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
                                        modifier = Modifier.padding(3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Button(
                                            onClick = {
                                                val cartItem = CartEntity(
                                                    uid = Firebase.auth.currentUser?.uid?:"" ,
                                                    productId = currentCloth.productId,
                                                    clothUrl = currentCloth.clothUrl,
                                                    price = currentCloth.price,
                                                    name = currentCloth.name,
                                                    rating = currentCloth.rating
                                                )
                                                // Perform database insert on a coroutine scope
                                                CoroutineScope(Dispatchers.IO).launch {
                                                    cartDao.insertCloth(cartItem)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),

                                        ) {
                                            Text("Add to Cart ", fontSize = 12.sp)
                                            Icon(
                                                imageVector = Icons.Filled.ShoppingCart,
                                                contentDescription = "Add ${currentCloth.name}"
                                            )
                                        }
                                    }
                                }


                            }

                    }
                }
            }

        }

    }

}

