package com.example.myspecial.quoteapplication.Stripe

data class PaymentModel(
    val id: String,
    val client_secret: String,
    val status: String,
    val canceled_at: String
)
