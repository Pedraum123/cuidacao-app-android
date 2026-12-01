package br.com.cuidacao.app.model

enum class AppScreen(val label: String) {
    INICIO("Início"),
    SAUDE("Saúde"),
    DENUNCIAS("Denúncias"),
    COMUNIDADE("Comunidade"),
    MAPA("Mapa"),
    CONFIGURACOES("Ajustes")
}

enum class ThemeMode(val label: String) {
    LIGHT("Claro"),
    DARK("Escuro"),
    AUTO("Automático")
}

data class UserProfile(
    val name: String,
    val identifier: String,
    val bairro: String
)

data class AccountPrefs(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val fontIndex: Int = 1,
    val highContrast: Boolean = false,
    val boldText: Boolean = false,
    val readingSpacing: Boolean = false,
    val largeTargets: Boolean = false,
    val reduceMotion: Boolean = false,
    val medAlerts: Boolean = true,
    val ongAlerts: Boolean = true
)

data class AppNotification(
    val id: Long,
    val tipo: String,
    val medicamento: String,
    val farmacia: String,
    val mensagem: String,
    val data: String,
    val lida: Boolean,
    val targetScreen: AppScreen
)

data class Medicamento(
    val id: Int,
    val nome: String,
    val dosagem: String,
    val categoria: String,
    val receita: String,
    val docs: String,
    val locais: String
)

data class FarmaciaPopular(
    val id: Int,
    val nome: String,
    val endereco: String,
    val bairro: String,
    val cidade: String,
    val uf: String,
    val cep: String,
    val telefone: String,
    val horario: String,
    val lat: Double,
    val lng: Double,
    val beneficios: String
)

data class NewsArticle(
    val id: Int,
    val tag: String,
    val title: String,
    val date: String,
    val desc: String,
    val img: String,
    val fullText: String
)

data class CommunityFeedback(
    val id: Long,
    val autor: String,
    val autorEmail: String,
    val nota: Int,
    val texto: String,
    val data: String,
    val likes: Int,
    val liked: Boolean
)

data class CommunityPost(
    val id: Long,
    val autor: String,
    val autorEmail: String,
    val tema: String,
    val texto: String,
    val imagem: String,
    val curtidas: Int,
    val apoiadores: List<String>,
    val feedbacks: List<CommunityFeedback>
)

data class DenunciaItem(
    val id: Long,
    val protocolo: String,
    val categoria: String,
    val tipo: String,
    val local: String,
    val descricao: String,
    val imagemUri: String,
    val lat: Double?,
    val lng: Double?,
    val status: String,
    val autorEmail: String
)

data class OngLocation(
    val id: Int,
    val name: String,
    val type: String,
    val badge: String,
    val colorHex: Long,
    val lat: Double,
    val lng: Double,
    val atuacao: String,
    val address: String,
    val contact: String,
    val hours: String
)
