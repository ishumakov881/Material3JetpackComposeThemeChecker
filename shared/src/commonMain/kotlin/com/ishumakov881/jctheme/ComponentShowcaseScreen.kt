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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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

private data class ColorToken(val label: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComponentShowcaseScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }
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
            ShowcaseSection("ColorScheme tokens") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    resolvedColors.forEach { token ->
                        ColorSwatch(label = token.label, color = token.color)
                    }
                }
            }
        }

        item {
            ShowcaseSection("Typography") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("displayLarge", style = MaterialTheme.typography.displayLarge)
                    Text("headlineMedium", style = MaterialTheme.typography.headlineMedium)
                    Text("titleLarge", style = MaterialTheme.typography.titleLarge)
                    Text("bodyLarge", style = MaterialTheme.typography.bodyLarge)
                    Text("labelMedium", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        item {
            ShowcaseSection("Buttons") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(onClick = {}) { Text("Filled") }
                    FilledTonalButton(onClick = {}) { Text("Tonal") }
                    OutlinedButton(onClick = {}) { Text("Outlined") }
                    TextButton(onClick = {}) { Text("Text") }
                    ElevatedButton(onClick = {}) { Text("Elevated") }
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
                        FloatingActionButton(onClick = {}) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                        }
                        SmallFloatingActionButton(onClick = {}) {
                            Icon(Icons.Filled.Star, contentDescription = null)
                        }
                        LargeFloatingActionButton(onClick = {}) {
                            Icon(Icons.Filled.Favorite, contentDescription = null)
                        }
                    }
                    ExtendedFloatingActionButton(onClick = {}) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Extended FAB")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(onClick = {}) {
                            Icon(Icons.Filled.Settings, contentDescription = null)
                        }
                        FilledIconButton(onClick = {}) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                        }
                        FilledTonalIconButton(onClick = {}) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        }
                        OutlinedIconButton(onClick = {}) {
                            Icon(Icons.Filled.Person, contentDescription = null)
                        }
                    }
                }
            }
        }

        item {
            ShowcaseSection("Chips") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Assist") },
                        leadingIcon = {
                            Icon(Icons.Filled.Star, contentDescription = null, Modifier.size(AssistChipDefaults.IconSize))
                        },
                    )
                    ElevatedAssistChip(onClick = {}, label = { Text("Elevated") })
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
                    ElevatedFilterChip(
                        selected = false,
                        onClick = {},
                        label = { Text("Elev. filter") },
                    )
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
                    SuggestionChip(onClick = {}, label = { Text("Suggestion") })
                }
            }
        }

        item {
            ShowcaseSection("Cards & Surfaces") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(colors = CardDefaults.cardColors()) {
                        ListItem(
                            headlineContent = { Text("Filled Card") },
                            supportingContent = { Text("Uses surface / onSurface") },
                        )
                    }
                    ElevatedCard {
                        ListItem(
                            headlineContent = { Text("Elevated Card") },
                            supportingContent = { Text("Elevation + surface tint") },
                        )
                    }
                    OutlinedCard {
                        ListItem(
                            headlineContent = { Text("Outlined Card") },
                            supportingContent = { Text("Uses outline color") },
                        )
                    }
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

        item {
            ShowcaseSection("Text fields") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = textFieldValue,
                        onValueChange = { textFieldValue = it },
                        label = { Text("TextField") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = outlinedValue,
                        onValueChange = { outlinedValue = it },
                        label = { Text("OutlinedTextField") },
                        singleLine = true,
                    )
                }
            }
        }

        item {
            ShowcaseSection("Selection controls") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = checked, onCheckedChange = { checked = it })
                        Text("Checkbox", modifier = Modifier.padding(start = 8.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = switched, onCheckedChange = { switched = it })
                        Text("Switch", modifier = Modifier.padding(start = 8.dp))
                    }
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

        item {
            ShowcaseSection("Slider & Progress") {
                val scheme = MaterialTheme.colorScheme
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProgressSubsectionLabel("Slider")
                    Text("Continuous: ${"%.0f".format(sliderValue * 100)}%")
                    Slider(value = sliderValue, onValueChange = { sliderValue = it })
                    Text("With steps (10): ${"%.0f".format(sliderStepsValue * 100)}%")
                    Slider(
                        value = sliderStepsValue,
                        onValueChange = { sliderStepsValue = it },
                        steps = 9,
                        valueRange = 0f..1f,
                    )
                    Text("Range: ${"%.0f".format(rangeValues.start * 100)}–${"%.0f".format(rangeValues.endInclusive * 100)}%")
                    RangeSlider(
                        value = rangeValues,
                        onValueChange = { rangeValues = it },
                        valueRange = 0f..1f,
                    )
                    Text("Disabled")
                    Slider(value = 0.3f, onValueChange = {}, enabled = false)

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("LinearProgressIndicator")
                    LinearProgressIndicator(
                        progress = { sliderValue },
                        modifier = Modifier.fillMaxWidth(),
                        strokeCap = StrokeCap.Round,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = scheme.secondary,
                        trackColor = scheme.secondaryContainer,
                        strokeCap = StrokeCap.Butt,
                    )
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = scheme.tertiary,
                        trackColor = scheme.tertiaryContainer,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        strokeCap = StrokeCap.Round,
                        drawStopIndicator = {},
                    )

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("CircularProgressIndicator")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(48.dp),
                            strokeWidth = 4.dp,
                        )
                        CircularProgressIndicator(
                            progress = { sliderValue },
                            modifier = Modifier.size(56.dp),
                            color = scheme.secondary,
                            trackColor = scheme.secondaryContainer,
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round,
                        )
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = scheme.tertiary,
                            trackColor = scheme.tertiaryContainer,
                            strokeWidth = 3.dp,
                        )
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(72.dp),
                            color = scheme.primary,
                            trackColor = scheme.surfaceVariant,
                            strokeWidth = 8.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    }

                    HorizontalDivider(color = scheme.outlineVariant)

                    ProgressSubsectionLabel("Custom loaders")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ThreeDotsLoadingIndicator(dotColor = scheme.primary)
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
                BadgedBox(
                    badge = { Badge { Text("3") } },
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(32.dp))
                }
            }
        }

        item {
            ShowcaseSection("NavigationBar") {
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
