package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.clickable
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
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.model.AppScreen
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag
import coil.compose.AsyncImage

@Composable
fun HomeScreen(vm: CuidAcaoViewModel) {
    var search by remember { mutableStateOf("") }
    val filteredNews = remember(search) {
        if (search.isBlank()) CuidAcaoData.news
        else CuidAcaoData.news.filter {
            it.title.contains(search, ignoreCase = true) ||
                it.desc.contains(search, ignoreCase = true) ||
                it.tag.contains(search, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Olá, ${vm.currentUser?.name ?: "Morador"}!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${vm.currentUser?.bairro ?: "Guarujá - SP"} • Plataforma Cívica e de Saúde",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Buscar notícias, serviços ou campanhas...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("Serviços Rápidos", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickServiceTile(
                    title = "Medicamentos",
                    subtitle = "SUS & RENAME",
                    icon = Icons.Filled.Medication,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        vm.saudeSubTab = 0
                        vm.currentScreen = AppScreen.SAUDE
                    }
                )
                QuickServiceTile(
                    title = "Farmácia Pop.",
                    subtitle = "Busca por CEP",
                    icon = Icons.Filled.LocalPharmacy,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        vm.saudeSubTab = 1
                        vm.currentScreen = AppScreen.SAUDE
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickServiceTile(
                    title = "Denúncias",
                    subtitle = "Meio Ambiente",
                    icon = Icons.Filled.Report,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.currentScreen = AppScreen.DENUNCIAS }
                )
                QuickServiceTile(
                    title = "Mapa de ONGs",
                    subtitle = "Guarujá e região",
                    icon = Icons.Filled.Map,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.currentScreen = AppScreen.MAPA }
                )
            }
        }

        item {
            Text("Notícias e Campanhas de Saúde", style = MaterialTheme.typography.titleMedium)
        }

        items(filteredNews, key = { it.id }) { article ->
            CuidAcaoCard(modifier = Modifier.clickable { vm.selectedNews = article }) {
                AsyncImage(
                    model = article.img,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillTag(article.tag)
                    Text(
                        article.date,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(article.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    article.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            val preview = vm.communityPosts.firstOrNull()
            if (preview != null) {
                Text("Destaque da Comunidade", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                CuidAcaoCard(modifier = Modifier.clickable { vm.currentScreen = AppScreen.COMUNIDADE }) {
                    PillTag(preview.tema)
                    Spacer(Modifier.height(6.dp))
                    Text(preview.autor, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(preview.texto, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${preview.curtidas} apoios • ${preview.feedbacks.size} comentários — Toque para ver o mural",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickServiceTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    CuidAcaoCard(modifier = modifier.clickable(onClick = onClick)) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
