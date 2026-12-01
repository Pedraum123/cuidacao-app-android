package br.com.cuidacao.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import br.com.cuidacao.app.data.CuidAcaoData
import br.com.cuidacao.app.state.CuidAcaoViewModel
import br.com.cuidacao.app.ui.components.CuidAcaoCard
import br.com.cuidacao.app.ui.components.PillTag
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapaScreen(vm: CuidAcaoViewModel) {
    val filters = listOf(
        "todos" to "Todas",
        "saude" to "Saúde Pública",
        "ambiental" to "Meio Ambiente",
        "animal" to "Proteção Animal"
    )
    val filtered = remember(vm.mapCategoryFilter) {
        if (vm.mapCategoryFilter == "todos") CuidAcaoData.ongsLocations
        else CuidAcaoData.ongsLocations.filter { it.type == vm.mapCategoryFilter }
    }
    val center = vm.mapFocusPoint ?: (-23.9932 to -46.2568)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mapa Interativo de ONGs", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = vm.mapCategoryFilter == key,
                        onClick = { vm.mapCategoryFilter = key },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(13.5)
                        controller.setCenter(GeoPoint(center.first, center.second))
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()
                    mapView.controller.setCenter(GeoPoint(center.first, center.second))
                    filtered.forEach { ong ->
                        val marker = Marker(mapView).apply {
                            position = GeoPoint(ong.lat, ong.lng)
                            title = ong.name
                            snippet = "${ong.badge} — ${ong.address}"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        }
                        mapView.overlays.add(marker)
                    }
                    mapView.invalidate()
                }
            )
        }

        items(filtered, key = { it.id }) { ong ->
            CuidAcaoCard {
                PillTag(
                    text = ong.badge,
                    containerColor = Color(ong.colorHex).copy(alpha = 0.16f),
                    contentColor = Color(ong.colorHex)
                )
                Spacer(Modifier.height(6.dp))
                Text(ong.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(ong.atuacao, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Endereço: ${ong.address}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Contato: ${ong.contact}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Horário: ${ong.hours}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
