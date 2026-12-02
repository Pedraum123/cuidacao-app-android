import SwiftUI
import UIKit
import WebKit

private let cuidacaoWebAppURL = URL(string: "https://cuidacao.netlify.app/")!

struct ContentView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var isLoading: Bool = true
    @State private var loadErrorMessage: String? = nil
    @State private var reloadTrigger: Int = 0

    var body: some View {
        ZStack {
            Color(red: 6 / 255, green: 78 / 255, blue: 59 / 255)
                .ignoresSafeArea()

            CuidAcaoWebView(
                url: cuidacaoWebAppURL,
                reloadTrigger: reloadTrigger,
                isLoading: $isLoading,
                loadErrorMessage: $loadErrorMessage
            )
            .ignoresSafeArea(edges: .bottom)

            if isLoading && loadErrorMessage == nil {
                VStack(spacing: 14) {
                    ProgressView()
                        .tint(.white)
                        .scaleEffect(1.2)
                    Text("Carregando cuidAÇÃO...")
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(.white)
                }
                .padding(.horizontal, 24)
                .padding(.vertical, 18)
                .background(Color.black.opacity(0.72))
                .clipShape(RoundedRectangle(cornerRadius: 16))
            }

            if let errorMessage = loadErrorMessage {
                VStack(spacing: 16) {
                    Image(systemName: "wifi.exclamationmark")
                        .font(.system(size: 40))
                        .foregroundColor(.white)
                    Text("Não foi possível conectar ao cuidAÇÃO")
                        .font(.headline)
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                    Text(errorMessage)
                        .font(.footnote)
                        .foregroundColor(.white.opacity(0.85))
                        .multilineTextAlignment(.center)
                    Button {
                        loadErrorMessage = nil
                        isLoading = true
                        reloadTrigger += 1
                    } label: {
                        Text("Tentar novamente")
                            .font(.subheadline.weight(.bold))
                            .padding(.horizontal, 20)
                            .padding(.vertical, 10)
                            .background(Color.white)
                            .foregroundColor(Color(red: 21 / 255, green: 153 / 255, blue: 71 / 255))
                            .clipShape(Capsule())
                    }
                }
                .padding(28)
                .background(Color(red: 6 / 255, green: 78 / 255, blue: 59 / 255).opacity(0.96))
                .clipShape(RoundedRectangle(cornerRadius: 20))
                .padding(24)
            }
        }
    }
}

private struct CuidAcaoWebView: UIViewRepresentable {
    let url: URL
    let reloadTrigger: Int
    @Binding var isLoading: Bool
    @Binding var loadErrorMessage: String?

    func makeCoordinator() -> Coordinator {
        Coordinator(isLoading: $isLoading, loadErrorMessage: $loadErrorMessage)
    }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        config.allowsInlineMediaPlayback = true

        let hideApkScriptSource = """
        (function() {
          var style = document.createElement('style');
          style.textContent = '#apk-download-box, a[href$=".apk"], a[href*="cuidacao.apk"] { display: none !important; }';
          if (document.head) { document.head.appendChild(style); }
        })();
        """
        let userScript = WKUserScript(
            source: hideApkScriptSource,
            injectionTime: .atDocumentEnd,
            forMainFrameOnly: true
        )
        config.userContentController.addUserScript(userScript)

        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.uiDelegate = context.coordinator
        webView.allowsBackForwardNavigationGestures = true
        webView.isOpaque = false
        webView.backgroundColor = UIColor(red: 6 / 255, green: 78 / 255, blue: 59 / 255, alpha: 1.0)
        webView.scrollView.backgroundColor = webView.backgroundColor

        let refreshControl = UIRefreshControl()
        refreshControl.tintColor = .white
        refreshControl.addTarget(context.coordinator, action: #selector(Coordinator.handleRefresh(_:)), for: .valueChanged)
        webView.scrollView.refreshControl = refreshControl
        context.coordinator.webView = webView

        var request = URLRequest(url: url, cachePolicy: .reloadRevalidatingCacheData, timeoutInterval: 30)
        request.setValue("pt-BR,pt;q=0.9", forHTTPHeaderField: "Accept-Language")
        webView.load(request)
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {
        if context.coordinator.lastReloadTrigger != reloadTrigger {
            context.coordinator.lastReloadTrigger = reloadTrigger
            let request = URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 30)
            uiView.load(request)
        }
    }

    final class Coordinator: NSObject, WKNavigationDelegate, WKUIDelegate {
        @Binding var isLoading: Bool
        @Binding var loadErrorMessage: String?
        weak var webView: WKWebView?
        var lastReloadTrigger: Int = 0

        init(isLoading: Binding<Bool>, loadErrorMessage: Binding<String?>) {
            _isLoading = isLoading
            _loadErrorMessage = loadErrorMessage
        }

        @objc func handleRefresh(_ sender: UIRefreshControl) {
            webView?.reload()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                sender.endRefreshing()
            }
        }

        func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
            DispatchQueue.main.async {
                self.isLoading = true
                self.loadErrorMessage = nil
            }
        }

        func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            DispatchQueue.main.async {
                self.isLoading = false
                self.loadErrorMessage = nil
                webView.scrollView.refreshControl?.endRefreshing()
            }
        }

        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            handleError(error)
        }

        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            handleError(error)
        }

        private func handleError(_ error: Error) {
            let nsError = error as NSError
            if nsError.code == NSURLErrorCancelled { return }
            DispatchQueue.main.async {
                self.isLoading = false
                self.loadErrorMessage = error.localizedDescription
                self.webView?.scrollView.refreshControl?.endRefreshing()
            }
        }

        func webView(
            _ webView: WKWebView,
            decidePolicyFor navigationAction: WKNavigationAction,
            decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
        ) {
            guard let targetURL = navigationAction.request.url else {
                decisionHandler(.allow)
                return
            }
            let host = targetURL.host?.lowercased() ?? ""
            if navigationAction.navigationType == .linkActivated,
               !host.isEmpty,
               !host.contains("cuidacao.netlify.app"),
               !host.contains("cuidacao-api.onrender.com") {
                UIApplication.shared.open(targetURL)
                decisionHandler(.cancel)
                return
            }
            decisionHandler(.allow)
        }

        func webView(
            _ webView: WKWebView,
            createWebViewWith configuration: WKWebViewConfiguration,
            for navigationAction: WKNavigationAction,
            windowFeatures: WKWindowFeatures
        ) -> WKWebView? {
            if let url = navigationAction.request.url {
                UIApplication.shared.open(url)
            }
            return nil
        }

        private func topViewController() -> UIViewController? {
            let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
            let keyWindow = scenes.flatMap { $0.windows }.first { $0.isKeyWindow }
            var top = keyWindow?.rootViewController
            while let presented = top?.presentedViewController {
                top = presented
            }
            return top
        }

        func webView(
            _ webView: WKWebView,
            runJavaScriptAlertPanelWithMessage message: String,
            initiatedByFrame frame: WKFrameInfo,
            completionHandler: @escaping () -> Void
        ) {
            let alert = UIAlertController(title: "cuidAÇÃO", message: message, preferredStyle: .alert)
            alert.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler() })
            if let vc = topViewController() {
                vc.present(alert, animated: true)
            } else {
                completionHandler()
            }
        }

        func webView(
            _ webView: WKWebView,
            runJavaScriptConfirmPanelWithMessage message: String,
            initiatedByFrame frame: WKFrameInfo,
            completionHandler: @escaping (Bool) -> Void
        ) {
            let alert = UIAlertController(title: "cuidAÇÃO", message: message, preferredStyle: .alert)
            alert.addAction(UIAlertAction(title: "Cancelar", style: .cancel) { _ in completionHandler(false) })
            alert.addAction(UIAlertAction(title: "Confirmar", style: .default) { _ in completionHandler(true) })
            if let vc = topViewController() {
                vc.present(alert, animated: true)
            } else {
                completionHandler(false)
            }
        }

        func webView(
            _ webView: WKWebView,
            runJavaScriptTextInputPanelWithPrompt prompt: String,
            defaultText: String?,
            initiatedByFrame frame: WKFrameInfo,
            completionHandler: @escaping (String?) -> Void
        ) {
            let alert = UIAlertController(title: "cuidAÇÃO", message: prompt, preferredStyle: .alert)
            alert.addTextField { tf in tf.text = defaultText }
            alert.addAction(UIAlertAction(title: "Cancelar", style: .cancel) { _ in completionHandler(nil) })
            alert.addAction(UIAlertAction(title: "Salvar", style: .default) { _ in
                completionHandler(alert.textFields?.first?.text)
            })
            if let vc = topViewController() {
                vc.present(alert, animated: true)
            } else {
                completionHandler(nil)
            }
        }
    }
}
