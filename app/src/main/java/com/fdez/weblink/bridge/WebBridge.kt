package com.fdez.weblink.bridge

import android.webkit.JavascriptInterface

class WebBridge(private val onMessageReceived: (String) -> Unit) {

    @JavascriptInterface
    fun postMessage(message: String) {
        onMessageReceived(message)
    }
}
