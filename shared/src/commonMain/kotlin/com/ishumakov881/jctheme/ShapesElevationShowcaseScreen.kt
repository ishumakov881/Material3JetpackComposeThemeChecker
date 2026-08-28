package com.ishumakov881.jctheme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShapesElevationShowcaseScreen(modifier: Modifier = Modifier) {
    var inspectedSpec by remember { mutableStateOf<ComponentStyleSpec?>(null) }
    val onInspect: (ComponentStyleSpec) -> Unit = { inspectedSpec = it }
    val shapes = MaterialTheme.shapes
    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "MaterialTheme.shapes + elevation (shadow vs tonal). Tap any sample to inspect.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }

        item {
            ShapesElevationSection(
                title = "Shape tokens (${ShapeTokenCatalog.allLabels.size})",
                description = "MaterialTheme.shapes — corner family for components",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ShapeTokenCatalog.allLabels.forEach { label ->
                        val shape = with(ShapeTokenCatalog) { shapes.shapeForLabel(label) }
                        InspectableComponent(
                            spec = { extractShapeTokenSpec(label, shape) },
                            onInspect = onInspect,
                        ) {
                            ShapePreviewTile(label = label, shape = shape)
                        }
                    }
                }
            }
        }

        item {
            ShapesElevationSection(
                title = "Shapes on components",
                description = "Default M3 mapping: chip/button → small, card → medium, FAB → large",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InspectableComponent(
                        spec = { extractShapeTokenSpec("small", shapes.small) },
                        onInspect = onInspect,
                    ) {
                        AssistChip(onClick = {}, label = { Text("AssistChip · shapes.small") })
                    }
                    InspectableComponent(
                        spec = { extractShapeTokenSpec("medium", shapes.medium) },
                        onInspect = onInspect,
                    ) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text("Card · shapes.medium", modifier = Modifier.padding(16.dp))
                        }
                    }
                    InspectableComponent(
                        spec = { extractShapeTokenSpec("large", shapes.large) },
                        onInspect = onInspect,
                    ) {
                        FloatingActionButton(onClick = {}) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                        }
                    }
                }
            }
        }

        item {
            ShapesElevationSection(
                title = "Card variants (shape + elevation)",
                description = "Filled vs Elevated vs Outlined — разные container и elevation defaults",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filledElevation = 0.dp
                    val elevatedElevation = 1.dp
                    val outlinedElevation = 0.dp
                    InspectableComponent(
                        spec = {
                            extractCardElevationSpec(
                                "Filled Card",
                                CardColorVariant.Filled,
                                filledElevation,
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text("FilledCard — elevation 0", modifier = Modifier.padding(12.dp))
                        }
                    }
                    InspectableComponent(
                        spec = {
                            extractCardElevationSpec(
                                "Elevated Card",
                                CardColorVariant.Elevated,
                                elevatedElevation,
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Text("ElevatedCard — default Level 1", modifier = Modifier.padding(12.dp))
                        }
                    }
                    InspectableComponent(
                        spec = {
                            extractCardElevationSpec(
                                "Outlined Card",
                                CardColorVariant.Outlined,
                                outlinedElevation,
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Text("OutlinedCard — border + elevation 0", modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }

        item {
            ShapesElevationSection(
                title = "Shadow elevation ladder",
                description = "Surface с shadowElevation = tonalElevation (типичный elevated block)",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MaterialElevationCatalog.levels.forEach { level ->
                        InspectableComponent(
                            spec = {
                                extractElevationSpec(
                                    label = level.label,
                                    shadowElevation = level.dp,
                                    tonalElevation = level.dp,
                                    extraHints = listOf(level.hint),
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = shapes.medium,
                                shadowElevation = level.dp,
                                tonalElevation = level.dp,
                                color = scheme.surface,
                            ) {
                                Text(
                                    "${level.label} — ${level.dp.value} dp",
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            ShapesElevationSection(
                title = "Tonal only (no shadow)",
                description = "shadowElevation = 0, только primary-tint overlay через tonalElevation",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0.dp, 1.dp, 3.dp, 6.dp).forEach { tonal ->
                        InspectableComponent(
                            spec = {
                                extractElevationSpec(
                                    label = "tonal ${tonal.value} dp",
                                    shadowElevation = 0.dp,
                                    tonalElevation = tonal,
                                    defaultsSource = "Surface(shadow=0, tonal=$tonal)",
                                    extraHints = listOf("Сравни с shadow ladder — нет тени, только tint"),
                                )
                            },
                            onInspect = onInspect,
                        ) {
                            Surface(
                                modifier = Modifier.width(140.dp),
                                shape = shapes.small,
                                shadowElevation = 0.dp,
                                tonalElevation = tonal,
                                color = scheme.surface,
                            ) {
                                Text(
                                    "tonal ${tonal.value}",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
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
private fun ShapePreviewTile(label: String, shape: Shape) {
    val scheme = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(width = 88.dp, height = 56.dp),
            shape = shape,
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            shadowElevation = 1.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ShapesElevationSection(
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            content()
        }
    }
}
