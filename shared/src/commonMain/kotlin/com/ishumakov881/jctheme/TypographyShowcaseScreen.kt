package com.ishumakov881.jctheme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

private data class TypographyToken(
    val name: String,
    val sampleText: String,
)

private data class TypographyGroup(
    val title: String,
    val description: String,
    val tokens: List<TypographyToken>,
)

private val typographyGroups = listOf(
    TypographyGroup(
        title = "Display",
        description = "Крупные акцентные заголовки (hero, splash)",
        tokens = listOf(
            TypographyToken("displayLarge", "Display Large"),
            TypographyToken("displayMedium", "Display Medium"),
            TypographyToken("displaySmall", "Display Small"),
        ),
    ),
    TypographyGroup(
        title = "Headline",
        description = "Заголовки экранов и крупные секции",
        tokens = listOf(
            TypographyToken("headlineLarge", "Headline Large"),
            TypographyToken("headlineMedium", "Headline Medium"),
            TypographyToken("headlineSmall", "Headline Small"),
        ),
    ),
    TypographyGroup(
        title = "Title",
        description = "Заголовки карточек, списков, панелей",
        tokens = listOf(
            TypographyToken("titleLarge", "Title Large"),
            TypographyToken("titleMedium", "Title Medium"),
            TypographyToken("titleSmall", "Title Small"),
        ),
    ),
    TypographyGroup(
        title = "Body",
        description = "Основной текст, параграфы, описания",
        tokens = listOf(
            TypographyToken("bodyLarge", "Body Large — longer reading text at comfortable size."),
            TypographyToken("bodyMedium", "Body Medium — default paragraph and list supporting text."),
            TypographyToken("bodySmall", "Body Small — captions under components."),
        ),
    ),
    TypographyGroup(
        title = "Label",
        description = "Кнопки, chips, tabs, мелкие подписи",
        tokens = listOf(
            TypographyToken("labelLarge", "Label Large"),
            TypographyToken("labelMedium", "Label Medium"),
            TypographyToken("labelSmall", "Label Small"),
        ),
    ),
)

private fun Typography.textStyleFor(name: String): TextStyle = when (name) {
    "displayLarge" -> displayLarge
    "displayMedium" -> displayMedium
    "displaySmall" -> displaySmall
    "headlineLarge" -> headlineLarge
    "headlineMedium" -> headlineMedium
    "headlineSmall" -> headlineSmall
    "titleLarge" -> titleLarge
    "titleMedium" -> titleMedium
    "titleSmall" -> titleSmall
    "bodyLarge" -> bodyLarge
    "bodyMedium" -> bodyMedium
    "bodySmall" -> bodySmall
    "labelLarge" -> labelLarge
    "labelMedium" -> labelMedium
    "labelSmall" -> labelSmall
    else -> bodyMedium
}

@Composable
fun TypographyShowcaseScreen(modifier: Modifier = Modifier) {
    var inspectedSpec by remember { mutableStateOf<ComponentStyleSpec?>(null) }
    val onInspect: (ComponentStyleSpec) -> Unit = { inspectedSpec = it }
    val typography = MaterialTheme.typography
    val scheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                "All MaterialTheme.typography styles (15). Tap a row to inspect fontSize, weight, lineHeight, letterSpacing.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }

        typographyGroups.forEach { group ->
            item {
                TypographyShowcaseSection(title = group.title, description = group.description) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        group.tokens.forEach { token ->
                            val style = typography.textStyleFor(token.name)
                            InspectableComponent(
                                spec = { extractTypographySpec(token.name, style) },
                                onInspect = onInspect,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        token.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary,
                                    )
                                    Text(
                                        token.sampleText,
                                        style = style,
                                        color = scheme.onSurface,
                                    )
                                }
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
private fun TypographyShowcaseSection(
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
