package com.example.myspecial.quoteapplication.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalMapOf
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myspecial.quoteapplication.R
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import java.util.Locale

@Composable
fun CartItemCard(item: CartEntity, modifier: Modifier) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .background(
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(5.dp)
            .padding(vertical = 5.dp, horizontal = 10.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier.padding(8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                AsyncImage(
                    model = item.clothUrl,
                    contentDescription = "this is ${item.name}",
                    modifier = modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    placeholder = painterResource(R.drawable.shopping_cart_svgrepo_com)
                )
                item.name?.let { itemName ->
                    Text(itemName.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(
                        Locale.ROOT
                    ) else it.toString()
                }, fontSize = 16.sp, fontFamily = fontRoboto, fontWeight = FontWeight.SemiBold) }
                Text("$ ${item.price}/-", fontSize = 16.sp, fontFamily = fontRoboto, fontWeight = FontWeight.SemiBold)

            }
            Column {
                QuantityModifier(item, modifier = modifier)
                if (item.rating != null) {
                    RatingBar(
                        modifier = modifier.size(25.dp),
                        rating = item.rating,
                        starColor = Color.Yellow
                    )
                } else {
                    Text(text = "No rating", fontSize = 14.sp)
                }


            }

        }
    }
}

