package com.example.expirationtracker

import android.app.Application
import androidx.room.Room
import com.example.expirationtracker.data.SampleDataInitializer
import com.example.expirationtracker.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ExpirationApplication : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "expiration_database"
        ).build()

        CoroutineScope(Dispatchers.IO).launch {
            SampleDataInitializer(database).initialize()
        }
    }
}