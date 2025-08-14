package com.example.myspecial.quoteapplication.RoomDatabase

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "CartEntity")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    val clothId:Long?  = null,
    val productId: Double? = 0.0,
    val uid: String? = null,
    val clothUrl: String? = "",
    val price: Double? = 0.0,
    val name: String? = "",
    val rating: Float? = 0f,
)