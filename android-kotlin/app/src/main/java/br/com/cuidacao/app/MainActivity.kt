package br.com.cuidacao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.cuidacao.app.model.AppScreen
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoLogoBadge
import br.com.cuidacao.app.ui.components.ToastBanner
import br.com.cuidacao.app.ui.screens.*
import br.com.cuidacao.app.ui.theme.CuidAcaoTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        enableEdgeToEdge()
        setContent {
            val vm: CuidAcaoViewModel = viewModel()
            CuidAcaoTheme(prefs = vm.prefs) {
                CuidAcaoAppRoot(vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuidAcaoAppRoot(vm: CuidAcaoViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (vm.currentUser == null) {
            LoginScreen(vm)
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CuidAcaoLogoBadge(size = 32.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "cuidAÇÃO",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = vm.currentScreen.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { vm.toggleQuickTheme() }) {
                                Icon(Icons.Filled.Brightness6, contentDescription = "Alternar tema")
                            }
                            IconButton(onClick = { vm.showNotificationsSheet = true }) {
                                BadgedBox(
                                    badge = {
                                        val count = vm.unreadNotificationsCount
                                        if (count > 0) {
                                            Badge { Text("$count") }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notificações")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        val items = listOf(
                            AppScreen.INICIO to Icons.Filled.Home,
                            AppScreen.SAUDE to Icons.Filled.Medication,
                            AppScreen.DENUNCIAS to Icons.Filled.Report,
                            AppScreen.COMUNIDADE to Icons.Filled.Groups,
                            AppScreen.MAPA to Icons.Filled.Map,
                            AppScreen.CONFIGURACOES to Icons.Filled.Settings
                        )
                        items.forEach { (screen, icon) ->
                            NavigationBarItem(
                                selected = vm.currentScreen == screen,
                                onClick = { vm.currentScreen = screen },
                                icon = { Icon(icon, contentDescription = screen.label) },
                                label = { Text(screen.label, maxLines = 1) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (vm.currentScreen) {
                        AppScreen.INICIO -> HomeScreen(vm)
                        AppScreen.SAUDE -> SaudeScreen(vm)
                        AppScreen.DENUNCIAS -> DenunciasScreen(vm)
                        AppScreen.COMUNIDADE -> ComunidadeScreen(vm)
                        AppScreen.MAPA -> MapaScreen(vm)
                        AppScreen.CONFIGURACOES -> ConfiguracoesScreen(vm)
                    }
                }
            }
        }

        if (vm.showNotificationsSheet) {
            NotificationsSheet(vm = vm, onDismiss = { vm.showNotificationsSheet = false })
        }

        vm.selectedNews?.let { article ->
            NewsDetailDialog(
                article = article,
                onSpeak = { vm.speak("${article.title}. ${article.fullText}") },
                onDismiss = {
                    vm.stopSpeaking()
                    vm.selectedNews = null
                }
            )
        }

        vm.toastMessage?.let { msg ->
            ToastBanner(
                message = msg,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 86.dp)
            )
        }
    }
}
