package com.ishumakov881.jctheme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CardColors
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.TextFieldColors
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString

data class ComponentStyleProperty(
    val name: String,
    val value: String,
)

data class ComponentStyleSpec(
    val componentType: String,
    val label: String,
    val properties: List<ComponentStyleProperty>,
    val defaultsSource: String? = null,
)

fun ComponentStyleSpec.toClipboardText(): String = buildString {
    appendLine("$componentType — $label")
    defaultsSource?.let { appendLine("Defaults: $it") }
    appendLine()
    properties.forEach { property ->
        appendLine("${property.name} = ${property.value}")
    }
}.trimEnd()

fun formatColorHex(color: Color): String {
    val argb = color.value.toULong() and 0xFFFFFFFFu
    return "#${argb.toString(16).padStart(8, '0').uppercase()}"
}

fun ColorScheme.tokenNameFor(color: Color): String? {
    val pairs = listOf(
        "primary" to primary,
        "onPrimary" to onPrimary,
        "primaryContainer" to primaryContainer,
        "onPrimaryContainer" to onPrimaryContainer,
        "secondary" to secondary,
        "onSecondary" to onSecondary,
        "secondaryContainer" to secondaryContainer,
        "onSecondaryContainer" to onSecondaryContainer,
        "tertiary" to tertiary,
        "onTertiary" to onTertiary,
        "tertiaryContainer" to tertiaryContainer,
        "onTertiaryContainer" to onTertiaryContainer,
        "error" to error,
        "onError" to onError,
        "errorContainer" to errorContainer,
        "onErrorContainer" to onErrorContainer,
        "background" to background,
        "onBackground" to onBackground,
        "surface" to surface,
        "onSurface" to onSurface,
        "surfaceVariant" to surfaceVariant,
        "onSurfaceVariant" to onSurfaceVariant,
        "surfaceContainer" to surfaceContainer,
        "surfaceContainerHigh" to surfaceContainerHigh,
        "surfaceContainerHighest" to surfaceContainerHighest,
        "surfaceContainerLow" to surfaceContainerLow,
        "surfaceContainerLowest" to surfaceContainerLowest,
        "outline" to outline,
        "outlineVariant" to outlineVariant,
        "inverseSurface" to inverseSurface,
        "inverseOnSurface" to inverseOnSurface,
        "inversePrimary" to inversePrimary,
        "scrim" to scrim,
    )
    return pairs.firstOrNull { (_, tokenColor) -> tokenColor.value == color.value }?.first
}

@Composable
private fun colorProperty(name: String, color: Color): ComponentStyleProperty {
    val scheme = MaterialTheme.colorScheme
    val token = scheme.tokenNameFor(color)
    val value = if (token != null) {
        "$token (${formatColorHex(color)})"
    } else {
        formatColorHex(color)
    }
    return ComponentStyleProperty(name, value)
}

@Composable
private fun plainProperty(name: String, value: String): ComponentStyleProperty =
    ComponentStyleProperty(name, value)

@Composable
fun extractCardColorsSpec(
    label: String,
    colors: CardColors,
    defaultsSource: String = "CardDefaults.cardColors()",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Card",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("containerColor", colors.containerColor),
        colorProperty("contentColor", colors.contentColor),
        colorProperty("disabledContainerColor", colors.disabledContainerColor),
        colorProperty("disabledContentColor", colors.disabledContentColor),
    ),
)

@Composable
fun extractSurfaceSpec(
    label: String,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    defaultsSource: String = "Surface defaults (theme surface / onSurface)",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Surface",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("color", color),
        colorProperty("contentColor", contentColor),
        plainProperty("tonalElevation", "${tonalElevation.value} dp"),
        plainProperty("shadowElevation", "${shadowElevation.value} dp"),
    ),
)

@Composable
fun extractButtonColorsSpec(
    label: String,
    colors: ButtonColors,
    defaultsSource: String,
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Button",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("containerColor", colors.containerColor),
        colorProperty("contentColor", colors.contentColor),
        colorProperty("disabledContainerColor", colors.disabledContainerColor),
        colorProperty("disabledContentColor", colors.disabledContentColor),
    ),
)

@Composable
fun extractFabSpec(
    label: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    elevation: Dp = 6.dp,
    defaultsSource: String = "FAB theme primaryContainer / onPrimaryContainer",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "FloatingActionButton",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("containerColor", containerColor),
        colorProperty("contentColor", contentColor),
        plainProperty("elevation", "${elevation.value} dp"),
    ),
)

@Composable
fun extractIconButtonColorsSpec(
    label: String,
    colors: IconButtonColors,
    defaultsSource: String,
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "IconButton",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("containerColor", colors.containerColor),
        colorProperty("contentColor", colors.contentColor),
        colorProperty("disabledContainerColor", colors.disabledContainerColor),
        colorProperty("disabledContentColor", colors.disabledContentColor),
    ),
)

@Composable
fun extractChipStyleSpec(
    label: String,
    defaultsSource: String,
    vararg resolvedColors: Pair<String, Color>,
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Chip",
    label = label,
    defaultsSource = defaultsSource,
    properties = resolvedColors.map { (name, color) -> colorProperty(name, color) },
)

@Composable
fun extractTextFieldColorsSpec(
    label: String,
    colors: TextFieldColors,
    defaultsSource: String,
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "TextField",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("focusedTextColor", colors.focusedTextColor),
        colorProperty("unfocusedTextColor", colors.unfocusedTextColor),
        colorProperty("disabledTextColor", colors.disabledTextColor),
        colorProperty("focusedContainerColor", colors.focusedContainerColor),
        colorProperty("unfocusedContainerColor", colors.unfocusedContainerColor),
        colorProperty("focusedIndicatorColor", colors.focusedIndicatorColor),
        colorProperty("unfocusedIndicatorColor", colors.unfocusedIndicatorColor),
        colorProperty("cursorColor", colors.cursorColor),
    ),
)

@Composable
fun extractCheckboxColorsSpec(
    label: String,
    colors: CheckboxColors = CheckboxDefaults.colors(),
    defaultsSource: String = "CheckboxDefaults.colors()",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Checkbox",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("checkedCheckmarkColor", colors.checkedCheckmarkColor),
        colorProperty("uncheckedCheckmarkColor", colors.uncheckedCheckmarkColor),
        colorProperty("checkedBoxColor", colors.checkedBoxColor),
        colorProperty("uncheckedBoxColor", colors.uncheckedBoxColor),
        colorProperty("disabledCheckedBoxColor", colors.disabledCheckedBoxColor),
        colorProperty("disabledUncheckedBoxColor", colors.disabledUncheckedBoxColor),
    ),
)

@Composable
fun extractSwitchColorsSpec(
    label: String,
    colors: SwitchColors = SwitchDefaults.colors(),
    defaultsSource: String = "SwitchDefaults.colors()",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Switch",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("checkedThumbColor", colors.checkedThumbColor),
        colorProperty("checkedTrackColor", colors.checkedTrackColor),
        colorProperty("uncheckedThumbColor", colors.uncheckedThumbColor),
        colorProperty("uncheckedTrackColor", colors.uncheckedTrackColor),
        colorProperty("disabledCheckedThumbColor", colors.disabledCheckedThumbColor),
        colorProperty("disabledUncheckedThumbColor", colors.disabledUncheckedThumbColor),
    ),
)

@Composable
fun extractRadioButtonColorsSpec(
    label: String,
    colors: RadioButtonColors = RadioButtonDefaults.colors(),
    defaultsSource: String = "RadioButtonDefaults.colors()",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "RadioButton",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("selectedColor", colors.selectedColor),
        colorProperty("unselectedColor", colors.unselectedColor),
        colorProperty("disabledSelectedColor", colors.disabledSelectedColor),
        colorProperty("disabledUnselectedColor", colors.disabledUnselectedColor),
    ),
)

@Composable
fun extractSliderColorsSpec(
    label: String,
    thumbColor: Color,
    activeTrackColor: Color,
    inactiveTrackColor: Color,
    activeTickColor: Color = activeTrackColor,
    inactiveTickColor: Color = inactiveTrackColor,
    enabled: Boolean = true,
    defaultsSource: String = "SliderDefaults.colors() resolved",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Slider",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        plainProperty("enabled", enabled.toString()),
        colorProperty("thumbColor", thumbColor),
        colorProperty("activeTrackColor", activeTrackColor),
        colorProperty("inactiveTrackColor", inactiveTrackColor),
        colorProperty("activeTickColor", activeTickColor),
        colorProperty("inactiveTickColor", inactiveTickColor),
    ),
)

@Composable
fun extractSliderDefaultsSpec(
    label: String,
    enabled: Boolean = true,
): ComponentStyleSpec {
    val scheme = MaterialTheme.colorScheme
    return extractSliderColorsSpec(
        label = label,
        thumbColor = scheme.primary,
        activeTrackColor = scheme.primary,
        inactiveTrackColor = scheme.surfaceVariant,
        activeTickColor = scheme.onPrimary,
        inactiveTickColor = scheme.onSurfaceVariant,
        enabled = enabled,
        defaultsSource = "SliderDefaults.colors()",
    )
}

@Composable
fun extractLinearProgressSpec(
    label: String,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    strokeCap: StrokeCap = StrokeCap.Butt,
    defaultsSource: String = "ProgressIndicatorDefaults (primary / surfaceVariant)",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "LinearProgressIndicator",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("color", color),
        colorProperty("trackColor", trackColor),
        plainProperty("strokeCap", strokeCap.toString()),
    ),
)

@Composable
fun extractCircularProgressSpec(
    label: String,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    strokeWidth: Dp = 4.dp,
    strokeCap: StrokeCap = StrokeCap.Butt,
    defaultsSource: String = "ProgressIndicatorDefaults (primary / surfaceVariant)",
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "CircularProgressIndicator",
    label = label,
    defaultsSource = defaultsSource,
    properties = listOf(
        colorProperty("color", color),
        colorProperty("trackColor", trackColor),
        plainProperty("strokeWidth", "${strokeWidth.value} dp"),
        plainProperty("strokeCap", strokeCap.toString()),
    ),
)

@Composable
fun extractColorSchemeTokenSpec(label: String, color: Color): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "ColorScheme",
    label = label,
    defaultsSource = "MaterialTheme.colorScheme.$label",
    properties = listOf(
        colorProperty("color", color),
    ),
)

@Composable
fun extractTypographySpec(label: String, style: TextStyle): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Typography",
    label = label,
    defaultsSource = "MaterialTheme.typography.$label",
    properties = listOf(
        plainProperty("fontSize", "${style.fontSize.value} sp"),
        plainProperty("fontWeight", style.fontWeight?.weight?.toString() ?: "default"),
        plainProperty("lineHeight", "${style.lineHeight.value} sp"),
        plainProperty("letterSpacing", "${style.letterSpacing.value} sp"),
        colorProperty("color (default onSurface)", MaterialTheme.colorScheme.onSurface),
    ),
)

@Composable
fun extractNavigationBarSpec(
    label: String = "NavigationBar",
    defaultsSource: String = "NavigationBarDefaults.containerColor",
): ComponentStyleSpec {
    val scheme = MaterialTheme.colorScheme
    return ComponentStyleSpec(
        componentType = "NavigationBar",
        label = label,
        defaultsSource = defaultsSource,
        properties = listOf(
            colorProperty("containerColor", NavigationBarDefaults.containerColor),
            colorProperty("contentColor", scheme.onSurface),
        ),
    )
}

@Composable
fun extractCustomLoaderSpec(
    label: String,
    dotColor: Color,
    note: String,
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Custom loader",
    label = label,
    defaultsSource = note,
    properties = listOf(
        colorProperty("dotColor", dotColor),
    ),
)

@Composable
fun InspectableComponent(
    spec: @Composable () -> ComponentStyleSpec,
    onInspect: (ComponentStyleSpec) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = false,
    content: @Composable () -> Unit,
) {
    val resolvedSpec = spec()
    Box(
        modifier = modifier,
    ) {
        content()

        Text(modifier = Modifier.then(
            if (interactive) {
                Modifier.pointerInput(resolvedSpec) {
                    detectTapGestures(onLongPress = { onInspect(resolvedSpec) })
                }
            } else {
                Modifier.clickable { onInspect(resolvedSpec) }
            }
        ).align(Alignment.TopEnd), text="[Clickable]", color = Color.Red )
    }
}

@Composable
fun ComponentStyleInspectorDialog(
    spec: ComponentStyleSpec?,
    onDismiss: () -> Unit,
) {
    if (spec == null) return
    val clipboard = LocalClipboardManager.current
    val copyText = spec.toClipboardText()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(spec.componentType)
                Text(spec.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "Select text or tap Copy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    spec.defaultsSource?.let { source ->
                        Text(
                            "Defaults: $source",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    spec.properties.forEach { property ->
                        Text(
                            "${property.name} = ${property.value}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    clipboard.setText(AnnotatedString(copyText))
                },
            ) {
                Text("Copy")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        },
    )
}
