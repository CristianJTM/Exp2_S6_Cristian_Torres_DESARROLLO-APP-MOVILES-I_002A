package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.repositorio.ClienteRepositorio

// Lista de clientes para la pantalla de solo lectura.
class ClientesViewModel(
    private val clienteRepositorio: ClienteRepositorio
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    init {
        actualizar()
    }

    // Relee la fuente al entrar para reflejar clientes nuevos.
    fun actualizar() {
        _clientes.value = clienteRepositorio.listar()
    }
}
