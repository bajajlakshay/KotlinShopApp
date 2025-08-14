package com.example.myspecial.quoteapplication.Stripe

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Utilities {
    fun getApiInterface():ApiService{
        return  Retrofit.Builder().baseUrl("https://api.stripe.com/").addConverterFactory(GsonConverterFactory.create())
            .build().create(ApiService::class.java)
    }
}