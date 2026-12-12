package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.repositorio.ClienteRepositorio
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

// Lista de clientes para la pantalla de solo lectura.
// Se mantiene sincronizada con el flujo del repositorio.
class ClientesViewModel(
    clienteRepositorio: ClienteRepositorio
) : ViewModel() {

    private val _clientes = MutableLiveData(clienteRepositorio.clientes.value)
    val clientes: LiveData<List<Cliente>> = _clientes

    init {
        viewModelScope.launch {
            clienteRepositorio.clientes.collect { _clientes.value = it }
        }
    }
}
