package com.example.myspecial.quoteapplication

import androidx.compose.runtime.Composable
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import com.example.myspecial.quoteapplication.models.Cloths
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun Cloths.toCartEntity(): CartEntity {
    val uid = Firebase.auth.currentUser?.uid
    return CartEntity(
        productId = this.productId ?: 0.0,  // Default to 0.0 if productId is null
        clothUrl = this.clothUrl,
        uid = uid?:"",
        price = this.price,
        name = this.name,
        rating = this.rating ?: 0f  // Default to 0 if rating is null
    )
}