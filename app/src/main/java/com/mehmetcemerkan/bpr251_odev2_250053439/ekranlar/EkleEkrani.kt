package com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KitapViewModel
import com.mehmetcemerkan.bpr251_odev2_250053439.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkleEkrani(
    viewModel: KitapViewModel,
    onGeri: () -> Unit,
    onKitapEklendi: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var ad by rememberSaveable { mutableStateOf("") }
    var yazar by rememberSaveable { mutableStateOf("") }
    var sayfaSayisiMetni by rememberSaveable { mutableStateOf("") }
    var seciliTur by rememberSaveable { mutableStateOf("Roman") }
    var sayfaHatasi by rememberSaveable { mutableStateOf(false) }

    val mevcutturler = listOf("Roman", "Tarih", "Bilim Kurgu", "Felsefe", "Kişisel Gelişim", "Diğer")

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.yeni_kitap_baslik)) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Kitap Adı
            OutlinedTextField(
                value = ad,
                onValueChange = { ad = it },
                label = { Text(text = stringResource(R.string.kitap_adi)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Yazar Adı
            OutlinedTextField(
                value = yazar,
                onValueChange = { yazar = it },
                label = { Text(text = stringResource(R.string.yazar_adi)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sayfa Sayısı
            OutlinedTextField(
                value = sayfaSayisiMetni,
                onValueChange = {
                    sayfaSayisiMetni = it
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

            Spacer(modifier = Modifier.height(24.dp))

            // Tür Seçimi
            Text(
                text = stringResource(R.string.tur_secin),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mevcutturler) { tur ->
                    val secili = tur == seciliTur
                    FilterChip(
                        selected = secili,
                        onClick = { seciliTur = tur },
                        label = { Text(text = tur) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Kaydet Düğmesi
            val kaydetEtkin = ad.isNotBlank() && yazar.isNotBlank()
            Button(
                onClick = {
                    val sayi = sayfaSayisiMetni.toIntOrNull()
                    if (sayi != null && sayi in 1..5000) {
                        sayfaHatasi = false
                        viewModel.kitapEkle(
                            ad = ad.trim(),
                            yazar = yazar.trim(),
                            tur = seciliTur,
                            sayfaSayisi = sayi,
                            onTamamlandi = { yeniId ->
                                onKitapEklendi(yeniId)
                            }
                        )
                    } else {
                        sayfaHatasi = true
                    }
                },
                enabled = kaydetEtkin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.kaydet),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
