package com.ishumakov881.jctheme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.softartdev.theme.pref.PreferableMaterialTheme.themePrefs
import com.softartdev.theme.pref.ThemeEnum

private val themeLabPreviewTokens = listOf(
    "primary",
    "secondary",
    "tertiary",
    "surface",
    "surfaceContainer",
    "surfaceContainerHigh",
    "error",
    "outline",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeLabScreen(modifier: Modifier = Modifier) {
    var inspectedSpec by remember { mutableStateOf<ComponentStyleSpec?>(null) }
    val onInspect: (ComponentStyleSpec) -> Unit = { inspectedSpec = it }
    val scheme = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    val typography = MaterialTheme.typography

    val themeModeLabel = when (themePrefs.themeState.value) {
        ThemeEnum.Light -> "Light (app preference)"
        ThemeEnum.Dark -> "Dark (app preference)"
        ThemeEnum.SystemDefault -> {
            if (isSystemInDarkTheme()) "System → Dark" else "System → Light"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "Theme lab — active PreferableMaterialTheme + M3 reference schemes. Toggle theme in app bar.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }

        item {
            ThemeLabSection("Active theme") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = {
                            extractThemeLabSpec(
                                label = "Current mode",
                                description = "PreferableMaterialTheme.themePrefs + App.kt toggle",
                                codeSnippet = """
                                    PreferableMaterialTheme {
                                        // Toggle in TopAppBar:
                                        // themePrefs.themeState.value = ThemeEnum.Light / Dark
                                        val scheme = MaterialTheme.colorScheme
                                    }
                                """.trimIndent(),
                                properties = listOf(
                                    plainProperty("mode", themeModeLabel),
                                    plainProperty("typography", "MaterialTheme.typography (15 roles)"),
                                    plainProperty("shapes", "extraSmall … extraLarge"),
                                ),
                            )
                        },
                        onInspect = onInspect,
                    ) {
                        Text(
                            "Mode: $themeModeLabel",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.primary,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        themeLabPreviewTokens.forEach { token ->
                            val color = scheme.colorForTokenLabel(token)
                            InspectableComponent(
                                spec = { extractColorSchemeTokenSpec(token) },
                                onInspect = onInspect,
                            ) {
                                ThemeLabColorChip(label = token, color = color)
                            }
                        }
                    }
                }
            }
        }

        item {
            ThemeLabSection("M3 reference — light vs dark") {
                Text(
                    "Built-in lightColorScheme() / darkColorScheme() for comparison (not your custom palette).",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeReferencePanel(
                        title = "lightColorScheme()",
                        colorScheme = lightColorScheme(),
                        modifier = Modifier.weight(1f),
                        onInspect = onInspect,
                    )
                    ThemeReferencePanel(
                        title = "darkColorScheme()",
                        colorScheme = darkColorScheme(),
                        modifier = Modifier.weight(1f),
                        onInspect = onInspect,
                    )
                }
            }
        }

        item {
            ThemeLabSection("Typography & shapes snapshot") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InspectableComponent(
                        spec = { extractTypographySpec("bodyMedium", typography.bodyMedium) },
                        onInspect = onInspect,
                    ) {
                        Text("bodyMedium — default reading style", style = typography.bodyMedium)
                    }
                    InspectableComponent(
                        spec = { extractTypographySpec("titleLarge", typography.titleLarge) },
                        onInspect = onInspect,
                    ) {
                        Text("titleLarge — screen title", style = typography.titleLarge)
                    }
                    InspectableComponent(
                        spec = { extractShapeTokenSpec("medium", shapes.medium) },
                        onInspect = onInspect,
                    ) {
                        Surface(
                            shape = shapes.medium,
                            color = scheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "shapes.medium — Card, Dialog, SearchBar",
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            ThemeLabSection("Customize ColorScheme") {
                InspectableComponent(
                    spec = {
                        extractThemeLabSpec(
                            label = "Override primary",
                            description = "Local MaterialTheme copy — for experiments only",
                            codeSnippet = """
                                MaterialTheme(
                                    colorScheme = MaterialTheme.colorScheme.copy(
                                        primary = Color(0xFF6750A4),
                                        onPrimary = Color.White,
                                    ),
                                ) {
                                    // children see updated primary
                                }
                            """.trimIndent(),
                            properties = listOf(
                                colorProperty("current primary", scheme.primary),
                                plainProperty(
                                    "tip",
                                    "PreferableMaterialTheme wraps app — override in subtree for previews",
                                ),
                            ),
                        )
                    },
                    onInspect = onInspect,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Override example", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tap for copy-paste snippet with colorScheme.copy(...)",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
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
private fun ThemeReferencePanel(
    title: String,
    colorScheme: androidx.compose.material3.ColorScheme,
    modifier: Modifier = Modifier,
    onInspect: (ComponentStyleSpec) -> Unit,
) {
    InspectableComponent(
        spec = {
            extractThemeLabSpec(
                label = title,
                description = "Material3 baseline reference scheme",
                codeSnippet = """
                    MaterialTheme(
                        colorScheme = $title,
                    ) {
                        // preview content
                    }
                """.trimIndent(),
                properties = themeLabPreviewTokens.map { token ->
                    plainProperty(token, formatColorHex(colorScheme.colorForTokenLabel(token)))
                },
            )
        },
        onInspect = onInspect,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(colorScheme.surface)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
            )
            themeLabPreviewTokens.forEach { token ->
                val color = colorScheme.colorForTokenLabel(token)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color),
                    )
                    Text(
                        token,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeLabColorChip(label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(color),
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun ThemeLabSection(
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
