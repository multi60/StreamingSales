package com.streaming.sales.data.repository

import com.streaming.sales.data.database.dao.ClienteDao
import com.streaming.sales.data.database.entity.ClienteEntity
import kotlinx.coroutines.flow.Flow

class ClienteRepository(private val clienteDao: ClienteDao) {

    val allClientes: Flow<List<ClienteEntity>> = clienteDao.getAllClientes()

    fun searchClientes(query: String): Flow<List<ClienteEntity>> =
        clienteDao.searchClientes(query)

    suspend fun getClienteById(id: Long): ClienteEntity? =
        clienteDao.getClienteById(id)

    suspend fun insertCliente(cliente: ClienteEntity): Long =
        clienteDao.insertCliente(cliente)

    suspend fun updateCliente(cliente: ClienteEntity) =
        clienteDao.updateCliente(cliente)

    suspend fun deleteCliente(cliente: ClienteEntity) =
        clienteDao.deleteCliente(cliente)

    suspend fun deleteClienteById(id: Long) =
        clienteDao.deleteClienteById(id)

    val totalClientes: Flow<Int> = clienteDao.getTotalClientes()
}
