package com.streaming.sales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streaming.sales.SalesApp
import com.streaming.sales.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SalesApp
    private val ventaRepo = app.ventaRepository
    private val clienteRepo = app.clienteRepository

    val totalClientes: StateFlow<Int> = clienteRepo.totalClientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalVentas: StateFlow<Int> = ventaRepo.totalVentas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalIngresos: StateFlow<Double> = ventaRepo.totalIngresos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGanancias: StateFlow<Double> = ventaRepo.totalGanancias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cuentasActivas: StateFlow<Int> = ventaRepo.cuentasActivas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val proximosVencer: StateFlow<Int> = ventaRepo.proximosVencer
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendientesCobro: StateFlow<Int> = ventaRepo.cantidadPendientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalPendienteCobro: StateFlow<Double> = ventaRepo.totalPendienteCobro
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        actualizarEstados()
    }

    private fun actualizarEstados() {
        viewModelScope.launch {
            ventaRepo.allVentas.collect { ventas ->
                val hoy = System.currentTimeMillis()
                ventas.forEach { venta ->
                    val diasRestantes = DateUtils.daysUntil(venta.fechaVencimiento)
                    val nuevoEstado = when {
                        diasRestantes < 0 -> "Vencida"
                        diasRestantes <= 3 -> "Próximo a vencer"
                        else -> "Activa"
                    }
                    if (venta.estado != nuevoEstado) {
                        ventaRepo.updateVenta(venta.copy(estado = nuevoEstado))
                    }
                }
            }
        }
    }
}
