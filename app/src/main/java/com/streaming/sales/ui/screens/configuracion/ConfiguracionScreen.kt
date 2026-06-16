package com.streaming.sales.ui.screens.configuracion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.streaming.sales.SalesApp
import com.streaming.sales.ui.theme.ActiveGreen
import com.streaming.sales.util.ExportUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as SalesApp
    val scope = rememberCoroutineScope()

    val clientes by app.clienteRepository.allClientes.collectAsState(initial = emptyList())
    val ventas by app.ventaRepository.allVentas.collectAsState(initial = emptyList())
    val categorias by app.categoriaRepository.allCategorias.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Respaldo de Datos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            ExportOptionCard(
                title = "Exportar a Excel",
                description = "Genera un archivo .xlsx con todos los datos",
                icon = Icons.Default.TableChart,
                color = ActiveGreen,
                onClick = {
                    scope.launch {
                        ExportUtils.exportToExcel(context, clientes, ventas, categorias)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            ExportOptionCard(
                title = "Exportar a PDF",
                description = "Genera un archivo .pdf con el resumen de datos",
                icon = Icons.Default.Description,
                color = MaterialTheme.colorScheme.primary,
                onClick = {
                    scope.launch {
                        ExportUtils.exportToPdf(context, clientes, ventas, categorias)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            ExportOptionCard(
                title = "Copia de Seguridad",
                description = "Crea una copia de la base de datos local",
                icon = Icons.Default.FileDownload,
                color = MaterialTheme.colorScheme.tertiary,
                onClick = {
                    // Backup DB - copy file
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
