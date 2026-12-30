package com.example.ratewise.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.ratewise.R
import com.example.ratewise.ui.theme.RatewiseTheme

@Composable
fun ChoiceList(
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = RatewiseTheme.dimensions
    DropdownMenu(
        shape = RoundedCornerShape(dimensions.controlRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        shadowElevation = dimensions.menuElevation,
        tonalElevation = dimensions.surfaceElevation,
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier.onPreviewKeyEvent { event ->
            val escape = event.key == Key.Escape && event.type == KeyEventType.KeyDown
            if (escape) onDismiss()
            escape
        }
    ) {
        ChoiceListContent(choices, selectedId, expanded, onSelect)
    }
}

@Composable
internal fun ChoiceListContent(
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onSelect: (String) -> Unit
) {
    val initial = selectedId ?: choices.firstOrNull { it.available }?.id
    val focus = remember { FocusRequester() }
    if (initial == null) {
        Text(
            text = stringResource(R.string.no_currencies_available),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(RatewiseTheme.dimensions.controlInset)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .focusRequester(focus)
                .focusable()
        )
    }
    choices.forEach { choice ->
        ChoiceRow(
            choice,
            selected = choice.id == selectedId,
            onSelect = onSelect,
            modifier = if (choice.id == initial) Modifier.focusRequester(focus) else Modifier
        )
    }
    LaunchedEffect(expanded, initial) {
        if (expanded) focus.requestFocus()
    }
}
