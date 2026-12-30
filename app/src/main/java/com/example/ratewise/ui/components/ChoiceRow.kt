package com.example.ratewise.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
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
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null
) {
    val unavailable = stringResource(R.string.choice_unavailable)
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val nameColor = if (choice.available) colors.onSurface else RatewiseTheme.disabled
    val codeColor = if (choice.available) colors.onSurfaceVariant else RatewiseTheme.disabled
    val dimensions = RatewiseTheme.dimensions
    val fill = if (selected) colors.secondaryContainer else colors.surface
    val shape = RoundedCornerShape(dimensions.rowRadius)
    var focused by remember { mutableStateOf(false) }
    val ring = if (focused) Modifier.border(dimensions.focusRing, colors.primary, shape) else Modifier
    DropdownMenuItem(
        interactionSource = interactionSource,
        trailingIcon = if (selected) ({ Checkmark() }) else null,
        contentPadding = PaddingValues(dimensions.controlInset),
        enabled = choice.available,
        onClick = { if (choice.available) onSelect(choice.id) },
        modifier = modifier
            .sizeIn(minWidth = dimensions.minimumTarget, minHeight = dimensions.minimumTarget)
            .focusProperties { canFocus = choice.available }
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .then(ring)
            .background(fill)
            .semantics {
                this.selected = selected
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

@Composable
private fun Checkmark() {
    val dimensions = RatewiseTheme.dimensions
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(dimensions.indicatorSize)) {
        val stroke = dimensions.focusRing.toPx()
        val corner = Offset(size.width * 0.4f, size.height * 0.75f)
        drawLine(accent, Offset(size.width * 0.15f, size.height * 0.5f), corner, stroke)
        drawLine(accent, corner, Offset(size.width * 0.85f, size.height * 0.25f), stroke)
    }
}
