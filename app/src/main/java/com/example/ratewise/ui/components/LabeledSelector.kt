package com.example.ratewise.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ratewise.ui.theme.RatewiseTheme

@Composable
fun LabeledSelector(
    label: String,
    prompt: String,
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = RatewiseTheme.dimensions
    val selected = choices.firstOrNull { it.id == selectedId }
    val value = selected?.displayLabel ?: prompt
    OutlinedButton(
        onClick = onOpen,
        modifier = modifier.semantics { contentDescription = "$label, $value" },
        contentPadding = PaddingValues(dimensions.controlInset)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.labelGap)) {
            val colors = MaterialTheme.colorScheme
            val type = MaterialTheme.typography
            Text(label, style = type.labelMedium, color = colors.onSurfaceVariant)
            if (selected == null) {
                Text(prompt, style = type.bodySmall, color = colors.onSurfaceVariant)
            } else {
                Text(selected.name, style = type.bodyLarge, color = colors.onSurface)
                selected.code?.let { Text("($it)", style = type.labelSmall, color = colors.onSurfaceVariant) }
            }
        }
    }
}
