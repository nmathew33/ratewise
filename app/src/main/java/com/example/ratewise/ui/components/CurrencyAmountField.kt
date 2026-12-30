package com.example.ratewise.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import com.example.ratewise.R
import com.example.ratewise.ui.theme.RatewiseTheme

@Composable
internal fun CurrencyAmountField(
    label: String,
    choices: List<Choice>,
    selectedId: String?,
    symbol: String?,
    expanded: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    amount: String,
    validation: String?,
    onEdit: (String) -> Unit
) {
    val d = RatewiseTheme.dimensions
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(d.controlRadius)
    val selected = choices.find { it.id == selectedId }
    val prompt = stringResource(R.string.select_currency)
    val expansion = stringResource(if (expanded) R.string.selector_expanded else R.string.selector_collapsed)
    val amountLabel = if (selectedId == null) stringResource(R.string.amount_label, label)
        else stringResource(R.string.selected_amount_label, label, selectedId)
    var selecting by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    fun ring(focused: Boolean) = if (focused) Modifier.border(d.focusRing, colors.primary, shape) else Modifier

    SelectorPopup(choices, selectedId, expanded, onDismiss, onSelect) { anchor, focus ->
        Column(anchor.fillMaxWidth().border(d.boundary, colors.outline, shape)) {
            Row(
                focus.fillMaxWidth().heightIn(min = d.minimumTarget)
                    .then(ring(selecting))
                    .focusProperties { canFocus = true }
                    .onFocusChanged { selecting = it.isFocused }
                    .semantics {
                        contentDescription = "$label, ${selected?.displayLabel ?: prompt}"
                        stateDescription = expansion
                    }
                    .clickable(role = Role.Button, onClick = onOpen)
                    .padding(horizontal = d.controlInset, vertical = d.inlineGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(d.labelGap)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    Text(selected?.name ?: prompt, style = MaterialTheme.typography.bodyLarge)
                    if (selectedId != null) Text("($selectedId)", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.width(d.inlineGap))
                Chevron(expanded)
            }
            BasicTextField(
                value = amount,
                onValueChange = onEdit,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.titleLarge.copy(color = colors.onSurface),
                modifier = Modifier.fillMaxWidth().heightIn(min = d.minimumTarget)
                    .then(ring(editing)).onFocusChanged { editing = it.isFocused }
                    .semantics {
                        contentDescription = amountLabel
                        if (validation != null) error(validation)
                    },
                decorationBox = { input ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = d.controlInset),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f)) { input() }
                        if (symbol != null) Text(symbol, Modifier.padding(start = d.inlineGap))
                    }
                }
            )
        }
    }
}
