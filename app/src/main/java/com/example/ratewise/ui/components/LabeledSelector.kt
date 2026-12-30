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
    OutlinedButton(
        onClick = onOpen,
        modifier = modifier.semantics { contentDescription = "$label, $prompt" },
        contentPadding = PaddingValues(dimensions.controlInset)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.labelGap)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
