package com.moist.monitor

import android.app.Application

class MoistApplication : Application() {

    val database: MoistDatabase by lazy {
        DatabaseProvider.getDatabase(this)
    }
}
