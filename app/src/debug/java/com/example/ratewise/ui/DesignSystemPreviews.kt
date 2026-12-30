package com.example.ratewise.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ratewise.ui.theme.Dimensions
import com.example.ratewise.ui.theme.RatewiseTheme

@Preview(name = "Spacing · Light", widthDp = 320)
@Composable
private fun LightSpacing() = SpacingExamples(darkTheme = false)

@Preview(name = "Spacing · Dark", widthDp = 320)
@Composable
private fun DarkSpacing() = SpacingExamples(darkTheme = true)

@Composable
private fun SpacingExamples(darkTheme: Boolean) {
    RatewiseTheme(darkTheme = darkTheme) {
        val dimensions = RatewiseTheme.dimensions
        Column(
            Modifier.background(MaterialTheme.colorScheme.background).padding(dimensions.pageInset),
            verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
        ) {
            ValueAndAction()
            RatewiseTheme(darkTheme = darkTheme, dimensions = dimensions.copy(controlInset = 20.dp)) {
                ValueAndAction()
            }
        }
    }
}

@Composable
private fun ValueAndAction() {
    val dimensions = RatewiseTheme.dimensions
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        Modifier.background(colors.surface).padding(horizontal = dimensions.controlInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.labelGap)
    ) {
        Text("From", style = type.labelMedium, color = colors.onSurfaceVariant)
        Text("US Dollar", style = type.bodyLarge, color = colors.onSurface)
    }
    OutlinedButton(onClick = {}, contentPadding = PaddingValues(horizontal = dimensions.controlInset)) {
        Text("Select currency", style = type.bodySmall, color = colors.onSurface)
    }
}
