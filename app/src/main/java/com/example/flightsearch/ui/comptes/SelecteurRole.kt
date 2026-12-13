package com.example.flightsearch.ui.comptes

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.flightsearch.data.Role
import androidx.compose.ui.semantics.Role as RoleSemantique

/** Choix du rôle avec des boutons radio. */
@Composable
fun SelecteurRole(
    roleChoisi: Role,
    onChoix: (Role) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        Text("Rôle", style = MaterialTheme.typography.labelLarge)
        Role.entries.forEach { role ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    //.testTag(TestTags.role(role.name))
                    .selectable(
                        selected = role == roleChoisi,
                        onClick = { onChoix(role) },
                        role = RoleSemantique.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = role == roleChoisi, onClick = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(role.libelle)
            }
        }
    }
}
