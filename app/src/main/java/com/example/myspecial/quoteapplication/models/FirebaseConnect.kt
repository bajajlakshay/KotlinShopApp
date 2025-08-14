package com.example.myspecial.quoteapplication.models

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.google.firebase.storage.FirebaseStorage
import com.stripe.model.Price
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirebaseConnect : ViewModel() {


    private val _cloths = MutableStateFlow<List<Cloths>>(emptyList())
    val cloths: StateFlow<List<Cloths>> = _cloths.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _endReached = MutableStateFlow(false)
    val endReached: StateFlow<Boolean> = _endReached.asStateFlow()

    private val database = Firebase.database
    private val myRef = database.getReference("cloths")
    private val pageSize = 10
    private var lastLoadedClothKey: String? = null
    private val user = Firebase.auth.currentUser
    init {
        loadInitialData()
    }
    private fun loadInitialData() {
        _isLoading.value = true
        myRef.orderByKey().limitToFirst(pageSize)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val newCloths = snapshot.children.mapNotNull { it.getValue(Cloths::class.java) }
                    _cloths.value = newCloths
                    val clothKey = newCloths.lastOrNull()?.productId?.toInt().toString()
                    Log.d("clothkey","${clothKey}")
                    lastLoadedClothKey = clothKey
                    _isLoading.value = false
                    if (newCloths.size < pageSize) {
                        _endReached.value = true
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseError", "Error: ${error.message}")
                    _isLoading.value = false
                }
            })
    }

    fun loadMoreData() {
        if (_isLoading.value || _endReached.value || lastLoadedClothKey == null) return
        _isLoading.value = true
        myRef.orderByKey().startAfter(lastLoadedClothKey!!).limitToFirst(pageSize)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val newCloths = snapshot.children.mapNotNull { it.getValue(Cloths::class.java) }
                    _cloths.value += newCloths
                    lastLoadedClothKey = newCloths.lastOrNull()?.productId?.toInt().toString()
                    Log.d("newCloths","${newCloths}")
                    _isLoading.value = false
                    if (newCloths.size < pageSize) {
                        _endReached.value = true
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseError", "Error: ${error.message}")
                    _isLoading.value = false
                }
            })
    }

    fun addProduct(product: Cloths) {
        val productRef = myRef.child(product.productId?.toInt().toString())

        productRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                productRef.setValue(product).addOnSuccessListener {
                    Log.d("Firebase", "Product updated successfully")
                }.addOnFailureListener {
                    Log.e("Firebase", "Failed to update product: ${it.message}")
                }
            } else {
                productRef.setValue(product).addOnSuccessListener {
                    Log.d("Firebase", "Product added successfully")
                }.addOnFailureListener {
                    Log.e("Firebase", "Failed to add product: ${it.message}")
                }
            }
        }.addOnFailureListener {
            Log.e("Firebase", "Error checking product: ${it.message}")
        }
    }

    fun getClothDetails(pId: Float, onClothDetailsReceived: (Cloths?) -> Unit) {
        myRef.orderByChild("productId").equalTo(pId.toDouble())
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val fetchedCloth = snapshot.children.firstOrNull()?.getValue(Cloths::class.java)
                    onClothDetailsReceived(fetchedCloth)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseError", "Error: ${error.message}")
                    onClothDetailsReceived(null)
                }
            })
    }
    // Helper function to upload the image and update user profile

}