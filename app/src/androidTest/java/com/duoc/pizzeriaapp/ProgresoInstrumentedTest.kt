package com.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.remember
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.duoc.pizzeriaapp.repositorio.RepositorioProvider
import com.duoc.pizzeriaapp.ui.ResumenScreen
import com.duoc.pizzeriaapp.ui.navegacion.NavegacionViewModel
import com.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import com.duoc.pizzeriaapp.ui.viewmodel.PedidosViewModel
import com.duoc.pizzeriaapp.ui.viewmodel.RegistroViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Prueba del progreso con una carga ampliada para observar el estado estable.
@RunWith(AndroidJUnit4::class)
class ProgresoInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun configurarPantalla() {
        composeRule.setContent {
            PizzeriaAppTheme {
                // Los ViewModels se crean en el hilo principal (composición).
                val navegacionViewModel = remember { NavegacionViewModel(retardoCargaMs = 2_000) }
                val mainViewModel = remember {
                    MainViewModel(
                        clienteRepositorio = RepositorioProvider.clientes,
                        pedidoRepositorio = RepositorioProvider.pedidos
                    )
                }
                val registroViewModel = remember {
                    RegistroViewModel(
                        clienteRepositorio = RepositorioProvider.clientes,
                        productoRepositorio = RepositorioProvider.productos,
                        pedidoRepositorio = RepositorioProvider.pedidos,
                        alCambiarDatos = mainViewModel::actualizar
                    )
                }
                val pedidosViewModel = remember {
                    PedidosViewModel(RepositorioProvider.pedidos)
                }
                ResumenScreen(
                    navegacionViewModel = navegacionViewModel,
                    mainViewModel = mainViewModel,
                    registroViewModel = registroViewModel,
                    pedidosViewModel = pedidosViewModel
                )
            }
        }
    }

    @Test
    fun muestraProgresoConMensajeContextualAntesDelContenido() {
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText("Pedidos").performClick()

        // Con la carga ampliada, el spinner y su mensaje son estables.
        composeRule.onNodeWithText("Generando resumen de pedidos...").assertIsDisplayed()
        composeRule.onNodeWithText("Activos").assertDoesNotExist()

        composeRule.waitUntil(timeoutMillis = 6_000) {
            composeRule.onAllNodesWithText("Activos").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
