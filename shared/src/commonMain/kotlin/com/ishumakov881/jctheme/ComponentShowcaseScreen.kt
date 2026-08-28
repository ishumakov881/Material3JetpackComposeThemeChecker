package com.ishumakov881.jctheme

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class ColorToken(val label: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComponentShowcaseScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }
    var inspectedSpec by remember { mutableStateOf<ComponentStyleSpec?>(null) }
    val onInspect: (ComponentStyleSpec) -> Unit = { inspectedSpec = it }
    var checked by remember { mutableStateOf(true) }
    var switched by remember { mutableStateOf(true) }
    var selectedOption by remember { mutableStateOf("A") }
    var sliderValue by remember { mutableFloatStateOf(0.4f) }
    var progress by remember { mutableFloatStateOf(0.65f) }
    var rangeValues by remember { mutableStateOf(0.25f..0.75f) }
    var sliderStepsValue by remember { mutableFloatStateOf(0.5f) }
    var filterSelected by remember { mutableStateOf(true) }
    var inputChipSelected by remember { mutableStateOf(false) }
    var navIndex by remember { mutableIntStateOf(0) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var segmentedIndex by remember { mutableIntStateOf(0) }
    var textFieldValue by remember { mutableStateOf("Sample text") }
    var outlinedValue by remember { mutableStateOf("Outlined field") }
    var searchQuery by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarMessage = "Snackbar — theme applied"

    val colorTokens = remember {
        listOf(
            ColorToken("primary", Color.Unspecified),
            ColorToken("onPrimary", Color.Unspecified),
            ColorToken("primaryContainer", Color.Unspecified),
            ColorToken("onPrimaryContainer", Color.Unspecified),
            ColorToken("secondary", Color.Unspecified),
            ColorToken("onSecondary", Color.Unspecified),
            ColorToken("secondaryContainer", Color.Unspecified),
            ColorToken("onSecondaryContainer", Color.Unspecified),
            ColorToken("tertiary", Color.Unspecified),
            ColorToken("onTertiary", Color.Unspecified),
            ColorToken("tertiaryContainer", Color.Unspecified),
            ColorToken("onTertiaryContainer", Color.Unspecified),
            ColorToken("error", Color.Unspecified),
            ColorToken("onError", Color.Unspecified),
            ColorToken("errorContainer", Color.Unspecified),
            ColorToken("onErrorContainer", Color.Unspecified),
            ColorToken("background", Color.Unspecified),
            ColorToken("onBackground", Color.Unspecified),
            ColorToken("surface", Color.Unspecified),
            ColorToken("onSurface", Color.Unspecified),
            ColorToken("surfaceVariant", Color.Unspecified),
            ColorToken("onSurfaceVariant", Color.Unspecified),
            ColorToken("outline", Color.Unspecified),
            ColorToken("outlineVariant", Color.Unspecified),
            ColorToken("inverseSurface", Color.Unspecified),
            ColorToken("inverseOnSurface", Color.Unspecified),
            ColorToken("inversePrimary", Color.Unspecified),
        )
    }

    val resolvedColors = MaterialTheme.colorScheme.let { scheme ->
        colorTokens.map { token ->
            token.copy(
                color = when (token.label) {
                    "primary" -> scheme.primary
                    "onPrimary" -> scheme.onPrimary
                    "primaryContainer" -> scheme.primaryContainer
                    "onPrimaryContainer" -> scheme.onPrimaryContainer
                    "secondary" -> scheme.secondary
                    "onSecondary" -> scheme.onSecondary
                    "secondaryContainer" -> scheme.secondaryContainer
                    "onSecondaryContainer" -> scheme.onSecondaryContainer
                    "tertiary" -> scheme.tertiary
                    "onTertiary" -> scheme.onTertiary
                    "tertiaryContainer" -> scheme.tertiaryContainer
                    "onTertiaryContainer" -> scheme.onTertiaryContainer
                    "error" -> scheme.error
                    "onError" -> scheme.onError
                    "errorContainer" -> scheme.errorContainer
                    "onErrorContainer" -> scheme.onErrorContainer
                    "background" -> scheme.background
                    "onBackground" -> scheme.onBackground
                    "surface" -> scheme.surface
                    "onSurface" -> scheme.onSurface
                    "surfaceVariant" -> scheme.surfaceVariant
                    "onSurfaceVariant" -> scheme.onSurfaceVariant
                    "outline" -> scheme.outline
                    "outlineVariant" -> scheme.outlineVariant
                    "inverseSurface" -> scheme.inverseSurface
                    "inverseOnSurface" -> scheme.inverseOnSurface
                    "inversePrimary" -> scheme.inversePrimary
                    else -> scheme.surface
                },
            )
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "Tap static UI or long-press interactive controls to inspect Material defaults (containerColor, contentColor, …).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            ShowcaseSection("ColorScheme tokens") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    resolvedColors.forEach { token ->
                        InspectableComponent(
                            spec = { extractColorSchemeTokenSpec(token.label) },
                            onInspect = onInspect,
                        ) {
                            ColorSwatch(label = token.label, color = token.color)
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Typography") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    InspectableComponent(
                        spec = { extractTypographySpec("displayLarge", MaterialTheme.typography.displayLarge) },
                        onInspect = onInspect,
                    ) { Text("displayLarge", style = MaterialTheme.typography.displayLarge) }
                    InspectableComponent(
                        spec = { extractTypographySpec("headlineMedium", MaterialTheme.typography.headlineMedium) },
                        onInspect = onInspect,
                    ) { Text("headlineMedium", style = MaterialTheme.typography.headlineMedium) }
                    InspectableComponent(
                        spec = { extractTypographySpec("titleLarge", MaterialTheme.typography.titleLarge) },
                        onInspect = onInspect,
                    ) { Text("titleLarge", style = MaterialTheme.typography.titleLarge) }
                    InspectableComponent(
                        spec = { extractTypographySpec("bodyLarge", MaterialTheme.typography.bodyLarge) },
                        onInspect = onInspect,
                    ) { Text("bodyLarge", style = MaterialTheme.typography.bodyLarge) }
                    InspectableComponent(
                        spec = { extractTypographySpec("labelMedium", MaterialTheme.typography.labelMedium) },
                        onInspect = onInspect,
                    ) { Text("labelMedium", style = MaterialTheme.typography.labelMedium) }
                }
            }
        }

        item {
            ShowcaseSection("Buttons") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InspectableComponent(
                        spec = { extractButtonColorsSpec("Filled", ButtonDefaults.buttonColors(), "ButtonDefaults.buttonColors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) { Button(onClick = {}) { Text("Filled") } }
                    InspectableComponent(
                        spec = { extractButtonColorsSpec("FilledTonal", ButtonDefaults.filledTonalButtonColors(), "ButtonDefaults.filledTonalButtonColors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) { FilledTonalButton(onClick = {}) { Text("Tonal") } }
                    InspectableComponent(
                        spec = { extractButtonColorsSpec("Outlined", ButtonDefaults.outlinedButtonColors(), "ButtonDefaults.outlinedButtonColors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) { OutlinedButton(onClick = {}) { Text("Outlined") } }
                    InspectableComponent(
                        spec = { extractButtonColorsSpec("Text", ButtonDefaults.textButtonColors(), "ButtonDefaults.textButtonColors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) { TextButton(onClick = {}) { Text("Text") } }
                    InspectableComponent(
                        spec = { extractButtonColorsSpec("Elevated", ButtonDefaults.elevatedButtonColors(), "ButtonDefaults.elevatedButtonColors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) { ElevatedButton(onClick = {}) { Text("Elevated") } }
                }
            }
        }

        item {
            ShowcaseSection("FAB & Icon buttons") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InspectableComponent(
                            spec = { extractFabSpec("FloatingActionButton") },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            FloatingActionButton(onClick = {}) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                            }
                        }
                        InspectableComponent(
                            spec = { extractFabSpec("SmallFloatingActionButton", elevation = 3.dp) },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            SmallFloatingActionButton(onClick = {}) {
                                Icon(Icons.Filled.Star, contentDescription = null)
                            }
                        }
                        InspectableComponent(
                            spec = { extractFabSpec("LargeFloatingActionButton", elevation = 8.dp) },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            LargeFloatingActionButton(onClick = {}) {
                                Icon(Icons.Filled.Favorite, contentDescription = null)
                            }
                        }
                    }
                    InspectableComponent(
                        spec = { extractFabSpec("ExtendedFloatingActionButton") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        ExtendedFloatingActionButton(onClick = {}) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Extended FAB")
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InspectableComponent(
                            spec = { extractIconButtonColorsSpec("IconButton", IconButtonDefaults.iconButtonColors(), "IconButtonDefaults.iconButtonColors()") },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            IconButton(onClick = {}) {
                                Icon(Icons.Filled.Settings, contentDescription = null)
                            }
                        }
                        InspectableComponent(
                            spec = { extractIconButtonColorsSpec("FilledIconButton", IconButtonDefaults.filledIconButtonColors(), "IconButtonDefaults.filledIconButtonColors()") },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            FilledIconButton(onClick = {}) {
                                Icon(Icons.Filled.Check, contentDescription = null)
                            }
                        }
                        InspectableComponent(
                            spec = { extractIconButtonColorsSpec("FilledTonalIconButton", IconButtonDefaults.filledTonalIconButtonColors(), "IconButtonDefaults.filledTonalIconButtonColors()") },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            FilledTonalIconButton(onClick = {}) {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            }
                        }
                        InspectableComponent(
                            spec = { extractIconButtonColorsSpec("OutlinedIconButton", IconButtonDefaults.outlinedIconButtonColors(), "IconButtonDefaults.outlinedIconButtonColors()") },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            OutlinedIconButton(onClick = {}) {
                                Icon(Icons.Filled.Person, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Chips") {
                val scheme = MaterialTheme.colorScheme
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "AssistChip",
                                "AssistChipDefaults.assistChipColors()",
                                "containerColor" to scheme.surfaceContainerLow,
                                "labelColor" to scheme.onSurfaceVariant,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Assist") },
                            leadingIcon = {
                                Icon(Icons.Filled.Star, contentDescription = null, Modifier.size(AssistChipDefaults.IconSize))
                            },
                        )
                    }
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "ElevatedAssistChip",
                                "AssistChipDefaults.elevatedAssistChipColors()",
                                "containerColor" to scheme.surfaceContainerLow,
                                "labelColor" to scheme.onSurfaceVariant,
                                "shadow" to scheme.surfaceTint,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) { ElevatedAssistChip(onClick = {}, label = { Text("Elevated") }) }
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "FilterChip",
                                "FilterChipDefaults.filterChipColors()",
                                "containerColor (selected=$filterSelected)" to if (filterSelected) scheme.secondaryContainer else scheme.surfaceContainerLow,
                                "labelColor (selected=$filterSelected)" to if (filterSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        FilterChip(
                            selected = filterSelected,
                            onClick = { filterSelected = !filterSelected },
                            label = { Text("Filter") },
                            leadingIcon = if (filterSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(AssistChipDefaults.IconSize)) }
                            } else {
                                null
                            },
                        )
                    }
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "ElevatedFilterChip",
                                "FilterChipDefaults.elevatedFilterChipColors()",
                                "containerColor" to scheme.surfaceContainerLow,
                                "labelColor" to scheme.onSurfaceVariant,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        ElevatedFilterChip(selected = false, onClick = {}, label = { Text("Elev. filter") })
                    }
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "InputChip",
                                "InputChipDefaults.inputChipColors()",
                                "containerColor (selected=$inputChipSelected)" to if (inputChipSelected) scheme.secondaryContainer else scheme.surfaceContainerLow,
                                "labelColor (selected=$inputChipSelected)" to if (inputChipSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        InputChip(
                            selected = inputChipSelected,
                            onClick = { inputChipSelected = !inputChipSelected },
                            label = { Text("Input") },
                            trailingIcon = if (inputChipSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(AssistChipDefaults.IconSize)) }
                            } else {
                                null
                            },
                        )
                    }
                    InspectableComponent(
                        spec = {
                            extractChipStyleSpec(
                                "SuggestionChip",
                                "SuggestionChipDefaults.suggestionChipColors()",
                                "containerColor" to scheme.surfaceContainerLow,
                                "labelColor" to scheme.onSurfaceVariant,
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) { SuggestionChip(onClick = {}, label = { Text("Suggestion") }) }
                }
            }
        }

        item {
            ShowcaseSection("Cards & Surfaces") {
                val filledCardColors = CardDefaults.cardColors()
                val elevatedCardColors = CardDefaults.elevatedCardColors()
                val outlinedCardColors = CardDefaults.outlinedCardColors()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = { extractCardColorsSpec("Filled Card", filledCardColors) },
                        onInspect = onInspect,
                    ) {
                        Card(colors = filledCardColors) {
                            ListItem(
                                headlineContent = { Text("Filled Card") },
                                supportingContent = { Text("Uses surface / onSurface") },
                            )
                        }
                    }
                    InspectableComponent(
                        spec = { extractCardColorsSpec("Elevated Card", elevatedCardColors, "CardDefaults.elevatedCardColors()", CardColorVariant.Elevated) },
                        onInspect = onInspect,
                    ) {
                        ElevatedCard(colors = elevatedCardColors) {
                            ListItem(
                                headlineContent = { Text("Elevated Card") },
                                supportingContent = { Text("Elevation + surface tint") },
                            )
                        }
                    }
                    InspectableComponent(
                        spec = { extractCardColorsSpec("Outlined Card", outlinedCardColors, "CardDefaults.outlinedCardColors()", CardColorVariant.Outlined) },
                        onInspect = onInspect,
                    ) {
                        OutlinedCard(colors = outlinedCardColors) {
                            ListItem(
                                headlineContent = { Text("Outlined Card") },
                                supportingContent = { Text("Uses outline color") },
                            )
                        }
                    }
                    InspectableComponent(
                        spec = {
                            extractSurfaceSpec(
                                label = "Surface tonalElevation=3.dp",
                                tonalElevation = 3.dp,
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        Surface(
                            tonalElevation = 3.dp,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Surface tonalElevation = 3.dp", modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Text fields") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = { extractTextFieldColorsSpec("TextField", TextFieldDefaults.colors(), "TextFieldDefaults.colors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        TextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            label = { Text("TextField") },
                            singleLine = true,
                        )
                    }
                    InspectableComponent(
                        spec = { extractTextFieldColorsSpec("OutlinedTextField", OutlinedTextFieldDefaults.colors(), "OutlinedTextFieldDefaults.colors()") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        OutlinedTextField(
                            value = outlinedValue,
                            onValueChange = { outlinedValue = it },
                            label = { Text("OutlinedTextField") },
                            singleLine = true,
                        )
                    }
                }
            }
        }

        item {
            ShowcaseSection("Selection controls") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = { extractCheckboxColorsSpec("Checkbox") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked, onCheckedChange = { checked = it })
                            Text("Checkbox", modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    InspectableComponent(
                        spec = { extractSwitchColorsSpec("Switch") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = switched, onCheckedChange = { switched = it })
                            Text("Switch", modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    InspectableComponent(
                        spec = { extractRadioButtonColorsSpec("RadioButton") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Column(Modifier.selectableGroup()) {
                            listOf("A", "B", "C").forEach { option ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = selectedOption == option,
                                            onClick = { selectedOption = option },
                                            role = Role.RadioButton,
                                        )
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selectedOption == option,
                                        onClick = null,
                                    )
                                    Text(option, modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Slider & Progress") {
                val scheme = MaterialTheme.colorScheme
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProgressSubsectionLabel("Slider")
                    Text("Continuous: ${(sliderValue * 100).roundToInt()}%")
                    InspectableComponent(
                        spec = { extractSliderDefaultsSpec("Slider") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Slider(value = sliderValue, onValueChange = { sliderValue = it })
                    }
                    Text("With steps (10): ${(sliderStepsValue * 100).roundToInt()}%")
                    InspectableComponent(
                        spec = { extractSliderDefaultsSpec("Slider (steps)") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Slider(
                            value = sliderStepsValue,
                            onValueChange = { sliderStepsValue = it },
                            steps = 9,
                            valueRange = 0f..1f,
                        )
                    }
                    Text("Range: ${(rangeValues.start * 100).roundToInt()}–${(rangeValues.endInclusive * 100).roundToInt()}%")
                    InspectableComponent(
                        spec = { extractSliderDefaultsSpec("RangeSlider") },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        RangeSlider(
                            value = rangeValues,
                            onValueChange = { rangeValues = it },
                            valueRange = 0f..1f,
                        )
                    }
                    Text("Disabled")
                    InspectableComponent(
                        spec = { extractSliderDefaultsSpec("Slider (disabled)", enabled = false) },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        Slider(value = 0.3f, onValueChange = {}, enabled = false)
                    }

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("LinearProgressIndicator")
                    InspectableComponent(
                        spec = { extractLinearProgressSpec("Linear (default)", color = scheme.primary, trackColor = scheme.surfaceVariant) },
                        onInspect = onInspect,
                    ) {
                        LinearProgressIndicator(
                            progress = { sliderValue },
                            modifier = Modifier.fillMaxWidth(),
                            strokeCap = StrokeCap.Round,
                        )
                    }
                    InspectableComponent(
                        spec = {
                            extractLinearProgressSpec(
                                "Linear (secondary)",
                                color = scheme.secondary,
                                trackColor = scheme.secondaryContainer,
                                strokeCap = StrokeCap.Butt,
                                defaultsSource = "custom secondary / secondaryContainer",
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = scheme.secondary,
                            trackColor = scheme.secondaryContainer,
                            strokeCap = StrokeCap.Butt,
                        )
                    }
                    InspectableComponent(
                        spec = {
                            extractLinearProgressSpec(
                                "Linear (indeterminate tertiary)",
                                color = scheme.tertiary,
                                trackColor = scheme.tertiaryContainer,
                                defaultsSource = "custom tertiary / tertiaryContainer",
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = scheme.tertiary,
                            trackColor = scheme.tertiaryContainer,
                        )
                    }
                    InspectableComponent(
                        spec = { extractLinearProgressSpec("Linear (thick)", strokeCap = StrokeCap.Round) },
                        onInspect = onInspect,
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                    }

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("CircularProgressIndicator")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        InspectableComponent(
                            spec = { extractCircularProgressSpec("Circular default", color = scheme.primary, trackColor = scheme.surfaceVariant) },
                            onInspect = onInspect,
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 4.dp,
                            )
                        }
                        InspectableComponent(
                            spec = {
                                extractCircularProgressSpec(
                                    "Circular secondary",
                                    color = scheme.secondary,
                                    trackColor = scheme.secondaryContainer,
                                    strokeWidth = 6.dp,
                                    strokeCap = StrokeCap.Round,
                                    defaultsSource = "custom secondary / secondaryContainer",
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            CircularProgressIndicator(
                                progress = { sliderValue },
                                modifier = Modifier.size(56.dp),
                                color = scheme.secondary,
                                trackColor = scheme.secondaryContainer,
                                strokeWidth = 6.dp,
                                strokeCap = StrokeCap.Round,
                            )
                        }
                        InspectableComponent(
                            spec = {
                                extractCircularProgressSpec(
                                    "Circular indeterminate tertiary",
                                    color = scheme.tertiary,
                                    trackColor = scheme.tertiaryContainer,
                                    strokeWidth = 3.dp,
                                    defaultsSource = "custom tertiary / tertiaryContainer",
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = scheme.tertiary,
                                trackColor = scheme.tertiaryContainer,
                                strokeWidth = 3.dp,
                            )
                        }
                        InspectableComponent(
                            spec = {
                                extractCircularProgressSpec(
                                    "Circular large primary",
                                    color = scheme.primary,
                                    trackColor = scheme.surfaceVariant,
                                    strokeWidth = 8.dp,
                                    strokeCap = StrokeCap.Round,
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(72.dp),
                                color = scheme.primary,
                                trackColor = scheme.surfaceVariant,
                                strokeWidth = 8.dp,
                                strokeCap = StrokeCap.Round,
                            )
                        }
                    }

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("Custom loaders")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            InspectableComponent(
                                spec = { extractCustomLoaderSpec("3 dots bounce", scheme.primary, "InfiniteTransition animation") },
                                onInspect = onInspect,
                            ) {
                                ThreeDotsLoadingIndicator(dotColor = scheme.primary)
                            }
                            Text("3 dots bounce", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ThreeDotsLoadingIndicator(
                                dotColor = scheme.secondary,
                                dotSize = 6.dp,
                                bounceHeight = 10.dp,
                            )
                            Text("Small / secondary", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ThreeDotsLoadingIndicator(
                                dotColor = scheme.tertiary,
                                animationStyle = DotAnimationStyle.Alpha,
                            )
                            Text("3 dots alpha", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Badge") {
                InspectableComponent(
                    spec = {
                        ComponentStyleSpec(
                            componentType = "Badge",
                            label = "BadgedBox + Badge",
                            defaultsSource = "BadgeDefaults.containerColor / BadgeDefaults.contentColor",
                            properties = listOf(
                                ComponentStyleProperty("containerColor", formatColorHex(MaterialTheme.colorScheme.error)),
                                ComponentStyleProperty("contentColor", formatColorHex(MaterialTheme.colorScheme.onError)),
                            ),
                        )
                    },
                    onInspect = onInspect,
                ) {
                    BadgedBox(
                        badge = { Badge { Text("3") } },
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        item {
            ShowcaseSection("NavigationBar") {
                InspectableComponent(
                    spec = { extractNavigationBarSpec() },
                    onInspect = onInspect,
                    interactive = true,
                ) {
                    NavigationBar {
                        val items = listOf("Home" to Icons.Filled.Home, "Profile" to Icons.Filled.Person, "Settings" to Icons.Filled.Settings)
                        items.forEachIndexed { index, (label, icon) ->
                            NavigationBarItem(
                                selected = navIndex == index,
                                onClick = { navIndex = index },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("TabRow") {
                Column {
                    TabRow(selectedTabIndex = tabIndex) {
                        listOf("Tab 1", "Tab 2", "Tab 3").forEachIndexed { index, title ->
                            Tab(
                                selected = tabIndex == index,
                                onClick = { tabIndex = index },
                                text = { Text(title) },
                            )
                        }
                    }
                    Text(
                        "Selected tab: ${tabIndex + 1}",
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }

        item {
            ShowcaseSection("Segmented buttons") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Day", "Week", "Month").forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = segmentedIndex == index,
                            onClick = { segmentedIndex = index },
                            shape = SegmentedButtonDefaults.itemShape(index, count = 3),
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("SearchBar") {
                SearchBar(
                    inputField = {
                        SearchBarDefaults.InputField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            onSearch = { searchExpanded = false },
                            expanded = searchExpanded,
                            onExpandedChange = { searchExpanded = it },
                            placeholder = { Text("Search components") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        )
                    },
                    expanded = searchExpanded,
                    onExpandedChange = { searchExpanded = it },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Suggestions", style = MaterialTheme.typography.titleSmall)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        listOf("Primary button", "Filter chip", "Navigation bar").forEach { suggestion ->
                            ListItem(
                                headlineContent = { Text(suggestion) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("ListItem & Dividers") {
                Column {
                    ListItem(
                        headlineContent = { Text("Headline") },
                        supportingContent = { Text("Supporting text uses onSurfaceVariant") },
                        leadingContent = { Icon(Icons.Outlined.Email, contentDescription = null) },
                        trailingContent = { Icon(Icons.Filled.Star, contentDescription = null) },
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Overline style row") },
                        overlineContent = { Text("OVERLINE") },
                    )
                    @Suppress("DEPRECATION")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Vertical")
                        VerticalDivider(modifier = Modifier.padding(horizontal = 16.dp).height(32.dp))
                        Text("Divider")
                    }
                }
            }
        }

        item {
            ShowcaseSection("Feedback") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(onClick = { showDialog = true }) { Text("AlertDialog") }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(snackbarMessage)
                            }
                        },
                    ) {
                        Text("Snackbar")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (inspectedSpec != null) {
        ComponentStyleInspectorDialog(
            spec = inspectedSpec,
            onDismiss = { inspectedSpec = null },
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            title = { Text("Theme check") },
            text = { Text("Dialog uses surfaceContainerHigh and onSurfaceVariant for supporting roles.") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProgressSubsectionLabel(title: String) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

private enum class DotAnimationStyle { Bounce, Alpha }

@Composable
private fun ThreeDotsLoadingIndicator(
    modifier: Modifier = Modifier,
    dotColor: Color = MaterialTheme.colorScheme.primary,
    dotSize: Dp = 8.dp,
    bounceHeight: Dp = 8.dp,
    animationStyle: DotAnimationStyle = DotAnimationStyle.Bounce,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "threeDots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            when (animationStyle) {
                DotAnimationStyle.Bounce -> {
                    val offsetY by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 450),
                            repeatMode = RepeatMode.Reverse,
                            initialStartOffset = StartOffset(index * 120),
                        ),
                        label = "dotOffset$index",
                    )
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .offset(y = (-bounceHeight * offsetY))
                            .background(dotColor, CircleShape),
                    )
                }
                DotAnimationStyle.Alpha -> {
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.25f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 600),
                            repeatMode = RepeatMode.Reverse,
                            initialStartOffset = StartOffset(index * 160),
                        ),
                        label = "dotAlpha$index",
                    )
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .background(dotColor.copy(alpha = alpha), CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun ShowcaseSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ColorSwatch(label: String, color: Color) {
    val onColor = MaterialTheme.colorScheme.onSurface
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 72.dp, height = 40.dp)
                .background(color, MaterialTheme.shapes.small)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = onColor,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun VerticalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}
