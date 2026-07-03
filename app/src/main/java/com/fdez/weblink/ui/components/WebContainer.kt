package com.fdez.weblink.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.fdez.weblink.bridge.WebBridge

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebContainer(
    url: String,
    bridge: WebBridge,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                addJavascriptInterface(bridge, "AndroidBridge")
                onWebViewCreated(this)
                loadUrl(url)
            }
        },
        modifier = modifier,
        update = { webView ->
            // Update URL if needed, though usually handled by loadUrl in factory for simple cases
            // webView.loadUrl(url) 
        }
    )
}
