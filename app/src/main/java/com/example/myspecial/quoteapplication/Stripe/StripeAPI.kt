package com.example.myspecial.quoteapplication.Stripe

import com.example.myspecial.quoteapplication.BuildConfig
import retrofit2.Response
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

//    @Headers("Authorization: Bearer ${StripeUtils.secretKey}")
@Headers("Authorization: Bearer ${BuildConfig.stripe_secret_key}")

@POST("v1/customers")
    suspend fun getCustomers(): Response<CustomerModel>

    @Headers("Authorization: Bearer ${BuildConfig.stripe_secret_key}","Stripe-Version: 2025-01-27.acacia")
    @POST("v1/ephemeral_keys")
    suspend fun getEphemeral(
        @Query("customer") customer: String
    ): Response<EphemeralModel>

    @Headers("Authorization: Bearer ${BuildConfig.stripe_secret_key}")
    @POST("v1/payment_intents")
    suspend fun getPaymentIntent(
        @Query("customer") customer: String,
        @Query("amount") amount: Int,
        @Query("currency") currency: String = "usd",
        @Query("automatic_payment_methods[enabled]") autoMate: Boolean = true,
        ): Response<PaymentModel>



}