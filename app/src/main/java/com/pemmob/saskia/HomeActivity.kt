package com.pemmob.saskia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pemmob.saskia.ui.screen.DaftarProductScreen
import com.pemmob.saskia.ui.screen.DetailProductScreen
import com.pemmob.saskia.ui.screen.HubungiKamiScreen
import com.pemmob.saskia.ui.theme.JualanTheme

class HomeActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            JualanTheme {

                val navController =
                    rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "daftar_produk"
                ) {

                    // DAFTAR PRODUK
                    composable(
                        route = "daftar_produk"
                    ) {

                        DaftarProductScreen(
                            navController = navController
                        )
                    }


                    // DETAIL PRODUK
                    composable(
                        route = "detail/{productId}",
                        arguments = listOf(
                            navArgument("productId") {
                                type = NavType.IntType
                            }
                        )
                    ) { backStackEntry ->

                        val productId =
                            backStackEntry
                                .arguments
                                ?.getInt("productId")
                                ?: 0

                        DetailProductScreen(
                            productId = productId,
                            navController = navController
                        )
                    }


                    // HUBUNGI KAMI
                    composable(
                        route = "hubungi_kami"
                    ) {

                        HubungiKamiScreen(
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}