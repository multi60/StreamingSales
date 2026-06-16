package com.streaming.sales.ui.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.streaming.sales.ui.components.StatCard
import com.streaming.sales.ui.navigation.NavRoutes
import com.streaming.sales.ui.navigation.Screen
import com.streaming.sales.ui.theme.ActiveGreen
import com.streaming.sales.ui.theme.ExpiredRed
import com.streaming.sales.ui.theme.ExpiringYellow
import com.streaming.sales.util.Formatters
import com.streaming.sales.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    val totalClientes by viewModel.totalClientes.collectAsState()
    val totalVentas by viewModel.totalVentas.collectAsState()
    val totalIngresos by viewModel.totalIngresos.collectAsState()
    val totalGanancias by viewModel.totalGanancias.collectAsState()
    val cuentasActivas by viewModel.cuentasActivas.collectAsState()
    val proximosVencer by viewModel.proximosVencer.collectAsState()
    val pendientesCobro by viewModel.pendientesCobro.collectAsState()
    val totalPendienteCobro by viewModel.totalPendienteCobro.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Streaming Sales", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.CONFIGURACION) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configuración")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Resumen",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                item { StatCard("Clientes", totalClientes.toString(), Icons.Default.People, MaterialTheme.colorScheme.primary) }
                item { StatCard("Ventas", totalVentas.toString(), Icons.Default.ShoppingCart, MaterialTheme.colorScheme.secondary) }
                item { StatCard("Ingresos", Formatters.formatCurrency(totalIngresos), Icons.Default.AttachMoney, ActiveGreen) }
                item { StatCard("Ganancias", Formatters.formatCurrency(totalGanancias), Icons.Default.CreditCard, MaterialTheme.colorScheme.primary) }
                item { StatCard("Activas", cuentasActivas.toString(), Icons.Default.Subscriptions, ActiveGreen) }
                item { StatCard("Próximas Vencer", proximosVencer.toString(), Icons.Default.Warning, ExpiringYellow) }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (pendientesCobro > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ExpiredRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, tint = ExpiredRed)
                        Spacer(modifier = Modifier.padding(8.dp))
                        Column {
                            Text("Cobros Pendientes: $pendientesCobro", fontWeight = FontWeight.Bold, color = ExpiredRed)
                            Text(Formatters.formatCurrency(totalPendienteCobro), color = ExpiredRed)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "Acceso Rápido",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                item {
                    QuickAccessCard(
                        title = "Clientes",
                        icon = Icons.Default.Person,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = { navController.navigate(Screen.Clientes.route) }
                    )
                }
                item {
                    QuickAccessCard(
                        title = "Ventas",
                        icon = Icons.Default.ShoppingCart,
                        color = MaterialTheme.colorScheme.secondary,
                        onClick = { navController.navigate(Screen.Ventas.route) }
                    )
                }
                item {
                    QuickAccessCard(
                        title = "Categorías",
                        icon = Icons.Default.Category,
                        color = ExpiringYellow,
                        onClick = { navController.navigate(Screen.Categorias.route) }
                    )
                }
                item {
                    QuickAccessCard(
                        title = "Informes",
                        icon = Icons.Default.Description,
                        color = MaterialTheme.colorScheme.tertiary,
                        onClick = { navController.navigate(Screen.Informes.route) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(bottom = 8.dp))
            Text(title, fontWeight = FontWeight.Medium)
        }
    }
}
