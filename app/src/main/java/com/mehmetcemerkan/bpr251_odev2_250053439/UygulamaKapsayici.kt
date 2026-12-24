package com.mehmetcemerkan.bpr251_odev2_250053439

import android.content.Context
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.KitapDeposu
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.KulupDeposu

class UygulamaKapsayici(context: Context) {
    val kitapDeposu: KitapDeposu by lazy { KitapDeposu(context) }
    val kulupDeposu: KulupDeposu by lazy { KulupDeposu(context) }
}
