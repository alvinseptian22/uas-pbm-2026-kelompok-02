package com.coffeecash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.coffeecash.ui.theme.CoffeeCashTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeCashApp(
    sharedViewModel: CoffeCashViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by sharedViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val ruteAktif = navBackStackEntry?.destination?.route

    val sembunyikanBar = ruteAktif == "splash" ||
            ruteAktif?.startsWith("detail_transaksi") == true ||
            ruteAktif == "pengaturan"

    // Dialog hasil tarik data REST API
    uiState.pesanApi?.let { pesan ->
        AlertDialog(
            onDismissRequest = { sharedViewModel.hapusPesanApi() },
            title = { Text("Sinkronisasi Server") },
            text = { Text(pesan) },
            confirmButton = {
                TextButton(onClick = { sharedViewModel.hapusPesanApi() }) {
                    Text("OK")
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
                                contentDescription = "Logo Kafe",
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
                                    .padding(end = 8.dp)
                                    .size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(onClick = { sharedViewModel.sinkronkanMenuOnline() }) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = "Tarik Menu REST API"
                                )
                            }
                        }

                        // 2. Tombol Pengaturan (tepat di samping REST API)
                        IconButton(
                            onClick = {
                                if (ruteAktif != "pengaturan") {
                                    navController.navigate("pengaturan") {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Pengaturan"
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
                        selected = ruteAktif == "kasir",
                        onClick = { navController.navigate("kasir") },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Kasir", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == "keranjang",
                        onClick = { navController.navigate("keranjang") },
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
                        label = { Text("Keranjang", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == "riwayat",
                        onClick = { navController.navigate("riwayat") },
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = { Text("Laporan", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = ruteAktif == "admin",
                        onClick = { navController.navigate("admin") },
                        icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        label = { Text("Admin", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("splash") {
                SplashScreen(
                    onSelesai = {
                        navController.navigate("kasir") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }
            composable("kasir") { CashierScreen(sharedViewModel) }
            composable("keranjang") { CartScreen(sharedViewModel) }
            composable("riwayat") {
                HistoryScreen(
                    viewModel = sharedViewModel,
                    onPilihTransaksi = { id ->
                        navController.navigate("detail_transaksi/$id")
                    }
                )
            }
            composable(
                route = "detail_transaksi/{transaksiId}",
                arguments = listOf(navArgument("transaksiId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("transaksiId") ?: 0
                TransactionDetailScreen(
                    transaksiId = id,
                    viewModel = sharedViewModel,
                    onKembali = { navController.popBackStack() }
                )
            }
            composable("admin") { AdminMenuScreen(sharedViewModel) }
            composable("pengaturan") {
                SettingsScreen(
                    viewModel = sharedViewModel,
                    onKembali = { navController.popBackStack() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CoffeCashAppPreview() {
    CoffeeCashTheme {
        CoffeCashApp()
    }
}