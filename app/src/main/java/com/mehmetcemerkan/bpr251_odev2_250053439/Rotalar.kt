package com.mehmetcemerkan.bpr251_odev2_250053439

import kotlinx.serialization.Serializable

@Serializable
object ListeRota

@Serializable
data class DetayRota(val kitapId: Int)

@Serializable
object EkleRota

@Serializable
object KitapBulRota

@Serializable
object GirisKayitRota

@Serializable
object KulupAkisiRota

@Serializable
data class IncelemeYazRota(val kitapAdi: String, val puan: Int)
