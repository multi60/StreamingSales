package com.streaming.sales.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.streaming.sales.ui.navigation.DetailScreen
import com.streaming.sales.ui.navigation.NavRoutes
import com.streaming.sales.ui.navigation.Screen
import com.streaming.sales.ui.screens.categorias.CategoriasScreen
import com.streaming.sales.ui.screens.clientes.ClienteDetailScreen
import com.streaming.sales.ui.screens.clientes.ClientesScreen
import com.streaming.sales.ui.screens.dashboard.DashboardScreen
import com.streaming.sales.ui.screens.configuracion.ConfiguracionScreen
import com.streaming.sales.ui.screens.informes.InformesScreen
import com.streaming.sales.ui.screens.ventas.VentaDetailScreen
import com.streaming.sales.ui.screens.ventas.VentaFormScreen
import com.streaming.sales.ui.screens.ventas.VentasScreen

@Composable
fun StreamingSalesApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomScreens = listOf(
        Screen.Dashboard,
        Screen.Clientes,
        Screen.Ventas,
        Screen.Categorias,
        Screen.Informes,
        Screen.Configuracion
    )

    val showBottomBar = bottomScreens.any { screen ->
        currentDestination?.hierarchy?.any { it.route == screen.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomScreens.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == screen.route
                        } == true
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController = navController)
            }

            composable(Screen.Clientes.route) {
                ClientesScreen(navController = navController)
            }

            composable(Screen.Categorias.route) {
                CategoriasScreen(navController = navController)
            }

            composable(Screen.Ventas.route) {
                VentasScreen(navController = navController)
            }

            composable(Screen.Informes.route) {
                InformesScreen(navController = navController)
            }

            composable(NavRoutes.CONFIGURACION) {
                ConfiguracionScreen(navController = navController)
            }

            composable(
                route = NavRoutes.CLIENTE_DETAIL,
                arguments = listOf(navArgument("clienteId") { type = androidx.navigation.NavType.LongType })
            ) { backStackEntry ->
                val clienteId = backStackEntry.arguments?.getLong("clienteId") ?: 0L
                ClienteDetailScreen(
                    clienteId = clienteId,
                    navController = navController
                )
            }

            composable(
                route = NavRoutes.VENTA_DETAIL,
                arguments = listOf(navArgument("ventaId") { type = androidx.navigation.NavType.LongType })
            ) { backStackEntry ->
                val ventaId = backStackEntry.arguments?.getLong("ventaId") ?: 0L
                VentaDetailScreen(
                    ventaId = ventaId,
                    navController = navController
                )
            }

            composable(
                route = NavRoutes.VENTA_FORM,
                arguments = listOf(
                    navArgument("clienteId") {
                        type = androidx.navigation.NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val clienteId = backStackEntry.arguments?.getLong("clienteId") ?: -1L
                VentaFormScreen(
                    clienteId = if (clienteId == -1L) null else clienteId,
                    navController = navController
                )
            }
        }
    }
}
