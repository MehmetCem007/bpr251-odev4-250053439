# BPR 251 Ödev 4 – Veri Envanteri ve Yapay Zekâ Kullanım Beyanı

## 1. Veri Envanteri

| Veri | Nerede Saklanıyor? | Neden Saklanıyor? | Başkaları Görebiliyor mu? |
| :--- | :--- | :--- | :--- |
| **E-posta Adresi** | Firebase Authentication | Kullanıcının hesap oluşturması, giriş yapması ve oturumunu doğrulaması için. | **Hayır** (Firestore'a yazılmaz, diğer kullanıcılar göremez). |
| **Kullanıcı Kimliği (UID)** | Firebase Auth & Cloud Firestore | İncelemelerin hangi kullanıcıya ait olduğunu belirlemek ve yalnızca kendi incelemelerini silmesine izin vermek için. | **Hayır** (Arayüzde gösterilmez, güvenlik kurallarında kontrol edilir). |
| **Kitap İncelemeleri (Yorum & Puan)** | Cloud Firestore | Kitap Kulübü akışında başkalarının okuduğu kitaplar hakkındaki görüşlerini görmesi için. | **Evet** (Kitap kulübüne giriş yapmış tüm kullanıcılar görebilir). |
| **Yerel Kitaplık Verileri** | Room 3 (SQLite Veritabanı) | Kullanıcının eklediği kitapları, okuma durumunu ve sayfalarını cihazda kalıcı tutmak için. | **Hayır** (Sadece kullanıcının telefonunda saklanır). |
| **Seçili Tür Tercihi** | DataStore Preferences | Kullanıcının en son seçtiği filtre kategorisini telefon hafızasında tutmak için. | **Hayır** (Sadece kullanıcının telefonunda saklanır). |

*Uygulama Google Play Store üzerinde yayınlansaydı, kullanıcıların hesaplarını ve verilerini silmelerine olanak tanıyan bir hesap/veri silme yolu (Account & Data Deletion Flow) sunulması yasal bir zorunluluk olurdu.*

---

## 2. Yapay Zekâ Kullanım Beyanı

- **Kullanılan Araç:** Android Studio Gemini AI Assistant
- **Hangi Adımda ve Ne İçin Kullanıldı?**
  1. Jetpack Compose mimarisinin katmanlı yapıya (`veri` ve `arayuz`) dönüştürülmesi ve `UygulamaKapsayici` bağımlılık enjeksiyonunun kurulmasında mimari danışmanlık alındı.
  2. Firebase Authentication ve Cloud Firestore `snapshots()` akışlarının Compose `collectAsStateWithLifecycle()` ile entegrasyonu için kod örnekleri incelendi.
  3. Firestore Güvenlik Kurallarının (`firestore.rules`) yazılması ve Rules Playground senaryolarının hazırlanmasında doğrulama yapıldı.
