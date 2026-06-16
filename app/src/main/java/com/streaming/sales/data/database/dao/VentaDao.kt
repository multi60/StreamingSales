package com.streaming.sales.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.streaming.sales.data.database.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {

    @Query("SELECT * FROM ventas ORDER BY fecha_venta DESC")
    fun getAllVentas(): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun getVentaById(id: Long): VentaEntity?

    @Query("SELECT * FROM ventas WHERE cliente_id = :clienteId ORDER BY fecha_venta DESC")
    fun getVentasByCliente(clienteId: Long): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE categoria_id = :categoriaId ORDER BY fecha_venta DESC")
    fun getVentasByCategoria(categoriaId: Long): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE estado = :estado ORDER BY fecha_venta DESC")
    fun getVentasByEstado(estado: String): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE fecha_vencimiento BETWEEN :inicio AND :fin ORDER BY fecha_vencimiento ASC")
    fun getVentasByRangoFechas(inicio: Long, fin: Long): Flow<List<VentaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenta(venta: VentaEntity): Long

    @Update
    suspend fun updateVenta(venta: VentaEntity)

    @Delete
    suspend fun deleteVenta(venta: VentaEntity)

    @Query("DELETE FROM ventas WHERE id = :id")
    suspend fun deleteVentaById(id: Long)

    @Query("SELECT COUNT(*) FROM ventas")
    fun getTotalVentas(): Flow<Int>

    @Query("SELECT COALESCE(SUM(precio_venta), 0) FROM ventas")
    fun getTotalIngresos(): Flow<Double>

    @Query("SELECT COALESCE(SUM(ganancia), 0) FROM ventas")
    fun getTotalGanancias(): Flow<Double>

    @Query("SELECT COALESCE(SUM(costo), 0) FROM ventas")
    fun getTotalCostos(): Flow<Double>

    @Query("SELECT COUNT(*) FROM ventas WHERE estado = 'Activa'")
    fun getCuentasActivas(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ventas WHERE estado = 'Próximo a vencer'")
    fun getProximosVencer(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ventas WHERE estado = 'Vencida'")
    fun getVencidas(): Flow<Int>

    @Query("SELECT * FROM ventas WHERE fecha_vencimiento BETWEEN :inicio AND :fin ORDER BY fecha_vencimiento ASC")
    suspend fun getVentasByRangoFechasSync(inicio: Long, fin: Long): List<VentaEntity>

    @Query("SELECT COALESCE(SUM(precio_venta), 0) FROM ventas WHERE fecha_venta BETWEEN :inicio AND :fin")
    suspend fun getTotalIngresosByRango(inicio: Long, fin: Long): Double

    @Query("SELECT COALESCE(SUM(ganancia), 0) FROM ventas WHERE fecha_venta BETWEEN :inicio AND :fin")
    suspend fun getTotalGananciasByRango(inicio: Long, fin: Long): Double

    @Query("SELECT COALESCE(SUM(costo), 0) FROM ventas WHERE fecha_venta BETWEEN :inicio AND :fin")
    suspend fun getTotalCostosByRango(inicio: Long, fin: Long): Double

    @Query("SELECT COUNT(*) FROM ventas WHERE fecha_venta BETWEEN :inicio AND :fin")
    suspend fun getTotalVentasByRango(inicio: Long, fin: Long): Int

    @Query("""
        SELECT c.nombre, COUNT(v.id) as total FROM ventas v
        INNER JOIN categorias c ON v.categoria_id = c.id
        WHERE v.fecha_venta BETWEEN :inicio AND :fin
        GROUP BY v.categoria_id
        ORDER BY total DESC
    """)
    suspend fun getCategoriasMasVendidas(inicio: Long, fin: Long): List<CategoriaVentaCount>

    @Query("SELECT * FROM ventas WHERE pagada = 0 ORDER BY fecha_vencimiento ASC")
    fun getCobrosPendientes(): Flow<List<VentaEntity>>

    @Query("SELECT COALESCE(SUM(precio_venta), 0) FROM ventas WHERE pagada = 0")
    fun getTotalPendienteCobro(): Flow<Double>

    @Query("SELECT COUNT(*) FROM ventas WHERE pagada = 0")
    fun getCantidadPendientes(): Flow<Int>
}

data class CategoriaVentaCount(
    val nombre: String,
    val total: Int
)
