import SwiftUI

struct ContentView: View {
    @EnvironmentObject var store: CuidAcaoStore

    var body: some View {
        ZStack(alignment: .bottom) {
            if store.currentUser == nil {
                LoginView()
            } else {
                TabView(selection: $store.selectedTab) {
                    NavigationStack { HomeView() }
                        .tabItem { Label(AppTab.inicio.title, systemImage: AppTab.inicio.icon) }
                        .tag(AppTab.inicio)

                    NavigationStack { SaudeView() }
                        .tabItem { Label(AppTab.saude.title, systemImage: AppTab.saude.icon) }
                        .tag(AppTab.saude)

                    NavigationStack { DenunciasView() }
                        .tabItem { Label(AppTab.denuncias.title, systemImage: AppTab.denuncias.icon) }
                        .tag(AppTab.denuncias)

                    NavigationStack { ComunidadeView() }
                        .tabItem { Label(AppTab.comunidade.title, systemImage: AppTab.comunidade.icon) }
                        .tag(AppTab.comunidade)

                    NavigationStack { MapaView() }
                        .tabItem { Label(AppTab.mapa.title, systemImage: AppTab.mapa.icon) }
                        .tag(AppTab.mapa)

                    NavigationStack { ConfiguracoesView() }
                        .tabItem { Label(AppTab.configuracoes.title, systemImage: AppTab.configuracoes.icon) }
                        .tag(AppTab.configuracoes)
                }
                .tint(Color.brandPrimary)
            }

            if let msg = store.toastMessage {
                HStack(spacing: 8) {
                    Circle().fill(Color.green).frame(width: 8, height: 8)
                    Text(msg).font(.footnote.weight(.semibold)).foregroundColor(.white)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(Color.black.opacity(0.88))
                .clipShape(Capsule())
                .padding(.bottom, 64)
                .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .sheet(isPresented: $store.showNotificationsSheet) {
            NotificationsSheetView()
                .environmentObject(store)
        }
        .sheet(item: $store.selectedNews) { article in
            NewsDetailSheetView(article: article)
                .environmentObject(store)
        }
    }
}
