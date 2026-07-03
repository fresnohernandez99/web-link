# WebLink iOS Client (Swift)

Este es un cliente nativo para iOS que replica la funcionalidad del cliente Android.

## Características
- **SwiftUI**: Interfaz moderna y reactiva.
- **WKWebView**: Integración de contenido web de alto rendimiento.
- **Bridge de Interoperabilidad**: Compatible con el mismo `index.html` de Android.
- **Shim de Compatibilidad**: El código Swift inyecta automáticamente un pequeño script para que `window.AndroidBridge` funcione en iOS redirigiendo las llamadas a `window.webkit.messageHandlers`.

## Cómo usar
1. Crea un nuevo proyecto en Xcode de tipo **App** usando **SwiftUI**.
2. Copia los archivos `ContentView.swift` y `WebLinkApp.swift` a tu proyecto.
3. Copia el archivo `index.html` (ubicado en `app/src/main/assets/` del proyecto Android) a tu proyecto de Xcode.
4. Asegúrate de que `index.html` esté incluido en el "Target Membership" de tu app para que se empaquete en el Bundle.
5. ¡Ejecuta y prueba!
