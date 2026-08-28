# JCTheme / Material3JetpackComposeThemeChecker

**Полный roadmap разработки + инструкция для ИИ-программиста по воссозданию проекта с нуля без исходного кода.**

---

## 1. Назначение проекта

Интерактивный **KMP Compose Material 3 Theme Checker** — учебное/демо-приложение для плотного изучения Material Design 3 в Jetpack Compose Multiplatform:

- просмотр всех semantic color tokens темы;
- showcase компонентов M3 с **inspect по tap/long-press**;
- «живая» вёрстка с правильной иерархией `surfaceContainer*`;
- типографика, shapes, elevation, interaction states, theme lab;
- переключение Light/Dark через `PreferableMaterialTheme` (как в ldsonline).

**Live (GitHub Pages):** https://ishumakov881.github.io/Material3JetpackComposeThemeChecker/

**Репозиторий:** https://github.com/ishumakov881/Material3JetpackComposeThemeChecker

**Локальная папка:** `C:\Users\reznichenko.i\Desktop\aa`

**Gradle root name:** `JCTheme`

**Package:** `com.ishumakov881.jctheme`

---

## 2. Хронологический roadmap (как строили)

| Этап | Задача | Результат |
|------|--------|-----------|
| 1 | Базовый KMP + Compose + theme-material3 | `App.kt`, `PreferableMaterialTheme`, TopAppBar с toggle темы |
| 2 | Tab «Components» — showcase M3 | `ComponentShowcaseScreen.kt` — секции компонентов |
| 3 | Tab «Real UI» | `ThemeHarmonyScreen.kt` — layered UI, surfaceContainer иерархия |
| 4 | Style Inspector | `ComponentStyleInspector.kt` — extractors + dialog + Copy |
| 5 | Inspect wiring | `InspectableComponent` — tap (static) / long-press (interactive) |
| 6 | ColorScheme tokens | 33 токена + `material3UsageHints` при клике на swatch |
| 7 | Fix hex | `Color.toArgb()` вместо сырого `Color.value` (CMP packed color) |
| 8 | Card colors fix | `Color.Unspecified` → resolve через `CardDefaults.cardColors()` baseline |
| 9 | Copy + code snippets | `codeSnippet` / `inferCodeSnippet()` / monospace block в dialog |
| 10 | Wasm build fix | `"%.0f".format()` → `(value * 100).roundToInt()` для wasmJs |
| 11 | GitHub Pages | `webApp/webpack.config.d/github-pages.js`, CI workflow, ветка `gh-pages` |
| 12 | Tab «Typography» | 15 стилей `MaterialTheme.typography` |
| 13 | Tab «Shapes» | shapes tokens + elevation ladder + Card variants |
| 14 | Tab «States» | enabled/disabled/error/selected матрица |
| 15 | Tab «Theme» | PreferableMaterialTheme lab + light/dark reference |
| 16 | 6 tabs navigation | `ScrollableTabRow` в `MainTabsScreen.kt` |

---

## 3. Архитектура

```
App.kt (PreferableMaterialTheme + Scaffold + TopAppBar)
  └── MainTabsScreen.kt (ScrollableTabRow, 6 вкладок)
        ├── 0: ComponentShowcaseScreen.kt
        ├── 1: ThemeHarmonyScreen.kt
        ├── 2: TypographyShowcaseScreen.kt
        ├── 3: ShapesElevationShowcaseScreen.kt
        ├── 4: StatesShowcaseScreen.kt
        └── 5: ThemeLabScreen.kt

ComponentStyleInspector.kt (общий для всех вкладок)
  ├── ComponentStyleSpec / extractors
  ├── ComponentStyleInspectorDialog
  └── InspectableComponent
```

**Принцип:** UI-экраны только показывают контент; вся логика inspect — в одном файле `ComponentStyleInspector.kt`.

---

## 4. Модули Gradle

| Модуль | Назначение |
|--------|------------|
| `:shared` | Весь UI + inspector (`commonMain`) |
| `:androidApp` | Android shell |
| `:desktopApp` | JVM/Desktop (Compose Desktop) |
| `:webApp` | wasmJs + js browser entry |

`settings.gradle.kts`: `include(":androidApp", ":desktopApp", ":shared", ":webApp")`

### Targets в `:shared`

- `android`, `jvm`, `js`, `wasmJs`, `iosArm64`, `iosSimulatorArm64`
- Для wasm/desktop достаточно `jvm` + `wasmJs`; `kotlin.native.ignoreDisabledTargets=true` в `gradle.properties` (Windows без macOS для iOS)

---

## 5. Зависимости (gradle/libs.versions.toml)

```toml
kotlin = "2.4.10"
composeMultiplatform = "1.11.1"
material3 = "1.11.0-alpha07"
themeMaterial3 = "1.0.0"   # io.github.softartdev:theme-material3
agp = "9.0.1"
android-compileSdk = "36"
android-minSdk = "24"
```

**`:shared` commonMain:**

- `compose.runtime`, `foundation`, `material3`, `ui`, `components.resources`
- `api(theme-material3)` — `PreferableMaterialTheme`
- `compose-material-icons-extended`
- `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`

**Примечание:** `theme-material3` не поддерживает **js** target — warning в Gradle; **wasmJs / jvm / android** собираются.

---

## 6. Шесть вкладок — содержание

### Tab 0 — Components (`ComponentShowcaseScreen.kt`)

**Секции showcase:**

1. ColorScheme tokens (33) — swatch + inspect usage
2. Buttons — Filled, FilledTonal, Outlined, Text, Elevated
3. FAB & Icon buttons
4. Chips — Assist, ElevatedAssist, Filter, Input, Suggestion
5. Cards & Surfaces — Filled/Elevated/Outlined Card, Surface tonal
6. Text fields — Filled, Outlined
7. Selection controls — Checkbox, Switch, RadioButton
8. Slider & Progress — sliders, range, linear/circular, custom 3-dot loaders
9. Badge
10. NavigationBar
11. TabRow
12. Segmented buttons
13. SearchBar
14. ListItem & Dividers
15. Feedback — Snackbar trigger, AlertDialog

**Inspect:** tap на static, **long-press** на interactive (`InspectableComponent(interactive = true)`).

### Tab 1 — Real UI (`ThemeHarmonyScreen.kt`)

Реалистичный UI: профили, bullet list, message archive, error banner, snackbar inverse, scrim+dialog, ladder `surfaceContainerLowest` → `Highest`, semantic role legend (RU).

### Tab 2 — Typography (`TypographyShowcaseScreen.kt`)

15 стилей в 5 группах: Display, Headline, Title, Body, Label. Tap → `extractTypographySpec`.

### Tab 3 — Shapes (`ShapesElevationShowcaseScreen.kt`)

- 5 shape tokens (`extraSmall` … `extraLarge`)
- Shapes on Chip/Card/FAB
- Card Filled / Elevated / Outlined elevation
- Shadow ladder Level 0–5 (0, 1, 3, 6, 8, 12 dp)
- Tonal-only surfaces (shadow=0)

### Tab 4 — States (`StatesShowcaseScreen.kt`)

Button, TextField (normal/error/disabled), FilterChip, Checkbox, Switch, RadioButton — enabled vs disabled (+ selected где нужно).

### Tab 5 — Theme (`ThemeLabScreen.kt`)

- Текущий режим `PreferableMaterialTheme` (Light/Dark/System)
- Swatch ключевых токенов активной темы
- Side-by-side `lightColorScheme()` vs `darkColorScheme()` (M3 reference)
- Snapshot typography + shapes
- Snippet `colorScheme.copy(primary = …)`

---

## 7. Component Style Inspector — ядро системы

**Файл:** `shared/src/commonMain/kotlin/com/ishumakov881/jctheme/ComponentStyleInspector.kt` (~1300 строк)

### Модели

```kotlin
data class ComponentStyleProperty(val name: String, val value: String)

data class ComponentStyleSpec(
    val componentType: String,
    val label: String,
    val properties: List<ComponentStyleProperty>,
    val defaultsSource: String? = null,
    val codeSnippet: String? = null,
)
```

### Ключевые функции

| Функция | Назначение |
|---------|------------|
| `formatColorHex(color)` | **Обязательно** `color.toArgb()`, не `color.value` |
| `ColorScheme.tokenNameFor(color)` | Сравнение через `toArgb()`; skip `isUnspecified` |
| `ColorScheme.colorForTokenLabel(label)` | 33 токена |
| `ColorSchemeTokenCatalog` | `allLabels` + `material3UsageHints(token)` |
| `ShapeTokenCatalog` | 5 shapes + usage hints |
| `MaterialElevationCatalog` | Level 0–5 |
| `extract*Spec(...)` | Extractors для каждого типа |
| `inferCodeSnippet(...)` | Авто-генерация Kotlin snippet |
| `resolvedCodeSnippet()` | `codeSnippet ?: inferCodeSnippet(...)` |
| `toClipboardText()` | Spec + Code example для Copy |
| `InspectableComponent` | Обёртка tap/long-press → dialog |
| `ComponentStyleInspectorDialog` | AlertDialog + SelectionContainer + Copy |

### Extractors (полный список)

- `extractCardColorsSpec` — resolve `Color.Unspecified` через baseline `CardDefaults.cardColors()`
- `extractSurfaceSpec`, `extractButtonColorsSpec`, `extractFabSpec`, `extractIconButtonColorsSpec`
- `extractChipStyleSpec`, `extractTextFieldColorsSpec`
- `extractCheckboxColorsSpec`, `extractSwitchColorsSpec`, `extractRadioButtonColorsSpec`
- `extractSliderColorsSpec`, `extractSliderDefaultsSpec`
- `extractLinearProgressSpec`, `extractCircularProgressSpec`
- `extractColorSchemeTokenSpec`
- `extractTypographySpec`
- `extractShapeTokenSpec`, `extractElevationSpec`, `extractCardElevationSpec`
- `extractNavigationBarSpec`
- `extractInteractionStateSpec`, `extractThemeLabSpec`
- `extractCustomLoaderSpec`

### CardColors и Unspecified

`CardDefaults.cardColors()` с default params кладёт в объект **`Color.Unspecified`** — не реальный цвет. Card при draw подставляет theme default (`surfaceContainerHighest` для Filled).

Inspector **resolve:**

```kotlin
private fun CardColors.resolveForInspector(variant: CardColorVariant): CardColors {
    val baseline = when (variant) {
        Filled -> CardDefaults.cardColors()
        Elevated -> CardDefaults.elevatedCardColors()
        Outlined -> CardDefaults.outlinedCardColors()
    }
    return CardColors(
        containerColor = containerColor.takeOrElse { baseline.containerColor },
        // ...
    )
}
```

### InspectableComponent (поведение пользователя)

```kotlin
@Composable
fun InspectableComponent(
    spec: @Composable () -> ComponentStyleSpec,
    onInspect: (ComponentStyleSpec) -> Unit,
    interactive: Boolean = false,
    content: @Composable () -> Unit,
) {
    val resolvedSpec = spec()
    Box {
        content()
        Text(
            modifier = Modifier
                .then(if (interactive) Modifier.pointerInput { detectTapGestures(onLongPress = { onInspect(resolvedSpec) }) }
                      else Modifier.clickable { onInspect(resolvedSpec) })
                .align(Alignment.TopEnd),
            text = "[*]",
            color = Color.Red,
        )
    }
}
```

> **Важно:** красный маркер `[*]` — debug overlay пользователя; не удалять без явной просьбы.

---

## 8. App shell (`App.kt`)

```kotlin
PreferableMaterialTheme {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("JCTheme") },
                actions = {
                    IconButton(onClick = {
                        val next = if (isDark) ThemeEnum.Light else ThemeEnum.Dark
                        themePrefs.themeState.value = next
                        themePrefs.preferenceHelper.themeEnum = next
                    }) { /* LightMode / DarkMode icon */ }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        MainTabsScreen(snackbarHostState, Modifier.padding(padding).fillMaxSize())
    }
}
```

Imports: `com.softartdev.theme.material3.PreferableMaterialTheme`, `themePrefs`, `ThemeEnum`.

---

## 9. Web / GitHub Pages

### publicPath

**Файл:** `webApp/webpack.config.d/github-pages.js`

```javascript
;(function (config) {
    config.output.publicPath = "/Material3JetpackComposeThemeChecker/";
})(config);
```

Имя репозитория = subpath на `*.github.io`.

### Сборка wasm

```powershell
cd aa
.\gradlew.bat :webApp:wasmJsBrowserDistribution
```

**Output:** `webApp/build/dist/wasmJs/productionExecutable/`

### CI (`.github/workflows/deploy-pages.yml`)

- Trigger: push `main`
- `chmod +x gradlew`
- `./gradlew :webApp:wasmJsBrowserDistribution`
- `actions/upload-pages-artifact` → `actions/deploy-pages`

**Известная проблема:** шаг `deploy` падает, если в Settings → Pages не выбран source **GitHub Actions**. Обход — публикация через ветку **`gh-pages`**:

```powershell
# После wasmJsBrowserDistribution — скопировать productionExecutable в orphan repo и:
git push -f origin gh-pages
```

### Dev run

```powershell
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
# или desktop:
$env:SKIKO_RENDER_API="SOFTWARE"
.\gradlew.bat :desktopApp:run
```

---

## 10. Wasm / KMP pitfalls (обязательно знать при воссоздании)

| Проблема | Решение |
|----------|---------|
| `"%.0f".format(x)` не компилируется на wasmJs | `(x * 100).roundToInt()` + `import kotlin.math.roundToInt` |
| `Color.value` → `#00000000` в inspector | Использовать `Color.toArgb()` |
| `Color.Unspecified` в CardColors | `takeOrElse { baseline.* }` |
| `CornerSize.Zero` недоступен в CMP | `corner.toString()` в `describeCornerSize` |
| DirectX12 на Windows desktop | `$env:SKIKO_RENDER_API="SOFTWARE"` |
| Gradle CI exit 126 | `chmod +x gradlew` перед build |
| theme-material3 + js target | Warning only; не использовать js для production web — только wasmJs |

---

## 11. Пошаговое воссоздание с нуля (для ИИ)

### Шаг A — Scaffold проекта

1. Создать **Kotlin Multiplatform** проект с Compose Multiplatform Wizard (или KMP template).
2. Modules: `shared`, `androidApp`, `desktopApp`, `webApp`.
3. Прописать версии из раздела 5 в `libs.versions.toml`.
4. В `:shared` подключить `theme-material3`, material3, icons-extended.

### Шаг B — App + навигация

1. `App.kt` — `PreferableMaterialTheme`, Scaffold, theme toggle.
2. `MainTabsScreen.kt` — начать с 1 tab, постепенно добавлять до 6.
3. `ScrollableTabRow` при >4 вкладках.

### Шаг C — Inspector (сделать рано)

1. Создать `ComponentStyleInspector.kt`:
   - `ComponentStyleSpec`, `formatColorHex` через `toArgb()`
   - `ComponentStyleInspectorDialog` + Copy (`LocalClipboardManager`)
   - `InspectableComponent`
2. Первый extractor: `extractColorSchemeTokenSpec`.
3. Подключить dialog в showcase screen: `var inspectedSpec by remember { mutableStateOf(null) }`.

### Шаг D — Tab Components

1. `ComponentShowcaseScreen.kt` — LazyColumn + `ShowcaseSection` helper.
2. `ColorSchemeTokenCatalog.allLabels` — 33 токена.
3. Оборачивать виджеты в `InspectableComponent`.
4. Добавлять секции по списку из раздела 6.

### Шаг E — Tab Real UI

1. `ThemeHarmonyScreen.kt` — LazyVerticalGrid / Column с layered cards.
2. Демонстрировать `surfaceContainerLowest` … `Highest`, semantic colors, inverse snackbar, scrim.

### Шаг F — Tabs Typography / Shapes / States / Theme

Создать отдельные файлы по образцу `TypographyShowcaseScreen.kt` (секции в Card, inspect на каждый row).

### Шаг G — Code snippets

1. Добавить `codeSnippet` в `ComponentStyleSpec`.
2. Реализовать `inferCodeSnippet()` switch по `componentType`.
3. В dialog — `Surface(surfaceContainerHigh)` + `FontFamily.Monospace`.

### Шаг H — GitHub Pages

1. `webApp/webpack.config.d/github-pages.js` с правильным `publicPath`.
2. Workflow + `kotlin-js-store/wasm/yarn.lock` commit.
3. `kotlin.native.ignoreDisabledTargets=true`.

---

## 12. Инвентарь исходников (commonMain UI)

```
com/ishumakov881/jctheme/
├── App.kt                          # Root + theme toggle
├── MainTabsScreen.kt               # 6 tabs router
├── ComponentShowcaseScreen.kt      # Tab 0 (~1100 lines)
├── ThemeHarmonyScreen.kt           # Tab 1
├── TypographyShowcaseScreen.kt     # Tab 2
├── ShapesElevationShowcaseScreen.kt # Tab 3
├── StatesShowcaseScreen.kt         # Tab 4
├── ThemeLabScreen.kt               # Tab 5
├── ComponentStyleInspector.kt    # Inspector + all extractors (~1300 lines)
├── Greeting.kt / GreetingUtil.kt / Platform.kt  # KMP template leftovers (optional)
```

---

## 13. Git history (ключевые коммиты)

| Commit | Смысл |
|--------|-------|
| `9d4c2cb` | Color inspector fix, wasm, GitHub Pages workflow |
| `af4894a` | CI: chmod gradlew |
| `8752af4` | 6 tabs, snippets, States, Theme lab |

---

## 14. ColorScheme — полный список 33 токенов

```
primary, onPrimary, primaryContainer, onPrimaryContainer,
secondary, onSecondary, secondaryContainer, onSecondaryContainer,
tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
error, onError, errorContainer, onErrorContainer,
background, onBackground,
surface, onSurface, surfaceVariant, onSurfaceVariant,
surfaceContainerLowest, surfaceContainerLow, surfaceContainer,
surfaceContainerHigh, surfaceContainerHighest,
outline, outlineVariant,
inverseSurface, inverseOnSurface, inversePrimary,
scrim
```

---

## 15. Typography — 15 стилей

```
displayLarge, displayMedium, displaySmall,
headlineLarge, headlineMedium, headlineSmall,
titleLarge, titleMedium, titleSmall,
bodyLarge, bodyMedium, bodySmall,
labelLarge, labelMedium, labelSmall
```

---

## 16. Shapes — 5 токенов

```
extraSmall, small, medium, large, extraLarge
```

M3 defaults (reference): ~4, 8, 12, 16, 28 dp corners.

---

## 17. Elevation — M3 levels

| Level | dp | Пример использования |
|-------|-----|----------------------|
| 0 | 0 | Filled Card rest |
| 1 | 1 | Elevated Card rest |
| 2 | 3 | FAB rest |
| 3 | 6 | FAB pressed |
| 4 | 8 | Large FAB |
| 5 | 12 | App bar scrolled |

---

## 18. Критерии готовности (Definition of Done)

- [ ] 6 вкладок переключаются, состояние tab saveable
- [ ] Light/Dark toggle в AppBar работает
- [ ] Tap/long-press открывает dialog с properties + code snippet
- [ ] Copy копирует spec + snippet
- [ ] Color hex совпадает с визуальным swatch
- [ ] Card inspect показывает resolved colors, не `#00000000`
- [ ] `:shared:compileKotlinWasmJs` успешен
- [ ] `:webApp:wasmJsBrowserDistribution` успешен
- [ ] GitHub Pages открывается по subpath URL

---

## 19. Что НЕ входит в проект (намеренно)

- Koin / DI
- Navigation Compose (только tabs)
- Dynamic color / Material You seed
- Полный inspect на каждый widget в Tab 0 (TabRow, SearchBar частично без inspect)
- `LocalClipboard` migration (deprecated warning on `LocalClipboardManager`)
- js target production (только wasmJs для web)

---

## 20. Prompt для ИИ (копировать целиком)

```
Создай KMP Compose проект "JCTheme" (package com.ishumakov881.jctheme) — Material 3 Theme Checker.

Stack: Kotlin 2.4.10, Compose Multiplatform 1.11.1, material3 1.11.0-alpha07,
io.github.softartdev:theme-material3:1.0.0 (PreferableMaterialTheme).

Modules: shared (UI), androidApp, desktopApp, webApp (wasmJs).

App: PreferableMaterialTheme + TopAppBar theme toggle + MainTabsScreen (6 tabs):
0 ComponentShowcaseScreen — M3 components + 33 ColorScheme swatches + InspectableComponent
1 ThemeHarmonyScreen — realistic layered UI with surfaceContainer hierarchy
2 TypographyShowcaseScreen — all 15 typography styles
3 ShapesElevationShowcaseScreen — shapes + elevation ladders
4 StatesShowcaseScreen — enabled/disabled/error states
5 ThemeLabScreen — active theme + light/dark reference + customization snippet

ComponentStyleInspector.kt: ComponentStyleSpec, extractors, dialog with Copy,
Color.toArgb() for hex, Color.Unspecified resolution for CardColors,
inferCodeSnippet() for Kotlin examples, InspectableComponent (tap/long-press).

Web: webApp/webpack.config.d/github-pages.js publicPath=/RepoName/,
gradlew :webApp:wasmJsBrowserDistribution, GitHub Pages via gh-pages branch or Actions.

Wasm: no String.format on Float; use roundToInt().
Desktop: SKIKO_RENDER_API=SOFTWARE if DirectX fails.

Follow docs/PROJECT_ROADMAP_AND_AI_RECREATION.md in repo for full spec.
```

---

*Документ создан: 2026-08-28. Актуально для commit `8752af4` (main) и gh-pages deploy с 6 вкладками.*
