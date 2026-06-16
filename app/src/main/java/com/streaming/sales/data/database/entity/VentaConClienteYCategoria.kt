package com.streaming.sales.data.database.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class VentaConCliente(
    @Embedded val venta: VentaEntity,
    @Relation(
        parentColumn = "cliente_id",
        entityColumn = "id"
    )
    val cliente: ClienteEntity
)

data class VentaConClienteYCategoria(
    @Embedded val venta: VentaEntity,
    @Relation(
        parentColumn = "cliente_id",
        entityColumn = "id"
    )
    val cliente: ClienteEntity,
    @Relation(
        parentColumn = "categoria_id",
        entityColumn = "id"
    )
    val categoria: CategoriaEntity
)
