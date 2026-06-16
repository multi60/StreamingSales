package com.streaming.sales.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streaming.sales.SalesApp
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientesViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SalesApp
    private val repo = app.clienteRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val clientes: StateFlow<List<ClienteEntity>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) repo.allClientes
            else repo.searchClientes(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun saveCliente(
        id: Long?,
        nombre: String,
        telefono: String,
        observacion: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (id == null || id == 0L) {
                    repo.insertCliente(
                        ClienteEntity(
                            nombre = nombre,
                            telefono = telefono,
                            observacion = observacion,
                            fechaRegistro = System.currentTimeMillis()
                        )
                    )
                } else {
                    val existing = repo.getClienteById(id)
                    if (existing != null) {
                        repo.updateCliente(
                            existing.copy(
                                nombre = nombre,
                                telefono = telefono,
                                observacion = observacion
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

    fun deleteCliente(cliente: ClienteEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteCliente(cliente)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }
}
