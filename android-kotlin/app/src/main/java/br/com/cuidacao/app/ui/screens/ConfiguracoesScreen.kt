package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.model.ThemeMode
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import kotlin.math.roundToInt

@Composable
fun ConfiguracoesScreen(vm: CuidAcaoViewModel) {
    var editing by remember { mutableStateOf(false) }
    var editName by remember(vm.currentUser) { mutableStateOf(vm.currentUser?.name ?: "") }
    var editBairro by remember(vm.currentUser) { mutableStateOf(vm.currentUser?.bairro ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Configurações e Acessibilidade", style = MaterialTheme.typography.titleLarge)

        CuidAcaoCard {
            Text(vm.currentUser?.name ?: "Morador", style = MaterialTheme.typography.titleMedium)
            Text(
                "${vm.currentUser?.identifier ?: ""} • ${vm.currentUser?.bairro ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            if (!editing) {
                OutlinedButton(onClick = { editing = true }, shape = RoundedCornerShape(50)) {
                    Text("Editar perfil")
                }
            } else {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nome") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editBairro,
                    onValueChange = { editBairro = it },
                    label = { Text("Bairro") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        vm.updateProfile(editName, editBairro)
                        editing = false
                    }) { Text("Salvar") }
                    OutlinedButton(onClick = { editing = false }) { Text("Cancelar") }
                }
            }
        }

        CuidAcaoCard {
            Text("Aparência", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = vm.prefs.themeMode == mode,
                        onClick = { vm.updatePrefs { it.copy(themeMode = mode) } },
                        label = { Text(mode.label) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Tamanho da Fonte: ${CuidAcaoData.fontNames.getOrElse(vm.prefs.fontIndex) { "Padrão" }}",
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = vm.prefs.fontIndex.toFloat(),
                onValueChange = { v -> vm.updatePrefs { it.copy(fontIndex = v.roundToInt().coerceIn(0, 4)) } },
                valueRange = 0f..4f,
                steps = 3
            )
        }

        CuidAcaoCard {
            Text("Acessibilidade", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            PrefSwitch("Alto Contraste (Modo Escuro)", vm.prefs.highContrast) { checked ->
                vm.updatePrefs { it.copy(highContrast = checked) }
            }
            PrefSwitch("Texto em Negrito", vm.prefs.boldText) { checked ->
                vm.updatePrefs { it.copy(boldText = checked) }
            }
            PrefSwitch("Espaçamento de Leitura", vm.prefs.readingSpacing) { checked ->
                vm.updatePrefs { it.copy(readingSpacing = checked) }
            }
            PrefSwitch("Botões Ampliados", vm.prefs.largeTargets) { checked ->
                vm.updatePrefs { it.copy(largeTargets = checked) }
            }
            PrefSwitch("Reduzir Animações", vm.prefs.reduceMotion) { checked ->
                vm.updatePrefs { it.copy(reduceMotion = checked) }
            }
        }

        CuidAcaoCard {
            Text("Notificações", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            PrefSwitch("Alertas de Chegada de Medicamentos", vm.prefs.medAlerts) { checked ->
                vm.updatePrefs { it.copy(medAlerts = checked) }
            }
            PrefSwitch("Alertas de Ações e ONGs", vm.prefs.ongAlerts) { checked ->
                vm.updatePrefs { it.copy(ongAlerts = checked) }
            }
        }

        Button(
            onClick = { vm.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Sair da conta")
        }
    }
}

@Composable
private fun PrefSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
