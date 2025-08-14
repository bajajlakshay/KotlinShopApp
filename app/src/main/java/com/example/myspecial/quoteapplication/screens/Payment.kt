package com.example.myspecial.quoteapplication.screens

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.BuildConfig
import com.example.myspecial.quoteapplication.Stripe.Utilities
import com.example.myspecial.quoteapplication.datamanager.DataManager
import com.example.myspecial.quoteapplication.models.GoogleSignInModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import retrofit2.HttpException

fun onPaymentSheetResult(paymentSheetResult: PaymentSheetResult, context: Context, navHostController: NavHostController) {

    when(paymentSheetResult) {
        is PaymentSheetResult.Canceled -> {
            Log.d("paymentsheet cancel",paymentSheetResult.toString())
            Toast.makeText(context,"Payment is cancelled",Toast.LENGTH_SHORT).show()
        }
        is PaymentSheetResult.Failed -> {
            Toast.makeText(context,"Payment is already done or  Failed due to ${paymentSheetResult.error.message.toString()}",Toast.LENGTH_SHORT).show()
            Log.d("paymentsheet error",paymentSheetResult.error.message.toString())
        }
        is PaymentSheetResult.Completed -> {

            // Display for example, an order confirmation screen
            Log.d("paymentsheet error ",paymentSheetResult.toString())
            DataManager.TotalOfAll.doubleValue = 0.0
            Toast.makeText(context,"Payment is done",Toast.LENGTH_SHORT).show()
            navHostController.navigate("PaymentStatus")

        }
    }

}


@Composable
fun PaymentSite(navHostController: NavHostController){
    val context = LocalContext.current
    val total2 = DataManager.TotalOfAll.doubleValue
    Log.d("totalpricepayment","$total2")
    val auth = Firebase.auth.currentUser
    val coroutineScope = rememberCoroutineScope()
    val gstTotal = total2 + (total2 * 0.18)
    val paymentSheet = rememberPaymentSheet{result -> onPaymentSheetResult(result,context,navHostController) }
    var isLoading by remember { mutableStateOf(true) }

    var customerConfig by remember { mutableStateOf<PaymentSheet.CustomerConfiguration?>(null) }
    var paymentIntentClientSecret by remember { mutableStateOf<String?>(null) }

    val currentConfig = customerConfig
    val currentClientSecret = paymentIntentClientSecret

    val isenabled = remember { mutableStateOf(false) }

    isenabled.value = gstTotal > 0

    LaunchedEffect(context) {
        try {
            val customerResponse = Utilities.getApiInterface().getCustomers()
            if (customerResponse.isSuccessful) {
                val customer = customerResponse.body()?.id ?: ""


                val ephemeralResponse = Utilities.getApiInterface().getEphemeral(customer)
                if (ephemeralResponse.isSuccessful) {
                    val ephemeralKey =  ephemeralResponse.body()?.secret ?: ""


                    val paymentIntentResponse = Utilities.getApiInterface().getPaymentIntent(
                        customer = customer,
                        amount = gstTotal.toInt() * 100,
                    )
                    Log.d("paymentIntentResponse","$paymentIntentResponse")
                    if (paymentIntentResponse.isSuccessful) {
                        val paymentIntent = paymentIntentResponse.body()?.client_secret ?: ""
                        val publishableKey = BuildConfig.stripe_publishable_key
                        Log.d("paymentIntent_publishkey", paymentIntent)
                        Log.d("paymentIntent_publishkey", publishableKey)
                        paymentIntentClientSecret = paymentIntent
                        customerConfig = PaymentSheet.CustomerConfiguration(
                            id = customer,
                            ephemeralKeySecret = ephemeralKey,
                        )
                        PaymentConfiguration.init(context, publishableKey)
                        isLoading = false
                    } else {
                        Log.d("Stripe Error", "Failed to fetch payment intent: ${paymentIntentResponse.message()}")
                    }
                } else {
                    Log.d("Stripe Error", "Failed to fetch ephemeral key: ${ephemeralResponse.message()}")
                }
            } else {
                Log.d("Stripe Error", "Failed to fetch customer: ${customerResponse.message()}")
            }
        } catch (e: HttpException) {
            Log.e("Stripe Error", "HttpException: ${e.message()}")
        } catch (e: Exception) {
            Log.e("Stripe Error", "Exception: ${e.message}")
        }
    }




    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()){
        GoogleSignInModel.doGoogleSignIn(
            context = context,
            scope = coroutineScope,
            launcher = null,
            login = {
                Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
            },
            navHostController = navHostController
        )

    }


    Box(contentAlignment = Alignment.Center, modifier = Modifier
        .fillMaxSize()
        .background(color = MaterialTheme.colorScheme.background)
        .padding(horizontal = 10.dp)) {

        if(isLoading){
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.inverseSurface
            )
        }
        else{
        Card(
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),


        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(3.dp)
                ) {
                    Text(
                        text = "Your Total is: \n $${total2}/- \n for total items of: \n $total2",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(3.dp)
                    )

                    Text(
                        text = "Your Total after GST is: \n $${
                            total2 + (total2 * 0.18)
                        }/-",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(3.dp)
                    )
                    Spacer(Modifier.padding(3.dp))
                }

                Button(enabled = isenabled.value ,onClick = {

                    if(auth?.isAnonymous?.not() == true) {

                        if (currentConfig != null && currentClientSecret != null) {
                            Log.d("Stripe Debug", "Presenting payment sheet with customerConfig: $customerConfig")

                            presentPaymentSheet(paymentSheet = paymentSheet, customerConfig = currentConfig, paymentIntentClientSecret = currentClientSecret)
                        }

                        else{
                            Log.d("Stripe Debug", "Cannot present payment sheet. customerConfig: $customerConfig, paymentIntentClientSecret: $paymentIntentClientSecret")

                        }
                            }
                    else{
                            Toast.makeText(context,"Please Sign in first",Toast.LENGTH_LONG).show()
                            GoogleSignInModel.doGoogleSignIn(
                                context = context,
                                scope = coroutineScope,
                                launcher = launcher,
                                login = {
                                    Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                                },
                                navHostController = navHostController
                            )

                        }
                }) {
                    Column {
                            Text(
                                "Pay here $", fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(3.dp)
                            )

                    }
                }

            }


        }
        }
    }

}

private fun presentPaymentSheet(
    paymentSheet: PaymentSheet,
    customerConfig: PaymentSheet.CustomerConfiguration,
    paymentIntentClientSecret: String
) {
    paymentSheet.presentWithPaymentIntent(
        paymentIntentClientSecret = paymentIntentClientSecret,
        PaymentSheet.Configuration(
            merchantDisplayName = "Shopping App",
            customer = customerConfig,
            // Set `allowsDelayedPaymentMethods` to true if your business handles
            // delayed notification payment methods like US bank accounts.
            allowsDelayedPaymentMethods = true,
        )
    )
}