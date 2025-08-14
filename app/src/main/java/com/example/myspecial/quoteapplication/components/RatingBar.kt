package com.example.myspecial.quoteapplication.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.StarHalf
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun RatingBar(
    modifier: Modifier,
    rating: Float,
    stars: Int = 5,
    starColor: Color = Color.Yellow,

) {
    var isHalfStar = (rating % 1).toDouble() != 0.0
    Row {
        for (
        index in 1..stars
        ) {
            Icon(
                modifier = modifier,
                contentDescription = "",
                tint = starColor,
                imageVector = if (index <= rating) {
                    Icons.Rounded.Star
                } else {
                    if (isHalfStar) {
                        isHalfStar = false
                        Icons.AutoMirrored.Rounded.StarHalf
                    } else {
                        Icons.Rounded.StarOutline
                    }
                }

            )
        }
    }
}