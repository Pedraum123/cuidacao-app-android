import Foundation
import SwiftUI
import AVFoundation

@MainActor
final class CuidAcaoStore: ObservableObject {
    @Published var currentUser: UserProfile? = nil
    @Published var prefs: AccountPrefs = AccountPrefs()
    @Published var selectedTab: AppTab = .inicio
    @Published var saudeSubTab: Int = 0
    @Published var showNotificationsSheet: Bool = false
    @Published var selectedNews: NewsArticle? = nil
    @Published var toastMessage: String? = nil

    @Published var favoriteMedIds: Set<Int> = []
    @Published var subscribedMedAlerts: Set<Int> = []
    @Published var notifications: [AppNotification] = CuidAcaoData.defaultNotifications
    @Published var communityPosts: [CommunityPost] = CuidAcaoData.defaultCommunityPosts
    @Published var denuncias: [DenunciaItem] = CuidAcaoData.defaultDenuncias

    @Published var fpQuery: String = ""
    @Published var cepStatus: String? = nil
    @Published var isLoadingCep: Bool = false
    @Published var mapCategoryFilter: String = "todos"
    @Published var mapFocusCoord: (Double, Double)? = nil

    private let synthesizer = AVSpeechSynthesizer()
    private let userDefaultsKeyUser = "cuidacao_ios_user"
    private let userDefaultsKeyPrefs = "cuidacao_ios_prefs"

    init() {
        loadPersisted()
    }

    var preferredColorScheme: ColorScheme? {
        switch prefs.themeMode {
        case .light: return .light
        case .dark: return .dark
        case .auto: return nil
        }
    }

    var fontScale: CGFloat {
        let idx = min(max(prefs.fontIndex, 0), CuidAcaoData.fontScales.count - 1)
        return CuidAcaoData.fontScales[idx]
    }

    var unreadNotificationsCount: Int {
        notifications.filter { !$0.lida }.count
    }

    private func loadPersisted() {
        if let uData = UserDefaults.standard.data(forKey: userDefaultsKeyUser),
           let decoded = try? JSONDecoder().decode(UserProfile.self, from: uData) {
            currentUser = decoded
        }
        if let pData = UserDefaults.standard.data(forKey: userDefaultsKeyPrefs),
           let decoded = try? JSONDecoder().decode(AccountPrefs.self, from: pData) {
            prefs = decoded
        }
    }

    func saveUser() {
        if let user = currentUser, let data = try? JSONEncoder().encode(user) {
            UserDefaults.standard.set(data, forKey: userDefaultsKeyUser)
        } else {
            UserDefaults.standard.removeObject(forKey: userDefaultsKeyUser)
        }
    }

    func savePrefs() {
        if let data = try? JSONEncoder().encode(prefs) {
            UserDefaults.standard.set(data, forKey: userDefaultsKeyPrefs)
        }
    }

    func showToast(_ message: String) {
        toastMessage = message
        Task {
            try? await Task.sleep(nanoseconds: 2_600_000_000)
            if toastMessage == message {
                toastMessage = nil
            }
        }
    }

    func speak(_ text: String) {
        if synthesizer.isSpeaking {
            synthesizer.stopSpeaking(at: .immediate)
            return
        }
        let utterance = AVSpeechUtterance(string: text)
        utterance.voice = AVSpeechSynthesisVoice(language: "pt-BR")
        synthesizer.speak(utterance)
        showToast("Leitura em voz alta iniciada")
    }

    func stopSpeaking() {
        synthesizer.stopSpeaking(at: .immediate)
    }

    func containsProfanity(_ text: String) -> Bool {
        let lower = text.lowercased()
        for word in CuidAcaoData.palavrasProibidas {
            if lower.range(of: "\\b" + NSRegularExpression.escapedPattern(for: word) + "\\b", options: .regularExpression) != nil {
                return true
            }
        }
        return false
    }

    func login(identifier: String, password: String) -> Bool {
        guard !identifier.trimmingCharacters(in: .whitespaces).isEmpty, password.count >= 4 else {
            showToast("Preencha e-mail/CPF e uma senha válida.")
            return false
        }
        let name = identifier.contains("@")
            ? String(identifier.split(separator: "@").first ?? "Morador").capitalized
            : "Morador CuidAção"
        currentUser = UserProfile(name: name, identifier: identifier.trimmingCharacters(in: .whitespaces), bairro: "Pitangueiras, Guarujá")
        saveUser()
        selectedTab = .inicio
        showToast("Bem-vindo(a), \(name)!")
        return true
    }

    func register(name: String, doc: String, bairro: String, password: String) -> Bool {
        guard !name.isEmpty, !doc.isEmpty, password.count >= 4 else {
            showToast("Preencha nome, e-mail/CPF e senha (mín. 4 caracteres).")
            return false
        }
        currentUser = UserProfile(
            name: name.trimmingCharacters(in: .whitespaces),
            identifier: doc.trimmingCharacters(in: .whitespaces),
            bairro: bairro.isEmpty ? "Guarujá - SP" : bairro.trimmingCharacters(in: .whitespaces)
        )
        saveUser()
        selectedTab = .inicio
        showToast("Cadastro concluído!")
        return true
    }

    func updateProfile(name: String, bairro: String) {
        guard var u = currentUser else { return }
        if !name.trimmingCharacters(in: .whitespaces).isEmpty { u.name = name.trimmingCharacters(in: .whitespaces) }
        if !bairro.trimmingCharacters(in: .whitespaces).isEmpty { u.bairro = bairro.trimmingCharacters(in: .whitespaces) }
        currentUser = u
        saveUser()
        showToast("Perfil atualizado.")
    }

    func logout() {
        stopSpeaking()
        currentUser = nil
        saveUser()
        showToast("Sessão encerrada.")
    }

    func toggleQuickTheme() {
        prefs.themeMode = (prefs.themeMode == .dark) ? .light : .dark
        savePrefs()
    }

    func stepFontSize() {
        prefs.fontIndex = (prefs.fontIndex + 1) % CuidAcaoData.fontScales.count
        savePrefs()
        showToast("Fonte: \(CuidAcaoData.fontNames[prefs.fontIndex])")
    }

    func toggleFavoriteMed(_ id: Int) {
        if favoriteMedIds.contains(id) {
            favoriteMedIds.remove(id)
            showToast("Removido dos favoritos")
        } else {
            favoriteMedIds.insert(id)
            showToast("Adicionado aos favoritos")
        }
    }

    func toggleMedAlert(_ med: Medicamento) {
        if subscribedMedAlerts.contains(med.id) {
            subscribedMedAlerts.remove(med.id)
            showToast("Alerta desativado para \(med.nome)")
        } else {
            subscribedMedAlerts.insert(med.id)
            notifications.insert(
                AppNotification(
                    id: Int(Date().timeIntervalSince1970),
                    tipo: "medicamento",
                    medicamento: "\(med.nome) \(med.dosagem)",
                    farmacia: med.locais,
                    mensagem: "Alerta ativado! Você será avisado(a) assim que houver nova reposição.",
                    data: "Agora",
                    lida: false,
                    targetTab: .saude
                ),
                at: 0
            )
            showToast("Alerta ativado para \(med.nome)")
        }
    }

    func markNotificationRead(_ id: Int) {
        if let idx = notifications.firstIndex(where: { $0.id == id }) {
            notifications[idx].lida = true
        }
    }

    func markAllNotificationsRead() {
        for i in notifications.indices {
            notifications[i].lida = true
        }
        showToast("Todas as notificações marcadas como lidas.")
    }

    func searchCep(_ query: String) {
        fpQuery = query
        let digits = query.filter { $0.isNumber }
        guard digits.count == 8 else {
            cepStatus = nil
            return
        }
        isLoadingCep = true
        cepStatus = "Consultando CEP \(digits) via ViaCEP..."
        Task {
            let res = await ViaCepService.lookup(rawCep: digits)
            isLoadingCep = false
            if let r = res {
                let rua = (r.logradouro?.isEmpty == false) ? r.logradouro! : "Logradouro"
                cepStatus = "CEP: \(rua), \(r.bairro ?? "") — \(r.localidade ?? "")/\(r.uf ?? "")"
            } else {
                cepStatus = "CEP não encontrado. Exibindo rede credenciada de Guarujá."
            }
        }
    }

    func focusOnMap(lat: Double, lng: Double) {
        mapFocusCoord = (lat, lng)
        selectedTab = .mapa
    }

    func submitDenuncia(categoria: String, tipo: String, local: String, descricao: String, lat: Double?, lng: Double?) -> Bool {
        guard !local.trimmingCharacters(in: .whitespaces).isEmpty, descricao.count >= 10 else {
            showToast("Informe o local e uma descrição com pelo menos 10 caracteres.")
            return false
        }
        if containsProfanity(descricao) || containsProfanity(local) {
            showToast("Linguagem inadequada detectada. Revise o texto.")
            return false
        }
        let protocolo = "DEN-\(Int.random(in: 100000...999999))"
        denuncias.insert(
            DenunciaItem(
                id: Int(Date().timeIntervalSince1970),
                protocolo: protocolo,
                categoria: categoria,
                tipo: tipo,
                local: local.trimmingCharacters(in: .whitespaces),
                descricao: descricao.trimmingCharacters(in: .whitespaces),
                lat: lat,
                lng: lng,
                status: "Protocolo registrado",
                autorEmail: currentUser?.identifier ?? "cidadao"
            ),
            at: 0
        )
        showToast("Denúncia registrada! Protocolo: \(protocolo)")
        return true
    }

    func deleteDenuncia(_ id: Int) {
        denuncias.removeAll { $0.id == id }
        showToast("Registro removido.")
    }

    func toggleLikePost(_ id: Int) {
        let email = currentUser?.identifier ?? "morador@cuidacao.org.br"
        guard let idx = communityPosts.firstIndex(where: { $0.id == id }) else { return }
        if let pos = communityPosts[idx].apoiadores.firstIndex(of: email) {
            communityPosts[idx].apoiadores.remove(at: pos)
            communityPosts[idx].curtidas = max(0, communityPosts[idx].curtidas - 1)
        } else {
            communityPosts[idx].apoiadores.append(email)
            communityPosts[idx].curtidas += 1
        }
    }

    func addCommunityPost(tema: String, texto: String) -> Bool {
        let clean = texto.trimmingCharacters(in: .whitespacesAndNewlines)
        guard clean.count >= 8 else {
            showToast("Escreva pelo menos 8 caracteres.")
            return false
        }
        if containsProfanity(clean) {
            showToast("Linguagem inadequada detectada.")
            return false
        }
        let email = currentUser?.identifier ?? "cidadao"
        communityPosts.insert(
            CommunityPost(
                id: Int(Date().timeIntervalSince1970),
                autor: currentUser?.name ?? "Morador",
                autorEmail: email,
                tema: tema,
                texto: clean,
                imagem: "",
                curtidas: 1,
                apoiadores: [email],
                feedbacks: []
            ),
            at: 0
        )
        showToast("Publicação enviada!")
        return true
    }

    func addFeedback(postId: Int, nota: Int, texto: String) -> Bool {
        let clean = texto.trimmingCharacters(in: .whitespacesAndNewlines)
        guard clean.count >= 4 else { return false }
        if containsProfanity(clean) {
            showToast("Comentário bloqueado por linguagem inadequada.")
            return false
        }
        guard let idx = communityPosts.firstIndex(where: { $0.id == postId }) else { return false }
        let fb = CommunityFeedback(
            id: Int(Date().timeIntervalSince1970),
            autor: currentUser?.name ?? "Morador",
            autorEmail: currentUser?.identifier ?? "cidadao",
            nota: min(max(nota, 1), 5),
            texto: clean,
            data: "Agora",
            likes: 0,
            liked: false
        )
        communityPosts[idx].feedbacks.insert(fb, at: 0)
        showToast("Feedback publicado!")
        return true
    }

    func deletePost(_ id: Int) {
        communityPosts.removeAll { $0.id == id }
        showToast("Publicação removida.")
    }
}
