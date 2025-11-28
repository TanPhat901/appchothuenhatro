package com.example.timnhatroapp

import android.app.Application
import com.cloudinary.android.MediaManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        val config: HashMap<String, String> = hashMapOf(
            "cloud_name" to "dojvrqnih",
                "api_key" to "578756417765834",
            "api_secret" to "xl9mNMK-XUe4W_9gOXqLm5hHX1U"
        )

        MediaManager.init(this, config)
    }
}
