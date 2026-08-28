package com.ishumakov881.jctheme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatesShowcaseScreen(modifier: Modifier = Modifier) {
    var inspectedSpec by remember { mutableStateOf<ComponentStyleSpec?>(null) }
    val onInspect: (ComponentStyleSpec) -> Unit = { inspectedSpec = it }
    var chipSelected by remember { mutableStateOf(true) }
    var checkboxChecked by remember { mutableStateOf(true) }
    var switchOn by remember { mutableStateOf(true) }
    var radioSelected by remember { mutableStateOf(true) }
    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "Interaction states — tap a row to inspect colors, behavior, and a code snippet.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }

        item {
            StatesSection("Button") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "Button (Filled)",
                                stateLabel = "enabled",
                                behaviorNotes = listOf(
                                    "containerColor / contentColor from ButtonDefaults.buttonColors()",
                                    "Ripple + pressed elevation from interaction source",
                                ),
                                codeSnippet = """
                                    Button(onClick = { }) {
                                        Text("Enabled")
                                    }
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) { Button(onClick = {}) { Text("Enabled") } }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "Button (Filled)",
                                stateLabel = "disabled",
                                behaviorNotes = listOf(
                                    "disabledContainerColor / disabledContentColor",
                                    "onClick ignored, no ripple",
                                ),
                                codeSnippet = """
                                    Button(
                                        onClick = { },
                                        enabled = false,
                                    ) {
                                        Text("Disabled")
                                    }
                                """.trimIndent(),
                                extraProperties = listOf(
                                    colorProperty("disabledContainerColor", ButtonDefaults.buttonColors().disabledContainerColor),
                                    colorProperty("disabledContentColor", ButtonDefaults.buttonColors().disabledContentColor),
                                ),
                            )
                        },
                        onInspect = onInspect,
                    ) { Button(onClick = {}, enabled = false) { Text("Disabled") } }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "OutlinedButton",
                                stateLabel = "enabled",
                                behaviorNotes = listOf(
                                    "Border uses outline role; contentColor onSurface",
                                ),
                                codeSnippet = """
                                    OutlinedButton(onClick = { }) {
                                        Text("Outlined")
                                    }
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) { OutlinedButton(onClick = {}) { Text("Outlined") } }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "TextButton",
                                stateLabel = "enabled",
                                behaviorNotes = listOf(
                                    "Transparent container; contentColor primary",
                                ),
                                codeSnippet = """
                                    TextButton(onClick = { }) {
                                        Text("Text")
                                    }
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) { TextButton(onClick = {}) { Text("Text") } }
                }
            }
        }

        item {
            StatesSection("TextField") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "OutlinedTextField",
                                stateLabel = "normal",
                                behaviorNotes = listOf(
                                    "unfocusedIndicatorColor — outline",
                                    "focusedIndicatorColor — primary",
                                ),
                                codeSnippet = """
                                    OutlinedTextField(
                                        value = value,
                                        onValueChange = { value = it },
                                        label = { Text("Label") },
                                        isError = false,
                                        enabled = true,
                                    )
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        OutlinedTextField(
                            value = "Normal",
                            onValueChange = {},
                            label = { Text("Normal") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "OutlinedTextField",
                                stateLabel = "error",
                                behaviorNotes = listOf(
                                    "isError = true → error indicator + supporting text",
                                    "focusedIndicatorColor / error indicator use error token",
                                ),
                                codeSnippet = """
                                    OutlinedTextField(
                                        value = value,
                                        onValueChange = { value = it },
                                        label = { Text("Email") },
                                        isError = true,
                                        supportingText = { Text("Invalid input") },
                                    )
                                """.trimIndent(),
                                extraProperties = listOf(
                                    colorProperty("error indicator", scheme.error),
                                ),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        OutlinedTextField(
                            value = "bad@",
                            onValueChange = {},
                            label = { Text("Error") },
                            isError = true,
                            supportingText = { Text("Invalid input") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "OutlinedTextField",
                                stateLabel = "disabled",
                                behaviorNotes = listOf(
                                    "disabledTextColor, disabledBorderColor",
                                    "Input blocked",
                                ),
                                codeSnippet = """
                                    OutlinedTextField(
                                        value = value,
                                        onValueChange = { value = it },
                                        enabled = false,
                                        label = { Text("Disabled") },
                                    )
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        OutlinedTextField(
                            value = "Disabled",
                            onValueChange = {},
                            enabled = false,
                            label = { Text("Disabled") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "TextField (filled)",
                                stateLabel = "disabled",
                                behaviorNotes = listOf(
                                    "Filled container uses surfaceVariant when disabled",
                                ),
                                codeSnippet = """
                                    TextField(
                                        value = value,
                                        onValueChange = { value = it },
                                        enabled = false,
                                        label = { Text("Filled disabled") },
                                    )
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        TextField(
                            value = "Disabled",
                            onValueChange = {},
                            enabled = false,
                            label = { Text("Filled disabled") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        item {
            StatesSection("FilterChip") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "FilterChip",
                                stateLabel = if (chipSelected) "selected" else "unselected",
                                behaviorNotes = listOf(
                                    "Selected → secondaryContainer / onSecondaryContainer",
                                    "Unselected → surfaceContainerLow",
                                ),
                                codeSnippet = """
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selected = !selected },
                                        label = { Text("Filter") },
                                    )
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                        interactive = true,
                    ) {
                        FilterChip(
                            selected = chipSelected,
                            onClick = { chipSelected = !chipSelected },
                            label = { Text(if (chipSelected) "Selected" else "Unselected") },
                        )
                    }

                    InspectableComponent(
                        spec = {
                            extractInteractionStateSpec(
                                component = "FilterChip",
                                stateLabel = "disabled",
                                behaviorNotes = listOf(
                                    "disabledContainerColor / disabledLabelColor",
                                    "onClick not invoked",
                                ),
                                codeSnippet = """
                                    FilterChip(
                                        selected = false,
                                        onClick = { },
                                        enabled = false,
                                        label = { Text("Disabled") },
                                    )
                                """.trimIndent(),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = {},
                            enabled = false,
                            label = { Text("Disabled") },
                        )
                    }
                }
            }
        }

        item {
            StatesSection("Checkbox · Switch · RadioButton") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "Checkbox",
                                    stateLabel = if (checkboxChecked) "checked" else "unchecked",
                                    behaviorNotes = listOf(
                                        "checked → primary; unchecked → outline/onSurfaceVariant",
                                    ),
                                    codeSnippet = """
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { checked = it },
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            Checkbox(checked = checkboxChecked, onCheckedChange = { checkboxChecked = it })
                        }

                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "Checkbox",
                                    stateLabel = "disabled",
                                    behaviorNotes = listOf(
                                        "disabledCheckedBoxColor / disabledUncheckedBoxColor",
                                    ),
                                    codeSnippet = """
                                        Checkbox(
                                            checked = true,
                                            onCheckedChange = null,
                                            enabled = false,
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            Checkbox(checked = true, onCheckedChange = null, enabled = false)
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "Switch",
                                    stateLabel = if (switchOn) "checked" else "unchecked",
                                    behaviorNotes = listOf(
                                        "checkedTrack → primary; thumb contrasts",
                                    ),
                                    codeSnippet = """
                                        Switch(
                                            checked = checked,
                                            onCheckedChange = { checked = it },
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            Switch(checked = switchOn, onCheckedChange = { switchOn = it })
                        }

                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "Switch",
                                    stateLabel = "disabled",
                                    behaviorNotes = listOf(
                                        "disabledCheckedTrackColor / disabledUncheckedTrackColor",
                                    ),
                                    codeSnippet = """
                                        Switch(
                                            checked = true,
                                            onCheckedChange = null,
                                            enabled = false,
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            Switch(checked = true, onCheckedChange = null, enabled = false)
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "RadioButton",
                                    stateLabel = if (radioSelected) "selected" else "unselected",
                                    behaviorNotes = listOf(
                                        "selectedColor → primary",
                                    ),
                                    codeSnippet = """
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selected = true },
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                            interactive = true,
                        ) {
                            RadioButton(selected = radioSelected, onClick = { radioSelected = true })
                        }

                        InspectableComponent(
                            spec = {
                                extractInteractionStateSpec(
                                    component = "RadioButton",
                                    stateLabel = "disabled",
                                    behaviorNotes = listOf(
                                        "disabledSelectedColor / disabledUnselectedColor",
                                    ),
                                    codeSnippet = """
                                        RadioButton(
                                            selected = true,
                                            onClick = null,
                                            enabled = false,
                                        )
                                    """.trimIndent(),
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            RadioButton(selected = true, onClick = null, enabled = false)
                        }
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
}

@Composable
private fun StatesSection(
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
