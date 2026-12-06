package com.duoc.pizzeriaapp.ui.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector

// Acciones de la TopAppBar: icono de menú y dropdown con los 4 destinos.
@Composable
internal fun MenuNavegacion(onSeleccionar: (Pantalla) -> Unit) {
    var menuAbierto by rememberSaveable { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuAbierto = true }) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Abrir menú"
            )
        }
        DropdownMenu(
            expanded = menuAbierto,
            onDismissRequest = { menuAbierto = false }
        ) {
            Pantalla.entries.forEach { pantalla ->
                DropdownMenuItem(
                    text = { Text(pantalla.titulo) },
                    leadingIcon = {
                        Icon(
                            imageVector = iconoDe(pantalla),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuAbierto = false
                        onSeleccionar(pantalla)
                    }
                )
            }
        }
    }
}

// Ícono representativo de cada pantalla del menú.
private fun iconoDe(pantalla: Pantalla): ImageVector = when (pantalla) {
    Pantalla.Resumen -> Icons.Default.Home
    Pantalla.Clientes -> Icons.Default.Person
    Pantalla.Productos -> Icons.AutoMirrored.Filled.List
    Pantalla.Pedidos -> Icons.Default.ShoppingCart
}
