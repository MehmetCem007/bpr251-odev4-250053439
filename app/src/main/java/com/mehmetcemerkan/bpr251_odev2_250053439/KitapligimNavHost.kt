package com.mehmetcemerkan.bpr251_odev2_250053439

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KitapViewModel
import com.mehmetcemerkan.bpr251_odev2_250053439.arayuz.KulupViewModel
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.DetayEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.EkleEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.GirisKayitEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.IncelemeYazEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.KitapBulEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.KulupAkisiEkrani
import com.mehmetcemerkan.bpr251_odev2_250053439.ekranlar.ListeEkrani

@Composable
fun KitapligimNavHost(
    navController: NavHostController,
    kitapViewModel: KitapViewModel = viewModel(factory = KitapViewModel.Fabrika),
    kulupViewModel: KulupViewModel = viewModel(factory = KulupViewModel.Fabrika)
) {
    NavHost(
        navController = navController,
        startDestination = ListeRota
    ) {
        composable<ListeRota> {
            ListeEkrani(
                viewModel = kitapViewModel,
                onKitapSecildi = { id ->
                    navController.navigate(DetayRota(kitapId = id))
                },
                onEkleTiklandi = {
                    navController.navigate(EkleRota)
                },
                onKitapBulTiklandi = {
                    navController.navigate(KitapBulRota)
                },
                onKulupTiklandi = {
                    if (kulupViewModel.oturumAcikMi) {
                        navController.navigate(KulupAkisiRota)
                    } else {
                        navController.navigate(GirisKayitRota)
                    }
                }
            )
        }
        composable<DetayRota> { backStackEntry ->
            val route: DetayRota = backStackEntry.toRoute()
            DetayEkrani(
                kitapId = route.kitapId,
                viewModel = kitapViewModel,
                onGeri = {
                    navController.popBackStack()
                },
                onKitapSilindi = {
                    navController.popBackStack()
                },
                onKuluptePaylas = { kitapAdi, puan ->
                    if (kulupViewModel.oturumAcikMi) {
                        navController.navigate(IncelemeYazRota(kitapAdi = kitapAdi, puan = puan))
                    } else {
                        navController.navigate(GirisKayitRota)
                    }
                }
            )
        }
        composable<EkleRota> {
            EkleEkrani(
                viewModel = kitapViewModel,
                onGeri = {
                    navController.popBackStack()
                },
                onKitapEklendi = { yeniId ->
                    navController.navigate(DetayRota(kitapId = yeniId)) {
                        popUpTo<ListeRota> { inclusive = false }
                    }
                }
            )
        }
        composable<KitapBulRota> {
            KitapBulEkrani(
                viewModel = kitapViewModel,
                onGeri = {
                    navController.popBackStack()
                }
            )
        }
        composable<GirisKayitRota> {
            GirisKayitEkrani(
                viewModel = kulupViewModel,
                onGirisBasarili = {
                    navController.navigate(KulupAkisiRota) {
                        popUpTo<ListeRota> { inclusive = false }
                    }
                },
                onGeri = {
                    navController.popBackStack()
                }
            )
        }
        composable<KulupAkisiRota> {
            KulupAkisiEkrani(
                viewModel = kulupViewModel,
                onCikisYapildi = {
                    navController.navigate(GirisKayitRota) {
                        popUpTo<ListeRota> { inclusive = false }
                    }
                },
                onGeri = {
                    navController.popBackStack()
                }
            )
        }
        composable<IncelemeYazRota> { backStackEntry ->
            val route: IncelemeYazRota = backStackEntry.toRoute()
            IncelemeYazEkrani(
                kitapAdi = route.kitapAdi,
                puan = route.puan,
                viewModel = kulupViewModel,
                onGeri = {
                    navController.popBackStack()
                },
                onPaylasildi = {
                    navController.navigate(KulupAkisiRota) {
                        popUpTo<ListeRota> { inclusive = false }
                    }
                }
            )
        }
    }
}
