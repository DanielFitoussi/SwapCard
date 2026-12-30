package com.danielfitoussi.swapcard.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

// A change to an entity needs a new version, a migration and its test (D3).
@Database(entities = [ListingEntity::class, ProfileEntity::class], version = 1)
abstract class SwapCardDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao

    abstract fun profileDao(): ProfileDao
}

// Only the Metro graph calls this in the app, once (D1).
fun swapCardDatabase(context: Context, name: String = "swapcard.db"): SwapCardDatabase =
    Room.databaseBuilder<SwapCardDatabase>(context, name)
        .setDriver(AndroidSQLiteDriver())
        .addCallback(SampleData)
        .build()
