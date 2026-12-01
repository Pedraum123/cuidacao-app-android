import SwiftUI

struct ComunidadeView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var showNewPost = false
    @State private var tema = "Saúde Pública"
    @State private var texto = ""
    @State private var expandedPostId: Int? = nil
    @State private var commentText = ""

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                if showNewPost {
                    CuidAcaoCard {
                        Text("Nova Publicação no Mural").font(.headline)
                        Picker("Tema", selection: $tema) {
                            Text("Saúde Pública").tag("Saúde Pública")
                            Text("Meio Ambiente").tag("Meio Ambiente")
                            Text("Proteção Animal").tag("Proteção Animal")
                        }
                        .pickerStyle(.segmented)

                        TextEditor(text: $texto)
                            .frame(minHeight: 100)
                            .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.secondary.opacity(0.3)))

                        HStack {
                            Button("Cancelar") { showNewPost = false }.buttonStyle(.bordered)
                            Spacer()
                            Button("Publicar") {
                                if store.addCommunityPost(tema: tema, texto: texto) {
                                    texto = ""
                                    showNewPost = false
                                }
                            }
                            .buttonStyle(.borderedProminent)
                            .tint(Color.brandPrimary)
                        }
                    }
                }

                ForEach(store.communityPosts) { post in
                    let email = store.currentUser?.identifier ?? "morador@cuidacao.org.br"
                    let supported = post.apoiadores.contains(email)
                    let isExpanded = expandedPostId == post.id

                    CuidAcaoCard {
                        HStack {
                            PillTag(text: post.tema)
                            Spacer()
                            if post.autorEmail == email {
                                Button(role: .destructive) { store.deletePost(post.id) } label: {
                                    Image(systemName: "trash")
                                }
                            }
                        }
                        Text(post.autor).font(.headline)
                        Text(post.texto).font(.subheadline)
                        if !post.imagem.isEmpty {
                            AsyncImage(url: URL(string: post.imagem)) { img in
                                img.resizable().scaledToFill()
                            } placeholder: {
                                Color.brandLight
                            }
                            .frame(height: 150)
                            .clipped()
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                        }

                        HStack(spacing: 10) {
                            Button { store.toggleLikePost(post.id) } label: {
                                Label("\(post.curtidas)", systemImage: supported ? "hand.thumbsup.fill" : "hand.thumbsup")
                                    .font(.caption.weight(.semibold))
                            }
                            .buttonStyle(.bordered)

                            Button {
                                expandedPostId = isExpanded ? nil : post.id
                            } label: {
                                Label("\(post.feedbacks.count)", systemImage: "bubble.right")
                                    .font(.caption.weight(.semibold))
                            }
                            .buttonStyle(.bordered)

                            Button {
                                store.speak("\(post.autor) publicou sobre \(post.tema): \(post.texto)")
                            } label: {
                                Label("Ouvir", systemImage: "speaker.wave.2.fill")
                                    .font(.caption.weight(.semibold))
                            }
                            .buttonStyle(.bordered)
                        }

                        if isExpanded {
                            Divider()
                            ForEach(post.feedbacks) { fb in
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("\(fb.autor) (\(fb.data)) • \(String(repeating: "★", count: fb.nota))")
                                        .font(.caption.weight(.bold))
                                    Text(fb.texto).font(.footnote)
                                }
                            }
                            HStack {
                                TextField("Escreva um comentário...", text: $commentText)
                                    .textFieldStyle(.roundedBorder)
                                Button {
                                    if store.addFeedback(postId: post.id, nota: 5, texto: commentText) {
                                        commentText = ""
                                    }
                                } label: {
                                    Image(systemName: "paperplane.fill")
                                }
                                .buttonStyle(.borderedProminent)
                                .tint(Color.brandPrimary)
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Comunidade")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button { showNewPost.toggle() } label: {
                    Image(systemName: "square.and.pencil")
                }
            }
        }
    }
}
