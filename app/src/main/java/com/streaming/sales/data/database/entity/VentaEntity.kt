package com.streaming.sales.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ventas",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["cliente_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoriaEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoria_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("cliente_id"),
        Index("categoria_id")
    ]
)
data class VentaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "cliente_id") val clienteId: Long,
    @ColumnInfo(name = "categoria_id") val categoriaId: Long,
    @ColumnInfo(name = "costo") val costo: Double,
    @ColumnInfo(name = "precio_venta") val precioVenta: Double,
    @ColumnInfo(name = "ganancia") val ganancia: Double,
    @ColumnInfo(name = "fecha_venta") val fechaVenta: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "fecha_vencimiento") val fechaVencimiento: Long,
    @ColumnInfo(name = "estado") val estado: String = "Activa",
    @ColumnInfo(name = "pagada") val pagada: Boolean = true
)
