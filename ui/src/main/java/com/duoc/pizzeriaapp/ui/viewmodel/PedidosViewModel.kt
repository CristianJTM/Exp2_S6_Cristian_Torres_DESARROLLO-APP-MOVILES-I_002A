package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.repositorio.PedidoRepositorio
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

// Pedidos agrupados para la pantalla: activos y enviados (historial).
// Se mantienen sincronizados con el flujo del repositorio.
class PedidosViewModel(
    private val pedidoRepositorio: PedidoRepositorio
) : ViewModel() {

    private val _pedidosActivos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidosActivos: LiveData<List<Pedido>> = _pedidosActivos

    private val _pedidosEnviados = MutableLiveData<List<Pedido>>(emptyList())
    val pedidosEnviados: LiveData<List<Pedido>> = _pedidosEnviados

    // Mensaje de resultado de la accion marcar enviado (exito o rechazo).
    private val _mensaje = MutableLiveData<String?>(null)
    val mensaje: LiveData<String?> = _mensaje

    init {
        viewModelScope.launch {
            pedidoRepositorio.pedidos.collect { publicarGrupos(it) }
        }
    }

    // Refleja la transición válida hacia ENVIADO definida en el dominio
    // (Pedido): solo desde EN_PREPARACION o EN_CAMINO; LISTO requiere pasar
    // antes por EN_CAMINO. La View solo consume este valor.
    fun puedeMarcarEnviado(pedido: Pedido): Boolean =
        pedido.estado == EstadoPedido.EN_PREPARACION ||
            pedido.estado == EstadoPedido.EN_CAMINO

    // Marca el pedido como enviado; el flujo del repositorio refresca la lista.
    fun marcarEnviado(pedido: Pedido) {
        if (pedidoRepositorio.marcarEnviado(pedido)) {
            _mensaje.value = "Pedido #${pedido.id} marcado como enviado."
        } else {
            _mensaje.value = "No se puede marcar como enviado el pedido #${pedido.id}."
        }
    }

    // Limpia el mensaje de la visita anterior; los datos llegan por el flujo.
    fun alEntrar() {
        _mensaje.value = null
    }

    private fun publicarGrupos(pedidos: List<Pedido>) {
        _pedidosActivos.value = pedidos.filter { it.estado != EstadoPedido.ENVIADO }
        _pedidosEnviados.value = pedidos.filter { it.estado == EstadoPedido.ENVIADO }
    }
}
