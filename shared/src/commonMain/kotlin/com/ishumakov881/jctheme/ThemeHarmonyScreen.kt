package com.ishumakov881.jctheme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class DemoUser(
    val name: String,
    val role: String,
    val status: String,
    val initials: String,
)

private data class DemoBullet(
    val text: String,
    val roleHint: String,
)

private data class DemoMessage(
    val subject: String,
    val preview: String,
    val date: String,
)

private enum class MessageFolder { Inbox, Sent, Archive }

private data class SurfaceContainerStep(
    val label: String,
    val container: Color,
    val usage: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeHarmonyScreen(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val users = remember {
        listOf(
            DemoUser("Анна К.", "Менеджер", "Online", "АК"),
            DemoUser("Иван П.", "Инженер", "Away", "ИП"),
        )
    }
    val bullets = remember {
        listOf(
            DemoBullet(
                "background — только корень экрана; текст onBackground",
                "background / onBackground",
            ),
            DemoBullet(
                "surfaceContainerLowest → Low → default → High → Highest — ступень вложенности, не случайный выбор",
                "surfaceContainer* / onSurface",
            ),
            DemoBullet(
                "onSurfaceVariant — вторичный текст на любой surface-роли",
                "onSurfaceVariant",
            ),
            DemoBullet(
                "outline / outlineVariant — границы и dividers, не заливка блоков",
                "outline*",
            ),
        )
    }
    val inboxMessages = remember {
        listOf(
            DemoMessage("Счёт за август", "Документ готов к оплате", "28.08"),
            DemoMessage("Обновление тарифа", "Изменения вступят с 1 сентября", "27.08"),
        )
    }
    val sentMessages = remember {
        listOf(
            DemoMessage("Заявка на подключение", "Отправлено в техподдержку", "26.08"),
        )
    }
    var messageFolder by remember { mutableIntStateOf(0) }
    val folders = MessageFolder.entries

    val containerSteps = remember(scheme) {
        listOf(
            SurfaceContainerStep("Lowest", scheme.surfaceContainerLowest, "Подложка под весь блок контента"),
            SurfaceContainerStep("Low", scheme.surfaceContainerLow, "Секция / группа карточек"),
            SurfaceContainerStep("", scheme.surfaceContainer, "Обычная карточка"),
            SurfaceContainerStep("High", scheme.surfaceContainerHigh, "Приподнятый элемент"),
            SurfaceContainerStep("Highest", scheme.surfaceContainerHighest, "Верхний слой / акцентный блок"),
        )
    }

    LazyVerticalGrid(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background),
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Surface(
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Real UI — semantic ColorScheme", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Каждый токен — в своей роли. «On*» — только для контента поверх пары *.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        item(span = { GridItemSpan(2) }) {
            SurfaceContainerContrastStrip(steps = containerSteps)
        }

        item(span = { GridItemSpan(2) }) {
            SurfaceContainerLadder(steps = containerSteps)
        }

        item(span = { GridItemSpan(2) }) {
            SemanticRoleLegend()
        }

        item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(scheme.surfaceContainerLow)
                    .padding(12.dp),
            ) {
                Text(
                    "surfaceContainerLow — секция «Команда»",
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        items(users) { user ->
            UserProfileCard(user)
        }

        item(span = { GridItemSpan(2) }) {
            BulletedListCard(bullets)
        }

        item(span = { GridItemSpan(2) }) {
            PrimarySecondaryTertiaryStrip()
        }

        item(span = { GridItemSpan(2) }) {
            ErrorRoleBanner()
        }

        item(span = { GridItemSpan(2) }) {
            MessagesArchiveSection(
                folders = folders,
                messageFolder = messageFolder,
                onFolderChange = { messageFolder = it },
                inboxMessages = inboxMessages,
                sentMessages = sentMessages,
            )
        }

        item(span = { GridItemSpan(2) }) {
            InverseSurfaceStrip()
        }

        item(span = { GridItemSpan(2) }) {
            OutlineRolesDemo()
        }

        item(span = { GridItemSpan(2) }) {
            ScrimOverlayDemo()
        }

        item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SurfaceContainerContrastStrip(steps: List<SurfaceContainerStep>) {
    val scheme = MaterialTheme.colorScheme
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Ступени surfaceContainer* рядом", style = MaterialTheme.typography.titleSmall)
            Text(
                "Если полоски сливаются — проблема палитры, не компонента",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                steps.forEach { step ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(step.container)
                            .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.extraSmall)
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            step.label.ifEmpty { "default" },
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceContainerLadder(steps: List<SurfaceContainerStep>) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(scheme.surfaceContainerLowest)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "Lowest — базовый inset экрана",
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        steps.drop(1).forEach { step ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(step.container)
                    .padding(12.dp),
            ) {
                Column {
                    Text(
                        "surfaceContainer${step.label}".let { if (step.label.isEmpty()) "surfaceContainer" else it },
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                    Text(step.usage, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SemanticRoleLegend() {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceVariant),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Карта ролей (кратко)", style = MaterialTheme.typography.titleSmall, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            RoleLine("surface / onSurface", "базовые плоскости компонентов")
            RoleLine("surfaceVariant / onSurfaceVariant", "более мягкий фон, вторичный текст")
            RoleLine("primary* / onPrimary*", "главные CTA и бренд")
            RoleLine("secondary* / onSecondary*", "второстепенные акценты")
            RoleLine("tertiary* / onTertiary*", "контрастные акценты, badges")
            RoleLine("error* / onError*", "ошибки: container — фон баннера, error — иконка/кнопка")
            RoleLine("inverse*", "Snackbar, tooltip на тёмной/светлой плашке")
            RoleLine("outline*", "обводки, не background")
        }
    }
}

@Composable
private fun RoleLine(token: String, meaning: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(token, style = MaterialTheme.typography.labelSmall, color = scheme.primary, modifier = Modifier.weight(0.45f))
        Text(meaning, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.weight(0.55f))
    }
}

@Composable
private fun UserProfileCard(user: DemoUser) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = scheme.surfaceContainer,
            contentColor = scheme.onSurface,
        ),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(user.initials, style = MaterialTheme.typography.labelLarge, color = scheme.onPrimaryContainer)
                }
                Column(Modifier.padding(start = 8.dp).weight(1f)) {
                    Text(user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(user.role, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(color = scheme.tertiaryContainer, contentColor = scheme.onTertiaryContainer, shape = MaterialTheme.shapes.small) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, Modifier.size(14.dp))
                    Text(user.status, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun BulletedListCard(bullets: List<DemoBullet>) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = scheme.primary)
                Text(
                    "Правила сочетания цветов",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            bullets.forEachIndexed { index, bullet ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(bullet.text, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                        Text(bullet.roleHint, style = MaterialTheme.typography.labelSmall, color = scheme.outline)
                    }
                }
                if (index < bullets.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = scheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun PrimarySecondaryTertiaryStrip() {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(scheme.surfaceContainerLowest)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Primary / Secondary / Tertiary — только по назначению", style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = scheme.primary, contentColor = scheme.onPrimary)) {
            Text("primary + onPrimary")
        }
        FilledTonalButton(onClick = {}, colors = ButtonDefaults.filledTonalButtonColors(containerColor = scheme.secondaryContainer, contentColor = scheme.onSecondaryContainer)) {
            Text("secondaryContainer")
        }
        Surface(color = scheme.tertiaryContainer, contentColor = scheme.onTertiaryContainer, shape = MaterialTheme.shapes.small) {
            Text("tertiaryContainer badge", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
        }
    }
}

@Composable
private fun ErrorRoleBanner() {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = scheme.errorContainer,
            contentColor = scheme.onErrorContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null)
                Column(Modifier.padding(start = 12.dp)) {
                    Text("errorContainer — фон предупреждения", style = MaterialTheme.typography.titleSmall)
                    Text("onErrorContainer — текст на нём", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = scheme.error)
            Text("error — только иконка/мелкий акцент, не фон экрана", style = MaterialTheme.typography.bodySmall, color = scheme.onSurface)
        }
    }
}

@Composable
private fun MessagesArchiveSection(
    folders: List<MessageFolder>,
    messageFolder: Int,
    onFolderChange: (Int) -> Unit,
    inboxMessages: List<DemoMessage>,
    sentMessages: List<DemoMessage>,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(scheme.secondaryContainer)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Archive, contentDescription = null, tint = scheme.onSecondaryContainer)
            Text("Архив сообщений", style = MaterialTheme.typography.titleMedium, color = scheme.onSecondaryContainer)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            folders.forEachIndexed { index, folder ->
                FilterChip(
                    selected = messageFolder == index,
                    onClick = { onFolderChange(index) },
                    label = {
                        Text(
                            when (folder) {
                                MessageFolder.Inbox -> "Входящие"
                                MessageFolder.Sent -> "Отправленные"
                                MessageFolder.Archive -> "Архив"
                            },
                        )
                    },
                    leadingIcon = when (folder) {
                        MessageFolder.Inbox -> {
                            { Icon(Icons.Filled.Inbox, contentDescription = null, Modifier.size(18.dp)) }
                        }
                        MessageFolder.Sent -> {
                            { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, Modifier.size(18.dp)) }
                        }
                        MessageFolder.Archive -> {
                            { Icon(Icons.Filled.Archive, contentDescription = null, Modifier.size(18.dp)) }
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        MessagesArchiveCard(
            messages = when (folders[messageFolder]) {
                MessageFolder.Inbox -> inboxMessages
                MessageFolder.Sent -> sentMessages
                MessageFolder.Archive -> emptyList()
            },
            emptyHint = when (folders[messageFolder]) {
                MessageFolder.Archive -> "Архив пуст"
                else -> "Нет сообщений"
            },
        )
    }
}

@Composable
private fun MessagesArchiveCard(messages: List<DemoMessage>, emptyHint: String) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerHighest),
    ) {
        Column(Modifier.padding(12.dp)) {
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(scheme.surfaceVariant)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emptyHint, color = scheme.onSurfaceVariant)
                }
            } else {
                messages.forEachIndexed { index, message ->
                    Column(Modifier.fillMaxWidth()) {
                        Text(message.subject, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                        Text(message.preview, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        Text(message.date, style = MaterialTheme.typography.labelSmall, color = scheme.outline, modifier = Modifier.padding(top = 2.dp))
                    }
                    if (index < messages.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = scheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun InverseSurfaceStrip() {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = scheme.inverseSurface,
        contentColor = scheme.inverseOnSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("inverseSurface — Snackbar / toast", style = MaterialTheme.typography.titleSmall)
                Text("inverseOnSurface — текст", style = MaterialTheme.typography.bodySmall)
            }
            Text("Action", color = scheme.inversePrimary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun OutlineRolesDemo() {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                "outline — граница OutlinedCard",
                modifier = Modifier.padding(16.dp),
                color = scheme.onSurface,
            )
        }
        HorizontalDivider(color = scheme.outlineVariant)
        Text("outlineVariant — HorizontalDivider", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun ScrimOverlayDemo() {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(MaterialTheme.shapes.medium),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scheme.surfaceContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text("Контент под модалкой", color = scheme.onSurface)
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scheme.scrim.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerHigh)) {
                Text(
                    "scrim — затемнение; surfaceContainerHigh — диалог",
                    modifier = Modifier.padding(16.dp),
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
