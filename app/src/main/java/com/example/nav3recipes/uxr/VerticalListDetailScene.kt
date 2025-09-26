@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.nav3recipes.uxr

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.Scene
import androidx.navigation3.ui.SceneStrategy
import com.example.nav3recipes.uxr.VerticalListDetailScene.Companion.VERTICAL_LIST_DETAIL_KEY

internal class VerticalListDetailScene<T : Any>(
    val list: NavEntry<T>,
    val detail: NavEntry<T>?,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {

    override val entries: List<NavEntry<T>> = listOfNotNull(list, detail)
    override val key: Any = entries.last().contentKey

    override val content: @Composable (() -> Unit)
        get() = {
            Column {
                Column {
                    Row(modifier = Modifier.weight(0.5f)) {
                        list.Content()
                    }
                    detail?.let {
                        Row(modifier = Modifier.weight(0.5f)) {
                            it.Content()
                        }
                    }
                }
            }
        }

    companion object {
        const val VERTICAL_LIST_DETAIL_KEY = "VerticalListDetail"

        fun list(sceneKey: Any = VERTICAL_LIST_DETAIL_KEY + "_List") =
            mapOf(VERTICAL_LIST_DETAIL_KEY to VerticalListDetailMetadata.ListMetadata(sceneKey))

        fun detail(sceneKey: Any = VERTICAL_LIST_DETAIL_KEY + "_Detail") =
            mapOf(VERTICAL_LIST_DETAIL_KEY to VerticalListDetailMetadata.DetailMetadata(sceneKey))
    }
}

internal sealed interface VerticalListDetailMetadata {
    val sceneKey: Any

    data class ListMetadata(override val sceneKey: Any) : VerticalListDetailMetadata
    data class DetailMetadata(override val sceneKey: Any) : VerticalListDetailMetadata
}

internal class VerticalListDetailSceneStrategy<T : Any> : SceneStrategy<T> {

    @Composable
    override fun calculateScene(
        entries: List<NavEntry<T>>,
        onBack: (Int) -> Unit
    ): Scene<T>? {
        val size = LocalWindowInfo.current.containerSize

        if (size.width >= size.height) {
            return null
        }

        val candidates = entries.reversed().takeWhile {
            it.metadata.containsKey(VERTICAL_LIST_DETAIL_KEY)
        }

        val listToDetailPair: Pair<NavEntry<T>, NavEntry<T>?>? =
            if (candidates.size == 1 && candidates.first().isList()) {
                candidates.first() to null
            } else if (candidates.size == 2 && candidates[0].isDetail() && candidates[1].isList()) {
                candidates[1] to candidates[0]
            } else {
                null
            }

        if (listToDetailPair == null) {
            return null
        }

        return VerticalListDetailScene(
            list = listToDetailPair.first,
            detail = listToDetailPair.second,
            previousEntries = entries.dropLast(1)
        )
    }

    private fun NavEntry<T>.isList() = metadata.get(VERTICAL_LIST_DETAIL_KEY) is VerticalListDetailMetadata.ListMetadata
    private fun NavEntry<T>.isDetail() = metadata.get(VERTICAL_LIST_DETAIL_KEY) is VerticalListDetailMetadata.DetailMetadata

}