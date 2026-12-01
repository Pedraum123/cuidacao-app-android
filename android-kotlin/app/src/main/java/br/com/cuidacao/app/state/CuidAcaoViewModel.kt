package br.com.cuidacao.app.state

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.data.CuidAcaoPreferences
import br.com.cuidacao.app.data.ViaCepResult
import br.com.cuidacao.app.data.ViaCepService
import br.com.cuidacao.app.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

class CuidAcaoViewModel(application: Application) : AndroidViewModel(application) {
    private val store = CuidAcaoPreferences(application)

    var currentUser by mutableStateOf<UserProfile?>(store.loadUser())
        private set

    var prefs by mutableStateOf(store.loadPrefs())
        private set

    var currentScreen by mutableStateOf(AppScreen.INICIO)
    var showNotificationsSheet by mutableStateOf(false)
    var selectedNews by mutableStateOf<NewsArticle?>(null)
    var toastMessage by mutableStateOf<String?>(null)
        private set

    // Saúde
    var saudeSubTab by mutableStateOf(0) // 0 = Catálogo, 1 = Farmácia Popular
    var medQuery by mutableStateOf("")
    var medCategory by mutableStateOf("todos")
    var favoriteMedIds by mutableStateOf(store.loadFavorites())
        private set
    var subscribedMedAlerts by mutableStateOf(store.loadSubscribedAlerts())
        private set

    var fpQuery by mutableStateOf("")
    var cepLookupStatus by mutableStateOf<String?>(null)
    var viaCepResult by mutableStateOf<ViaCepResult?>(null)
    var isLoadingCep by mutableStateOf(false)

    // Mapa focus
    var mapCategoryFilter by mutableStateOf("todos")
    var mapFocusPoint by mutableStateOf<Pair<Double, Double>?>(null)

    // Lists
    val notifications = mutableStateListOf<AppNotification>().apply {
        addAll(CuidAcaoData.defaultNotifications)
    }
    val communityPosts = mutableStateListOf<CommunityPost>().apply {
        addAll(CuidAcaoData.defaultCommunityPosts)
    }
    val denuncias = mutableStateListOf<DenunciaItem>().apply {
        addAll(CuidAcaoData.defaultDenuncias)
    }

    // TTS pt-BR
    private var tts: TextToSpeech? = null
    var isSpeaking by mutableStateOf(false)
        private set

    init {
        tts = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
            }
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    fun speak(text: String) {
        if (isSpeaking) {
            stopSpeaking()
            return
        }
        isSpeaking = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "cuidacao_tts")
        showToast("Leitura em voz alta iniciada")
    }

    fun stopSpeaking() {
        tts?.stop()
        isSpeaking = false
    }

    fun showToast(msg: String) {
        toastMessage = msg
        viewModelScope.launch {
            delay(2800)
            if (toastMessage == msg) {
                toastMessage = null
            }
        }
    }

    fun containsProfanity(text: String): Boolean {
        val normalized = text.lowercase(Locale("pt", "BR"))
        return CuidAcaoData.palavrasProibidas.any { word ->
            Regex("\\b" + Regex.escape(word) + "\\b").containsMatchIn(normalized)
        }
    }

    // Auth
    fun login(identifier: String, password: String): Boolean {
        if (identifier.isBlank() || password.length < 4) {
            showToast("Preencha seu e-mail/CPF e uma senha válida.")
            return false
        }
        val displayName = if (identifier.contains("@")) {
            identifier.substringBefore("@").replaceFirstChar { it.uppercase() }
        } else {
            "Morador CuidAção"
        }
        val profile = UserProfile(
            name = displayName,
            identifier = identifier.trim(),
            bairro = "Pitangueiras, Guarujá"
        )
        currentUser = profile
        store.saveUser(profile)
        currentScreen = AppScreen.INICIO
        showToast("Bem-vindo(a), ${profile.name}!")
        return true
    }

    fun register(name: String, doc: String, bairro: String, password: String): Boolean {
        if (name.isBlank() || doc.isBlank() || password.length < 4) {
            showToast("Preencha nome, e-mail/CPF e senha (mín. 4 caracteres).")
            return false
        }
        val profile = UserProfile(
            name = name.trim(),
            identifier = doc.trim(),
            bairro = bairro.ifBlank { "Guarujá - SP" }
        )
        currentUser = profile
        store.saveUser(profile)
        currentScreen = AppScreen.INICIO
        showToast("Cadastro concluído! Bem-vindo(a), ${profile.name}.")
        return true
    }

    fun updateProfile(name: String, bairro: String) {
        val cur = currentUser ?: return
        val updated = cur.copy(
            name = name.ifBlank { cur.name }.trim(),
            bairro = bairro.ifBlank { cur.bairro }.trim()
        )
        currentUser = updated
        store.saveUser(updated)
        showToast("Perfil atualizado com sucesso.")
    }

    fun logout() {
        stopSpeaking()
        currentUser = null
        store.saveUser(null)
        showToast("Sessão encerrada.")
    }

    // Preferences & Accessibility
    fun updatePrefs(transform: (AccountPrefs) -> AccountPrefs) {
        val next = transform(prefs)
        prefs = next
        store.savePrefs(next)
    }

    fun toggleQuickTheme() {
        val next = when (prefs.themeMode) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.AUTO -> ThemeMode.DARK
        }
        updatePrefs { it.copy(themeMode = next) }
    }

    fun stepFontSize() {
        val next = (prefs.fontIndex + 1) % CuidAcaoData.fontScales.size
        updatePrefs { it.copy(fontIndex = next) }
        showToast("Fonte: ${CuidAcaoData.fontNames[next]}")
    }

    // Notifications
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.lida }

    fun markNotificationRead(id: Long) {
        val idx = notifications.indexOfFirst { it.id == id }
        if (idx >= 0) {
            notifications[idx] = notifications[idx].copy(lida = true)
        }
    }

    fun markAllNotificationsRead() {
        for (i in notifications.indices) {
            notifications[i] = notifications[i].copy(lida = true)
        }
        showToast("Todas as notificações marcadas como lidas.")
    }

    // Medicamentos
    fun toggleFavoriteMed(id: Int) {
        val next = if (id in favoriteMedIds) favoriteMedIds - id else favoriteMedIds + id
        favoriteMedIds = next
        store.saveFavorites(next)
        showToast(if (id in next) "Adicionado aos favoritos" else "Removido dos favoritos")
    }

    fun toggleMedAlert(med: Medicamento) {
        val next = if (med.id in subscribedMedAlerts) {
            subscribedMedAlerts - med.id
        } else {
            subscribedMedAlerts + med.id
        }
        subscribedMedAlerts = next
        store.saveSubscribedAlerts(next)
        if (med.id in next) {
            notifications.add(
                0,
                AppNotification(
                    id = System.currentTimeMillis(),
                    tipo = "medicamento",
                    medicamento = "${med.nome} ${med.dosagem}",
                    farmacia = med.locais,
                    mensagem = "Alerta ativado! Você será avisado(a) assim que houver nova reposição nas farmácias públicas.",
                    data = "Agora",
                    lida = false,
                    targetScreen = AppScreen.SAUDE
                )
            )
            showToast("Alerta de chegada ativado para ${med.nome}")
        } else {
            showToast("Alerta desativado para ${med.nome}")
        }
    }

    // Farmácia Popular + ViaCEP
    fun searchCep(query: String) {
        fpQuery = query
        val digits = query.filter { it.isDigit() }
        if (digits.length == 8) {
            viewModelScope.launch {
                isLoadingCep = true
                cepLookupStatus = "Consultando CEP $digits via ViaCEP..."
                val res = ViaCepService.lookupCep(digits)
                isLoadingCep = false
                viaCepResult = res
                cepLookupStatus = if (res != null) {
                    "CEP encontrado: ${res.logradouro.ifBlank { "Logradouro não informado" }}, ${res.bairro} — ${res.localidade}/${res.uf}"
                } else {
                    "CEP não localizado na base ViaCEP. Exibindo rede credenciada de Guarujá."
                }
            }
        } else {
            viaCepResult = null
            cepLookupStatus = null
        }
    }

    fun focusOnMap(lat: Double, lng: Double) {
        mapFocusPoint = lat to lng
        currentScreen = AppScreen.MAPA
    }

    // Denúncias
    fun submitDenuncia(
        categoria: String,
        tipo: String,
        local: String,
        descricao: String,
        imagemUri: String,
        lat: Double?,
        lng: Double?
    ): Boolean {
        if (local.isBlank() || descricao.length < 10) {
            showToast("Informe o local e uma descrição com pelo menos 10 caracteres.")
            return false
        }
        if (containsProfanity(descricao) || containsProfanity(local)) {
            showToast("Linguagem inadequada detectada. Revise o texto antes de enviar.")
            return false
        }
        val protocolo = "DEN-" + Random.nextInt(100000, 999999)
        denuncias.add(
            0,
            DenunciaItem(
                id = System.currentTimeMillis(),
                protocolo = protocolo,
                categoria = categoria,
                tipo = tipo,
                local = local.trim(),
                descricao = descricao.trim(),
                imagemUri = imagemUri,
                lat = lat,
                lng = lng,
                status = "Protocolo registrado",
                autorEmail = currentUser?.identifier ?: "cidadao"
            )
        )
        showToast("Denúncia registrada! Protocolo: $protocolo")
        return true
    }

    fun deleteDenuncia(id: Long) {
        denuncias.removeAll { it.id == id }
        showToast("Registro removido do histórico.")
    }

    // Comunidade
    fun toggleLikePost(postId: Long) {
        val email = currentUser?.identifier ?: "morador@cuidacao.org.br"
        val idx = communityPosts.indexOfFirst { it.id == postId }
        if (idx < 0) return
        val post = communityPosts[idx]
        val liked = email in post.apoiadores
        val nextApoiadores = if (liked) post.apoiadores - email else post.apoiadores + email
        val nextCount = if (liked) (post.curtidas - 1).coerceAtLeast(0) else post.curtidas + 1
        communityPosts[idx] = post.copy(curtidas = nextCount, apoiadores = nextApoiadores)
    }

    fun addCommunityPost(tema: String, texto: String, imagemUri: String): Boolean {
        if (texto.trim().length < 8) {
            showToast("Escreva pelo menos 8 caracteres na publicação.")
            return false
        }
        if (containsProfanity(texto)) {
            showToast("Linguagem inadequada detectada. Revise o conteúdo.")
            return false
        }
        val user = currentUser
        communityPosts.add(
            0,
            CommunityPost(
                id = System.currentTimeMillis(),
                autor = user?.name ?: "Morador",
                autorEmail = user?.identifier ?: "cidadao",
                tema = tema,
                texto = texto.trim(),
                imagem = imagemUri,
                curtidas = 1,
                apoiadores = listOf(user?.identifier ?: "cidadao"),
                feedbacks = emptyList()
            )
        )
        showToast("Publicação enviada ao mural da comunidade!")
        return true
    }

    fun addFeedback(postId: Long, nota: Int, texto: String): Boolean {
        if (texto.trim().length < 4) {
            showToast("Escreva um comentário antes de enviar.")
            return false
        }
        if (containsProfanity(texto)) {
            showToast("Comentário bloqueado por linguagem inadequada.")
            return false
        }
        val idx = communityPosts.indexOfFirst { it.id == postId }
        if (idx < 0) return false
        val post = communityPosts[idx]
        val user = currentUser
        val fb = CommunityFeedback(
            id = System.currentTimeMillis(),
            autor = user?.name ?: "Morador",
            autorEmail = user?.identifier ?: "cidadao",
            nota = nota.coerceIn(1, 5),
            texto = texto.trim(),
            data = "Agora",
            likes = 0,
            liked = false
        )
        communityPosts[idx] = post.copy(feedbacks = listOf(fb) + post.feedbacks)
        showToast("Feedback publicado!")
        return true
    }

    fun deleteCommunityPost(postId: Long) {
        communityPosts.removeAll { it.id == postId }
        showToast("Publicação removida.")
    }
}
