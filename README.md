# WebLink Communication Core

Este proyecto implementa un puente (bridge) de comunicación bidireccional entre código nativo (Android/iOS) y contenido web (JavaScript). El objetivo es permitir que una aplicación web cargada en un WebView interactúe con funciones del sistema operativo de forma transparente y unificada.

## 1. El Contrato de Comunicación (Interface)

Para mantener la compatibilidad multiplataforma utilizando el mismo código HTML/JS, se ha definido un estándar basado en el objeto `AndroidBridge`.

- **Web -> Nativo**: `window.AndroidBridge.postMessage(String)`
- **Nativo -> Web**: `window.receiveMessage(String)` (Función global en JS)

---

## 2. Web Layer (Shared Assets)

La parte web es agnóstica a la plataforma. Solo necesita interactuar con el objeto inyectado por el sistema nativo.

### Enviar mensajes al código nativo
```javascript
function sendToNative(data) {
    if (window.AndroidBridge) {
        window.AndroidBridge.postMessage(data);
    }
}
```

### Recibir mensajes desde el código nativo
El código nativo ejecutará directamente una función en el contexto global de la página:
```javascript
window.receiveMessage = function(message) {
    console.log("Recibido desde Nativo:", message);
    // Lógica para procesar el mensaje
};
```

---

## 3. Android Core (Kotlin)

### La Interfaz del Bridge
Se utiliza la anotación `@JavascriptInterface` para exponer métodos de Kotlin al motor de JavaScript de Chromium.

```kotlin
class WebBridge(private val onMessageReceived: (String) -> Unit) {
    @JavascriptInterface
    fun postMessage(message: String) {
        onMessageReceived(message) // Ejecutado en el hilo de la WebView
    }
}
```

### Configuración del WebView
Es crucial habilitar JavaScript y añadir la interfaz con el nombre exacto `"AndroidBridge"`.

```kotlin
webView.settings.javaScriptEnabled = true
webView.addJavascriptInterface(webBridge, "AndroidBridge")
```

### Enviar mensajes a JS
```kotlin
webView.evaluateJavascript("receiveMessage('$mensaje')", null)
```

---

## 4. iOS Core (Swift)

iOS utiliza `WKWebView` y su sistema de `messageHandlers`. Para mantener la compatibilidad con el nombre `AndroidBridge`, se inyecta un "Shim" de compatibilidad.

### El Handler Nativo
Swift implementa el protocolo `WKScriptMessageHandler`.

```swift
func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
    if message.name == "AndroidBridge", let body = message.body as? String {
        // Mensaje recibido desde JS
    }
}
```

### Shim de Compatibilidad (Inyección de Script)
Debido a que iOS usa por defecto `window.webkit.messageHandlers`, inyectamos este script al inicio de la carga para mapear `AndroidBridge`:

```swift
let scriptSource = "window.AndroidBridge = { postMessage: function(msg) { window.webkit.messageHandlers.AndroidBridge.postMessage(msg); } };"
let script = WKUserScript(source: scriptSource, injectionTime: .atDocumentStart, forMainFrameOnly: true)
userContentController.addUserScript(script)
userContentController.add(handler, name: "AndroidBridge")
```

### Enviar mensajes a JS
```swift
webView.evaluateJavaScript("receiveMessage('\(mensaje)')", completionHandler: nil)
```

---

## 5. Resumen de Flujo de Datos

| Dirección | Método Nativo | Mecanismo Web |
| :--- | :--- | :--- |
| **JS -> Native** | `postMessage(String)` | `window.AndroidBridge.postMessage` |
| **Native -> JS** | `evaluateJavascript` / `evaluateJavaScript` | `window.receiveMessage` |

Este diseño permite que el equipo de desarrollo web trabaje en una única versión del sitio/app, mientras que los equipos móviles implementan el "conector" nativo siguiendo estas especificaciones.
