package com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import com.mehmetcemerkan.bpr251_odev2_250053439.R
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KulupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncelemeYazEkrani(
    kitapAdi: String,
    puan: Int,
    viewModel: KulupViewModel,
    onGeri: () -> Unit,
    onPaylasildi: () -> Unit,
    modifier: Modifier = Modifier
) {
    var yorum by rememberSaveable { mutableStateOf("") }
    val karakterSayisi = yorum.trim().length
    val gecerliYorum = karakterSayisi in 10..300

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.inceleme_yaz_baslik)) },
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
            // Kitap ve Puan Bilgi Kartı
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = kitapAdi,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "★".repeat(puan),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Yorum Kutusu
            OutlinedTextField(
                value = yorum,
                onValueChange = { yorum = it },
                label = { Text(text = stringResource(R.string.yorumunuz_label)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.karakter_sayaci, karakterSayisi),
                style = MaterialTheme.typography.bodySmall,
                color = if (gecerliYorum) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error
            )

            viewModel.hataMesaji?.let { hata ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = hata,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Paylaş Düğmesi
            Button(
                onClick = {
                    if (gecerliYorum) {
                        viewModel.incelemeEkle(kitapAdi, puan, yorum, onBasarili = onPaylasildi)
                    }
                },
                enabled = gecerliYorum && !viewModel.islemYukleniyor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.kulupte_paylas))
            }
        }
    }
}
