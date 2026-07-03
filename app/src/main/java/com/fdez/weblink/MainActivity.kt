package com.fdez.weblink

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fdez.weblink.bridge.WebBridge
import com.fdez.weblink.ui.components.InteractionConsole
import com.fdez.weblink.ui.components.WebContainer
import com.fdez.weblink.ui.theme.WebLinkTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebLinkTheme {
                val messages = remember { mutableStateListOf<String>() }
                var webView: WebView? by remember { mutableStateOf(null) }
                val bridge = remember { WebBridge { msg -> messages.add(0, msg) } }
                val navigator = rememberSupportingPaneScaffoldNavigator()
                val scope = rememberCoroutineScope()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    floatingActionButton = {
                        if (navigator.scaffoldValue[SupportingPaneScaffoldRole.Supporting] == PaneAdaptedValue.Hidden) {
                            FloatingActionButton(onClick = {
                                scope.launch {
                                    navigator.navigateTo(SupportingPaneScaffoldRole.Supporting)
                                }
                            }) {
                                Icon(Icons.Default.Terminal, contentDescription = "Console")
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        SupportingPaneScaffold(
                            directive = navigator.scaffoldDirective,
                            value = navigator.scaffoldValue,
                            mainPane = {
                                AnimatedPane(modifier = Modifier.fillMaxSize()) {
                                    WebContainer(
                                        url = "file:///android_asset/index.html",
                                        bridge = bridge,
                                        modifier = Modifier.fillMaxSize(),
                                        onWebViewCreated = { webView = it }
                                    )
                                }
                            },
                            supportingPane = {
                                AnimatedPane(modifier = Modifier.fillMaxSize()) {
                                    InteractionConsole(
                                        messages = messages,
                                        onSendMessage = { msg ->
                                            webView?.evaluateJavascript("receiveMessage('$msg')", null)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
