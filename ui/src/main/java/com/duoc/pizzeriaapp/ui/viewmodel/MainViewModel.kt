package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.repositorio.ClienteRepositorio
import com.duoc.pizzeriaapp.repositorio.PedidoRepositorio
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Totales del resumen: única responsabilidad de este ViewModel.
// Observa los flujos de los repositorios, sin actualizaciones manuales.
class MainViewModel(
    clienteRepositorio: ClienteRepositorio,
    pedidoRepositorio: PedidoRepositorio
) : ViewModel() {

    private val _totalClientes = MutableLiveData(0)
    private val _totalPedidos = MutableLiveData(0)
    private val _nombreUltimoCliente = MutableLiveData("Sin clientes")

    val totalClientes: LiveData<Int> = _totalClientes
    val totalPedidos: LiveData<Int> = _totalPedidos
    val nombreUltimoCliente: LiveData<String> = _nombreUltimoCliente

    init {
        viewModelScope.launch {
            combine(clienteRepositorio.clientes, pedidoRepositorio.pedidos) { clientes, pedidos ->
                clientes to pedidos
            }.collect { (clientes, pedidos) ->
                _totalClientes.value = clientes.size
                _totalPedidos.value = pedidos.size
                _nombreUltimoCliente.value = clientes.lastOrNull()?.nombre ?: "Sin clientes"
            }
        }
    }
}
