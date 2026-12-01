import SwiftUI

struct NotificationsSheetView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @Environment(\.dismiss) var dismiss
    @State private var onlyUnread = false

    var list: [AppNotification] {
        onlyUnread ? store.notifications.filter { !$0.lida } : store.notifications
    }

    var body: some View {
        NavigationStack {
            VStack {
                Picker("Filtro", selection: $onlyUnread) {
                    Text("Todas").tag(false)
                    Text("Não lidas").tag(true)
                }
                .pickerStyle(.segmented)
                .padding(.horizontal)

                ScrollView {
                    VStack(spacing: 10) {
                        ForEach(list) { n in
                            Button {
                                store.markNotificationRead(n.id)
                                store.selectedTab = n.targetTab
                                dismiss()
                            } label: {
                                CuidAcaoCard {
                                    HStack {
                                        PillTag(text: n.lida ? "Lida" : "Nova")
                                        Spacer()
                                        Text(n.data).font(.caption).foregroundColor(.secondary)
                                    }
                                    Text(n.medicamento).font(.headline).foregroundColor(.primary)
                                    Text(n.farmacia).font(.caption.weight(.semibold)).foregroundColor(Color.brandPrimary)
                                    Text(n.mensagem).font(.footnote).foregroundColor(.secondary).multilineTextAlignment(.leading)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("Notificações")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Ler todas") { store.markAllNotificationsRead() }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Fechar") { dismiss() }
                }
            }
        }
    }
}

struct NewsDetailSheetView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @Environment(\.dismiss) var dismiss
    let article: NewsArticle

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    AsyncImage(url: URL(string: article.img)) { img in
                        img.resizable().scaledToFill()
                    } placeholder: {
                        Color.brandLight
                    }
                    .frame(height: 190)
                    .clipped()
                    .clipShape(RoundedRectangle(cornerRadius: 14))

                    HStack {
                        PillTag(text: article.tag)
                        Spacer()
                        Text(article.date).font(.caption).foregroundColor(.secondary)
                    }
                    Text(article.title).font(.title3.weight(.bold))
                    Text(article.fullText).font(.body)

                    Button {
                        store.speak("\(article.title). \(article.fullText)")
                    } label: {
                        Label("Ouvir notícia em voz alta", systemImage: "speaker.wave.2.fill")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(Color.brandPrimary)
                }
                .padding()
            }
            .navigationTitle("Notícia")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Fechar") {
                        store.stopSpeaking()
                        dismiss()
                    }
                }
            }
        }
    }
}
