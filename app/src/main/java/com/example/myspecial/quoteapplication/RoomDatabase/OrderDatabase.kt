package com.example.myspecial.quoteapplication.RoomDatabase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase



@Database(entities = [CartEntity::class], version = 1)
abstract class OrderDatabase: RoomDatabase() {
    abstract fun orderDao(): OrderDao

    companion object {
        private var INSTANCE: OrderDatabase? = null

        fun getDatabase(context: Context): OrderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OrderDatabase::class.java,
                    "OrderDB"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}