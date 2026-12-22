package com.mehmetcemerkan.bpr251_odev2_250053439.veri

import android.content.Context
import com.mehmetcemerkan.bpr251_odev2_250053439.ag.AgIstemcisi
import com.mehmetcemerkan.bpr251_odev2_250053439.ag.AramaYaniti
import kotlinx.coroutines.flow.Flow

class KitapDeposu(context: Context) {

    private val db = KitaplikVeritabaniNesnesi.veritabaniGetir(context)
    private val dao = db.kitapDao()
    private val ayarDeposu = AyarDeposu(context)

    val tumKitaplarFlow: Flow<List<KitapKaydi>> = dao.tumKitaplariGetir()
    val seciliTurFlow: Flow<String> = ayarDeposu.seciliTurFlow

    suspend fun kitapSayisiGetir(): Int = dao.kitapSayisiGetir()

    suspend fun seciliTurKaydet(tur: String) = ayarDeposu.seciliTurKaydet(tur)

    suspend fun kitapEkle(kitap: KitapKaydi): Long = dao.kitapEkle(kitap)

    suspend fun openLibraryAnahtariIleBul(anahtar: String): KitapKaydi? = dao.openLibraryAnahtariIleBul(anahtar)

    suspend fun kitapGuncelle(kitap: KitapKaydi) = dao.kitapGuncelle(kitap)

    suspend fun kitapSil(kitap: KitapKaydi) = dao.kitapSil(kitap)

    suspend fun openLibraryAramaYap(sorgu: String): AramaYaniti = AgIstemcisi.servis.kitapAra(sorgu)
}
