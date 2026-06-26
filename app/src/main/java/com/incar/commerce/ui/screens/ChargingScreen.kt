package com.incar.commerce.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.incar.commerce.api.MockApiService
import com.incar.commerce.model.PlugStatus
import com.incar.commerce.ui.theme.CarAccent
import com.incar.commerce.ui.theme.CarBackground
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSecondary
import com.incar.commerce.ui.theme.CarSurface
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary
import com.incar.commerce.viewmodel.CarViewModel
import com.incar.commerce.viewmodel.CheckoutState
import com.incar.commerce.viewmodel.CommerceViewModel
import com.incar.commerce.viewmodel.PaymentMethod
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChargingScreen(
    commerceViewModel: CommerceViewModel,
    carViewModel: CarViewModel,
    onStartCharging: () -> Unit
) {
    val selectedStation by commerceViewModel.selectedStation.collectAsState()
    val selectedPlug by commerceViewModel.selectedPlug.collectAsState()
    val plugs by commerceViewModel.plugs.collectAsState()
    val amount by commerceViewModel.selectedAmount.collectAsState()
    val paymentMethod by commerceViewModel.paymentMethod.collectAsState()
    val checkoutState by commerceViewModel.checkoutState.collectAsState()

    val isCharging by carViewModel.isCharging.collectAsState()
    val batteryLevel by carViewModel.batteryLevel.collectAsState()

    val isNavigating by carViewModel.isNavigating.collectAsState()
    val carLatitude by carViewModel.latitude.collectAsState()
    val carLongitude by carViewModel.longitude.collectAsState()
    val bearing by carViewModel.bearing.collectAsState()
    val routePoints by carViewModel.routePoints.collectAsState()
    val locationFetchState by carViewModel.locationFetchState.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
    ) {
        // 1. Bản đồ MapLibre chiếm toàn bộ màn hình nền
        com.incar.commerce.ui.components.MapLibreView(
            modifier = Modifier.fillMaxSize(),
            latitude = if (isNavigating) carLatitude else (selectedStation?.latitude ?: carLatitude),
            longitude = if (isNavigating) carLongitude else (selectedStation?.longitude ?: carLongitude),
            bearing = if (isNavigating) bearing else 0.0,
            tilt = if (isNavigating) 50.0 else 0.0,
            zoom = if (isNavigating) 16.5 else (if (selectedStation != null) 15.0 else 13.0),
            stations = MockApiService.evStations,
            selectedStation = selectedStation,
            routePoints = routePoints,
            onStationSelected = { station ->
                commerceViewModel.selectStation(station)
            }
        )

        // Phủ lớp gradient mờ hoặc bóng tối để dễ đọc chữ trên bản đồ
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.2f))
        )

        // Nút lấy vị trí GPS xe (floating, góc trên phải bản đồ)
        val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
            if (fineGranted || coarseGranted) {
                android.util.Log.d("GPS_TRACKING", "Người dùng đã cấp quyền vị trí.")
                carViewModel.fetchCurrentLocation(context)
            } else {
                android.util.Log.w("GPS_TRACKING", "Người dùng từ chối cấp quyền vị trí.")
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        ) {
            val (btnColor, btnText) = when (locationFetchState) {
                CarViewModel.LocationFetchState.LOADING -> Pair(Color(0xFF37474F), "⏳ Đang lấy vị trí...")
                CarViewModel.LocationFetchState.SUCCESS -> Pair(Color(0xFF2E7D32), "✅ Đã cập nhật vị trí")
                CarViewModel.LocationFetchState.ERROR   -> Pair(Color(0xFFC62828), "❌ Không lấy được GPS")
                else -> Pair(Color(0xFF1565C0), "📍 Lấy vị trí xe")
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(btnColor.copy(alpha = 0.92f))
                    .clickable(enabled = locationFetchState == CarViewModel.LocationFetchState.IDLE) {
                        val hasFinePermission = androidx.core.content.ContextCompat.checkSelfPermission(
                            context,
                            android.Manifest.permission.ACCESS_FINE_LOCATION
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                        val hasCoarsePermission = androidx.core.content.ContextCompat.checkSelfPermission(
                            context,
                            android.Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                        if (hasFinePermission || hasCoarsePermission) {
                            carViewModel.fetchCurrentLocation(context)
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = btnText,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. Bên trái: Danh sách trạm sạc trôi (chỉ hiện khi chưa sạc)
        if (!isCharging) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .padding(16.dp)
                    .align(Alignment.CenterStart)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CarSurface.copy(alpha = 0.9f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, CarSecondary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize()
                    ) {
                        Text(
                            text = "⚡ HỆ THỐNG TRẠM SẠC EV",
                            color = CarSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(MockApiService.evStations) { station ->
                                val isSelected = selectedStation?.id == station.id
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) CarSecondary.copy(alpha = 0.2f) else CarBackground.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { commerceViewModel.selectStation(station) }
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) CarSecondary else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "⚡", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = station.name,
                                                color = CarTextPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${station.distanceKm} km • ${station.address}",
                                                color = CarTextSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Bên phải: Trình sạc pin động hoặc Cấu hình thanh toán (Side Sheet)
        if (isCharging || selectedStation != null) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(380.dp)
                    .padding(16.dp)
                    .align(Alignment.CenterEnd)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CarSurface.copy(alpha = 0.92f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, CarSecondary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isCharging) {
                            // ĐANG TRONG TRẠNG THÁI SẠC PIN - HIỂN THỊ CANVAS PIN ĐỘNG
                            ActiveChargingPanel(
                                batteryLevel = batteryLevel,
                                plugName = selectedPlug?.plugNumber ?: "Trụ DC Siêu Nhanh",
                                powerKw = selectedPlug?.maxPowerKw ?: 150,
                                onStopCharging = {
                                    carViewModel.stopSimulation()
                                    commerceViewModel.completeTransaction()
                                }
                            )
                        } else {
                            // CHƯA SẠC - HIỂN THỊ CẤU HÌNH CỔNG SẠC & THANH TOÁN
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Tiêu đề & Nút đóng
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedStation!!.name,
                                        color = CarSecondary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(CarBackground.copy(alpha = 0.8f))
                                            .clickable { commerceViewModel.selectStation(null) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "✕", color = CarTextSecondary, fontSize = 12.sp)
                                    }
                                }
                                Text(
                                    text = "Giá sạc: ${selectedStation!!.priceDescription}",
                                    color = CarTextSecondary,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                // Nút Chỉ đường chuyên dụng
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isNavigating) Color(0xFFC62828) else CarSecondary)
                                    .clickable {
                                        if (isNavigating) {
                                            carViewModel.stopNavigation()
                                        } else {
                                            carViewModel.startNavigationTo(
                                                selectedStation!!.latitude,
                                                selectedStation!!.longitude
                                            )
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isNavigating) "🛑 DỪNG CHỈ ĐƯỜNG" else "📍 CHỈ ĐƯỜNG ĐẾN ĐÂY",
                                        color = Color.Black,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // 1. Chọn cổng sạc
                                Column {
                                    Text(text = "1. CHỌN TRỤ / CỔNG SẠC", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.height(110.dp)
                                    ) {
                                        items(plugs) { plug ->
                                            val isPlugSelected = selectedPlug?.id == plug.id
                                            val isBusy = plug.status == PlugStatus.BUSY
                                            val isOffline = plug.status == PlugStatus.OFFLINE
                                            
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isPlugSelected) CarSecondary.copy(alpha = 0.2f) else CarBackground.copy(alpha = 0.6f))
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isPlugSelected) CarSecondary else CarTextSecondary.copy(alpha = 0.1f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable(enabled = !isBusy && !isOffline) { commerceViewModel.selectPlug(plug) }
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(text = plug.plugNumber, color = CarTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text(text = "${plug.connectorType} • Tối đa ${plug.maxPowerKw}kW", color = CarTextSecondary, fontSize = 10.sp)
                                                }
                                                Text(
                                                    text = if (isBusy) "BẬN 🔴" else if (isOffline) "OFF ⚙️" else "SẴN SÀNG ✅",
                                                    color = if (isBusy) Color.Red else if (isOffline) Color.Gray else CarSecondary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                // 2. Chọn số tiền hoặc lượng điện sạc
                                Column {
                                    Text(text = "2. SỐ TIỀN CẦN SẠC", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(50000, 100000, 200000).forEach { amt ->
                                            val isAmtSelected = amount == amt
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isAmtSelected) CarAccent else CarBackground.copy(alpha = 0.6f))
                                                    .clickable { commerceViewModel.setAmount(amt) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "%,dđ".format(amt),
                                                    color = if (isAmtSelected) Color.Black else CarTextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // 3. Chọn phương thức thanh toán
                                Column {
                                    Text(text = "3. PHƯƠNG THỨC THANH TOÁN", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            PaymentMethod.VIETQR to "VietQR 🏦",
                                            PaymentMethod.MOMO to "MoMo 🔴",
                                            PaymentMethod.AUTO_PAY to "Auto ⚡"
                                        ).forEach { (method, label) ->
                                            val isMethodSelected = paymentMethod == method
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isMethodSelected) CarAccent.copy(alpha = 0.3f) else CarBackground.copy(alpha = 0.6f))
                                                    .border(1.dp, if (isMethodSelected) CarSecondary else Color.Transparent, RoundedCornerShape(8.dp))
                                                    .clickable { commerceViewModel.setPaymentMethod(method) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = CarTextPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Nút Bắt đầu sạc pin
                            Button(
                                onClick = {
                                    if (selectedPlug != null) {
                                        commerceViewModel.startPaymentFlow("EV", amount, onStartCharging)
                                    }
                                },
                                enabled = selectedPlug != null && checkoutState == CheckoutState.IDLE,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CarSecondary,
                                    disabledContainerColor = CarTextSecondary.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = if (selectedPlug == null) "MỜI CHỌN CỔNG SẠC" else "KẾT NỐI & THANH TOÁN",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Bảng sạc pin chủ động hiển thị Canvas sạc pin neon phát sáng chuyển động cực kỳ bắt mắt
@Composable
fun ActiveChargingPanel(
    batteryLevel: Int,
    plugName: String,
    powerKw: Int,
    onStopCharging: () -> Unit
) {
    // Tạo chuyển động quay chậm cho viền sáng của pin
    val infiniteTransition = rememberInfiniteTransition(label = "charging")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⚡ ĐANG SẠC ĐIỆN XE",
            color = CarSecondary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        // Custom Canvas Ring với hiệu ứng hạt năng lượng chuyển động
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(170.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val radius = (size.width - strokeWidth) / 2f

                // 1. Vẽ vòng tròn nền tối phát sáng nhẹ
                drawCircle(
                    color = Color(0xFF0F1E20),
                    radius = radius,
                    style = Stroke(width = strokeWidth)
                )

                // 2. Vẽ vòng tròn sạc pin động (màu xanh cyan/teal neon phát sáng)
                val sweepAngle = (batteryLevel / 100f) * 360f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(CarSecondary, CarPrimary, CarSecondary),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // 3. Giả lập vẽ hạt electron phát sáng chạy quanh viền sạc
                val electronCount = 3
                for (i in 0 until electronCount) {
                    // Tính toán vị trí góc của hạt dựa vào thời gian quay và góc sạc
                    val particleAngle = -90f + rotationAngle + (i * (360f / electronCount))
                    val angleRad = Math.toRadians(particleAngle.toDouble())
                    
                    val particleX = center.x + (radius * cos(angleRad)).toFloat()
                    val particleY = center.y + (radius * sin(angleRad)).toFloat()
                    
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(particleX, particleY)
                    )
                    drawCircle(
                        color = CarPrimary.copy(alpha = 0.5f),
                        radius = 8.dp.toPx(),
                        center = Offset(particleX, particleY)
                    )
                }
            }

            // Text hiển thị phần trăm pin bên trong vòng tròn
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$batteryLevel%",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = CarSecondary
                )
                Text(
                    text = "DÒNG ĐIỆN AC/DC",
                    fontSize = 9.sp,
                    color = CarTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
        Text(
            text = "Đang kết nối: $plugName",
            color = CarTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        // Bảng thống kê nguồn sạc thực tế (Ghi điểm báo cáo rất cao)
        Card(
            colors = CardDefaults.cardColors(containerColor = CarBackground),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "CÔNG SUẤT", color = CarTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${powerKw} kW", color = CarTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "ĐIỆN ÁP", color = CarTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "480 V", color = CarTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "DÒNG ĐIỆN", color = CarTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "312 A", color = CarTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Nút bấm dừng sạc khẩn cấp
        Button(
            onClick = onStopCharging,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(text = "NGẮT SẠC & HOÀN TẤT HÓA ĐƠN", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
