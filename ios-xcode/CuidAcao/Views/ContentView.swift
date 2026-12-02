import SwiftUI
import UIKit
import WebKit

private let cuidacaoBaseURLString = "https://cuidacao.netlify.app/"
private let cuidacaoCachedAppVersionKey = "cuidacao_ios_cached_app_version"

private func currentAppVersionTag() -> (short: String, build: String, combined: String) {
    let info = Bundle.main.infoDictionary
    let short = info?["CFBundleShortVersionString"] as? String ?? "2.2.0"
    let build = info?["CFBundleVersion"] as? String ?? "4"
    return (short, build, "\(short) (\(build))")
}

private func makeCacheBustedURL(basedOn existingURL: URL? = nil) -> URL {
    let version = currentAppVersionTag()
    let base: URL
    if let existing = existingURL,
       let host = existing.host?.lowercased(),
       host.contains("cuidacao.netlify.app") {
        base = existing
    } else {
        base = URL(string: cuidacaoBaseURLString)!
    }

    guard var components = URLComponents(url: base, resolvingAgainstBaseURL: false) else {
        return base
    }
    var items = (components.queryItems ?? []).filter { item in
        item.name != "v" && item.name != "b" && item.name != "t"
    }
    items.append(URLQueryItem(name: "v", value: version.short))
    items.append(URLQueryItem(name: "b", value: version.build))
    items.append(URLQueryItem(name: "t", value: String(Int(Date().timeIntervalSince1970))))
    components.queryItems = items
    return components.url ?? base
}

private func makeFreshWebAppRequest(basedOn existingURL: URL? = nil) -> URLRequest {
    let targetURL = makeCacheBustedURL(basedOn: existingURL)
    var request = URLRequest(
        url: targetURL,
        cachePolicy: .reloadIgnoringLocalAndRemoteCacheData,
        timeoutInterval: 30
    )
    request.setValue("pt-BR,pt;q=0.9", forHTTPHeaderField: "Accept-Language")
    request.setValue("no-cache, no-store, must-revalidate", forHTTPHeaderField: "Cache-Control")
    request.setValue("no-cache", forHTTPHeaderField: "Pragma")
    return request
}

private func clearHttpCachesOnly(
    in dataStore: WKWebsiteDataStore,
    completion: @escaping () -> Void
) {
    URLCache.shared.removeAllCachedResponses()
    // Limpa apenas caches de rede/disco/memória, preservando localStorage, cookies e sessão do usuário.
    let cacheOnlyTypes: Set<String> = [
        WKWebsiteDataTypeDiskCache,
        WKWebsiteDataTypeMemoryCache,
        WKWebsiteDataTypeFetchCache,
        WKWebsiteDataTypeOfflineWebApplicationCache
    ]
    dataStore.removeData(ofTypes: cacheOnlyTypes, modifiedSince: .distantPast) {
        DispatchQueue.main.async {
            completion()
        }
    }
}

private func clearCacheIfAppVersionChanged(
    in dataStore: WKWebsiteDataStore,
    completion: @escaping () -> Void
) {
    let current = currentAppVersionTag().combined
    let stored = UserDefaults.standard.string(forKey: cuidacaoCachedAppVersionKey)
    guard stored != current else {
        URLCache.shared.removeAllCachedResponses()
        completion()
        return
    }
    clearHttpCachesOnly(in: dataStore) {
        UserDefaults.standard.set(current, forKey: cuidacaoCachedAppVersionKey)
        completion()
    }
}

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
        config.defaultWebpagePreferences.allowsContentJavaScript = true
        config.preferences.javaScriptCanOpenWindowsAutomatically = true

        let hideApkScriptSource = """
        (function() {
          var css = '#apk-download-box, .apk-download-bar, .apk-download-link, a[href$=".apk"], a[href*="cuidacao.apk"], a[download$=".apk"] { display: none !important; }';
          var inject = function() {
            if (document.getElementById('cuidacao-ios-hide-apk')) return;
            var style = document.createElement('style');
            style.id = 'cuidacao-ios-hide-apk';
            style.textContent = css;
            (document.head || document.documentElement).appendChild(style);
          };
          inject();
          document.addEventListener('DOMContentLoaded', inject);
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

        clearCacheIfAppVersionChanged(in: config.websiteDataStore) {
            webView.load(makeFreshWebAppRequest())
        }
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {
        if context.coordinator.lastReloadTrigger != reloadTrigger {
            context.coordinator.lastReloadTrigger = reloadTrigger
            clearHttpCachesOnly(in: uiView.configuration.websiteDataStore) {
                uiView.load(makeFreshWebAppRequest())
            }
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

        private func isInternalAppHost(_ host: String) -> Bool {
            let normalized = host.lowercased()
            return normalized == "cuidacao.netlify.app"
                || normalized.hasSuffix(".cuidacao.netlify.app")
                || normalized == "cuidacao-api.onrender.com"
                || normalized.hasSuffix(".cuidacao-api.onrender.com")
        }

        private func openExternally(_ url: URL) {
            DispatchQueue.main.async {
                self.isLoading = false
                self.webView?.scrollView.refreshControl?.endRefreshing()
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
            }
        }

        @objc func handleRefresh(_ sender: UIRefreshControl) {
            guard let webView = webView else {
                sender.endRefreshing()
                return
            }
            clearHttpCachesOnly(in: webView.configuration.websiteDataStore) {
                webView.load(makeFreshWebAppRequest(basedOn: webView.url))
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
                if sender.isRefreshing {
                    sender.endRefreshing()
                }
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

        func webViewWebContentProcessDidTerminate(_ webView: WKWebView) {
            webView.load(makeFreshWebAppRequest(basedOn: webView.url))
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

            let scheme = targetURL.scheme?.lowercased() ?? ""
            if !scheme.isEmpty && !["http", "https", "about", "blob", "data"].contains(scheme) {
                openExternally(targetURL)
                decisionHandler(.cancel)
                return
            }

            let host = targetURL.host?.lowercased() ?? ""
            let isUserNavigation = navigationAction.navigationType == .linkActivated || navigationAction.targetFrame == nil
            if isUserNavigation && !host.isEmpty && !isInternalAppHost(host) {
                openExternally(targetURL)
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
                let host = url.host?.lowercased() ?? ""
                if !host.isEmpty && isInternalAppHost(host) {
                    webView.load(URLRequest(url: url, cachePolicy: .reloadIgnoringLocalAndRemoteCacheData, timeoutInterval: 30))
                } else {
                    openExternally(url)
                }
            }
            return nil
        }

        private func topViewController() -> UIViewController? {
            let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
            let keyWindow = scenes.flatMap { $0.windows }.first { $0.isKeyWindow } ?? scenes.flatMap { $0.windows }.first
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
            DispatchQueue.main.async {
                let alert = UIAlertController(title: "cuidAÇÃO", message: message, preferredStyle: .alert)
                alert.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler() })
                if let vc = self.topViewController() {
                    vc.present(alert, animated: true)
                } else {
                    completionHandler()
                }
            }
        }

        func webView(
            _ webView: WKWebView,
            runJavaScriptConfirmPanelWithMessage message: String,
            initiatedByFrame frame: WKFrameInfo,
            completionHandler: @escaping (Bool) -> Void
        ) {
            DispatchQueue.main.async {
                let alert = UIAlertController(title: "cuidAÇÃO", message: message, preferredStyle: .alert)
                alert.addAction(UIAlertAction(title: "Cancelar", style: .cancel) { _ in completionHandler(false) })
                alert.addAction(UIAlertAction(title: "Confirmar", style: .default) { _ in completionHandler(true) })
                if let vc = self.topViewController() {
                    vc.present(alert, animated: true)
                } else {
                    completionHandler(false)
                }
            }
        }

        func webView(
            _ webView: WKWebView,
            runJavaScriptTextInputPanelWithPrompt prompt: String,
            defaultText: String?,
            initiatedByFrame frame: WKFrameInfo,
            completionHandler: @escaping (String?) -> Void
        ) {
            DispatchQueue.main.async {
                let alert = UIAlertController(title: "cuidAÇÃO", message: prompt, preferredStyle: .alert)
                alert.addTextField { tf in tf.text = defaultText }
                alert.addAction(UIAlertAction(title: "Cancelar", style: .cancel) { _ in completionHandler(nil) })
                alert.addAction(UIAlertAction(title: "Salvar", style: .default) { _ in
                    completionHandler(alert.textFields?.first?.text)
                })
                if let vc = self.topViewController() {
                    vc.present(alert, animated: true)
                } else {
                    completionHandler(nil)
                }
            }
        }
    }
}
