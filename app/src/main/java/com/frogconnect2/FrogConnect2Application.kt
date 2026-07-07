package com.frogconnect2

import android.app.Application
import android.util.Log

/**
 * Application class for Frog Connect 2
 * Initializes logging and global configuration
 */
class FrogConnect2Application : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Log app initialization
        Log.d("FrogConnect2", "Frog Connect 2 initialized")
    }
}
