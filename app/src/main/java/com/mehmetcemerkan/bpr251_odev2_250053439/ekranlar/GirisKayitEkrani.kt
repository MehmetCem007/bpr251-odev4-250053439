package com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.mehmetcemerkan.bpr251_odev2_250053439.R
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KulupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GirisKayitEkrani(
    viewModel: KulupViewModel,
    onGirisBasarili: () -> Unit,
    onGeri: () -> Unit,
    modifier: Modifier = Modifier
) {
    var eposta by rememberSaveable { mutableStateOf("") }
    var sifre by rememberSaveable { mutableStateOf("") }
    var epostaHatali by rememberSaveable { mutableStateOf(false) }
    var sifreHatali by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.giris_kayit_baslik)) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.kulup_giris_aciklama),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            // E-posta Kutusu
            OutlinedTextField(
                value = eposta,
                onValueChange = {
                    eposta = it
                    epostaHatali = false
                    viewModel.hataMesajiniTemizle()
                },
                label = { Text(text = stringResource(R.string.eposta_label)) },
                isError = epostaHatali,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (epostaHatali) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.hata_gecersiz_eposta),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Şifre Kutusu
            OutlinedTextField(
                value = sifre,
                onValueChange = {
                    sifre = it
                    sifreHatali = false
                    viewModel.hataMesajiniTemizle()
                },
                label = { Text(text = stringResource(R.string.sifre_label)) },
                isError = sifreHatali,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (sifreHatali) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.hata_kisa_sifre),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Hata Mesajı Banner
            viewModel.hataMesaji?.let { hata ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = hata,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Düğmeler
            val yukleniyor = viewModel.islemYukleniyor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        val epostaGecerli = Patterns.EMAIL_ADDRESS.matcher(eposta.trim()).matches()
                        val sifreGecerli = sifre.trim().length >= 6
                        epostaHatali = !epostaGecerli
                        sifreHatali = !sifreGecerli

                        if (epostaGecerli && sifreGecerli) {
                            viewModel.girisYap(eposta, sifre, onBasarili = onGirisBasarili)
                        }
                    },
                    enabled = !yukleniyor,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.giris_yap))
                }

                OutlinedButton(
                    onClick = {
                        val epostaGecerli = Patterns.EMAIL_ADDRESS.matcher(eposta.trim()).matches()
                        val sifreGecerli = sifre.trim().length >= 6
                        epostaHatali = !epostaGecerli
                        sifreHatali = !sifreGecerli

                        if (epostaGecerli && sifreGecerli) {
                            viewModel.hesapOlustur(eposta, sifre, onBasarili = onGirisBasarili)
                        }
                    },
                    enabled = !yukleniyor,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.hesap_olustur))
                }
            }
        }
    }
}
