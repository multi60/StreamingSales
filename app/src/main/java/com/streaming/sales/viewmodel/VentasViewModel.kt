package com.streaming.sales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.entity.CategoriaEntity
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity
import com.streaming.sales.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VentaConInfo(
    val venta: VentaEntity,
    val clienteNombre: String = "",
    val categoriaNombre: String = ""
)

class VentasViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SalesApp
    private val ventaRepo = app.ventaRepository
    private val clienteRepo = app.clienteRepository
    private val categoriaRepo = app.categoriaRepository

    private val _filterEstado = MutableStateFlow("Todas")
    val filterEstado: StateFlow<String> = _filterEstado.asStateFlow()

    val allVentas: StateFlow<List<VentaConInfo>> = ventaRepo.allVentas
        .combine(clienteRepo.allClientes) { ventas, clientes ->
            ventas.map { venta ->
                val cliente = clientes.find { it.id == venta.clienteId }
                VentaConInfo(
                    venta = venta,
                    clienteNombre = cliente?.nombre ?: "Desconocido",
                    categoriaNombre = ""
                )
            }
        }
        .combine(categoriaRepo.allCategorias) { ventas, categorias ->
            ventas.map { vci ->
                val cat = categorias.find { it.id == vci.venta.categoriaId }
                vci.copy(categoriaNombre = cat?.nombre ?: "Desconocido")
            }
        }
        .combine(_filterEstado) { ventas, filtro ->
            if (filtro == "Todas") ventas
            else ventas.filter { it.venta.estado == filtro }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClientes: StateFlow<List<ClienteEntity>> = clienteRepo.allClientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategorias: StateFlow<List<CategoriaEntity>> = categoriaRepo.allCategorias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilterEstado(estado: String) { _filterEstado.value = estado }

    fun saveVenta(
        id: Long?,
        clienteId: Long,
        categoriaId: Long,
        costo: Double,
        precioVenta: Double,
        fechaVenta: Long,
        fechaVencimiento: Long,
        pagada: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val ganancia = precioVenta - costo
                val diasRestantes = DateUtils.daysUntil(fechaVencimiento)
                val estado = when {
                    diasRestantes < 0 -> "Vencida"
                    diasRestantes <= 3 -> "Próximo a vencer"
                    else -> "Activa"
                }
                if (id == null || id == 0L) {
                    ventaRepo.insertVenta(
                        VentaEntity(
                            clienteId = clienteId,
                            categoriaId = categoriaId,
                            costo = costo,
                            precioVenta = precioVenta,
                            ganancia = ganancia,
                            fechaVenta = fechaVenta,
                            fechaVencimiento = fechaVencimiento,
                            estado = estado,
                            pagada = pagada
                        )
                    )
                } else {
                    val existing = ventaRepo.getVentaById(id)
                    if (existing != null) {
                        ventaRepo.updateVenta(
                            existing.copy(
                                clienteId = clienteId,
                                categoriaId = categoriaId,
                                costo = costo,
                                precioVenta = precioVenta,
                                ganancia = ganancia,
                                fechaVencimiento = fechaVencimiento,
                                estado = estado,
                                pagada = pagada
                            )
                        )
                    }
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun deleteVenta(venta: VentaEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                ventaRepo.deleteVenta(venta)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }
}
