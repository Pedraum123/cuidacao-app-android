package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.cuidacao.app.model.NewsArticle
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag
import br.com.cuidacao.app.ui.components.SpeakButton
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(vm: CuidAcaoViewModel, onDismiss: () -> Unit) {
    var onlyUnread by remember { mutableStateOf(false) }
    val itemsList = remember(onlyUnread, vm.notifications.toList()) {
        if (onlyUnread) vm.notifications.filter { !it.lida } else vm.notifications.toList()
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notificações", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { vm.markAllNotificationsRead() }) {
                    Text("Marcar todas lidas")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !onlyUnread, onClick = { onlyUnread = false }, label = { Text("Todas") })
                FilterChip(selected = onlyUnread, onClick = { onlyUnread = true }, label = { Text("Não lidas") })
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(itemsList, key = { it.id }) { n ->
                    CuidAcaoCard(
                        modifier = Modifier.clickable {
                            vm.markNotificationRead(n.id)
                            vm.currentScreen = n.targetScreen
                            onDismiss()
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PillTag(if (n.lida) "Lida" else "Nova")
                            Text(n.data, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(n.medicamento, fontWeight = FontWeight.Bold)
                        Text(n.farmacia, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(n.mensagem, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun NewsDetailDialog(
    article: NewsArticle,
    onSpeak: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        },
        dismissButton = {
            SpeakButton(onClick = onSpeak, label = "Ouvir notícia")
        },
        title = {
            Column {
                PillTag(article.tag)
                Spacer(Modifier.height(6.dp))
                Text(article.title, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                AsyncImage(
                    model = article.img,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.height(8.dp))
                Text(article.date, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Text(article.fullText, style = MaterialTheme.typography.bodyMedium)
            }
        }
    )
}
