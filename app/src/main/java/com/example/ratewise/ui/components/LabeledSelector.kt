package com.example.ratewise.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.ratewise.R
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
    val expansion = stringResource(if (expanded) R.string.selector_expanded else R.string.selector_collapsed)
    val trigger = remember { FocusRequester() }
    var wasExpanded by remember { mutableStateOf(false) }
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(expanded, windowFocused) {
        if (expanded) {
            wasExpanded = true
        } else if (wasExpanded && windowFocused) {
            trigger.requestFocus()
            wasExpanded = false
        }
    }
    Box {
        OutlinedButton(
            onClick = onOpen,
            modifier = modifier.focusRequester(trigger).focusProperties { canFocus = true }.semantics {
                contentDescription = "$label, $value"
                stateDescription = expansion
            },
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
        ChoiceList(choices, selectedId, expanded, onDismiss, onSelect)
    }
}
