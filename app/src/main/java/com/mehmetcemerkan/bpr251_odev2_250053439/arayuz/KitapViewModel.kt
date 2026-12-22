package com.mehmetcemerkan.bpr251_odev2_250053439.arayuz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mehmetcemerkan.bpr251_odev2_250053439.KitapligimApplication
import com.mehmetcemerkan.bpr251_odev2_250053439.ag.AramaDurumu
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.KitapDeposu
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.KitapKaydi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class KitapViewModel(private val kitapDeposu: KitapDeposu) : ViewModel() {

    val seciliTurFlow: StateFlow<String> = kitapDeposu.seciliTurFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "Tümü"
        )

    val tumKitaplarFlow: StateFlow<List<KitapKaydi>> = kitapDeposu.tumKitaplarFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val filtrelenmisKitaplarFlow: StateFlow<List<KitapKaydi>> = combine(
        kitapDeposu.tumKitaplarFlow,
        seciliTurFlow
    ) { liste, tur ->
        if (tur == "Tümü") {
            liste
        } else {
            liste.filter { it.tur == tur }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    var aramaDurumu: AramaDurumu by mutableStateOf(AramaDurumu.Bekliyor)
        private set

    var sonAramaSorgusu: String = ""
        private set

    init {
        viewModelScope.launch {
            if (kitapDeposu.kitapSayisiGetir() == 0) {
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Nutuk", yazar = "Mustafa Kemal Atatürk", tur = "Tarih", sayfaSayisi = 600, okunanSayfa = 0, puan = null))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Suç ve Ceza", yazar = "Dostoyevski", tur = "Roman", sayfaSayisi = 705, okunanSayfa = 0, puan = null))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "1984", yazar = "George Orwell", tur = "Bilim Kurgu", sayfaSayisi = 350, okunanSayfa = 120, puan = null))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Devlet", yazar = "Platon", tur = "Felsefe", sayfaSayisi = 400, okunanSayfa = 250, puan = null))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Küçük Prens", yazar = "Antoine de Saint-Exupéry", tur = "Roman", sayfaSayisi = 96, okunanSayfa = 96, puan = 5))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Dönüşüm", yazar = "Franz Kafka", tur = "Roman", sayfaSayisi = 100, okunanSayfa = 100, puan = 4))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Fahrenheit 451", yazar = "Ray Bradbury", tur = "Bilim Kurgu", sayfaSayisi = 208, okunanSayfa = 100, puan = null))
                kitapDeposu.kitapEkle(KitapKaydi(ad = "Savaş ve Barış", yazar = "Lev Tolstoy", tur = "Roman", sayfaSayisi = 1225, okunanSayfa = 0, puan = null))
            }
        }
    }

    fun turSec(tur: String) {
        viewModelScope.launch {
            kitapDeposu.seciliTurKaydet(tur)
        }
    }

    fun kitapEkle(
        ad: String,
        yazar: String,
        tur: String,
        sayfaSayisi: Int,
        openLibraryAnahtari: String? = null,
        onTamamlandi: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            if (openLibraryAnahtari != null) {
                val mevcut = kitapDeposu.openLibraryAnahtariIleBul(openLibraryAnahtari)
                if (mevcut != null) {
                    onTamamlandi(mevcut.id)
                    return@launch
                }
            }
            val yeniKayit = KitapKaydi(
                ad = ad,
                yazar = yazar,
                tur = tur,
                sayfaSayisi = sayfaSayisi,
                okunanSayfa = 0,
                puan = null,
                openLibraryAnahtari = openLibraryAnahtari
            )
            val yeniId = kitapDeposu.kitapEkle(yeniKayit).toInt()
            onTamamlandi(yeniId)
        }
    }

    fun okunanSayfaGuncelle(kitap: KitapKaydi, yeniOkunan: Int) {
        viewModelScope.launch {
            val okunduMuYeni = yeniOkunan == kitap.sayfaSayisi
            val yeniPuan = if (okunduMuYeni) kitap.puan else null
            val guncel = kitap.copy(
                okunanSayfa = yeniOkunan,
                puan = yeniPuan
            )
            kitapDeposu.kitapGuncelle(guncel)
        }
    }

    fun puanVer(kitap: KitapKaydi, puan: Int) {
        viewModelScope.launch {
            if (kitap.okunanSayfa == kitap.sayfaSayisi) {
                val guncel = kitap.copy(puan = puan)
                kitapDeposu.kitapGuncelle(guncel)
            }
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            kitapDeposu.kitapSil(kitap)
        }
    }

    fun kitapAra(sorgu: String) {
        val temizSorgu = sorgu.trim()
        if (temizSorgu.length < 2) return
        sonAramaSorgusu = temizSorgu
        aramaDurumu = AramaDurumu.Yukleniyor
        viewModelScope.launch {
            try {
                val yanit = kitapDeposu.openLibraryAramaYap(temizSorgu)
                aramaDurumu = AramaDurumu.Basarili(yanit.sonuclar)
            } catch (e: IOException) {
                aramaDurumu = AramaDurumu.Hata("Bağlantı kurulamadı. Lütfen internet bağlantınızı kontrol edin.")
            } catch (e: HttpException) {
                aramaDurumu = AramaDurumu.Hata("İstek hatalı (kod ${e.code()}).")
            } catch (e: SerializationException) {
                aramaDurumu = AramaDurumu.Hata("Beklenmeyen yanıt formatı.")
            } catch (e: Exception) {
                aramaDurumu = AramaDurumu.Hata("Bir hata oluştu: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    fun tekrarDene() {
        if (sonAramaSorgusu.isNotBlank()) {
            kitapAra(sonAramaSorgusu)
        }
    }

    companion object {
        val Fabrika: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val uygulama = (this[APPLICATION_KEY] as KitapligimApplication)
                KitapViewModel(uygulama.uygulamaKapsayici.kitapDeposu)
            }
        }
    }
}
