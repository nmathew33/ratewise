package com.example.ratewise.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.ratewise.R
import com.example.ratewise.ui.theme.RatewiseTheme

data class Choice(
    val id: String,
    val name: String,
    val code: String? = null,
    val available: Boolean = true
) {
    val displayLabel: String
        get() = if (code == null) name else "$name ($code)"
}

@Composable
fun ChoiceRow(
    choice: Choice,
    selected: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unavailable = stringResource(R.string.choice_unavailable)
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val nameColor = if (choice.available) colors.onSurface else RatewiseTheme.disabled
    val codeColor = if (choice.available) colors.onSurfaceVariant else RatewiseTheme.disabled
    DropdownMenuItem(
        enabled = choice.available,
        onClick = { if (choice.available) onSelect(choice.id) },
        modifier = modifier.semantics {
            contentDescription = choice.displayLabel
            if (!choice.available) stateDescription = unavailable
        },
        text = {
            Column {
                Text(choice.name, style = type.bodyLarge, color = nameColor)
                choice.code?.let { Text("($it)", style = type.labelSmall, color = codeColor) }
                if (!choice.available) {
                    Text(unavailable, style = type.bodySmall, color = RatewiseTheme.disabled)
                }
            }
        }
    )
}
