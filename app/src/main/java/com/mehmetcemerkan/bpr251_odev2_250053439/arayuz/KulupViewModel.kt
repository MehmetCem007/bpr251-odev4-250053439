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
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.Inceleme
import com.mehmetcemerkan.bpr251_odev2_250053439.veri.KulupDeposu
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KulupViewModel(private val kulupDeposu: KulupDeposu) : ViewModel() {

    val mevcutKullaniciId: String?
        get() = kulupDeposu.mevcutKullaniciId

    val oturumAcikMi: Boolean
        get() = kulupDeposu.oturumAcikMi

    var islemYukleniyor by mutableStateOf(false)
        private set

    var hataMesaji: String? by mutableStateOf(null)
        private set

    val incelemelerFlow: StateFlow<List<Inceleme>> = kulupDeposu.incelemelerFlow
        .catch { e ->
            hataMesaji = "İncelemeler yüklenirken hata oluştu: ${e.localizedMessage}"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun hataMesajiniTemizle() {
        hataMesaji = null
    }

    fun girisYap(eposta: String, sifre: String, onBasarili: () -> Unit) {
        if (eposta.isBlank() || sifre.isBlank()) return
        islemYukleniyor = true
        hataMesaji = null
        viewModelScope.launch {
            try {
                kulupDeposu.girisYap(eposta, sifre)
                islemYukleniyor = false
                onBasarili()
            } catch (e: Exception) {
                islemYukleniyor = false
                hataMesaji = firebaseHatasiniTurkceyeCevir(e)
            }
        }
    }

    fun hesapOlustur(eposta: String, sifre: String, onBasarili: () -> Unit) {
        if (eposta.isBlank() || sifre.isBlank()) return
        islemYukleniyor = true
        hataMesaji = null
        viewModelScope.launch {
            try {
                kulupDeposu.hesapOlustur(eposta, sifre)
                islemYukleniyor = false
                onBasarili()
            } catch (e: Exception) {
                islemYukleniyor = false
                hataMesaji = firebaseHatasiniTurkceyeCevir(e)
            }
        }
    }

    fun cikisYap(onCikisYapildi: () -> Unit) {
        kulupDeposu.cikisYap()
        onCikisYapildi()
    }

    fun incelemeEkle(kitapAdi: String, puan: Int, yorum: String, onBasarili: () -> Unit) {
        if (yorum.trim().length !in 10..300) {
            hataMesaji = "Yorum 10 ile 300 karakter arasında olmalıdır."
            return
        }
        islemYukleniyor = true
        hataMesaji = null
        viewModelScope.launch {
            try {
                kulupDeposu.incelemeEkle(kitapAdi, puan, yorum)
                islemYukleniyor = false
                onBasarili()
            } catch (e: Exception) {
                islemYukleniyor = false
                hataMesaji = "İnceleme paylaşılamadı: ${e.localizedMessage ?: "Güvenlik kuralı engeli veya bağlantı hatası."}"
            }
        }
    }

    fun incelemeSil(inceleme: Inceleme) {
        viewModelScope.launch {
            try {
                kulupDeposu.incelemeSil(inceleme.id)
            } catch (e: Exception) {
                hataMesaji = "İnceleme silinemedi: ${e.localizedMessage}"
            }
        }
    }

    private fun firebaseHatasiniTurkceyeCevir(e: Exception): String {
        val msg = e.message ?: ""
        return when {
            msg.contains("API key not valid", ignoreCase = true) || msg.contains("API_KEY_INVALID", ignoreCase = true) ->
                "Firebase API anahtarı geçersiz. Gerçek Firebase projenizden indirdiğiniz google-services.json dosyasını projedeki app/ klasörüne yapıştırın."
            msg.contains("The email address is badly formatted", ignoreCase = true) -> "Geçersiz e-posta adresi biçimi."
            msg.contains("The email address is already in use", ignoreCase = true) -> "Bu e-postayla zaten bir hesap var."
            msg.contains("invalid-credential", ignoreCase = true) || msg.contains("wrong-password", ignoreCase = true) || msg.contains("user-not-found", ignoreCase = true) -> "E-posta ya da şifre hatalı."
            msg.contains("network error", ignoreCase = true) || msg.contains("network", ignoreCase = true) -> "İnternet bağlantısı yok."
            msg.contains("Password should be at least", ignoreCase = true) -> "Parola en az 6 karakter olmalıdır."
            else -> "İşlem başarısız: ${e.localizedMessage ?: "Bilinmeyen hata"}"
        }
    }

    companion object {
        val Fabrika: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val uygulama = (this[APPLICATION_KEY] as KitapligimApplication)
                KulupViewModel(uygulama.uygulamaKapsayici.kulupDeposu)
            }
        }
    }
}
