package com.duoc.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.pizzeriaapp.ui.componentes.Greeting
import com.duoc.pizzeriaapp.ui.viewmodel.ResumenViewModel

// Contenido de Resumen: saludo, resumen y formularios de cliente y pedido.
@Composable
internal fun PantallaResumen(viewModel: ResumenViewModel) {
    val totalClientes by viewModel.totalClientes.observeAsState(0)
    val totalPedidos by viewModel.totalPedidos.observeAsState(0)
    val nombreUltimoCliente by viewModel.nombreUltimoCliente.observeAsState("Sin clientes")
    val mensaje by viewModel.mensaje.observeAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Greeting(name = "Android")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Resumen", style = MaterialTheme.typography.titleLarge)
                Text("Clientes registrados: $totalClientes", style = MaterialTheme.typography.bodyLarge)
                Text("Pedidos realizados: $totalPedidos", style = MaterialTheme.typography.bodyLarge)
                Text("Último cliente: $nombreUltimoCliente", style = MaterialTheme.typography.bodyLarge)
            }
        }

        mensaje?.let { texto ->
            Text(
                text = texto,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        FormularioCliente(viewModel)
        FormularioPedido(viewModel)
    }
}
