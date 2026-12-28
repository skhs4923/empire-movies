package com.skhs4923.empiremovies

import android.app.Application
import com.google.firebase.FirebaseApp

class EmpireMoviesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Safe initialization when google-services.json is configured in CI/local builds
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
