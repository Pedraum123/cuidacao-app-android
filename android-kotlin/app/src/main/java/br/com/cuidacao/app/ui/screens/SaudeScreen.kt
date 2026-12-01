package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag
import br.com.cuidacao.app.ui.components.SpeakButton

@Composable
fun SaudeScreen(vm: CuidAcaoViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = vm.saudeSubTab) {
            Tab(
                selected = vm.saudeSubTab == 0,
                onClick = { vm.saudeSubTab = 0 },
                text = { Text("Guia SUS / RENAME") }
            )
            Tab(
                selected = vm.saudeSubTab == 1,
                onClick = { vm.saudeSubTab = 1 },
                text = { Text("Farmácia Popular") }
            )
        }

        if (vm.saudeSubTab == 0) {
            MedicamentosCatalogoView(vm)
        } else {
            FarmaciaPopularView(vm)
        }
    }
}

@Composable
private fun MedicamentosCatalogoView(vm: CuidAcaoViewModel) {
    val cats = listOf(
        "todos" to "Todos",
        "favoritos" to "Favoritos",
        "pressao" to "Pressão",
        "diabetes" to "Diabetes",
        "asma" to "Asma",
        "dor" to "Dor/Febre",
        "saude_mental" to "Saúde Mental"
    )
    val filtered = remember(vm.medQuery, vm.medCategory, vm.favoriteMedIds) {
        CuidAcaoData.medicamentos.filter { m ->
            val matchCat = when (vm.medCategory) {
                "todos" -> true
                "favoritos" -> m.id in vm.favoriteMedIds
                else -> m.categoria == vm.medCategory
            }
            val matchQ = vm.medQuery.isBlank() ||
                m.nome.contains(vm.medQuery, ignoreCase = true) ||
                m.locais.contains(vm.medQuery, ignoreCase = true) ||
                m.dosagem.contains(vm.medQuery, ignoreCase = true)
            matchCat && matchQ
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = vm.medQuery,
                onValueChange = { vm.medQuery = it },
                placeholder = { Text("Buscar medicamento (ex: Losartana, Metformina)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cats.forEach { (key, label) ->
                    FilterChip(
                        selected = vm.medCategory == key,
                        onClick = { vm.medCategory = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { med ->
            val isFav = med.id in vm.favoriteMedIds
            val isAlert = med.id in vm.subscribedMedAlerts
            CuidAcaoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(med.nome, style = MaterialTheme.typography.titleMedium)
                        Text(
                            med.dosagem,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { vm.toggleFavoriteMed(med.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Favoritar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Receita: ${med.receita}", style = MaterialTheme.typography.bodyMedium)
                Text("Documentos: ${med.docs}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Locais: ${med.locais}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { vm.toggleMedAlert(med) },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            if (isAlert) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAlert) "Alerta ativo" else "Avisar chegada")
                    }
                    SpeakButton(
                        onClick = {
                            vm.speak("${med.nome}, ${med.dosagem}. ${med.receita}. Disponível em ${med.locais}.")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmaciaPopularView(vm: CuidAcaoViewModel) {
    val filtered = remember(vm.fpQuery, vm.viaCepResult) {
        val q = vm.fpQuery.trim()
        if (q.isBlank() || q.all { it.isDigit() || it == '-' }) {
            CuidAcaoData.farmaciasPopulares
        } else {
            CuidAcaoData.farmaciasPopulares.filter {
                it.nome.contains(q, ignoreCase = true) ||
                    it.bairro.contains(q, ignoreCase = true) ||
                    it.endereco.contains(q, ignoreCase = true) ||
                    it.cep.contains(q, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = vm.fpQuery,
                onValueChange = { vm.searchCep(it) },
                placeholder = { Text("Digite CEP (8 dígitos) ou bairro (ex: Pitangueiras)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (vm.isLoadingCep) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            vm.cepLookupStatus?.let { status ->
                Spacer(Modifier.height(8.dp))
                PillTag(status)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${filtered.size} unidades credenciadas encontradas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(filtered, key = { it.id }) { fp ->
            CuidAcaoCard {
                Text(fp.nome, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("${fp.endereco} — ${fp.cidade}/${fp.uf}", style = MaterialTheme.typography.bodyMedium)
                Text("CEP: ${fp.cep} • Tel: ${fp.telefone}", style = MaterialTheme.typography.bodyMedium)
                Text("Horário: ${fp.horario}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    fp.beneficios,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { vm.focusOnMap(fp.lat, fp.lng) },
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ver no mapa")
                }
            }
        }
    }
}
