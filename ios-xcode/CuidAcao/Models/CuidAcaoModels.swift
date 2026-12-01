import Foundation
import SwiftUI

enum AppTab: Int, CaseIterable, Identifiable {
    case inicio, saude, denuncias, comunidade, mapa, configuracoes
    var id: Int { rawValue }
    var title: String {
        switch self {
        case .inicio: return "Início"
        case .saude: return "Saúde"
        case .denuncias: return "Denúncias"
        case .comunidade: return "Comunidade"
        case .mapa: return "Mapa"
        case .configuracoes: return "Ajustes"
        }
    }
    var icon: String {
        switch self {
        case .inicio: return "house.fill"
        case .saude: return "pills.fill"
        case .denuncias: return "exclamationmark.shield.fill"
        case .comunidade: return "person.3.fill"
        case .mapa: return "map.fill"
        case .configuracoes: return "gearshape.fill"
        }
    }
}

enum ThemeOption: String, CaseIterable, Codable {
    case light = "Claro"
    case dark = "Escuro"
    case auto = "Automático"
}

struct UserProfile: Codable, Equatable {
    var name: String
    var identifier: String
    var bairro: String
}

struct AccountPrefs: Codable, Equatable {
    var themeMode: ThemeOption = .light
    var fontIndex: Int = 1
    var highContrast: Bool = false
    var boldText: Bool = false
    var readingSpacing: Bool = false
    var largeTargets: Bool = false
    var reduceMotion: Bool = false
    var medAlerts: Bool = true
    var ongAlerts: Bool = true
}

struct AppNotification: Identifiable, Equatable {
    let id: Int
    let tipo: String
    let medicamento: String
    let farmacia: String
    let mensagem: String
    let data: String
    var lida: Bool
    let targetTab: AppTab
}

struct Medicamento: Identifiable, Equatable {
    let id: Int
    let nome: String
    let dosagem: String
    let categoria: String
    let receita: String
    let docs: String
    let locais: String
}

struct FarmaciaPopular: Identifiable, Equatable {
    let id: Int
    let nome: String
    let endereco: String
    let bairro: String
    let cidade: String
    let uf: String
    let cep: String
    let telefone: String
    let horario: String
    let lat: Double
    let lng: Double
    let beneficios: String
}

struct NewsArticle: Identifiable, Equatable {
    let id: Int
    let tag: String
    let title: String
    let date: String
    let desc: String
    let img: String
    let fullText: String
}

struct CommunityFeedback: Identifiable, Equatable {
    let id: Int
    let autor: String
    let autorEmail: String
    let nota: Int
    let texto: String
    let data: String
    var likes: Int
    var liked: Bool
}

struct CommunityPost: Identifiable, Equatable {
    let id: Int
    let autor: String
    let autorEmail: String
    let tema: String
    let texto: String
    let imagem: String
    var curtidas: Int
    var apoiadores: [String]
    var feedbacks: [CommunityFeedback]
}

struct DenunciaItem: Identifiable, Equatable {
    let id: Int
    let protocolo: String
    let categoria: String
    let tipo: String
    let local: String
    let descricao: String
    let lat: Double?
    let lng: Double?
    let status: String
    let autorEmail: String
}

struct OngLocation: Identifiable, Equatable {
    let id: Int
    let name: String
    let type: String
    let badge: String
    let colorHex: String
    let lat: Double
    let lng: Double
    let atuacao: String
    let address: String
    let contact: String
    let hours: String
}
