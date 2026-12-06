package com.duoc.pizzeriaapp.ui.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

// Zonas fijas de reparto que usa el modelo Cliente (sin tocar :datos).
private val ZONAS: List<String> = listOf("Centro", "Norte", "Sur")

// Dropdown de zona con las 3 opciones fijas (Centro, Norte, Sur).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ZonaDropdown(
    zona: String,
    error: String?,
    onZonaSeleccionada: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = zona,
            onValueChange = {},
            readOnly = true,
            label = { Text("Zona") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campoZona")
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            ZONAS.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onZonaSeleccionada(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
