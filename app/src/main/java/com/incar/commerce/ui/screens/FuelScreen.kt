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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.incar.commerce.api.MockApiService
import com.incar.commerce.ui.theme.CarAccent
import com.incar.commerce.ui.theme.CarBackground
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSecondary
import com.incar.commerce.ui.theme.CarSurface
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary
import com.incar.commerce.viewmodel.CheckoutState
import com.incar.commerce.viewmodel.CommerceViewModel
import com.incar.commerce.viewmodel.PaymentMethod
import com.incar.commerce.viewmodel.CarViewModel

@Composable
fun FuelScreen(
    commerceViewModel: CommerceViewModel,
    carViewModel: CarViewModel,
    onStartRefuel: () -> Unit
) {
    val selectedStation by commerceViewModel.selectedStation.collectAsState()
    val selectedPump by commerceViewModel.selectedPump.collectAsState()
    val selectedFuelType by commerceViewModel.selectedFuelType.collectAsState()
    val amount by commerceViewModel.selectedAmount.collectAsState()
    val pumps by commerceViewModel.pumps.collectAsState()
    val paymentMethod by commerceViewModel.paymentMethod.collectAsState()
    val checkoutState by commerceViewModel.checkoutState.collectAsState()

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
            stations = MockApiService.fuelStations,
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

        // 2. Bên trái: Danh sách cây xăng trôi (Floating Panel)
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
                    .border(1.dp, CarAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize()
                ) {
                    Text(
                        text = "⛽ HỆ THỐNG CÂY XĂNG",
                        color = CarPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(MockApiService.fuelStations) { station ->
                            val isSelected = selectedStation?.id == station.id
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) CarAccent.copy(alpha = 0.2f) else CarBackground.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { commerceViewModel.selectStation(station) }
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CarPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "⛽", fontSize = 20.sp)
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

        // 3. Bên phải: Chi tiết lựa chọn vòi bơm và thanh toán (Floating Side Sheet)
        if (selectedStation != null) {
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
                        .border(1.dp, CarAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Tiêu đề & Nút đóng
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedStation!!.name,
                                    color = CarPrimary,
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
                                text = "Địa chỉ: ${selectedStation!!.address}",
                                color = CarTextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Nút Chỉ đường chuyên dụng
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isNavigating) Color(0xFFC62828) else CarPrimary)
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
                                    color = if (isNavigating) Color.White else Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // 1. Chọn vòi bơm xăng
                            Column {
                                Text(text = "1. CHỌN VÒI BƠM XĂNG", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pumps.forEach { pump ->
                                        val isPumpSelected = selectedPump?.id == pump.id
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isPumpSelected) CarPrimary else CarBackground.copy(alpha = 0.6f))
                                                .border(1.dp, if (isPumpSelected) Color.Transparent else CarTextSecondary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .clickable { commerceViewModel.selectPump(pump) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = pump.pumpNumber,
                                                color = if (isPumpSelected) Color.Black else CarTextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Chọn loại xăng (nếu đã chọn vòi)
                            if (selectedPump != null) {
                                Column {
                                    Text(text = "2. CHỌN LOẠI XĂNG", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        selectedPump!!.fuelTypes.forEach { type ->
                                            val isTypeSelected = selectedFuelType == type
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isTypeSelected) CarSecondary else CarBackground.copy(alpha = 0.6f))
                                                    .clickable { commerceViewModel.selectFuelType(type) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = type,
                                                    color = if (isTypeSelected) Color.Black else CarTextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Chọn số tiền cần đổ
                            Column {
                                Text(text = "3. SỐ TIỀN THANH TOÁN", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(100000, 200000, 500000).forEach { amt ->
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

                            // 4. Chọn ví thanh toán
                            Column {
                                Text(text = "4. PHƯƠNG THỨC THANH TOÁN", color = CarTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                                .border(1.dp, if (isMethodSelected) CarPrimary else Color.Transparent, RoundedCornerShape(8.dp))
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

                        // Nút Bắt đầu đổ xăng
                        Button(
                            onClick = {
                                if (selectedPump != null) {
                                    commerceViewModel.startPaymentFlow("FUEL", amount, onStartRefuel)
                                }
                            },
                            enabled = selectedPump != null && checkoutState == CheckoutState.IDLE,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CarPrimary,
                                disabledContainerColor = CarTextSecondary.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (selectedPump == null) "MỜI CHỌN VÒI BƠM XĂNG" else "TIẾN HÀNH THANH TOÁN",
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

// Bản đồ vector nâng cấp với lưới tọa độ và hiệu ứng xung quanh vị trí xe
@Composable
fun MockVectorMap(modifier: Modifier = Modifier, isFuel: Boolean) {
    val roadColor = Color(0xFF1E2135)
    val pathColor = CarAccent.copy(alpha = 0.8f)
    val pinColor = if (isFuel) Color(0xFFFFB300) else CarSecondary
    
    // Tạo hiệu ứng phát xung nhịp vị trí xe (pulsing pulse effect)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing)
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing)
        ),
        label = "pulse_alpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Vẽ lưới tọa độ ô vuông nền (Grid lines)
        val gridCount = 8
        for (i in 0..gridCount) {
            val gridX = i * (w / gridCount)
            val gridY = i * (h / gridCount)
            // Đường dọc
            drawLine(
                color = Color(0xFF131522),
                start = Offset(gridX, 0f),
                end = Offset(gridX, h),
                strokeWidth = 1f
            )
            // Đường ngang
            drawLine(
                color = Color(0xFF131522),
                start = Offset(0f, gridY),
                end = Offset(w, gridY),
                strokeWidth = 1f
            )
        }

        // 2. Vẽ đường lộ trình giao thông chính (Road system)
        drawLine(color = roadColor, start = Offset(0f, h * 0.35f), end = Offset(w, h * 0.35f), strokeWidth = 16f)
        drawLine(color = roadColor, start = Offset(0f, h * 0.75f), end = Offset(w, h * 0.75f), strokeWidth = 16f)
        drawLine(color = roadColor, start = Offset(w * 0.3f, 0f), end = Offset(w * 0.3f, h), strokeWidth = 16f)
        drawLine(color = roadColor, start = Offset(w * 0.7f, 0f), end = Offset(w * 0.7f, h), strokeWidth = 16f)

        // 3. Vẽ vạch đứt lộ trình dẫn đường đang đi (Dashed routing path)
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        drawLine(
            color = pathColor,
            start = Offset(w * 0.3f, h),
            end = Offset(w * 0.3f, h * 0.75f),
            strokeWidth = 6f
        )
        drawLine(
            color = pathColor,
            start = Offset(w * 0.3f, h * 0.75f),
            end = Offset(w * 0.7f, h * 0.75f),
            strokeWidth = 6f
        )
        drawLine(
            color = pathColor,
            start = Offset(w * 0.7f, h * 0.75f),
            end = Offset(w * 0.7f, h * 0.35f),
            strokeWidth = 6f,
            pathEffect = pathEffect
        )

        // 4. Vẽ định vị xe hơi & hiệu ứng xung phát sáng (Pulse Glow)
        val carCenter = Offset(w * 0.3f, h * 0.88f)
        // Xung phát ra
        drawCircle(
            color = CarPrimary.copy(alpha = pulseAlpha),
            radius = pulseRadius,
            center = carCenter
        )
        // Xe chính
        drawCircle(color = CarPrimary, radius = 10f, center = carCenter)
        drawCircle(color = Color.White, radius = 5f, center = carCenter)

        // 5. Vẽ ghim các vị trí cây xăng/trạm sạc
        val stations = listOf(
            Offset(w * 0.7f, h * 0.35f),
            Offset(w * 0.15f, h * 0.2f),
            Offset(w * 0.85f, h * 0.8f)
        )
        stations.forEach { stationOffset ->
            // Ghim xung quanh điểm đến
            drawCircle(
                color = pinColor.copy(alpha = 0.2f),
                radius = 16f,
                center = stationOffset
            )
            drawCircle(
                color = pinColor,
                radius = 8f,
                center = stationOffset
            )
            drawCircle(
                color = Color.Black,
                radius = 3f,
                center = stationOffset
            )
        }
    }
}
