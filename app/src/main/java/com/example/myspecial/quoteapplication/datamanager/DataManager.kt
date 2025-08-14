package com.example.myspecial.quoteapplication.datamanager

import android.content.Context
import androidx.collection.mutableFloatSetOf
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.myspecial.quoteapplication.models.Cloths
import com.google.gson.Gson

object DataManager {
    var data = emptyArray<Cloths>()
    var cartData = mutableStateListOf<Cloths>()
    var orderList = mutableListOf<Cloths>()
    var TotalOfAll = mutableDoubleStateOf(0.0)
    val isAdmin = mutableStateOf(false)
    private var isDataLoaded = mutableStateOf(false)
    fun loadAssesFromFile(context: Context) {
        val inputStream = context.assets.open("ClothInfo.json")
        val size: Int = inputStream.available()
        val buffer = ByteArray(size)
        inputStream.read(buffer)
        inputStream.close()
        val json = String(buffer, Charsets.UTF_8)
        val gson = Gson()
        data = gson.fromJson(json, Array<Cloths>::class.java)
        isDataLoaded.value = true
    }
}