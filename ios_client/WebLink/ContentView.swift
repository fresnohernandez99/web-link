import SwiftUI
import WebKit

struct ContentView: View {
    @State private var messages: [String] = []
    @State private var textToSend: String = ""
    @State private var webView: WKWebView?

    var body: some View {
        VStack(spacing: 0) {
            // Native Interaction Console
            VStack(alignment: .leading, spacing: 12) {
                Text("Interaction Console")
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(.purple)
                
                HStack {
                    TextField("Command to JS", text: $textToSend)
                        .textFieldStyle(RoundedBorderTextFieldStyle())
                    
                    Button(action: sendMessage) {
                        Text("Send")
                            .bold()
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(Color.purple)
                            .foregroundColor(.white)
                            .cornerRadius(8)
                    }
                }
                
                Text("Incoming Messages:")
                    .font(.caption)
                    .fontWeight(.bold)
                
                ScrollView {
                    VStack(alignment: .leading) {
                        ForEach(messages.reversed(), id: \.self) { msg in
                            Text(msg)
                                .font(.system(.body, design: .monospaced))
                                .padding(.vertical, 2)
                            Divider()
                        }
                    }
                }
                .frame(height: 150)
                .background(Color(white: 0.95))
                .cornerRadius(8)
            }
            .padding()
            .background(Color.white)
            
            Divider()
            
            // WebView Container
            WebViewWrapper(webView: $webView) { message in
                messages.append(message)
            }
            .edgesIgnoringSafeArea(.bottom)
        }
    }

    func sendMessage() {
        guard !textToSend.isEmpty else { return }
        webView?.evaluateJavaScript("receiveMessage('\(textToSend)')", completionHandler: nil)
        textToSend = ""
    }
}

struct WebViewWrapper: UIViewRepresentable {
    @Binding var webView: WKWebView?
    var onMessage: (String) -> Void

    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        let controller = WKUserContentController()
        
        // Register the bridge
        controller.add(context.coordinator, name: "AndroidBridge")
        
        // Injection to make Android-focused JS work on iOS
        let scriptSource = "window.AndroidBridge = { postMessage: function(msg) { window.webkit.messageHandlers.AndroidBridge.postMessage(msg); } };"
        let script = WKUserScript(source: scriptSource, injectionTime: .atDocumentStart, forMainFrameOnly: true)
        controller.addUserScript(script)
        
        config.userContentController = controller
        
        let wv = WKWebView(frame: .zero, configuration: config)
        self.webView = wv
        
        if let url = Bundle.main.url(forResource: "index", withExtension: "html") {
            wv.loadFileURL(url, allowingReadAccessTo: url.deletingLastPathComponent())
        }
        
        return wv
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    class Coordinator: NSObject, WKScriptMessageHandler {
        var parent: WebViewWrapper

        init(_ parent: WebViewWrapper) {
            parent = parent
        }

        func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
            if message.name == "AndroidBridge", let body = message.body as? String {
                parent.onMessage(body)
            }
        }
    }
}
