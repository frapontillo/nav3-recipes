/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.example.nav3recipes.uxr

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.SceneStrategy
import com.example.nav3recipes.content.ContentBase
import com.example.nav3recipes.ui.setEdgeToEdgeConfig
import com.example.nav3recipes.ui.theme.Grey90
import com.example.nav3recipes.ui.theme.colors
import kotlinx.serialization.Serializable

/**
 * Scenes UXR Study Exercise
 */

@Serializable
object ConversationList : NavKey

@Serializable
data class ConversationDetail(val id: Int) : NavKey {
    val color: Color
        get() = colors[id % colors.size]
}

@Serializable
data object SomeDialog : NavKey

@Serializable
data object SomeOtherScreen : NavKey

@Serializable
data object SomeOtherScreen2 : NavKey

private operator fun <T: Any> SceneStrategy<T>.plus(other: SceneStrategy<T>) = this.then(other)

class Exercise1Activity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setEdgeToEdgeConfig()
        super.onCreate(savedInstanceState)
        setContent {
            val backStack = rememberNavBackStack<NavKey>(ConversationList)
            val windowAdaptiveInfo = currentWindowAdaptiveInfo()
            val directive = remember(windowAdaptiveInfo) {
                calculatePaneScaffoldDirective(windowAdaptiveInfo)
                    .copy(horizontalPartitionSpacerSize = 0.dp)
            }

            val listDetailStrategy = rememberListDetailSceneStrategy<Any>(directive = directive)
            val verticalListDetailSceneStrategy = remember {
                VerticalListDetailSceneStrategy<Any>()
            }

            val dialogStrategy = remember { DialogSceneStrategy<Any>() }
            val activityStrategy = remember { ActivitySceneStrategy<Any>(
                navBackStack = backStack
            ) }
            val context = LocalContext.current

            Scaffold { paddingValues ->
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.padding(paddingValues),
                    sceneStrategy = activityStrategy + dialogStrategy + verticalListDetailSceneStrategy + listDetailStrategy,
                    entryProvider = entryProvider {
                        entry<ConversationList>(
                            metadata = ListDetailSceneStrategy.listPane {
                                ContentBase(
                                    title = "Choose a conversation from the list",
                                    modifier = Modifier.background(Grey90)
                                )
                            } + VerticalListDetailScene.list()
                        ) {
                            ConversationListScreen(
                                onConversationClicked = { conversationDetail ->
                                    // Pop any existing ConversationDetail screens
                                    backStack.removeIf { it is ConversationDetail }
                                    backStack.add(conversationDetail)
                                }
                            )
                        }
                        entry<ConversationDetail>(
                            metadata = ListDetailSceneStrategy.detailPane()
                                    + VerticalListDetailScene.detail()
                        ) { key ->
                            ConversationDetailScreen(
                                conversationDetail = key,
                                onButtonClick = {
                                    backStack.add(SomeDialog)
                                }
                            )
                        }
                        entry<SomeDialog>(
                            metadata = DialogSceneStrategy.dialog(
                                dialogProperties = DialogProperties(
                                    windowTitle = "Dialog title"
                                )
                            )
                        ) {
                            AlertDialog(
                                onDismissRequest = {
                                    backStack.removeIf { it is SomeDialog }
                                },
                                confirmButton = {
                                    Button(onClick = {
                                        backStack.add(SomeOtherScreen2)
                                    }) {
                                        Text("Open another activity")
                                    }
                                },
                                dismissButton = {
                                    Button(onClick = {
                                        backStack.removeIf { it is SomeDialog }
                                    }) {
                                        Text("Close")
                                    }
                                },
                                title = {
                                    Text("Some title")
                                },
                                text = {
                                    Text("This is a dialog")
                                }
                            )
                        }

                        // to be used when launcher and input depend on data in the NavKey
                        entry<SomeOtherScreen> {
                            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                                backStack.removeIf { it is SomeOtherScreen }
                            }
                            val context = LocalContext.current
                            LaunchedEffect(launcher) {
                                launcher.launch(Intent().setClass(context, SomeActivity::class.java))
                            }
                        }

                        /*
                        // created helper function as activityEntry
                        entry<SomeOtherScreen2>(
                            metadata = ActivitySceneStrategy.activity(
                                contract = ActivityResultContracts.StartActivityForResult(),
                                input = Intent().setClass(context, SomeActivity::class.java)
                            )
                        ) {
                            // no content
                        }
                        */

                        /*
                        // to be used when launcher and input are fixed
                        activityEntry<SomeOtherScreen2, Intent, ActivityResult>(
                            contract = ActivityResultContracts.StartActivityForResult(),
                            input = Intent().setClass(context, SomeActivity::class.java)
                        )
                        */

                        // to be used when launcher and input depend on data in the NavKey
                        activityEntry<SomeOtherScreen2, Intent, ActivityResult>(
                            contractBuilder = {
                                ActivityResultContracts.StartActivityForResult()
                            },
                            inputBuilder = {
                                Intent().setClass(context, SomeActivity::class.java)
                            },
                            navBackStack = backStack
                        )
                    }
                )
            }
        }
    }
}
