package com.streaming.sales.ui.screens.clientes

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity
import com.streaming.sales.ui.components.InfoRow
import com.streaming.sales.ui.components.StatusBadge
import com.streaming.sales.ui.navigation.NavRoutes
import com.streaming.sales.ui.theme.ActiveGreen
import com.streaming.sales.util.DateUtils
import com.streaming.sales.util.Formatters
import com.streaming.sales.util.WhatsAppUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteDetailScreen(
    clienteId: Long,
    navController: NavController
) {
    val context = LocalContext.current
    val app = context.applicationContext as SalesApp
    var cliente by remember { mutableStateOf<ClienteEntity?>(null) }
    val ventas by app.ventaRepository.getVentasByCliente(clienteId)
        .collectAsState(initial = emptyList())
    val categorias by app.categoriaRepository.allCategorias
        .collectAsState(initial = emptyList())

    LaunchedEffect(clienteId) {
        cliente = app.clienteRepository.getClienteById(clienteId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Cliente") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (cliente == null) return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
                            Text(
                                text = cliente!!.nombre,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow("Teléfono", cliente!!.telefono, Icons.Default.Phone)
                        InfoRow("Registrado", DateUtils.formatDate(cliente!!.fechaRegistro), Icons.Default.DateRange)
                        if (cliente!!.observacion.isNotBlank()) {
                            InfoRow("Observaciones", cliente!!.observacion)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            WhatsAppUtils.openWhatsApp(context, cliente!!.telefono)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ActiveGreen)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null)
                        Text("WhatsApp", modifier = Modifier.padding(start = 8.dp))
                    }

                    Button(
                        onClick = {
                            navController.navigate(NavRoutes.ventaForm(clienteId))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null)
                        Text("Venta", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            item {
                Text(
                    text = "Suscripciones (${ventas.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(ventas) { venta ->
                VentaClienteCard(
                    venta = venta,
                    categoriaNombre = categorias.find { it.id == venta.categoriaId }?.nombre ?: "Desconocido",
                    onRenewMessage = {
                        val catName = categorias.find { it.id == venta.categoriaId }?.nombre ?: "Servicio"
                        val message = WhatsAppUtils.buildRenewalMessage(
                            cliente?.nombre ?: "Cliente",
                            catName,
                            DateUtils.formatDate(venta.fechaVencimiento)
                        )
                        WhatsAppUtils.openWhatsAppWithMessage(
                            context,
                            cliente!!.telefono,
                            message
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun VentaClienteCard(
    venta: VentaEntity,
    categoriaNombre: String,
    onRenewMessage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(categoriaNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                StatusBadge(venta.estado)
            }
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("Venta", DateUtils.formatDate(venta.fechaVenta), Icons.Default.DateRange)
            InfoRow("Vence", DateUtils.formatDate(venta.fechaVencimiento), Icons.Default.DateRange)
            InfoRow("Precio", Formatters.formatCurrency(venta.precioVenta))
            InfoRow("Ganancia", Formatters.formatCurrency(venta.ganancia))
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onRenewMessage,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ActiveGreen)
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Text("Enviar Mensaje de Renovación", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
