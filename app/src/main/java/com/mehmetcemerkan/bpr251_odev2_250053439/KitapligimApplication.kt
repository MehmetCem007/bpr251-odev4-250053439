package com.mehmetcemerkan.bpr251_odev2_250053439

import android.app.Application
import com.google.firebase.FirebaseApp

class KitapligimApplication : Application() {
    lateinit var uygulamaKapsayici: UygulamaKapsayici
        private set

    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            // google-services.json yoksa çökmeden devam et
        }
        uygulamaKapsayici = UygulamaKapsayici(this)
    }
}
