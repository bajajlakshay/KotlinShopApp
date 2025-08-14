package com.example.myspecial.quoteapplication.RoomDatabase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CartEntity::class], version = 1)
abstract class CartDatabase:RoomDatabase() {
    abstract fun cartDao(): CartDao


    companion object {
        private var INSTANCE: CartDatabase? = null

        fun getDatabase(context: Context): CartDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CartDatabase::class.java,
                    "cartDB"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}