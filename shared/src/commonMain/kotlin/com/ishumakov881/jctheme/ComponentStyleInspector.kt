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
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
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
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toArgb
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
import androidx.compose.ui.text.font.FontFamily

data class ComponentStyleProperty(
    val name: String,
    val value: String,
)

data class ComponentStyleSpec(
    val componentType: String,
    val label: String,
    val properties: List<ComponentStyleProperty>,
    val defaultsSource: String? = null,
    val codeSnippet: String? = null,
)

fun ComponentStyleSpec.resolvedCodeSnippet(): String =
    codeSnippet?.trim() ?: inferCodeSnippet(componentType, label, defaultsSource, properties)

fun ComponentStyleSpec.toClipboardText(): String = buildString {
    appendLine("$componentType — $label")
    defaultsSource?.let { appendLine("Defaults: $it") }
    appendLine()
    properties.forEach { property ->
        appendLine("${property.name} = ${property.value}")
    }
    val snippet = resolvedCodeSnippet()
    if (snippet.isNotBlank()) {
        appendLine()
        appendLine("Code example:")
        appendLine(snippet)
    }
}.trimEnd()

private fun propertyValue(properties: List<ComponentStyleProperty>, name: String): String? =
    properties.firstOrNull { it.name == name }?.value

private fun inferCodeSnippet(
    componentType: String,
    label: String,
    defaultsSource: String?,
    properties: List<ComponentStyleProperty>,
): String {
    val defaultsExpr = defaultsSource
        ?.substringBefore(" ·")
        ?.substringBefore(" —")
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

    return when (componentType) {
        "ColorScheme" -> """
            val scheme = MaterialTheme.colorScheme
            
            Surface(color = scheme.$label) {
                Text(
                    text = "Content",
                    color = scheme.onSurface,
                )
            }
        """.trimIndent()

        "Typography" -> """
            Text(
                text = "Sample text",
                style = MaterialTheme.typography.$label,
                color = MaterialTheme.colorScheme.onSurface,
            )
        """.trimIndent()

        "Shape" -> """
            Surface(
                shape = MaterialTheme.shapes.$label,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Text("Content", modifier = Modifier.padding(16.dp))
            }
        """.trimIndent()

        "Elevation" -> {
            val shadow = propertyValue(properties, "shadowElevation")?.substringBefore(" ") ?: "0"
            val tonal = propertyValue(properties, "tonalElevation")?.substringBefore(" ") ?: shadow
            """
            Surface(
                shape = MaterialTheme.shapes.medium,
                shadowElevation = ${shadow}.dp,
                tonalElevation = ${tonal}.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Text("Elevated surface", modifier = Modifier.padding(16.dp))
            }
            """.trimIndent()
        }

        "Card elevation" -> {
            val composable = when {
                label.contains("Elevated", ignoreCase = true) -> "ElevatedCard"
                label.contains("Outlined", ignoreCase = true) -> "OutlinedCard"
                else -> "Card"
            }
            val elevationExpr = when {
                label.contains("Elevated", ignoreCase = true) ->
                    "CardDefaults.elevatedCardElevation()"
                label.contains("Outlined", ignoreCase = true) ->
                    "CardDefaults.outlinedCardElevation()"
                else -> "CardDefaults.cardElevation()"
            }
            """
            $composable(
                modifier = Modifier.fillMaxWidth(),
                elevation = $elevationExpr,
            ) {
                Text("Card content", modifier = Modifier.padding(16.dp))
            }
            """.trimIndent()
        }

        "Card" -> {
            val composable = when {
                label.contains("Elevated", ignoreCase = true) -> "ElevatedCard"
                label.contains("Outlined", ignoreCase = true) -> "OutlinedCard"
                else -> "Card"
            }
            val colorsExpr = when {
                label.contains("Elevated", ignoreCase = true) -> "CardDefaults.elevatedCardColors()"
                label.contains("Outlined", ignoreCase = true) -> "CardDefaults.outlinedCardColors()"
                else -> defaultsExpr ?: "CardDefaults.cardColors()"
            }
            """
            $composable(
                colors = $colorsExpr,
            ) {
                Text("Card content", modifier = Modifier.padding(16.dp))
            }
            """.trimIndent()
        }

        "Button" -> {
            val colorsExpr = defaultsExpr ?: "ButtonDefaults.buttonColors()"
            val composable = when {
                label.contains("FilledTonal", ignoreCase = true) || label.contains("Tonal", ignoreCase = true) ->
                    "FilledTonalButton"
                label.equals("Outlined", ignoreCase = true) -> "OutlinedButton"
                label.equals("Text", ignoreCase = true) -> "TextButton"
                label.equals("Elevated", ignoreCase = true) -> "ElevatedButton"
                else -> "Button"
            }
            """
            $composable(
                onClick = { },
                colors = $colorsExpr,
            ) {
                Text("$label")
            }
            """.trimIndent()
        }

        "Surface" -> {
            val tonal = propertyValue(properties, "tonalElevation")?.substringBefore(" ") ?: "0"
            val shadow = propertyValue(properties, "shadowElevation")?.substringBefore(" ") ?: "0"
            """
            Surface(
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = ${tonal}.dp,
                shadowElevation = ${shadow}.dp,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("$label", modifier = Modifier.padding(16.dp))
            }
            """.trimIndent()
        }

        "FloatingActionButton" -> """
            FloatingActionButton(
                onClick = { },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        """.trimIndent()

        "IconButton" -> {
            val colorsExpr = defaultsExpr ?: "IconButtonDefaults.iconButtonColors()"
            """
            IconButton(
                onClick = { },
                colors = $colorsExpr,
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null)
            }
            """.trimIndent()
        }

        "Chip" -> """
            AssistChip(
                onClick = { },
                label = { Text("$label") },
                colors = AssistChipDefaults.assistChipColors(),
            )
        """.trimIndent()

        "TextField" -> {
            val colorsExpr = defaultsExpr ?: "TextFieldDefaults.colors()"
            """
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("$label") },
                colors = $colorsExpr,
            )
            """.trimIndent()
        }

        "Checkbox" -> """
            Checkbox(
                checked = checked,
                onCheckedChange = { checked = it },
                colors = CheckboxDefaults.colors(),
            )
        """.trimIndent()

        "Switch" -> """
            Switch(
                checked = enabled,
                onCheckedChange = { enabled = it },
                colors = SwitchDefaults.colors(),
            )
        """.trimIndent()

        "RadioButton" -> """
            RadioButton(
                selected = selected,
                onClick = { selected = true },
                colors = RadioButtonDefaults.colors(),
            )
        """.trimIndent()

        "Slider" -> """
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                colors = SliderDefaults.colors(),
            )
        """.trimIndent()

        "LinearProgressIndicator" -> """
            LinearProgressIndicator(
                progress = { progress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        """.trimIndent()

        "CircularProgressIndicator" -> """
            CircularProgressIndicator(
                progress = { progress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        """.trimIndent()

        "NavigationBar" -> """
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Home") },
                )
            }
        """.trimIndent()

        "Interaction state", "Theme lab" -> defaultsExpr ?: "// $label"

        else -> defaultsExpr?.let { "// $it\n// $label" } ?: "// $componentType — $label"
    }
}

fun formatColorHex(color: Color): String {
    if (color.isUnspecified) return "Unspecified"
    val argb = color.toArgb().toUInt() and 0xFFFFFFFFu
    return "#${argb.toString(16).padStart(8, '0').uppercase()}"
}

private fun colorsEqual(a: Color, b: Color): Boolean =
    a.isSpecified && b.isSpecified && a.toArgb() == b.toArgb()

fun ColorScheme.tokenNameFor(color: Color): String? {
    if (color.isUnspecified) return null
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
    return pairs.firstOrNull { (_, tokenColor) -> colorsEqual(tokenColor, color) }?.first
}

fun ColorScheme.colorForTokenLabel(label: String): Color = when (label) {
    "primary" -> primary
    "onPrimary" -> onPrimary
    "primaryContainer" -> primaryContainer
    "onPrimaryContainer" -> onPrimaryContainer
    "secondary" -> secondary
    "onSecondary" -> onSecondary
    "secondaryContainer" -> secondaryContainer
    "onSecondaryContainer" -> onSecondaryContainer
    "tertiary" -> tertiary
    "onTertiary" -> onTertiary
    "tertiaryContainer" -> tertiaryContainer
    "onTertiaryContainer" -> onTertiaryContainer
    "error" -> error
    "onError" -> onError
    "errorContainer" -> errorContainer
    "onErrorContainer" -> onErrorContainer
    "background" -> background
    "onBackground" -> onBackground
    "surface" -> surface
    "onSurface" -> onSurface
    "surfaceVariant" -> surfaceVariant
    "onSurfaceVariant" -> onSurfaceVariant
    "surfaceContainer" -> surfaceContainer
    "surfaceContainerHigh" -> surfaceContainerHigh
    "surfaceContainerHighest" -> surfaceContainerHighest
    "surfaceContainerLow" -> surfaceContainerLow
    "surfaceContainerLowest" -> surfaceContainerLowest
    "outline" -> outline
    "outlineVariant" -> outlineVariant
    "inverseSurface" -> inverseSurface
    "inverseOnSurface" -> inverseOnSurface
    "inversePrimary" -> inversePrimary
    "scrim" -> scrim
    else -> surface
}

/** Все семантические токены Material3 [ColorScheme] для первой вкладки. */
object ColorSchemeTokenCatalog {
    val allLabels: List<String> = listOf(
        "primary",
        "onPrimary",
        "primaryContainer",
        "onPrimaryContainer",
        "secondary",
        "onSecondary",
        "secondaryContainer",
        "onSecondaryContainer",
        "tertiary",
        "onTertiary",
        "tertiaryContainer",
        "onTertiaryContainer",
        "error",
        "onError",
        "errorContainer",
        "onErrorContainer",
        "background",
        "onBackground",
        "surface",
        "onSurface",
        "surfaceVariant",
        "onSurfaceVariant",
        "surfaceContainerLowest",
        "surfaceContainerLow",
        "surfaceContainer",
        "surfaceContainerHigh",
        "surfaceContainerHighest",
        "outline",
        "outlineVariant",
        "inverseSurface",
        "inverseOnSurface",
        "inversePrimary",
        "scrim",
    )

    fun material3UsageHints(token: String): List<String> = when (token) {
        "primary" -> listOf(
            "Button (Filled) — containerColor",
            "Slider / RangeSlider — thumbColor, activeTrackColor",
            "LinearProgressIndicator / CircularProgressIndicator — color",
            "Checkbox (checked) — checkmark, box",
            "Switch (checked) — track",
            "RadioButton (selected) — selectedColor",
            "TabRow — indicator",
            "NavigationBar — selected icon tint",
            "TextField / OutlinedTextField — cursorColor",
            "Badge — containerColor (default)",
        )
        "onPrimary" -> listOf(
            "Button (Filled) — contentColor (текст, иконка)",
            "Slider — activeTickColor (при steps)",
            "ProgressIndicator — контент поверх primary (редко)",
            "Badge — contentColor на primary фоне",
        )
        "primaryContainer" -> listOf(
            "FloatingActionButton — containerColor (по умолчанию)",
            "Button (FilledTonal) — containerColor",
            "AssistChip / ElevatedAssistChip — containerColor",
            "TopAppBar (часто) — containerColor",
        )
        "onPrimaryContainer" -> listOf(
            "FloatingActionButton — contentColor",
            "Button (FilledTonal) — contentColor",
            "AssistChip — labelColor, leading/trailing icon",
            "TopAppBar — titleContentColor, actionIconContentColor",
        )
        "secondary" -> listOf(
            "Button (Outlined) — contentColor, border (через outline)",
            "FilterChip (selected) — иногда secondary роли",
            "SegmentedButton — selected label/icon",
        )
        "onSecondary" -> listOf(
            "Button (Outlined) — contentColor",
            "Контент на secondary-акцентных поверхностях",
        )
        "secondaryContainer" -> listOf(
            "FilterChip / InputChip (selected) — containerColor",
            "SuggestionChip (selected) — containerColor",
            "SegmentedButton (active segment) — containerColor",
        )
        "onSecondaryContainer" -> listOf(
            "FilterChip / InputChip (selected) — labelColor, иконки",
            "SegmentedButton (active) — contentColor",
        )
        "tertiary" -> listOf(
            "Декоративные акценты, реже основные CTA",
            "Icon tint в tertiary-контексте (badges, chips)",
        )
        "onTertiary" -> listOf(
            "Текст и иконки на tertiary-фоне",
        )
        "tertiaryContainer" -> listOf(
            "Tonal surfaces с tertiary-оттенком",
            "Elevated tonal chips / вторичные плашки",
        )
        "onTertiaryContainer" -> listOf(
            "Контент на tertiaryContainer",
        )
        "error" -> listOf(
            "OutlinedTextField (error) — indicatorColor",
            "Checkbox / Switch — error state (если задано)",
            "Иконки ошибок, destructive TextButton",
            "Supporting text в error-состоянии",
        )
        "onError" -> listOf(
            "Текст/иконка на сплошном error-фоне",
            "Snackbar (error variant) — contentColor",
        )
        "errorContainer" -> listOf(
            "Alert / баннер ошибки — containerColor",
            "Snackbar (error) — containerColor",
            "Inline validation block — фон",
        )
        "onErrorContainer" -> listOf(
            "Alert / баннер ошибки — заголовок, body text",
            "Snackbar (error) — message color",
        )
        "background" -> listOf(
            "Корень приложения / legacy window background",
            "Scaffold (если не переопределён surface)",
        )
        "onBackground" -> listOf(
            "Текст на background (legacy, часто = onSurface)",
        )
        "surface" -> listOf(
            "Surface — color (базовая плоскость)",
            "OutlinedCard — containerColor",
            "ElevatedCard — containerColor + elevation tint",
            "NavigationBar — containerColor (default)",
            "SearchBar — containerColor",
        )
        "onSurface" -> listOf(
            "Typography default — color текста",
            "Surface — contentColor",
            "ListItem — headline, supporting text",
            "NavigationBar — unselected icon tint",
            "IconButton — contentColor (default)",
        )
        "surfaceVariant" -> listOf(
            "Slider — inactiveTrackColor",
            "ProgressIndicator — trackColor",
            "FilledCard (disabled) — disabledContainerColor composite",
            "TextField — unfocusedContainerColor (filled variant)",
            "Switch (unchecked) — track",
        )
        "onSurfaceVariant" -> listOf(
            "Supporting / hint text (ListItem, Card)",
            "TextField — placeholder, label (unfocused)",
            "OutlinedTextField — supporting text",
            "Checkbox / Radio (unselected) — border, icon",
            "NavigationBar — secondary label tone",
        )
        "surfaceContainerLowest" -> listOf(
            "Фон экрана / canvas под всем контентом",
            "Scaffold background в expressive M3",
            "Нижний слой вложенности surfaceContainer*",
        )
        "surfaceContainerLow" -> listOf(
            "Секция / группа карточек — containerColor",
            "AssistChip / SuggestionChip — containerColor (default)",
            "InputChip (unselected) — containerColor",
        )
        "surfaceContainer" -> listOf(
            "Card (custom) — containerColor",
            "Стандартная карточка среднего уровня вложенности",
            "List groups на одном elevation-уровне",
        )
        "surfaceContainerHigh" -> listOf(
            "Elevated surfaces — приподнятые блоки",
            "AlertDialog — containerColor (часто)",
            "Menu / dropdown panel",
        )
        "surfaceContainerHighest" -> listOf(
            "Card (Filled) — containerColor (CardDefaults.cardColors)",
            "Верхний слой вложенности, акцентные блоки",
        )
        "outline" -> listOf(
            "OutlinedButton — border Color",
            "OutlinedTextField — unfocusedIndicatorColor",
            "OutlinedCard — border (через outlineVariant чаще)",
            "Divider (альтернатива)",
        )
        "outlineVariant" -> listOf(
            "OutlinedCard — border (OutlinedCardDefaults)",
            "TextField — disabledIndicatorColor",
            "Subtle borders, ColorSwatch border в showcase",
            "HorizontalDivider (subtle)",
        )
        "inverseSurface" -> listOf(
            "Snackbar — containerColor",
            "Tooltip / inverse surface blocks",
        )
        "inverseOnSurface" -> listOf(
            "Snackbar — contentColor (текст, action)",
        )
        "inversePrimary" -> listOf(
            "Snackbar action / link на inverseSurface",
        )
        "scrim" -> listOf(
            "ModalBottomSheet — scrim за sheet",
            "AlertDialog / Dialog — затемнение фона",
            "ModalDrawer — overlay",
            "SearchBar expanded — dimmed backdrop",
        )
        else -> emptyList()
    }
}

@Composable
fun colorProperty(
    name: String,
    color: Color,
    inheritedFromTheme: Boolean = false,
): ComponentStyleProperty {
    val scheme = MaterialTheme.colorScheme
    val token = scheme.tokenNameFor(color)
    val colorPart = if (token != null) {
        "$token (${formatColorHex(color)})"
    } else {
        formatColorHex(color)
    }
    val value = if (inheritedFromTheme) {
        "$colorPart ← theme default"
    } else {
        colorPart
    }
    return ComponentStyleProperty(name, value)
}

private fun Color.resolveWithFallback(fallback: Color): Color = takeOrElse { fallback }

@Composable
private fun CardColors.resolveForInspector(variant: CardColorVariant): CardColors {
    val baseline = when (variant) {
        CardColorVariant.Filled -> CardDefaults.cardColors()
        CardColorVariant.Elevated -> CardDefaults.elevatedCardColors()
        CardColorVariant.Outlined -> CardDefaults.outlinedCardColors()
    }
    return CardColors(
        containerColor = containerColor.resolveWithFallback(baseline.containerColor),
        contentColor = contentColor.resolveWithFallback(baseline.contentColor),
        disabledContainerColor = disabledContainerColor.resolveWithFallback(baseline.disabledContainerColor),
        disabledContentColor = disabledContentColor.resolveWithFallback(baseline.disabledContentColor),
    )
}

enum class CardColorVariant {
    Filled,
    Elevated,
    Outlined,
}

@Composable
fun plainProperty(name: String, value: String): ComponentStyleProperty =
    ComponentStyleProperty(name, value)

@Composable
fun extractCardColorsSpec(
    label: String,
    colors: CardColors,
    defaultsSource: String = "CardDefaults.cardColors()",
    variant: CardColorVariant = CardColorVariant.Filled,
): ComponentStyleSpec {
    val resolved = colors.resolveForInspector(variant)
    return ComponentStyleSpec(
        componentType = "Card",
        label = label,
        defaultsSource = "$defaultsSource · Color.Unspecified = resolved from theme",
        properties = listOf(
            colorProperty(
                "containerColor",
                resolved.containerColor,
                inheritedFromTheme = colors.containerColor.isUnspecified,
            ),
            colorProperty(
                "contentColor",
                resolved.contentColor,
                inheritedFromTheme = colors.contentColor.isUnspecified,
            ),
            colorProperty(
                "disabledContainerColor",
                resolved.disabledContainerColor,
                inheritedFromTheme = colors.disabledContainerColor.isUnspecified,
            ),
            colorProperty(
                "disabledContentColor",
                resolved.disabledContentColor,
                inheritedFromTheme = colors.disabledContentColor.isUnspecified,
            ),
        ),
    )
}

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
fun extractColorSchemeTokenSpec(label: String): ComponentStyleSpec {
    val scheme = MaterialTheme.colorScheme
    val color = scheme.colorForTokenLabel(label)
    val value = if (color.isUnspecified) {
        "$label = Unspecified (not set in ColorScheme)"
    } else {
        "$label (${formatColorHex(color)})"
    }
    val usageLines = ColorSchemeTokenCatalog.material3UsageHints(label)
    val properties = buildList {
        add(ComponentStyleProperty("color", value))
        if (usageLines.isNotEmpty()) {
            add(
                ComponentStyleProperty(
                    "Material3 usage",
                    usageLines.joinToString("\n") { "• $it" },
                ),
            )
        }
    }
    return ComponentStyleSpec(
        componentType = "ColorScheme",
        label = label,
        defaultsSource = "MaterialTheme.colorScheme.$label",
        properties = properties,
    )
}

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

/** M3 corner-family tokens from [MaterialTheme.shapes]. */
object ShapeTokenCatalog {
    val allLabels = listOf(
        "extraSmall",
        "small",
        "medium",
        "large",
        "extraLarge",
    )

    fun Shapes.shapeForLabel(label: String): Shape = when (label) {
        "extraSmall" -> extraSmall
        "small" -> small
        "medium" -> medium
        "large" -> large
        "extraLarge" -> extraLarge
        else -> medium
    }

    fun material3UsageHints(token: String): List<String> = when (token) {
        "extraSmall" -> listOf(
            "TextField / OutlinedTextField — shape",
            "FilterChip, InputChip — shape",
            "Menu item, tooltip — мелкие контейнеры",
        )
        "small" -> listOf(
            "Button — shape (default)",
            "SuggestionChip — shape",
            "Badge, small Surface blocks",
        )
        "medium" -> listOf(
            "Card (Filled / Elevated / Outlined) — shape",
            "AlertDialog — shape",
            "SearchBar — shape",
            "NavigationBar segments",
        )
        "large" -> listOf(
            "FloatingActionButton — shape",
            "Extended FAB — shape",
            "Large cards, modal sheets (часто)",
        )
        "extraLarge" -> listOf(
            "BottomSheet (top corners) — large/extraLarge family",
            "Full-width dialog, hero cards",
        )
        else -> emptyList()
    }
}

/** Material3 elevation token steps (ElevationTokens Level0…Level5). */
object MaterialElevationCatalog {
    data class Level(val label: String, val dp: Dp, val hint: String)

    val levels = listOf(
        Level("Level 0", 0.dp, "Filled Card, flat Surface, page background"),
        Level("Level 1", 1.dp, "Elevated Card (rest), SearchBar, AssistChip"),
        Level("Level 2", 3.dp, "FAB (rest), Card hover, FilterChip hover"),
        Level("Level 3", 6.dp, "FAB pressed/focus, ElevatedCard dragged"),
        Level("Level 4", 8.dp, "Large FAB, Dialog elevation family"),
        Level("Level 5", 12.dp, "Top app bar scrolled / highest emphasis"),
    )
}

private fun describeCornerSize(corner: CornerSize): String = corner.toString()

fun describeShapeGeometry(shape: Shape): String {
    if (shape !is RoundedCornerShape) return shape::class.simpleName ?: "Shape"
    return listOf(
        "topStart=${describeCornerSize(shape.topStart)}",
        "topEnd=${describeCornerSize(shape.topEnd)}",
        "bottomEnd=${describeCornerSize(shape.bottomEnd)}",
        "bottomStart=${describeCornerSize(shape.bottomStart)}",
    ).joinToString(", ")
}

@Composable
fun extractShapeTokenSpec(label: String, shape: Shape): ComponentStyleSpec {
    val usageLines = ShapeTokenCatalog.material3UsageHints(label)
    val properties = buildList {
        add(plainProperty("corners", describeShapeGeometry(shape)))
        if (usageLines.isNotEmpty()) {
            add(
                ComponentStyleProperty(
                    "Material3 usage",
                    usageLines.joinToString("\n") { "• $it" },
                ),
            )
        }
    }
    return ComponentStyleSpec(
        componentType = "Shape",
        label = label,
        defaultsSource = "MaterialTheme.shapes.$label",
        properties = properties,
    )
}

@Composable
fun extractElevationSpec(
    label: String,
    shadowElevation: Dp,
    tonalElevation: Dp,
    shapeLabel: String = "medium",
    defaultsSource: String = "Surface shadowElevation / tonalElevation",
    extraHints: List<String> = emptyList(),
): ComponentStyleSpec {
    val scheme = MaterialTheme.colorScheme
    val hints = buildList {
        add("shadowElevation — тень под компонентом")
        add("tonalElevation — primary-tint overlay поверх surface (без тени, если shadow=0)")
        addAll(extraHints)
    }
    return ComponentStyleSpec(
        componentType = "Elevation",
        label = label,
        defaultsSource = defaultsSource,
        properties = buildList {
            add(plainProperty("shadowElevation", "${shadowElevation.value} dp"))
            add(plainProperty("tonalElevation", "${tonalElevation.value} dp"))
            add(plainProperty("shape", "MaterialTheme.shapes.$shapeLabel"))
            add(colorProperty("base color (surface)", scheme.surface))
            add(
                ComponentStyleProperty(
                    "Notes",
                    hints.joinToString("\n") { "• $it" },
                ),
            )
        },
    )
}

@Composable
fun extractCardElevationSpec(
    label: String,
    variant: CardColorVariant,
    defaultElevation: Dp,
    shapeLabel: String = "medium",
): ComponentStyleSpec {
    val defaultsSource = when (variant) {
        CardColorVariant.Filled -> "CardDefaults.cardElevation() — Level 0 at rest"
        CardColorVariant.Elevated -> "CardDefaults.elevatedCardElevation() — Level 1 at rest"
        CardColorVariant.Outlined -> "CardDefaults.outlinedCardElevation() — Level 0, border from outlineVariant"
    }
    val shape = with(ShapeTokenCatalog) { MaterialTheme.shapes.shapeForLabel(shapeLabel) }
    val variantHint = when (variant) {
        CardColorVariant.Filled -> "FilledCard — surfaceContainerHighest, без тени в rest"
        CardColorVariant.Elevated -> "ElevatedCard — surfaceContainerLow + shadow + tonal tint"
        CardColorVariant.Outlined -> "OutlinedCard — surface + outlineVariant border"
    }
    return ComponentStyleSpec(
        componentType = "Card elevation",
        label = label,
        defaultsSource = defaultsSource,
        properties = listOf(
            plainProperty("defaultElevation", "${defaultElevation.value} dp"),
            plainProperty("shape", "MaterialTheme.shapes.$shapeLabel"),
            plainProperty("shape geometry", describeShapeGeometry(shape)),
            plainProperty("variant", variantHint),
        ),
    )
}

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
fun extractInteractionStateSpec(
    component: String,
    stateLabel: String,
    behaviorNotes: List<String>,
    codeSnippet: String,
    extraProperties: List<ComponentStyleProperty> = emptyList(),
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Interaction state",
    label = "$component · $stateLabel",
    defaultsSource = "Material3 — enabled / disabled / error / selected semantics",
    properties = buildList {
        add(plainProperty("component", component))
        add(plainProperty("state", stateLabel))
        if (behaviorNotes.isNotEmpty()) {
            add(
                ComponentStyleProperty(
                    "behavior",
                    behaviorNotes.joinToString("\n") { "• $it" },
                ),
            )
        }
        addAll(extraProperties)
    },
    codeSnippet = codeSnippet,
)

@Composable
fun extractThemeLabSpec(
    label: String,
    description: String,
    codeSnippet: String,
    properties: List<ComponentStyleProperty> = emptyList(),
): ComponentStyleSpec = ComponentStyleSpec(
    componentType = "Theme lab",
    label = label,
    defaultsSource = description,
    properties = properties,
    codeSnippet = codeSnippet,
)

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
        ).align(Alignment.TopEnd), text="[*]", color = Color.Red )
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
    val codeSnippet = spec.resolvedCodeSnippet()
    val scheme = MaterialTheme.colorScheme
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
                    if (codeSnippet.isNotBlank()) {
                        Text(
                            "Code example",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = scheme.surfaceContainerHigh,
                        ) {
                            Text(
                                codeSnippet,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = scheme.onSurface,
                            )
                        }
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
