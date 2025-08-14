package com.example.myspecial.quoteapplication.models

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Properties
import java.util.UUID


class GoogleSignInModel:ComponentActivity(){


companion object{

    fun doGoogleSignIn(
        context: Context,
        scope: CoroutineScope,
        launcher: ManagedActivityResultLauncher<Intent,ActivityResult>?,
        login:()->Unit,
        navHostController: NavHostController
    ){
         val rawNonce = UUID.randomUUID().toString()
        val bytes = rawNonce.toByteArray()
        val md: MessageDigest =  MessageDigest.getInstance("SHA-256")
        val digest: ByteArray? = md.digest()
        val hashedNonce = digest?.fold(""){ str, it -> str + "%02x".format(it)}

        val credentialManager = CredentialManager.create(context)
        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(BuildConfig.google_server_client_id)
            .setNonce(hashedNonce)
            .build()
        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        scope.launch {
            try {
                val result = credentialManager.getCredential(context,request)
                when(result.credential){
                    is CustomCredential -> {
                        if (result.credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            val googleIdTokenCredential =
                                GoogleIdTokenCredential.createFrom(result.credential.data)
                            val googleTokenId = googleIdTokenCredential.idToken
                            val authCredential =
                                GoogleAuthProvider.getCredential(googleTokenId, null)
                            val user =
                                Firebase.auth.signInWithCredential(authCredential).await().user
                            if (user?.isAnonymous?.not() == true) {
                                navHostController.navigate("userProfile")
                            }

                        }
                    }
                    else ->{
                        navHostController.navigate("SignInPage")
                    }
                }
            }
            catch (e:GetCredentialCancellationException){
                Toast.makeText(context,"Cancelled by user",Toast.LENGTH_SHORT).show()
            }
            catch (e:GetCredentialException){
                Toast.makeText(context,e.toString(),Toast.LENGTH_SHORT).show()
                Log.d("GetCredentialException","${e.errorMessage.toString()} and ${e.toString()}")
            }
            catch (e:NoCredentialException){
                Toast.makeText(context,e.toString(),Toast.LENGTH_SHORT).show()
                Log.d("NoCredentialException","${e.errorMessage.toString()} and ${e.toString()}")

            }
        }


    }
}

}




