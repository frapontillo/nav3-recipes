package com.example.nav3recipes.uxr

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.EntryProviderBuilder
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entry
import androidx.navigation3.ui.Scene
import androidx.navigation3.ui.SceneStrategy
import com.example.nav3recipes.uxr.ActivitySceneStrategy.Companion.ACTIVITY_SCENE_KEY

data class ActivityTarget<I : Any, O : Any>(
    val contract: ActivityResultContract<I, O>,
    val input: I
)

inline fun <reified T : Any, I: Any, O: Any> EntryProviderBuilder<*>.activityEntry(
    contract: ActivityResultContract<I, O>,
    input: I,
    noinline clazzContentKey: (key: @JvmSuppressWildcards T) -> Any = { it.toString() }
) {
    entry<T>(
        metadata = ActivitySceneStrategy.activity(
            contract = contract,
            input = input
        ),
        clazzContentKey = clazzContentKey
    ) {
        // no content
    }
}

inline fun <reified T : Any, I: Any, O: Any> EntryProviderBuilder<*>.activityEntry(
    crossinline contractBuilder: (T) -> ActivityResultContract<I, O>,
    crossinline inputBuilder: (T) -> I,
    navBackStack: NavBackStack<NavKey>,
    noinline clazzContentKey: (key: @JvmSuppressWildcards T) -> Any = { it.toString() }
) {
    entry<T>(
        clazzContentKey = clazzContentKey
    ) {
        val launcher = rememberLauncherForActivityResult(contractBuilder.invoke(it)) {
            navBackStack.removeAt(navBackStack.lastIndex)
        }
        LaunchedEffect(launcher) {
            launcher.launch(inputBuilder(it))
        }
    }
}


class ActivityScene<T : Any>(
    val entry: NavEntry<T>,
    val navBackStack: NavBackStack<NavKey>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(entry)

    @Suppress("UNCHECKED_CAST")
    override val content: @Composable (() -> Unit)
        get() = {
            val target = entry.metadata[ACTIVITY_SCENE_KEY] as ActivityTarget<Any, Any>

            val launcher = rememberLauncherForActivityResult(target.contract) {
                navBackStack.removeAt(navBackStack.lastIndex)
            }
            LaunchedEffect(launcher) {
                launcher.launch(target.input)
            }
        }
}

class ActivitySceneStrategy<T : Any>(
    val navBackStack: NavBackStack<NavKey>
) : SceneStrategy<T> {

    @Composable
    override fun calculateScene(
        entries: List<NavEntry<T>>,
        onBack: (Int) -> Unit
    ): Scene<T>? {
        val lastEntry = entries.last()
        if (lastEntry.metadata.containsKey(ACTIVITY_SCENE_KEY)) {
            return ActivityScene(
                entry = lastEntry,
                navBackStack = navBackStack,
                key = lastEntry.contentKey,
                previousEntries = entries.dropLast(1)
            )
        }

        return null
    }

    companion object {
        const val ACTIVITY_SCENE_KEY = "ActivityScene"

        fun <I : Any, O: Any> activity(contract: ActivityResultContract<I, O>, input: I) = mapOf(
            ACTIVITY_SCENE_KEY to ActivityTarget(
                contract = contract,
                input = input
            )
        )
    }
}