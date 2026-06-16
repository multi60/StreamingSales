package com.streaming.sales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.dao.CategoriaVentaCount
import com.streaming.sales.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ReporteData(
    val totalClientes: Int = 0,
    val totalVentas: Int = 0,
    val totalFacturado: Double = 0.0,
    val totalInvertido: Double = 0.0,
    val gananciaTotal: Double = 0.0,
    val categoriasMasVendidas: List<CategoriaVentaCount> = emptyList(),
    val ventasPorMes: List<Pair<String, Int>> = emptyList(),
    val gananciasPorMes: List<Pair<String, Double>> = emptyList()
)

class InformesViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SalesApp
    private val ventaRepo = app.ventaRepository
    private val clienteRepo = app.clienteRepository

    private val _fechaInicio = MutableStateFlow(DateUtils.getTodayMidnight() - 30L * 24 * 60 * 60 * 1000)
    val fechaInicio: StateFlow<Long> = _fechaInicio.asStateFlow()

    private val _fechaFin = MutableStateFlow(DateUtils.getTodayMidnight() + 24 * 60 * 60 * 1000)
    val fechaFin: StateFlow<Long> = _fechaFin.asStateFlow()

    private val _reporteData = MutableStateFlow(ReporteData())
    val reporteData: StateFlow<ReporteData> = _reporteData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setFechaInicio(millis: Long) { _fechaInicio.value = millis }
    fun setFechaFin(millis: Long) { _fechaFin.value = millis }

    fun generarReporte() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val inicio = _fechaInicio.value
                val fin = _fechaFin.value

                val totalClientes = clienteRepo.totalClientes.first()
                val totalVentas = ventaRepo.getTotalVentasByRango(inicio, fin)
                val totalFacturado = ventaRepo.getTotalIngresosByRango(inicio, fin)
                val totalInvertido = ventaRepo.getTotalCostosByRango(inicio, fin)
                val gananciaTotal = ventaRepo.getTotalGananciasByRango(inicio, fin)
                val categoriasMasVendidas = ventaRepo.getCategoriasMasVendidas(inicio, fin)

                val ventasPorMes = mutableListOf<Pair<String, Int>>()
                val gananciasPorMes = mutableListOf<Pair<String, Double>>()
                for (i in 0..11) {
                    val cal = java.util.Calendar.getInstance()
                    cal.set(java.util.Calendar.MONTH, i)
                    cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                    cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                    cal.set(java.util.Calendar.MINUTE, 0)
                    cal.set(java.util.Calendar.SECOND, 0)
                    val mesInicio = cal.timeInMillis
                    cal.set(java.util.Calendar.DAY_OF_MONTH, cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
                    val mesFin = cal.timeInMillis + 86400000L

                    if (mesInicio >= inicio && mesInicio <= fin) {
                        val ventasMes = ventaRepo.getTotalVentasByRango(mesInicio, mesFin)
                        val gananciasMes = ventaRepo.getTotalGananciasByRango(mesInicio, mesFin)
                        ventasPorMes.add(DateUtils.getMonthName(i) to ventasMes)
                        gananciasPorMes.add(DateUtils.getMonthName(i) to gananciasMes)
                    }
                }

                _reporteData.value = ReporteData(
                    totalClientes = totalClientes,
                    totalVentas = totalVentas,
                    totalFacturado = totalFacturado,
                    totalInvertido = totalInvertido,
                    gananciaTotal = gananciaTotal,
                    categoriasMasVendidas = categoriasMasVendidas,
                    ventasPorMes = ventasPorMes,
                    gananciasPorMes = gananciasPorMes
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    init {
        generarReporte()
    }
}
