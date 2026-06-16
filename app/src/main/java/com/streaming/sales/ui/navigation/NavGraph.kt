package com.streaming.sales.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Clientes : Screen("clientes", "Clientes", Icons.Default.People)
    data object Categorias : Screen("categorias", "Categorías", Icons.Default.Category)
    data object Ventas : Screen("ventas", "Ventas", Icons.Default.ShoppingCart)
    data object Informes : Screen("informes", "Informes", Icons.Default.Assessment)
    data object Configuracion : Screen("configuracion", "Config", Icons.Default.Settings)
}

sealed class DetailScreen(val route: String) {
    data object ClienteDetail : DetailScreen("cliente/{clienteId}")
    data object VentaDetail : DetailScreen("venta/{ventaId}")
    data object VentaForm : DetailScreen("venta_form?clienteId={clienteId}")
}

object NavRoutes {
    const val CLIENTE_DETAIL = "cliente/{clienteId}"
    const val VENTA_DETAIL = "venta/{ventaId}"
    const val VENTA_FORM = "venta_form?clienteId={clienteId}"
    const val CONFIGURACION = "configuracion"

    fun clienteDetail(clienteId: Long) = "cliente/$clienteId"
    fun ventaDetail(ventaId: Long) = "venta/$ventaId"
    fun ventaForm(clienteId: Long? = null) =
        if (clienteId != null) "venta_form?clienteId=$clienteId" else "venta_form"
}
