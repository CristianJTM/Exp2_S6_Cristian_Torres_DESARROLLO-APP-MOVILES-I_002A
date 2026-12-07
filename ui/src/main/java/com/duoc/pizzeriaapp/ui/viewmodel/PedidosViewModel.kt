package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.repositorio.PedidoRepositorio

// Pedidos agrupados para la pantalla: activos y enviados (historial).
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
        actualizar()
    }

    // Refleja la transición válida hacia ENVIADO definida en el dominio
    // (Pedido): solo desde EN_PREPARACION o EN_CAMINO; LISTO requiere pasar
    // antes por EN_CAMINO. La View solo consume este valor.
    fun puedeMarcarEnviado(pedido: Pedido): Boolean =
        pedido.estado == EstadoPedido.EN_PREPARACION ||
            pedido.estado == EstadoPedido.EN_CAMINO

    // Marca el pedido como enviado y recarga la lista solo si la transicion fue valida.
    fun marcarEnviado(pedido: Pedido) {
        if (pedidoRepositorio.marcarEnviado(pedido)) {
            _mensaje.value = "Pedido #${pedido.id} marcado como enviado."
            actualizar()
        } else {
            _mensaje.value = "No se puede marcar como enviado el pedido #${pedido.id}."
        }
    }

    // Limpia el mensaje de la visita anterior y refresca la lista.
    fun alEntrar() {
        _mensaje.value = null
        actualizar()
    }

    // Relee la fuente unica y publica los grupos activos/enviados.
    fun actualizar() {
        // Los enviados quedan al final porque ya no son prioridad.
        val pedidos = pedidoRepositorio.listar()
            .sortedBy { if (it.estado == EstadoPedido.ENVIADO) 1 else 0 }
        _pedidosActivos.value = pedidos.filter { it.estado != EstadoPedido.ENVIADO }
        _pedidosEnviados.value = pedidos.filter { it.estado == EstadoPedido.ENVIADO }
    }
}
