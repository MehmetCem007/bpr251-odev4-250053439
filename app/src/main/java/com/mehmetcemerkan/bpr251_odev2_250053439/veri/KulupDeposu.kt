package com.mehmetcemerkan.bpr251_odev2_250053439.veri

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KulupDeposu {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    val mevcutKullaniciId: String?
        get() = auth.currentUser?.uid

    val mevcutKullaniciEposta: String?
        get() = auth.currentUser?.email

    val oturumAcikMi: Boolean
        get() = auth.currentUser != null

    suspend fun girisYap(eposta: String, sifre: String) {
        auth.signInWithEmailAndPassword(eposta.trim(), sifre.trim()).await()
    }

    suspend fun hesapOlustur(eposta: String, sifre: String) {
        auth.createUserWithEmailAndPassword(eposta.trim(), sifre.trim()).await()
    }

    fun cikisYap() {
        auth.signOut()
    }

    val incelemelerFlow: Flow<List<Inceleme>> = firestore
        .collection("incelemeler")
        .orderBy("olusturmaZamani", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
            snapshot.toObjects(Inceleme::class.java)
        }

    suspend fun incelemeEkle(kitapAdi: String, puan: Int, yorum: String) {
        val uid = mevcutKullaniciId ?: throw IllegalStateException("Oturum açık değil.")
        val veri = hashMapOf(
            "sahipId" to uid,
            "kitapAdi" to kitapAdi.trim(),
            "puan" to puan,
            "yorum" to yorum.trim(),
            "olusturmaZamani" to FieldValue.serverTimestamp()
        )
        firestore.collection("incelemeler").add(veri).await()
    }

    suspend fun incelemeSil(incelemeId: String) {
        firestore.collection("incelemeler").document(incelemeId).delete().await()
    }
}
