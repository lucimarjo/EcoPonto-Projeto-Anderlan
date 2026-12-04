package br.com.ecoponto.screens.map

// Tela de mapa do EcoPonto: apresenta um mapa geográfico real, filtros e detalhes dos pontos.
// Os pontos demonstrativos sem latitude/longitude continuam visíveis na lista, mas não são
// posicionados artificialmente no mapa. Assim evitamos mostrar locais fictícios como reais.

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.os.Looper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.ecoponto.components.EmptyState
import br.com.ecoponto.components.PageHeader
import br.com.ecoponto.components.PointCard
import br.com.ecoponto.components.SectionHeading
import br.com.ecoponto.data.demoPoints
import br.com.ecoponto.models.DemoPoint
import br.com.ecoponto.theme.BrightGreen
import br.com.ecoponto.theme.CardDark
import br.com.ecoponto.theme.LineColor
import br.com.ecoponto.theme.PaleGreen
import br.com.ecoponto.theme.TextPrimary
import br.com.ecoponto.theme.TextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Coordenada aproximada do centro de Pilar/AL usada somente como enquadramento inicial do mapa.
// Ela não representa um Ecoponto nem é usada para criar marcadores de coleta.
private val pilarAlCenter = GeoPoint(-9.5970, -35.9560)

@Composable
fun MapPage() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedPoint by remember { mutableStateOf(demoPoints.first()) }
    var activeFilter by remember { mutableStateOf("Todos") }
    var search by remember { mutableStateOf("") }
    var currentLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var mapMessage by remember { mutableStateOf<String?>(null) }

    val filteredPoints = demoPoints.filter { point ->
        (activeFilter == "Todos" || point.category == activeFilter) &&
            (search.isBlank() || point.name.contains(search, ignoreCase = true) ||
                point.address.contains(search, ignoreCase = true))
    }

    // Solicita permissão somente quando o usuário toca no botão de localização.
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            currentLocation = readLastKnownLocation(context)
            if (currentLocation != null) {
                mapMessage = null
            } else {
                mapMessage = "Obtendo sua localização..."
                requestCurrentLocation(context) { location ->
                    currentLocation = location
                    mapMessage = if (location == null) "Não foi possível obter sua localização. Verifique se o GPS está ativado." else null
                }
            }
        } else {
            mapMessage = "A permissão de localização foi negada. Você ainda pode navegar pelo mapa manualmente."
        }
    }

    fun centerOnUser() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            currentLocation = readLastKnownLocation(context)
            if (currentLocation != null) {
                mapMessage = null
            } else {
                mapMessage = "Obtendo sua localização..."
                requestCurrentLocation(context) { location ->
                    currentLocation = location
                    mapMessage = if (location == null) "Localização indisponível. Verifique se o GPS está ativado." else null
                }
            }
        } else {
            locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    LaunchedEffect(filteredPoints) {
        if (filteredPoints.isNotEmpty() && filteredPoints.none { it.id == selectedPoint.id }) {
            selectedPoint = filteredPoints.first()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { PageHeader("Mapa de Ecopontos", "Encontre pontos de descarte e locais de coleta.") }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar bairro ou ponto...", color = TextSecondary, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = BrightGreen,
                    unfocusedBorderColor = LineColor,
                    cursorColor = BrightGreen
                )
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Todos", "Reciclagem", "Coleta").forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter, fontSize = 10.sp) }
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LineColor, RoundedCornerShape(20.dp))
            ) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    OpenStreetMap(
                        points = filteredPoints,
                        userLocation = currentLocation,
                        onPointSelected = { selectedPoint = it }
                    )

                    MapControlButton("Localização", Icons.Default.MyLocation,
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                        onClick = ::centerOnUser
                    )

                    Text(
                        "OpenStreetMap · © colaboradores",
                        modifier = Modifier.align(Alignment.BottomStart)
                            .padding(7.dp)
                            .background(Color(0xDDFFFFFF), RoundedCornerShape(5.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        color = Color(0xFF26332A),
                        fontSize = 9.sp
                    )
                }
                Text(
                    text = if (filteredPoints.any { it.latitude != null && it.longitude != null })
                        "Marcadores: pontos com coordenadas cadastradas"
                    else "Mapa geográfico real · aguardando coordenadas dos Ecopontos",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.fillMaxWidth().background(CardDark).padding(9.dp)
                )
            }
        }

        if (mapMessage != null) {
            item {
                Text(mapMessage!!, color = PaleGreen, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp))
            }
        }

        if (filteredPoints.isEmpty()) {
            item { EmptyState("Nenhum ponto encontrado", "Tente outro termo ou selecione outro filtro.") }
        } else {
            item { SectionHeading("Pontos cadastrados", "Selecione um ponto para consultar os detalhes") }
            items(filteredPoints, key = { it.id }) { point ->
                PointCard(point = point, selected = selectedPoint.id == point.id, onClick = { selectedPoint = point })
            }
            item {
                Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF133D27))) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(selectedPoint.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(selectedPoint.address, color = Color(0xFFC9DCCB), fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = PaleGreen, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(selectedPoint.hours, color = PaleGreen, fontSize = 10.sp)
                        }
                        Button(
                            onClick = { openRoute(context, selectedPoint, onUnavailable = { mapMessage = it }) },
                            enabled = selectedPoint.latitude != null && selectedPoint.longitude != null,
                            colors = ButtonDefaults.buttonColors(containerColor = BrightGreen, disabledContainerColor = Color(0xFF405348)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Ver rota", fontSize = 11.sp)
                        }
                        if (selectedPoint.latitude == null || selectedPoint.longitude == null) {
                            Text("A rota ficará disponível quando este Ecoponto tiver coordenadas reais cadastradas.", color = PaleGreen, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenStreetMap(
    points: List<DemoPoint>,
    userLocation: GeoPoint?,
    onPointSelected: (DemoPoint) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            controller.setZoom(13.5)
            controller.setCenter(pilarAlCenter)
        }
    }

    // Mantém o ciclo de vida do MapView sincronizado com o ciclo de vida da tela Compose.
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    LaunchedEffect(userLocation) {
        userLocation?.let { location ->
            mapView.controller.animateTo(location)
            mapView.controller.setZoom(16.0)
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                // Reconstrói apenas os marcadores, preservando o mapa e o zoom escolhido pelo usuário.
                view.overlays.clear()
                points.filter { it.latitude != null && it.longitude != null }.forEach { point ->
                    val marker = Marker(view).apply {
                        position = GeoPoint(point.latitude!!, point.longitude!!)
                        title = point.name
                        snippet = point.address
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            onPointSelected(point)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
                userLocation?.let { location ->
                    val userMarker = Marker(view).apply {
                        position = location
                        title = "Você está aqui"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    view.overlays.add(userMarker)
                }
                view.invalidate()
            }
        )

        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            MapControlButton("Aproximar", Icons.Default.Add) { mapView.controller.zoomIn() }
            MapControlButton("Afastar", Icons.Default.Remove) { mapView.controller.zoomOut() }
        }
    }
}

@Composable
private fun MapControlButton(
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    androidx.compose.material3.IconButton(
        onClick = onClick,
        modifier = modifier.size(42.dp).background(Color.White, CircleShape)
    ) {
        Icon(icon, contentDescription = description, tint = Color(0xFF214B32))
    }
}

// Consulta a última localização conhecida sem iniciar rastreamento contínuo em segundo plano.
private fun readLastKnownLocation(context: Context): GeoPoint? {
    val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fineGranted && !coarseGranted) return null

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = locationManager.getProviders(true)
    val bestLocation: Location? = providers.mapNotNull { provider ->
        runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time }

    return bestLocation?.let { GeoPoint(it.latitude, it.longitude) }
}


// Solicita uma única atualização de localização quando ainda não existe posição recente em cache.
// Não mantém rastreamento contínuo e encerra a solicitação assim que recebe a primeira posição.
private fun requestCurrentLocation(context: Context, onResult: (GeoPoint?) -> Unit) {
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) {
        onResult(null)
        return
    }

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val provider = when {
        manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        else -> null
    }

    if (provider == null) {
        onResult(null)
        return
    }

    try {
        manager.requestSingleUpdate(provider, object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onResult(GeoPoint(location.latitude, location.longitude))
            }
        }, Looper.getMainLooper())
    } catch (_: SecurityException) {
        onResult(null)
    } catch (_: IllegalArgumentException) {
        onResult(null)
    }
}

// Abre a navegação externa somente quando o ponto possui latitude e longitude reais.
private fun openRoute(context: Context, point: DemoPoint, onUnavailable: (String) -> Unit) {
    val latitude = point.latitude
    val longitude = point.longitude
    if (latitude == null || longitude == null) {
        onUnavailable("Não há coordenadas cadastradas para este Ecoponto.")
        return
    }

    val destination = Uri.encode("$latitude,$longitude")
    val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destination")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        onUnavailable("Não foi encontrado um aplicativo para abrir a rota.")
    }
}
