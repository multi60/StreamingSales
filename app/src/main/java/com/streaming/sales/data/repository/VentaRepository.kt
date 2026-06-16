package com.streaming.sales.data.repository

import com.streaming.sales.data.database.dao.CategoriaVentaCount
import com.streaming.sales.data.database.dao.VentaDao
import com.streaming.sales.data.database.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

class VentaRepository(private val ventaDao: VentaDao) {

    val allVentas: Flow<List<VentaEntity>> = ventaDao.getAllVentas()
    val totalVentas: Flow<Int> = ventaDao.getTotalVentas()
    val totalIngresos: Flow<Double> = ventaDao.getTotalIngresos()
    val totalGanancias: Flow<Double> = ventaDao.getTotalGanancias()
    val totalCostos: Flow<Double> = ventaDao.getTotalCostos()
    val cuentasActivas: Flow<Int> = ventaDao.getCuentasActivas()
    val proximosVencer: Flow<Int> = ventaDao.getProximosVencer()
    val vencidas: Flow<Int> = ventaDao.getVencidas()

    fun getVentasByCliente(clienteId: Long): Flow<List<VentaEntity>> =
        ventaDao.getVentasByCliente(clienteId)

    fun getVentasByCategoria(categoriaId: Long): Flow<List<VentaEntity>> =
        ventaDao.getVentasByCategoria(categoriaId)

    fun getVentasByEstado(estado: String): Flow<List<VentaEntity>> =
        ventaDao.getVentasByEstado(estado)

    fun getVentasByRangoFechas(inicio: Long, fin: Long): Flow<List<VentaEntity>> =
        ventaDao.getVentasByRangoFechas(inicio, fin)

    suspend fun getVentaById(id: Long): VentaEntity? =
        ventaDao.getVentaById(id)

    suspend fun insertVenta(venta: VentaEntity): Long =
        ventaDao.insertVenta(venta)

    suspend fun updateVenta(venta: VentaEntity) =
        ventaDao.updateVenta(venta)

    suspend fun deleteVenta(venta: VentaEntity) =
        ventaDao.deleteVenta(venta)

    suspend fun deleteVentaById(id: Long) =
        ventaDao.deleteVentaById(id)

    suspend fun getVentasByRangoFechasSync(inicio: Long, fin: Long): List<VentaEntity> =
        ventaDao.getVentasByRangoFechasSync(inicio, fin)

    suspend fun getTotalIngresosByRango(inicio: Long, fin: Long): Double =
        ventaDao.getTotalIngresosByRango(inicio, fin)

    suspend fun getTotalGananciasByRango(inicio: Long, fin: Long): Double =
        ventaDao.getTotalGananciasByRango(inicio, fin)

    suspend fun getTotalCostosByRango(inicio: Long, fin: Long): Double =
        ventaDao.getTotalCostosByRango(inicio, fin)

    suspend fun getTotalVentasByRango(inicio: Long, fin: Long): Int =
        ventaDao.getTotalVentasByRango(inicio, fin)

    suspend fun getCategoriasMasVendidas(inicio: Long, fin: Long): List<CategoriaVentaCount> =
        ventaDao.getCategoriasMasVendidas(inicio, fin)

    val cobrosPendientes: Flow<List<VentaEntity>> = ventaDao.getCobrosPendientes()
    val totalPendienteCobro: Flow<Double> = ventaDao.getTotalPendienteCobro()
    val cantidadPendientes: Flow<Int> = ventaDao.getCantidadPendientes()
}
