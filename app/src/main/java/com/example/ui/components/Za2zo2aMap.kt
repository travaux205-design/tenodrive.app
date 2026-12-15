package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.BuildConfig
import com.example.core.model.GeoPoint
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.Za2zo2aColors
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TILE_DP = 256f

private fun lngToWorldX(lng: Double, worldPx: Double): Double =
    ((lng + 180.0) / 360.0) * worldPx

private fun latToWorldY(lat: Double, worldPx: Double): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    return ((1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0) * worldPx
}

private fun worldXToLng(worldX: Double, worldPx: Double): Double =
    (worldX / worldPx) * 360.0 - 180.0

private fun worldYToLat(worldY: Double, worldPx: Double): Double {
    val n = PI - 2.0 * PI * (worldY / worldPx)
    return Math.toDegrees(atan(sinh(n)))
}

private fun tileUrl(z: Int, x: Int, y: Int): String {
    val key = BuildConfig.MAPTILER_API_KEY
    return if (key.isNotBlank()) {
        "https://api.maptiler.com/maps/streets-v2/$z/$x/$y.png?key=$key"
    } else {
        "https://tile.openstreetmap.org/$z/$x/$y.png"
    }
}

@Composable
fun Za2zo2aMap(
    center: GeoPoint,
    modifier: Modifier = Modifier,
    initialZoom: Int = 14,
    userLocation: GeoPoint? = null,
    pickupLocation: GeoPoint? = null,
    destinationLocation: GeoPoint? = null,
    driverLocation: GeoPoint? = null,
    routePoints: List<GeoPoint> = emptyList(),
    interactive: Boolean = true,
    showZoomControls: Boolean = false,
    onCenterChanged: ((GeoPoint) -> Unit)? = null,
    onMapTapped: ((GeoPoint) -> Unit)? = null
) {
    val isDark = LocalExtendedColors.current.isDark
    val density = LocalDensity.current
    val tilePx = with(density) { TILE_DP.dp.toPx().toDouble() }
    var zoom by remember(initialZoom) { mutableIntStateOf(initialZoom.coerceIn(5, 18)) }
    var viewLat by remember(center.lat) { mutableDoubleStateOf(center.lat) }
    var viewLng by remember(center.lng) { mutableDoubleStateOf(center.lng) }

    val pulseTransition = rememberInfiniteTransition(label = "gps_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 12f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_r"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_a"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF1A1D24) else Color(0xFFEBEAE6))
    ) {
        val widthPx = with(density) { maxWidth.toPx().toDouble() }
        val heightPx = with(density) { maxHeight.toPx().toDouble() }
        val n = 2.0.pow(zoom.toDouble())
        val worldPx = n * tilePx
        val centerWorldX = lngToWorldX(viewLng, worldPx)
        val centerWorldY = latToWorldY(viewLat, worldPx)
        val topLeftWorldX = centerWorldX - widthPx / 2.0
        val topLeftWorldY = centerWorldY - heightPx / 2.0

        val gestureMod = if (interactive) {
            Modifier
                .pointerInput(zoom, worldPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val newWX = lngToWorldX(viewLng, worldPx) - dragAmount.x
                        val newWY = latToWorldY(viewLat, worldPx) - dragAmount.y
                        viewLng = worldXToLng(newWX.coerceIn(0.0, worldPx), worldPx)
                        viewLat = worldYToLat(newWY.coerceIn(0.0, worldPx), worldPx)
                        onCenterChanged?.invoke(GeoPoint(viewLat, viewLng))
                    }
                }
                .pointerInput(zoom, worldPx, widthPx, heightPx) {
                    detectTapGestures { tap ->
                        val tapWX = (lngToWorldX(viewLng, worldPx) - widthPx / 2.0) + tap.x
                        val tapWY = (latToWorldY(viewLat, worldPx) - heightPx / 2.0) + tap.y
                        val tappedPoint = GeoPoint(
                            lat = worldYToLat(tapWY.coerceIn(0.0, worldPx), worldPx),
                            lng = worldXToLng(tapWX.coerceIn(0.0, worldPx), worldPx)
                        )
                        onMapTapped?.invoke(tappedPoint)
                    }
                }
        } else {
            Modifier
        }

        Box(modifier = Modifier.fillMaxSize().then(gestureMod)) {
            // 1. Cartographic vector grid base (always crisp even while tiles load or offline)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val bg = if (isDark) Color(0xFF1E222B) else Color(0xFFECEBE6)
                val majorRoad = if (isDark) Color(0xFF2D3340) else Color(0xFFFFFFFF)
                val minorRoad = if (isDark) Color(0xFF252A34) else Color(0xFFF6F5F1)
                val park = if (isDark) Color(0xFF1B2B24) else Color(0xFFDCECD6)
                drawRect(bg)

                val gridStep = 140f
                val offsetX = ((-topLeftWorldX % gridStep) + gridStep) % gridStep
                val offsetY = ((-topLeftWorldY % gridStep) + gridStep) % gridStep

                // Subtle green block patches
                var gx = offsetX.toFloat()
                while (gx < size.width) {
                    var gy = offsetY.toFloat()
                    while (gy < size.height) {
                        if (((gx + gy).toInt() / 140) % 3 == 0) {
                            drawRect(
                                color = park,
                                topLeft = Offset(gx + 10f, gy + 10f),
                                size = androidx.compose.ui.geometry.Size(gridStep - 20f, gridStep - 20f)
                            )
                        }
                        gy += gridStep
                    }
                    gx += gridStep
                }

                // Minor roads
                var x = (offsetX % (gridStep / 2)).toFloat()
                while (x < size.width) {
                    drawLine(minorRoad, Offset(x, 0f), Offset(x, size.height), strokeWidth = 3f)
                    x += gridStep / 2f
                }
                var y = (offsetY % (gridStep / 2)).toFloat()
                while (y < size.height) {
                    drawLine(minorRoad, Offset(0f, y), Offset(size.width, y), strokeWidth = 3f)
                    y += gridStep / 2f
                }

                // Major avenues
                var mx = offsetX.toFloat()
                while (mx < size.width) {
                    drawLine(majorRoad, Offset(mx, 0f), Offset(mx, size.height), strokeWidth = 7f)
                    mx += gridStep
                }
                var my = offsetY.toFloat()
                while (my < size.height) {
                    drawLine(majorRoad, Offset(0f, my), Offset(size.width, my), strokeWidth = 7f)
                    my += gridStep
                }
            }

            // 2. Real OSM / MapTiler slippy tiles
            val minTileX = floor(topLeftWorldX / tilePx).toInt()
            val maxTileX = floor((topLeftWorldX + widthPx) / tilePx).toInt()
            val minTileY = floor(topLeftWorldY / tilePx).toInt().coerceAtLeast(0)
            val maxTileY = floor((topLeftWorldY + heightPx) / tilePx).toInt().coerceAtMost(n.toInt() - 1)
            val maxTileIndex = n.toInt()

            val context = LocalContext.current
            for (tx in minTileX..maxTileX) {
                val wrappedX = ((tx % maxTileIndex) + maxTileIndex) % maxTileIndex
                for (ty in minTileY..maxTileY) {
                    val leftPx = (tx * tilePx - topLeftWorldX).roundToInt()
                    val topPx = (ty * tilePx - topLeftWorldY).roundToInt()
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(tileUrl(zoom, wrappedX, ty))
                            .setHeader("User-Agent", "TenoDriveAndroid/2.0")
                            .crossfade(false)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset { IntOffset(leftPx, topPx) }
                            .size(TILE_DP.dp)
                    )
                }
            }

            // 3. Route Polyline & Pulsing User Location
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (routePoints.size >= 2) {
                    val path = Path()
                    routePoints.forEachIndexed { idx, pt ->
                        val sx = (lngToWorldX(pt.lng, worldPx) - topLeftWorldX).toFloat()
                        val sy = (latToWorldY(pt.lat, worldPx) - topLeftWorldY).toFloat()
                        if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.9f),
                        style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = Za2zo2aColors.Primary,
                        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                userLocation?.let { loc ->
                    val ux = (lngToWorldX(loc.lng, worldPx) - topLeftWorldX).toFloat()
                    val uy = (latToWorldY(loc.lat, worldPx) - topLeftWorldY).toFloat()
                    if (ux in -60f..size.width + 60f && uy in -60f..size.height + 60f) {
                        drawCircle(
                            color = Za2zo2aColors.Info.copy(alpha = pulseAlpha),
                            radius = pulseRadius.dp.toPx(),
                            center = Offset(ux, uy)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = Offset(ux, uy)
                        )
                        drawCircle(
                            color = Za2zo2aColors.Info,
                            radius = 7.dp.toPx(),
                            center = Offset(ux, uy)
                        )
                    }
                }
            }

            // 4. Pickup Marker
            pickupLocation?.let { pt ->
                val sx = (lngToWorldX(pt.lng, worldPx) - topLeftWorldX).roundToInt()
                val sy = (latToWorldY(pt.lat, worldPx) - topLeftWorldY).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(sx - 28, sy - 28) }
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Za2zo2aColors.Primary)
                        .border(3.dp, Color.White, CircleShape)
                )
            }

            // 5. Destination Marker
            destinationLocation?.let { pt ->
                val sx = (lngToWorldX(pt.lng, worldPx) - topLeftWorldX).roundToInt()
                val sy = (latToWorldY(pt.lat, worldPx) - topLeftWorldY).roundToInt()
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Destination",
                    tint = Za2zo2aColors.DestinationCoral,
                    modifier = Modifier
                        .offset { IntOffset(sx - 44, sy - 84) }
                        .size(36.dp)
                )
            }

            // 6. Driver Motorcycle Marker
            driverLocation?.let { pt ->
                val sx = (lngToWorldX(pt.lng, worldPx) - topLeftWorldX).roundToInt()
                val sy = (latToWorldY(pt.lat, worldPx) - topLeftWorldY).roundToInt()
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .offset { IntOffset(sx - 42, sy - 42) }
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.TwoWheeler,
                            contentDescription = "Motorcycle Driver",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 7. OSM Attribution Chip
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 4.dp)
            ) {
                Text(
                    text = "© OpenStreetMap",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // 8. Optional Zoom +/- controls
            if (showZoomControls) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 4.dp,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column {
                            IconButton(onClick = { if (zoom < 18) zoom++ }) {
                                Icon(Icons.Filled.Add, contentDescription = "Zoom in")
                            }
                            Spacer(modifier = Modifier.height(1.dp))
                            IconButton(onClick = { if (zoom > 5) zoom-- }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Zoom out")
                            }
                        }
                    }
                }
            }
        }
    }
}
