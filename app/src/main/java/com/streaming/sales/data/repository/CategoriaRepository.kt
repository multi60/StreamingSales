package com.streaming.sales.data.repository

import com.streaming.sales.data.database.dao.CategoriaDao
import com.streaming.sales.data.database.entity.CategoriaEntity
import kotlinx.coroutines.flow.Flow

class CategoriaRepository(private val categoriaDao: CategoriaDao) {

    val allCategorias: Flow<List<CategoriaEntity>> = categoriaDao.getAllCategorias()

    fun searchCategorias(query: String): Flow<List<CategoriaEntity>> =
        categoriaDao.searchCategorias(query)

    suspend fun getCategoriaById(id: Long): CategoriaEntity? =
        categoriaDao.getCategoriaById(id)

    suspend fun insertCategoria(categoria: CategoriaEntity): Long =
        categoriaDao.insertCategoria(categoria)

    suspend fun updateCategoria(categoria: CategoriaEntity) =
        categoriaDao.updateCategoria(categoria)

    suspend fun deleteCategoria(categoria: CategoriaEntity) =
        categoriaDao.deleteCategoria(categoria)

    suspend fun deleteCategoriaById(id: Long) =
        categoriaDao.deleteCategoriaById(id)

    val totalCategorias: Flow<Int> = categoriaDao.getTotalCategorias()
}
