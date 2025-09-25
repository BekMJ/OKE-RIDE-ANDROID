package com.okeride.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.maps.android.compose.MapType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    mapType: MapType = MapType.NORMAL,
    onMapTypeChange: (MapType) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val mapTypes = listOf(
        MapType.NORMAL to "Normal",
        MapType.SATELLITE to "Satellite",
        MapType.TERRAIN to "Terrain",
        MapType.HYBRID to "Hybrid",
        MapType.NONE to "None"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Map Type")
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                readOnly = true,
                value = mapTypes.firstOrNull { it.first == mapType }?.second ?: "Normal",
                onValueChange = {},
                label = { Text("Select map type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                mapTypes.forEach { (type, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = {
                        onMapTypeChange(type)
                        expanded = false
                    })
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(onClick = { Firebase.auth.signOut() }) {
            Text("Sign out")
        }
    }
}
