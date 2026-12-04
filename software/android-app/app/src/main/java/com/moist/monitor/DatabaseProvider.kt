package com.moist.monitor

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: MoistDatabase? = null

    fun getDatabase(context: Context): MoistDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                MoistDatabase::class.java,
                "moist_database"
            ).build().also {
                INSTANCE = it
            }
        }
    }
}
