package com.example.myspecial.quoteapplication.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

@Composable
fun SummaryColumn(
    title: String,
    content: String,
    alignment: Alignment.Horizontal,
    modifier: Modifier
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontFamily = fontRoboto
        )
        Text(
            text = content,
            fontSize = 13.sp,
            fontFamily = fontRoboto
        )
    }
}