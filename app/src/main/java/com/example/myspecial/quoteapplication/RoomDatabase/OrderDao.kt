package com.example.myspecial.quoteapplication.RoomDatabase

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface OrderDao {

    @Insert
    suspend fun insertCloth(cartEntity: CartEntity)

    @Update
    suspend fun updateCloth(cartEntity: CartEntity)

    @Delete
    suspend fun deleteCloth(cartEntity: CartEntity)

    @Query("select * from cartentity ORDER BY name")
    fun getCloth(): LiveData<List<CartEntity>>

    @Query("SELECT COUNT(*) FROM cartentity WHERE productId = :productId")
    fun getItemCount(productId: Double): LiveData<Long>

    @Query("SELECT * FROM cartentity WHERE productId = :productId LIMIT 1")
    suspend fun getItemByProductId(productId: kotlin.Double): CartEntity?

    @Query("DELETE FROM cartentity")
    suspend fun clearCart()
    @Query("DELETE FROM cartentity WHERE clothId = :clothId") // Delete by cartId
    suspend fun deleteClothByCartId(clothId: Long)
}