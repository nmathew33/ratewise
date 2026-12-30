package com.example.ratewise.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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
    val selected = choices.firstOrNull { it.id == selectedId }
    SelectorPopup(choices, selectedId, expanded, onDismiss, onSelect) { anchor, focus ->
        SelectorButton(
            label, prompt, selected, expanded, onOpen,
            modifier = modifier.then(anchor).then(focus)
        )
    }
}

@Composable
internal fun SelectorPopup(
    choices: List<Choice>,
    selectedId: String?,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    content: @Composable (anchor: Modifier, triggerFocus: Modifier) -> Unit
) {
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
    var anchorWidth by remember { mutableIntStateOf(0) }
    Box {
        content(Modifier.onSizeChanged { anchorWidth = it.width }, Modifier.focusRequester(trigger))
        ChoiceList(
            choices, selectedId, expanded, onDismiss, onSelect,
            modifier = Modifier.width(with(LocalDensity.current) { anchorWidth.toDp() })
        )
    }
}

@Composable
internal fun SelectorButton(
    label: String,
    prompt: String,
    selected: Choice?,
    expanded: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null
) {
    val dimensions = RatewiseTheme.dimensions
    val value = selected?.displayLabel ?: prompt
    val expansion = stringResource(if (expanded) R.string.selector_expanded else R.string.selector_collapsed)
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val border = if (focused) BorderStroke(dimensions.focusRing, colors.primary)
        else BorderStroke(dimensions.boundary, colors.outline)
    val shape = RoundedCornerShape(dimensions.controlRadius)
    OutlinedButton(
        onClick = onOpen,
        interactionSource = interactionSource,
        shape = shape,
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.surface, contentColor = colors.primary),
        modifier = modifier
            .sizeIn(minWidth = dimensions.minimumTarget, minHeight = dimensions.minimumTarget)
            .fillMaxWidth()
            .shadow(dimensions.surfaceElevation, shape)
            .focusProperties { canFocus = true }
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = "$label, $value"
                stateDescription = expansion
            },
        contentPadding = PaddingValues(dimensions.controlInset)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensions.labelGap)
        ) {
            val type = MaterialTheme.typography
            Text(label, style = type.labelMedium, color = colors.onSurfaceVariant)
            if (selected == null) {
                Text(prompt, style = type.bodySmall, color = colors.onSurfaceVariant)
            } else {
                Text(selected.name, style = type.bodyLarge, color = colors.onSurface)
                selected.code?.let { Text("($it)", style = type.labelSmall, color = colors.onSurfaceVariant) }
            }
        }
        Spacer(Modifier.width(dimensions.inlineGap))
        Chevron(expanded)
    }
}

@Composable
internal fun Chevron(expanded: Boolean) {
    val dimensions = RatewiseTheme.dimensions
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(dimensions.indicatorSize)) {
        val stroke = dimensions.focusRing.toPx()
        val edge = size.height * if (expanded) 0.65f else 0.35f
        val corner = Offset(size.width / 2, size.height - edge)
        drawLine(accent, Offset(size.width * 0.2f, edge), corner, stroke)
        drawLine(accent, corner, Offset(size.width * 0.8f, edge), stroke)
    }
}
