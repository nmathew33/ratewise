package com.example.ratewise.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

@Composable
fun ChoiceList(
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier.onPreviewKeyEvent { event ->
            val escape = event.key == Key.Escape && event.type == KeyEventType.KeyDown
            if (escape) onDismiss()
            escape
        }
    ) {
        val initial = selectedId ?: choices.firstOrNull { it.available }?.id
        val focus = remember { FocusRequester() }
        choices.forEach { choice ->
            ChoiceRow(
                choice,
                selected = choice.id == selectedId,
                onSelect = onSelect,
                modifier = if (choice.id == initial) {
                    Modifier.focusRequester(focus).focusProperties { canFocus = true }
                } else Modifier
            )
        }
        LaunchedEffect(expanded, initial) {
            if (expanded && initial != null) focus.requestFocus()
        }
    }
}
