package com.ishumakov881.jctheme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabsScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        "Components",
        "Real UI",
        "Typography",
        "Shapes",
        "States",
        "Theme",
    )

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.fillMaxWidth(),
            edgePadding = 8.dp,
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                )
            }
        }

        when (selectedTab) {
            0 -> ComponentShowcaseScreen(
                snackbarHostState = snackbarHostState,
                modifier = Modifier.fillMaxSize(),
            )
            1 -> ThemeHarmonyScreen(modifier = Modifier.fillMaxSize())
            2 -> TypographyShowcaseScreen(modifier = Modifier.fillMaxSize())
            3 -> ShapesElevationShowcaseScreen(modifier = Modifier.fillMaxSize())
            4 -> StatesShowcaseScreen(modifier = Modifier.fillMaxSize())
            else -> ThemeLabScreen(modifier = Modifier.fillMaxSize())
        }
    }
}
