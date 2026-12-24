package com.mehmetcemerkan.bpr251_odev2_250053439.veri

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KulupDeposu(private val context: Context) {

    private val auth: FirebaseAuth?
        get() = try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }

    private val firestore: FirebaseFirestore?
        get() = try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }

    val mevcutKullaniciId: String?
        get() = auth?.currentUser?.uid

    val mevcutKullaniciEposta: String?
        get() = auth?.currentUser?.email

    val oturumAcikMi: Boolean
        get() = auth?.currentUser != null

    suspend fun girisYap(eposta: String, sifre: String) {
        val a = auth ?: throw IllegalStateException("Firebase henüz yapılandırılmadı (app/google-services.json dosyasını ekleyin).")
        a.signInWithEmailAndPassword(eposta.trim(), sifre.trim()).await()
    }

    suspend fun hesapOlustur(eposta: String, sifre: String) {
        val a = auth ?: throw IllegalStateException("Firebase henüz yapılandırılmadı (app/google-services.json dosyasını ekleyin).")
        a.createUserWithEmailAndPassword(eposta.trim(), sifre.trim()).await()
    }

    fun cikisYap() {
        auth?.signOut()
    }

    val incelemelerFlow: Flow<List<Inceleme>> = flow {
        val db = firestore
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        db.collection("incelemeler")
            .orderBy("olusturmaZamani", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(Inceleme::class.java) }
            .collect { emit(it) }
    }

    suspend fun incelemeEkle(kitapAdi: String, puan: Int, yorum: String) {
        val db = firestore ?: throw IllegalStateException("Firebase henüz yapılandırılmadı (app/google-services.json dosyasını ekleyin).")
        val uid = mevcutKullaniciId ?: throw IllegalStateException("Oturum açık değil.")
        val veri = hashMapOf(
            "sahipId" to uid,
            "kitapAdi" to kitapAdi.trim(),
            "puan" to puan,
            "yorum" to yorum.trim(),
            "olusturmaZamani" to FieldValue.serverTimestamp()
        )
        db.collection("incelemeler").add(veri).await()
    }

    suspend fun incelemeSil(incelemeId: String) {
        val db = firestore ?: throw IllegalStateException("Firebase henüz yapılandırılmadı (app/google-services.json dosyasını ekleyin).")
        db.collection("incelemeler").document(incelemeId).delete().await()
    }
}
