package com.incar.commerce.ui.components

import android.os.Bundle
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.incar.commerce.R
import com.incar.commerce.model.Station
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.Polyline
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap

@Suppress("DEPRECATION", "UNUSED_PARAMETER")
@Composable
fun MapLibreView(
    modifier: Modifier = Modifier,
    latitude: Double = 10.7769, // Quận 1, TP. HCM làm tâm mặc định
    longitude: Double = 106.7009,
    bearing: Double = 0.0,
    tilt: Double = 0.0,
    zoom: Double = 13.0,
    stations: List<Station> = emptyList(),
    selectedStation: Station? = null,
    routePoints: List<Pair<Double, Double>> = emptyList(), // Danh sách các toạ độ đường đi
    onStationSelected: (Station) -> Unit = {},
    onMapReady: (MapLibreMap) -> Unit = {}
) {
    // Chế độ điều hướng: true = đang chỉ đường, false = xem bản đồ bình thường
    val hasRoute = routePoints.isNotEmpty()
    val context = LocalContext.current
    var activeMap by remember { mutableStateOf<MapLibreMap?>(null) }
    
    // Lưu trữ đối tượng Marker đại diện cho vị trí xe
    var carMarker by remember { mutableStateOf<Marker?>(null) }
    var activePolyline by remember { mutableStateOf<Polyline?>(null) }
    
    val iconFactory = remember(context) {
        org.maplibre.android.annotations.IconFactory.getInstance(context)
    }

    // ── Icon 1: Chấm GPS xanh (khi chưa chỉ đường) ─────────────────────────
    val gpsDotIcon = remember(context) {
        val d = context.resources.displayMetrics.density
        val size = (22 * d).toInt()
        val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val cv  = android.graphics.Canvas(bmp)
        val cx  = size / 2f
        val p   = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

        // Vòng sáng ngoài (halo trắng mờ)
        p.color = android.graphics.Color.argb(80, 33, 150, 243)
        cv.drawCircle(cx, cx, cx - 1f, p)

        // Viền trắng
        p.color = android.graphics.Color.WHITE
        cv.drawCircle(cx, cx, cx * 0.62f, p)

        // Chấm xanh Google Maps
        p.color = android.graphics.Color.parseColor("#2196F3")
        cv.drawCircle(cx, cx, cx * 0.46f, p)

        // Highlight nhỏ phía trên-trái
        p.color = android.graphics.Color.argb(120, 255, 255, 255)
        cv.drawCircle(cx * 0.75f, cx * 0.72f, cx * 0.14f, p)

        iconFactory.fromBitmap(bmp)
    }

    // ── Icon 2: Xe 3D Kenney isometric (khi đang chỉ đường) ─────────────────
    val carIcon = remember(context) {
        val density = context.resources.displayMetrics.density
        val targetSize = (56 * density).toInt()
        try {
            val raw = android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.ic_car_3d)
            if (raw != null) {
                val scaled = android.graphics.Bitmap.createScaledBitmap(raw, targetSize, targetSize, true)
                iconFactory.fromBitmap(scaled)
            } else {
                gpsDotIcon // fallback về dot nếu ảnh lỗi
            }
        } catch (e: Exception) {
            e.printStackTrace()
            gpsDotIcon
        }
    }

    // ── Chọn icon theo chế độ ────────────────────────────────────────────────
    val activeCarIcon = if (hasRoute) carIcon else gpsDotIcon
    
    // Sử dụng rememberUpdatedState để listener bất tuần tự luôn đọc giá trị mới nhất
    val currentOnStationSelected by rememberUpdatedState(onStationSelected)
    val currentStations by rememberUpdatedState(stations)
    
    // Khởi tạo MapView của MapLibre
    val mapView = remember {
        MapView(context).apply {
            var myMap: MapLibreMap? = null
            getMapAsync { mapboxMap ->
                myMap = mapboxMap
                // Nạp file style offline cấu hình từ assets
                mapboxMap.setStyle("asset://style-offline.json") { _ ->
                    activeMap = mapboxMap
                    onMapReady(mapboxMap)
                }
                
                // Đăng ký lắng nghe sự kiện click vào Marker trên bản đồ
                mapboxMap.setOnMarkerClickListener { marker ->
                    val matchedStation = currentStations.find { it.name == marker.title }
                    if (matchedStation != null) {
                        currentOnStationSelected(matchedStation)
                    }
                    true // Tiêu thụ sự kiện click để giữ camera hoặc thực hiện xử lý tùy chọn
                }
            }
            // Lắng nghe sự kiện lăn chuột để thu phóng bản đồ (Hữu ích khi test trên Emulator)
            setOnGenericMotionListener { _, event ->
                if (event.action == MotionEvent.ACTION_SCROLL) {
                    val value = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                    if (value != 0f) {
                        myMap?.let { map ->
                            val currentZoom = map.cameraPosition.zoom
                            // value > 0 nghĩa là cuộn lên (phóng to), ngược lại cuộn xuống (thu nhỏ)
                            val zoomDelta = if (value > 0) 0.5 else -0.5
                            val targetZoom = (currentZoom + zoomDelta).coerceIn(0.0, 22.0)
                            map.moveCamera(CameraUpdateFactory.zoomTo(targetZoom))
                        }
                        return@setOnGenericMotionListener true
                    }
                }
                false
            }
        }
    }

    // Tự động di chuyển camera:
    // • Khi chỉ đường: tilt 55° (3D như Google Maps), zoom 16, theo hướng xe
    // • Khi bình thường: tilt 0° (top-down), zoom 13
    val navTilt  = if (hasRoute) 55.0 else 0.0
    val navZoom  = if (hasRoute) 16.0 else zoom
    val navBearing = if (hasRoute) bearing else 0.0

    LaunchedEffect(activeMap, latitude, longitude, navZoom, navBearing, navTilt) {
        val map = activeMap ?: return@LaunchedEffect
        val cameraPosition = CameraPosition.Builder()
            .target(LatLng(latitude, longitude))
            .zoom(navZoom)
            .bearing(navBearing)
            .tilt(navTilt)
            .build()
        map.animateCamera(
            CameraUpdateFactory.newCameraPosition(cameraPosition),
            if (hasRoute) 1200 else 800
        )
    }

    // Tự động vẽ các Marker ghim vị trí các trạm xăng/sạc lên bản đồ
    LaunchedEffect(activeMap, stations) {
        val map = activeMap ?: return@LaunchedEffect
        map.clear() // Xóa hết ghim cũ trước khi vẽ ghim mới
        carMarker = null // Giải phóng marker xe để vẽ lại đúng quy trình
        activePolyline = null // Reset tham chiếu đường đi do map.clear() đã xoá sạch
        stations.forEach { station ->
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(station.latitude, station.longitude))
                    .title(station.name)
                    .snippet(station.priceDescription)
            )
        }
    }

    // Khi chế độ thay đổi (có / không có route) → rebuild marker với icon mới
    LaunchedEffect(activeMap, hasRoute) {
        val map = activeMap ?: return@LaunchedEffect
        carMarker?.remove()
        carMarker = null
        val newMarker = map.addMarker(
            MarkerOptions()
                .position(LatLng(latitude, longitude))
                .icon(activeCarIcon)
                .title(if (hasRoute) "Đang điều hướng" else "Vị trí của bạn")
        )
        carMarker = newMarker
    }

    // Tự động cập nhật vị trí marker xe khi tọa độ thay đổi (di chuyển)
    LaunchedEffect(activeMap, latitude, longitude) {
        val map = activeMap ?: return@LaunchedEffect
        val currentMarker = carMarker
        if (currentMarker != null) {
            currentMarker.setPosition(LatLng(latitude, longitude))
        } else {
            val newMarker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(latitude, longitude))
                    .icon(activeCarIcon)
                    .title(if (hasRoute) "Đang điều hướng" else "Vị trí của bạn")
            )
            carMarker = newMarker
        }
    }

    // Tự động vẽ và cập nhật đường đi (Polyline) trên bản đồ
    LaunchedEffect(activeMap, routePoints, stations) {
        val map = activeMap ?: return@LaunchedEffect
        activePolyline?.let {
            try {
                map.removePolyline(it)
            } catch (e: Exception) {
                // Đã bị clear trước đó
            }
        }
        activePolyline = null
        
        if (routePoints.isNotEmpty()) {
            val latLngs = routePoints.map { LatLng(it.first, it.second) }
            val polylineOptions = PolylineOptions()
                .addAll(latLngs)
                .color(android.graphics.Color.parseColor("#00E5FF")) // Màu xanh neon cyan sáng nổi bật
                .width(6f)
            activePolyline = map.addPolyline(polylineOptions)
        }
    }

    // Quản lý vòng đời (Lifecycle) của MapView để tránh rò rỉ bộ nhớ (memory leaks)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(Bundle())
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycle.removeObserver(lifecycleObserver)
            mapView.onDestroy()
        }
    }

    // Nhúng MapView vào giao diện Compose thông qua AndroidView
    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}
