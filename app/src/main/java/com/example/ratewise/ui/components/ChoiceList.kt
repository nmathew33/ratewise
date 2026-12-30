package com.example.ratewise.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ChoiceList(
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, modifier = modifier) {
        choices.forEach { choice ->
            ChoiceRow(choice, selected = choice.id == selectedId, onSelect = onSelect)
        }
    }
}
