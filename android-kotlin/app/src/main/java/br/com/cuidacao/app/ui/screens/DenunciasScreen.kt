package br.com.cuidacao.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag

@Composable
fun DenunciasScreen(vm: CuidAcaoViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var filterCat by remember { mutableStateOf("Todos") }
    val clipboard = LocalClipboardManager.current

    if (showForm) {
        NovaDenunciaForm(
            vm = vm,
            onDone = { showForm = false },
            onCancel = { showForm = false }
        )
        return
    }

    val list = remember(filterCat, vm.denuncias.size) {
        if (filterCat == "Todos") vm.denuncias.toList()
        else vm.denuncias.filter { it.categoria.equals(filterCat, ignoreCase = true) }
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
                Text("Denúncias Registradas", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = { showForm = true },
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nova")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Ambiental", "Proteção Animal").forEach { cat ->
                    FilterChip(
                        selected = filterCat == cat,
                        onClick = { filterCat = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        items(list, key = { it.id }) { item ->
            CuidAcaoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillTag(item.categoria)
                    Text(
                        item.protocolo,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(item.tipo, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("Local: ${item.local}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    item.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Status: ${item.status}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row {
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(item.protocolo))
                            vm.showToast("Protocolo ${item.protocolo} copiado!")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar protocolo")
                        }
                        if (item.autorEmail != "sistema") {
                            IconButton(onClick = { vm.deleteDenuncia(item.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Excluir")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NovaDenunciaForm(
    vm: CuidAcaoViewModel,
    onDone: () -> Unit,
    onCancel: () -> Unit
) {
    var categoria by remember { mutableStateOf("Ambiental") }
    val tipos = CuidAcaoData.denunciaTypes[categoria] ?: emptyList()
    var tipoSelecionado by remember(categoria) { mutableStateOf(tipos.firstOrNull() ?: "Outro") }
    var outroTipo by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf("") }
    var coords by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri.toString()
            vm.showToast("Foto anexada à denúncia.")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                }
                Text("Registrar Nova Denúncia", style = MaterialTheme.typography.titleLarge)
            }
        }
        item {
            CuidAcaoCard {
                Text("Categoria", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ambiental", "Proteção Animal").forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Tipo de Ocorrência", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                (tipos + "Outro").forEach { t ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = tipoSelecionado == t,
                            onClick = { tipoSelecionado = t }
                        )
                        Text(t, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (tipoSelecionado == "Outro") {
                    OutlinedTextField(
                        value = outroTipo,
                        onValueChange = { outroTipo = it },
                        label = { Text("Descreva o tipo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = local,
                    onValueChange = { local = it },
                    label = { Text("Endereço ou ponto de referência") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        coords = -23.9932 to -46.2568
                        if (local.isBlank()) local = "Guarujá - SP (GPS: -23.9932, -46.2568)"
                        vm.showToast("Coordenadas GPS vinculadas à denúncia.")
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Usar localização GPS")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { if (it.length <= 400) descricao = it },
                    label = { Text("Descrição detalhada (${descricao.length}/400)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (fotoUri.isEmpty()) "Anexar foto da galeria" else "Foto anexada ✓")
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val finalTipo = if (tipoSelecionado == "Outro") outroTipo.ifBlank { "Outro" } else tipoSelecionado
                        if (vm.submitDenuncia(categoria, finalTipo, local, descricao, fotoUri, coords?.first, coords?.second)) {
                            onDone()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Enviar Denúncia e Gerar Protocolo")
                }
            }
        }
    }
}
