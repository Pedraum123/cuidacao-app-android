package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag
import br.com.cuidacao.app.ui.components.SpeakButton
import coil.compose.AsyncImage

@Composable
fun ComunidadeScreen(vm: CuidAcaoViewModel) {
    var showNewPost by remember { mutableStateOf(false) }
    var openCommentsPostId by remember { mutableStateOf<Long?>(null) }

    if (showNewPost) {
        var tema by remember { mutableStateOf("Saúde Pública") }
        var texto by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showNewPost = false }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                }
                Text("Nova Publicação no Mural", style = MaterialTheme.typography.titleLarge)
            }
            CuidAcaoCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Saúde Pública", "Meio Ambiente", "Proteção Animal").forEach { t ->
                        FilterChip(
                            selected = tema == t,
                            onClick = { tema = t },
                            label = { Text(t) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = texto,
                    onValueChange = { if (it.length <= 350) texto = it },
                    label = { Text("Compartilhe uma ação ou aviso (${texto.length}/350)") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (vm.addCommunityPost(tema, texto, "")) {
                            showNewPost = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Publicar na Comunidade")
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mural da Comunidade", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { showNewPost = true }, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Publicar")
                }
            }
        }

        items(vm.communityPosts, key = { it.id }) { post ->
            val myEmail = vm.currentUser?.identifier ?: "morador@cuidacao.org.br"
            val supported = myEmail in post.apoiadores
            val showComments = openCommentsPostId == post.id

            CuidAcaoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillTag(post.tema)
                    if (post.autorEmail == myEmail) {
                        IconButton(onClick = { vm.deleteCommunityPost(post.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remover")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(post.autor, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(post.texto, style = MaterialTheme.typography.bodyMedium)
                if (post.imagem.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = post.imagem,
                        contentDescription = post.tema,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { vm.toggleLikePost(post.id) },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            if (supported) Icons.Filled.ThumbUp else Icons.Filled.ThumbUpOffAlt,
                            contentDescription = "Apoiar",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${post.curtidas}")
                    }
                    OutlinedButton(
                        onClick = { openCommentsPostId = if (showComments) null else post.id },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Comment, contentDescription = "Comentários", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${post.feedbacks.size}")
                    }
                    SpeakButton(onClick = { vm.speak("${post.autor} publicou sobre ${post.tema}: ${post.texto}") })
                }

                if (showComments) {
                    var commentText by remember(post.id) { mutableStateOf("") }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    post.feedbacks.forEach { fb ->
                        Text(
                            "${fb.autor} (${fb.data}) • ${"★".repeat(fb.nota)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(fb.texto, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = { Text("Escreva um comentário...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            if (vm.addFeedback(post.id, 5, commentText)) {
                                commentText = ""
                            }
                        }) {
                            Icon(Icons.Filled.Send, contentDescription = "Enviar")
                        }
                    }
                }
            }
        }
    }
}
