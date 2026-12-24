package com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmetcemerkan.bpr251_odev2_250053439.R
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KitapViewModel
import com.mehmetcemerkan.bpr251_odev2_250053439.bilesenler.PuanSecici

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetayEkrani(
    kitapId: Int,
    viewModel: KitapViewModel,
    onGeri: () -> Unit,
    onKitapSilindi: () -> Unit,
    onKuluptePaylas: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tumKitaplar by viewModel.tumKitaplarFlow.collectAsStateWithLifecycle()
    val kitap = tumKitaplar.find { it.id == kitapId }

    var silmeOnayiGoster by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.detay_baslik)) },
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
        if (kitap == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = stringResource(R.string.kitap_bulunamadi),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onGeri) {
                    Text(text = stringResource(R.string.geri))
                }
            }
        } else {
            var okunanSayfaGirdisi by rememberSaveable(kitap.id, kitap.okunanSayfa) {
                mutableStateOf(kitap.okunanSayfa.toString())
            }
            var hataVar by rememberSaveable { mutableStateOf(false) }

            val yuzde = if (kitap.sayfaSayisi > 0) (kitap.okunanSayfa * 100) / kitap.sayfaSayisi else 0
            val durumMesaji = when {
                yuzde == 0 && kitap.okunanSayfa == 0 -> stringResource(R.string.durum_baslamaya_ne_dersin)
                yuzde in 1..49 || (kitap.okunanSayfa > 0 && yuzde < 50) -> stringResource(R.string.durum_guzel_gidiyor)
                yuzde in 50..99 -> stringResource(R.string.durum_yariyi_gectin)
                else -> stringResource(R.string.durum_tebrikler_bitirdin)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Kitap Bilgileri Kartı
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = kitap.ad,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = kitap.yazar,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = kitap.tur,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Durum ve İlerleme Kartı
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.sayfa_durumu, kitap.okunanSayfa, kitap.sayfaSayisi, yuzde),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = durumMesaji,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Okunan Sayfayı Güncelleme
                Text(
                    text = stringResource(R.string.okunan_sayfa_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = okunanSayfaGirdisi,
                        onValueChange = {
                            okunanSayfaGirdisi = it
                            hataVar = false
                        },
                        isError = hataVar,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val yeniSayfa = okunanSayfaGirdisi.toIntOrNull()
                            if (yeniSayfa != null && yeniSayfa in 0..kitap.sayfaSayisi) {
                                viewModel.okunanSayfaGuncelle(kitap, yeniSayfa)
                                hataVar = false
                            } else {
                                hataVar = true
                            }
                        }
                    ) {
                        Text(text = stringResource(R.string.guncelle))
                    }
                }

                if (hataVar) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.hata_gecersiz_sayfa, kitap.sayfaSayisi),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Puan Verme Alanı (PuanSecici)
                Text(
                    text = stringResource(R.string.puan_ver),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                PuanSecici(
                    seciliPuan = kitap.puan,
                    etkin = kitap.okunduMu,
                    onPuanSecildi = { yeniPuan ->
                        viewModel.puanVer(kitap, yeniPuan)
                    }
                )

                // Kulüpte Paylaş Butonu (Yalnızca kitap bitmiş ve puan verilmişse)
                if (kitap.okunduMu && kitap.puan != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { onKuluptePaylas(kitap.ad, kitap.puan) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(R.string.kulupte_paylas)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.kulupte_paylas))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Eylem Düğmeleri: Paylaş & Sil
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    context.getString(R.string.paylas_metin, kitap.ad, kitap.yazar)
                                )
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.paylas)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.paylas))
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = { silmeOnayiGoster = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.sil)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.sil))
                    }
                }
            }

            // Material 3 Silme Onay Penceresi (AlertDialog)
            if (silmeOnayiGoster) {
                AlertDialog(
                    onDismissRequest = { silmeOnayiGoster = false },
                    title = { Text(text = stringResource(R.string.silme_onayi_baslik)) },
                    text = { Text(text = stringResource(R.string.silme_onayi_mesaj, kitap.ad)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                silmeOnayiGoster = false
                                viewModel.kitapSil(kitap)
                                onKitapSilindi()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(text = stringResource(R.string.sil))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { silmeOnayiGoster = false }) {
                            Text(text = stringResource(R.string.iptal))
                        }
                    }
                )
            }
        }
    }
}
