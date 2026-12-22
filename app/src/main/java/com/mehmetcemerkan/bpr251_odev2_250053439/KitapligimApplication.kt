package com.mehmetcemerkan.bpr251_odev2_250053439

import android.app.Application

class KitapligimApplication : Application() {
    lateinit var uygulamaKapsayici: UygulamaKapsayici
        private set

    override fun onCreate() {
        super.onCreate()
        uygulamaKapsayici = UygulamaKapsayici(this)
    }
}
