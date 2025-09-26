@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.nav3recipes.uxr

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.Scene
import androidx.navigation3.ui.SceneStrategy
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.example.nav3recipes.uxr.TitledSinglePaneScene.Companion.TITLED_SINGLE_PANE_KEY

internal class TitledSinglePaneScene<T: Any>(
    val entry: NavEntry<T>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
): Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(entry)

    override val content: @Composable (() -> Unit)
        get() = {
            Column {
                val title = entry.metadata[TITLED_SINGLE_PANE_KEY] as? String
                title?.let {
                    Row {
                        CenterAlignedTopAppBar(title = {
                            Text(it)
                        })
                    }
                }
                Row {
                    entry.Content()
                }
            }
        }

    companion object {
        const val TITLED_SINGLE_PANE_KEY = "TitledSinglePane"

        fun titledSinglePane(title: String) = mapOf(TITLED_SINGLE_PANE_KEY to title)
    }
}

internal class TitledSinglePaneSceneStrategy<T: Any> : SceneStrategy<T> {

    @Composable
    override fun calculateScene(
        entries: List<NavEntry<T>>,
        onBack: (Int) -> Unit
    ): Scene<T>? {
        val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

        if (windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)) {
            return null
        }

        val lastEntry = entries.lastOrNull()
        if (lastEntry == null || lastEntry.metadata.containsKey(TITLED_SINGLE_PANE_KEY).not()) {
            return null
        }

        val sceneKey = lastEntry.contentKey
        return TitledSinglePaneScene(
            entry = lastEntry,
            key = sceneKey,
            previousEntries = entries.dropLast(1)
        )
    }

}