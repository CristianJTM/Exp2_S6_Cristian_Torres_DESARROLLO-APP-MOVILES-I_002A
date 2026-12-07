package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.repositorio.ClienteRepositorio
import com.duoc.pizzeriaapp.repositorio.PedidoRepositorio
import kotlinx.coroutines.launch

// Totales del resumen: única responsabilidad de este ViewModel.
class MainViewModel(
    private val clienteRepositorio: ClienteRepositorio,
    private val pedidoRepositorio: PedidoRepositorio
) : ViewModel() {

    private val _totalClientes = MutableLiveData(0)
    private val _totalPedidos = MutableLiveData(0)
    private val _nombreUltimoCliente = MutableLiveData("Sin clientes")

    val totalClientes: LiveData<Int> = _totalClientes
    val totalPedidos: LiveData<Int> = _totalPedidos
    val nombreUltimoCliente: LiveData<String> = _nombreUltimoCliente

    init {
        actualizar()
    }

    // Relee los repositorios y publica los totales.
    fun actualizar() {
        viewModelScope.launch {
            val clientes = clienteRepositorio.listar()
            _totalClientes.value = clientes.size
            _totalPedidos.value = pedidoRepositorio.listar().size
            _nombreUltimoCliente.value = clientes.lastOrNull()?.nombre ?: "Sin clientes"
        }
    }
}
