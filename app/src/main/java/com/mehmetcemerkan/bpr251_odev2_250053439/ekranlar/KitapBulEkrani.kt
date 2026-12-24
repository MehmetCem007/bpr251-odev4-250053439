package com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KitapViewModel
import com.mehmetcemerkan.bpr251_odev2_250053439.R
import com.mehmetcemerkan.bpr251_odev2_250053439.ag.AramaDurumu
import com.mehmetcemerkan.bpr251_odev2_250053439.ag.KitapSonucu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitapBulEkrani(
    viewModel: KitapViewModel,
    onGeri: () -> Unit,
    modifier: Modifier = Modifier
) {
    var aramaMetni by rememberSaveable { mutableStateOf("") }
    val tumKitaplar by viewModel.tumKitaplarFlow.collectAsStateWithLifecycle()
    val mevcutAnahtarlar = tumKitaplar.mapNotNull { it.openLibraryAnahtari }.toSet()

    var seciliKitapSonucu by rememberSaveable { mutableStateOf<KitapSonucu?>(null) }
    var seciliAnahtar by rememberSaveable { mutableStateOf<String?>(null) }
    var sayfaMetni by rememberSaveable { mutableStateOf("") }
    var sayfaHatasi by rememberSaveable { mutableStateOf(false) }

    val aramaYapilabilir = aramaMetni.trim().length >= 2

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.kitap_bul_baslik)) },
                navigationIcon = {
                    IconButton(onClick = onGeri) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.geri)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Arama Kutusu ve Düğmesi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = aramaMetni,
                    onValueChange = { aramaMetni = it },
                    label = { Text(text = stringResource(R.string.kitap_arama_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (aramaYapilabilir) {
                                viewModel.kitapAra(aramaMetni)
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.kitapAra(aramaMetni) },
                    enabled = aramaYapilabilir
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.ara)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.ara))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Arama Durumu İçeriği
            when (val durum = viewModel.aramaDurumu) {
                is AramaDurumu.Bekliyor -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.arama_bekliyor_mesaj),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is AramaDurumu.Yukleniyor -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AramaDurumu.Basarili -> {
                    if (durum.sonuclar.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.sonuc_bulunamadi),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = durum.sonuclar,
                                key = { it.anahtar }
                            ) { sonuc ->
                                val kitapliktaVar = mevcutAnahtarlar.contains(sonuc.anahtar)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = sonuc.ad,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.yazar_label, sonuc.yazarMetni),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.yil_label, sonuc.yilMetni),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        if (kitapliktaVar) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = stringResource(R.string.kitaplikta_var),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    seciliKitapSonucu = sonuc
                                                    seciliAnahtar = sonuc.anahtar
                                                    sayfaMetni = ""
                                                    sayfaHatasi = false
                                                }
                                            ) {
                                                Text(text = stringResource(R.string.kitapliga_ekle))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is AramaDurumu.Hata -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = durum.mesaj,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.tekrarDene() }) {
                            Text(text = stringResource(R.string.tekrar_dene))
                        }
                    }
                }
            }
        }
    }

    // Kitaplığa Ekleme Sayfa Sayısı Penceresi (AlertDialog)
    seciliKitapSonucu?.let { sonuc ->
        AlertDialog(
            onDismissRequest = { seciliKitapSonucu = null },
            title = { Text(text = stringResource(R.string.kitapliga_ekle_baslik)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.ekle_dialog_aciklama, sonuc.ad),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = sayfaMetni,
                        onValueChange = {
                            sayfaMetni = it
                            sayfaHatasi = false
                        },
                        label = { Text(text = stringResource(R.string.sayfa_sayisi)) },
                        isError = sayfaHatasi,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (sayfaHatasi) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.hata_sayfa_aralik),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sayi = sayfaMetni.toIntOrNull()
                        if (sayi != null && sayi in 1..5000) {
                            viewModel.kitapEkle(
                                ad = sonuc.ad,
                                yazar = sonuc.yazarMetni,
                                tur = "Diğer",
                                sayfaSayisi = sayi,
                                openLibraryAnahtari = sonuc.anahtar
                            )
                            seciliKitapSonucu = null
                        } else {
                            sayfaHatasi = true
                        }
                    }
                ) {
                    Text(text = stringResource(R.string.ekle))
                }
            },
            dismissButton = {
                TextButton(onClick = { seciliKitapSonucu = null }) {
                    Text(text = stringResource(R.string.iptal))
                }
            }
        )
    }
}
