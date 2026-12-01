import SwiftUI

struct HomeView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var search = ""

    var filteredNews: [NewsArticle] {
        if search.trimmingCharacters(in: .whitespaces).isEmpty { return CuidAcaoData.news }
        return CuidAcaoData.news.filter {
            $0.title.localizedCaseInsensitiveContains(search) ||
            $0.desc.localizedCaseInsensitiveContains(search) ||
            $0.tag.localizedCaseInsensitiveContains(search)
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 4) {
                    Text("Olá, \(store.currentUser?.name ?? "Morador")!")
                        .font(.title2.weight(.heavy))
                    Text("\(store.currentUser?.bairro ?? "Guarujá - SP") • Plataforma Cívica e de Saúde")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                }

                HStack {
                    Image(systemName: "magnifyingglass").foregroundColor(.secondary)
                    TextField("Buscar notícias ou campanhas...", text: $search)
                    if !search.isEmpty {
                        Button { search = "" } label: { Image(systemName: "xmark.circle.fill").foregroundColor(.secondary) }
                    }
                }
                .padding(10)
                .background(Color(.secondarySystemGroupedBackground))
                .clipShape(RoundedRectangle(cornerRadius: 12))

                Text("Serviços Rápidos").font(.headline)
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    QuickTile(title: "Medicamentos", subtitle: "SUS & RENAME", icon: "pills.fill") {
                        store.saudeSubTab = 0
                        store.selectedTab = .saude
                    }
                    QuickTile(title: "Farmácia Pop.", subtitle: "Busca por CEP", icon: "cross.case.fill") {
                        store.saudeSubTab = 1
                        store.selectedTab = .saude
                    }
                    QuickTile(title: "Denúncias", subtitle: "Meio Ambiente", icon: "exclamationmark.shield.fill") {
                        store.selectedTab = .denuncias
                    }
                    QuickTile(title: "Mapa de ONGs", subtitle: "Guarujá e região", icon: "map.fill") {
                        store.selectedTab = .mapa
                    }
                }

                Text("Notícias e Campanhas de Saúde").font(.headline)
                ForEach(filteredNews) { article in
                    Button { store.selectedNews = article } label: {
                        CuidAcaoCard {
                            AsyncImage(url: URL(string: article.img)) { img in
                                img.resizable().scaledToFill()
                            } placeholder: {
                                Color.brandLight
                            }
                            .frame(height: 145)
                            .clipped()
                            .clipShape(RoundedRectangle(cornerRadius: 12))

                            HStack {
                                PillTag(text: article.tag)
                                Spacer()
                                Text(article.date).font(.caption).foregroundColor(.secondary)
                            }
                            Text(article.title)
                                .font(.headline)
                                .foregroundColor(.primary)
                                .multilineTextAlignment(.leading)
                            Text(article.desc)
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                                .multilineTextAlignment(.leading)
                        }
                    }
                    .buttonStyle(.plain)
                }

                if let preview = store.communityPosts.first {
                    Text("Destaque da Comunidade").font(.headline)
                    Button { store.selectedTab = .comunidade } label: {
                        CuidAcaoCard {
                            PillTag(text: preview.tema)
                            Text(preview.autor).font(.headline).foregroundColor(.primary)
                            Text(preview.texto).font(.subheadline).foregroundColor(.secondary).multilineTextAlignment(.leading)
                            Text("\(preview.curtidas) apoios • \(preview.feedbacks.count) comentários")
                                .font(.caption.weight(.semibold))
                                .foregroundColor(Color.brandPrimary)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("cuidAÇÃO")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) { CuidAcaoLogoBadge(size: 28) }
            ToolbarItemGroup(placement: .topBarTrailing) {
                Button { store.toggleQuickTheme() } label: { Image(systemName: "circle.lefthalf.filled") }
                Button { store.showNotificationsSheet = true } label: {
                    ZStack(alignment: .topTrailing) {
                        Image(systemName: "bell.fill")
                        if store.unreadNotificationsCount > 0 {
                            Text("\(store.unreadNotificationsCount)")
                                .font(.system(size: 10, weight: .bold))
                                .foregroundColor(.white)
                                .padding(3)
                                .background(Color.red)
                                .clipShape(Circle())
                                .offset(x: 6, y: -6)
                        }
                    }
                }
            }
        }
    }
}

private struct QuickTile: View {
    let title: String
    let subtitle: String
    let icon: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            CuidAcaoCard {
                Image(systemName: icon)
                    .font(.title2)
                    .foregroundColor(Color.brandPrimary)
                Text(title).font(.headline).foregroundColor(.primary)
                Text(subtitle).font(.caption).foregroundColor(.secondary)
            }
        }
        .buttonStyle(.plain)
    }
}
