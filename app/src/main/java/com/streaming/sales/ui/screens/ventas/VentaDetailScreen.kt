package com.streaming.sales.ui.screens.ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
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
import com.streaming.sales.data.database.entity.CategoriaEntity
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity
import com.streaming.sales.ui.components.InfoRow
import com.streaming.sales.ui.components.StatusBadge
import com.streaming.sales.ui.theme.ActiveGreen
import com.streaming.sales.util.DateUtils
import com.streaming.sales.util.Formatters
import com.streaming.sales.util.WhatsAppUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentaDetailScreen(
    ventaId: Long,
    navController: NavController
) {
    val context = LocalContext.current
    val app = context.applicationContext as SalesApp
    var venta by remember { mutableStateOf<VentaEntity?>(null) }
    var cliente by remember { mutableStateOf<ClienteEntity?>(null) }
    var categoria by remember { mutableStateOf<CategoriaEntity?>(null) }

    LaunchedEffect(ventaId) {
        venta = app.ventaRepository.getVentaById(ventaId)
        venta?.let {
            cliente = app.clienteRepository.getClienteById(it.clienteId)
            categoria = app.categoriaRepository.getCategoriaById(it.categoriaId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Venta") },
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
        if (venta == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = categoria?.nombre ?: "Servicio",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusBadge(venta!!.estado)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    InfoRow("Cliente", cliente?.nombre ?: "Desconocido", Icons.Default.Person)
                    InfoRow("Teléfono", cliente?.telefono ?: "", Icons.Default.Person)
                    InfoRow("Fecha Venta", DateUtils.formatDate(venta!!.fechaVenta), Icons.Default.DateRange)
                    InfoRow("Fecha Vencimiento", DateUtils.formatDate(venta!!.fechaVencimiento), Icons.Default.DateRange)
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Resumen Financiero", fontWeight = FontWeight.Bold)
                            InfoRow("Costo", Formatters.formatCurrency(venta!!.costo))
                            InfoRow("Precio Venta", Formatters.formatCurrency(venta!!.precioVenta))
                            InfoRow("Ganancia", Formatters.formatCurrency(venta!!.ganancia))
                            InfoRow("Pagada", if (venta!!.pagada) "Sí" else "No")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val message = WhatsAppUtils.buildRenewalMessage(
                                cliente?.nombre ?: "Cliente",
                                categoria?.nombre ?: "Servicio",
                                DateUtils.formatDate(venta!!.fechaVencimiento)
                            )
                            WhatsAppUtils.openWhatsAppWithMessage(
                                context,
                                cliente?.telefono ?: "",
                                message
                            )
                        },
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
    }
}
