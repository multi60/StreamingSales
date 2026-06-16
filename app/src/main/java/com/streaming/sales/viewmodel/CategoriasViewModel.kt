package com.streaming.sales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.entity.CategoriaEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriasViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SalesApp
    private val repo = app.categoriaRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val categorias: StateFlow<List<CategoriaEntity>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) repo.allCategorias
            else repo.searchCategorias(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun saveCategoria(
        id: Long?,
        nombre: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (id == null || id == 0L) {
                    repo.insertCategoria(CategoriaEntity(nombre = nombre))
                } else {
                    val existing = repo.getCategoriaById(id)
                    if (existing != null) {
                        repo.updateCategoria(existing.copy(nombre = nombre))
                    }
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun deleteCategoria(categoria: CategoriaEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteCategoria(categoria)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }
}
