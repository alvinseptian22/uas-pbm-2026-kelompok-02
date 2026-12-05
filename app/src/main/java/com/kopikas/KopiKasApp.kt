package com.kopikas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private object KopiKasRoutes {
    const val SPLASH = "splash"
    const val KASIR = "kasir"
    const val KERANJANG = "keranjang"
    const val RIWAYAT = "riwayat"
    const val ADMIN = "admin"
    const val PENGATURAN = "pengaturan"
    const val ARG_TRANSAKSI_ID = "transaksiId"
    const val DETAIL_TRANSAKSI_PATTERN = "detail_transaksi/{$ARG_TRANSAKSI_ID}"

    fun detailTransaksi(id: Int): String = "detail_transaksi/$id"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KopiKasApp(
    sharedViewModel: KopiKasViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by sharedViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val ruteAktif = navBackStackEntry?.destination?.route

    val sembunyikanBar = ruteAktif == KopiKasRoutes.SPLASH ||
            ruteAktif?.startsWith("detail_transaksi") == true ||
            ruteAktif == KopiKasRoutes.PENGATURAN

    // Dialog hasil tarik data REST API
    uiState.pesanApi?.let { pesan ->
        AlertDialog(
            onDismissRequest = { sharedViewModel.hapusPesanApi() },
            title = { Text(stringResource(R.string.dialog_server_sync_title)) },
            text = { Text(pesan) },
            confirmButton = {
                TextButton(
                    onClick = { sharedViewModel.hapusPesanApi() },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            if (!sembunyikanBar) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.kopikas2),
                                contentDescription = stringResource(R.string.cd_cafe_logo),
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.namaKafe,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        // 1. Tombol Sinkronisasi REST API
                        if (uiState.isLoadingApi) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(
                                onClick = { sharedViewModel.sinkronkanMenuOnline() },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = stringResource(R.string.cd_sync_menu_api)
                                )
                            }
                        }

                        // 2. Tombol Pengaturan
                        IconButton(
                            onClick = {
                                if (ruteAktif != KopiKasRoutes.PENGATURAN) {
                                    navController.navigate(KopiKasRoutes.PENGATURAN) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings)
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!sembunyikanBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = ruteAktif == KopiKasRoutes.KASIR,
                        onClick = { navController.navigateTab(KopiKasRoutes.KASIR) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_cashier),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == KopiKasRoutes.KERANJANG,
                        onClick = { navController.navigateTab(KopiKasRoutes.KERANJANG) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.totalItemKeranjang > 0) {
                                        Badge {
                                            Text("${uiState.totalItemKeranjang}")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_cart),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == KopiKasRoutes.RIWAYAT,
                        onClick = { navController.navigateTab(KopiKasRoutes.RIWAYAT) },
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_report),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == KopiKasRoutes.ADMIN,
                        onClick = { navController.navigateTab(KopiKasRoutes.ADMIN) },
                        icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_admin),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = KopiKasRoutes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(KopiKasRoutes.SPLASH) {
                SplashScreen(
                    onSelesai = {
                        navController.navigate(KopiKasRoutes.KASIR) {
                            popUpTo(KopiKasRoutes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(KopiKasRoutes.KASIR) { CashierScreen(sharedViewModel) }
            composable(KopiKasRoutes.KERANJANG) { CartScreen(sharedViewModel) }
            composable(KopiKasRoutes.RIWAYAT) {
                HistoryScreen(
                    viewModel = sharedViewModel,
                    onPilihTransaksi = { id ->
                        navController.navigate(KopiKasRoutes.detailTransaksi(id)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = KopiKasRoutes.DETAIL_TRANSAKSI_PATTERN,
                arguments = listOf(navArgument(KopiKasRoutes.ARG_TRANSAKSI_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt(KopiKasRoutes.ARG_TRANSAKSI_ID) ?: 0
                TransactionDetailScreen(
                    transaksiId = id,
                    viewModel = sharedViewModel,
                    onKembali = { navController.popBackStack() }
                )
            }
            composable(KopiKasRoutes.ADMIN) { AdminMenuScreen(sharedViewModel) }
            composable(KopiKasRoutes.PENGATURAN) {
                SettingsScreen(
                    viewModel = sharedViewModel,
                    onKembali = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
