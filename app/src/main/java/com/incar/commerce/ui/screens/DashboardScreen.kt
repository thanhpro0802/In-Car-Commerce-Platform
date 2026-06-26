package com.incar.commerce.ui.screens

import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.incar.commerce.ui.theme.CarAccent
import com.incar.commerce.ui.theme.CarBackground
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSecondary
import com.incar.commerce.ui.theme.CarSurface
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary
import com.incar.commerce.viewmodel.CarViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DashboardScreen(
    carViewModel: CarViewModel,
    onNavigateToFuel: () -> Unit,
    onNavigateToEv: () -> Unit,
    onNavigateToParking: () -> Unit,
    onNavigateToFood: () -> Unit
) {
    val fuelLevel by carViewModel.fuelLevel.collectAsState()
    val batteryLevel by carViewModel.batteryLevel.collectAsState()
    val speed by carViewModel.speed.collectAsState()
    val isCharging by carViewModel.isCharging.collectAsState()
    val isRefueling by carViewModel.isRefueling.collectAsState()
    val isNavigating by carViewModel.isNavigating.collectAsState()

    // Smooth speed animation
    val animatedSpeed by animateIntAsState(targetValue = speed, label = "speed")

    val rangeEv = batteryLevel * 4
    val rangeGas = fuelLevel * 5

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cột trái: Cockpit Instrument Cluster
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Speedometer Canvas (Giao diện bảng đồng hồ siêu thực)
            Box(
                modifier = Modifier
                    .size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                SpeedometerDial(speed = animatedSpeed)
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Text(
                        text = "$speed",
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Black,
                        color = CarPrimary
                    )
                    Text(
                        text = "KM/H",
                        fontSize = 11.sp,
                        color = CarTextSecondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card trạng thái động cơ với hiệu ứng gradient viền
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CarSurface, CarBackground)
                        )
                    )
                    .border(1.dp, CarAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CHẾ ĐỘ LÁI",
                        color = CarTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isCharging) "🔌 ĐANG SẠC ĐIỆN NHANH" 
                               else if (isRefueling) "⛽ ĐANG NẠP XĂNG DẦU" 
                               else if (isNavigating) "🚗 ĐANG CHỈ ĐƯỜNG 3D"
                               else "🅿️ ĐANG ĐỖ / SẴN SÀNG",
                        color = if (isCharging || isRefueling) CarSecondary else if (isNavigating) CarAccent else CarPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isNavigating) "Điểm đến: Trạm dịch vụ đã chọn"
                               else "Chọn trạm xăng/sạc và bấm 'Chỉ đường'",
                        color = CarTextSecondary,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Cột phải: Control Hub & Smart Actions
        Column(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bảng Điều Khiển Trung Tâm",
                    color = CarTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hệ thống: Bình thường",
                    color = CarSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Cards hiển thị mức năng lượng dạng gradient
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Thẻ Điện EV với thiết kế viền sáng
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CarSurface, Color(0xFF0F2624)) // Dark to deep teal
                            )
                        )
                        .border(1.dp, CarSecondary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToEv() }
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "⚡ ĐIỆN NĂNG", color = CarTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "AC/DC", color = CarSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "$batteryLevel%", color = CarSecondary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Tầm hoạt động: $rangeEv km", color = CarTextSecondary, fontSize = 12.sp)
                    }
                }

                // Thẻ Xăng với thiết kế viền ấm
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CarSurface, Color(0xFF281F0F)) // Dark to deep gold
                            )
                        )
                        .border(1.dp, Color(0xFFFFB300).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToFuel() }
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "⛽ XĂNG DẦU", color = CarTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "A95-V", color = Color(0xFFFFB300), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "$fuelLevel%", color = Color(0xFFFFB300), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Tầm hoạt động: $rangeGas km", color = CarTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            // Smart Cards Cảnh báo thông minh chủ động
            if (batteryLevel < 25) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF3A1010), Color(0xFF1E0707))
                            )
                        )
                        .border(1.dp, Color(0xFFFF3D00), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToEv() }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⚠️", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "NĂNG LƯỢNG XE YẾU ($batteryLevel%)",
                                color = Color(0xFFFF3D00),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Bấm để quét trạm sạc VinFast gần nhất và thanh toán tự động.",
                                color = CarTextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else if (fuelLevel < 20) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF38230B), Color(0xFF1F1204))
                            )
                        )
                        .border(1.dp, Color(0xFFFFB300), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToFuel() }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⚠️", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "MỨC NHIÊN LIỆU THẤP ($fuelLevel%)",
                                color = Color(0xFFFFB300),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Định vị ngay cây xăng Petrolimex lân cận và thanh toán tại vòi.",
                                color = CarTextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                // Đề xuất Highlands Drive-Thru nếu năng lượng an toàn
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CarSurface, Color(0xFF121E36))
                            )
                        )
                        .border(1.dp, CarAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToFood() }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "☕", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "TIỆN ÍCH DRIVE-THRU",
                                color = CarPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Gọi Highlands Coffee ngay trên hành trình. Nhận đồ uống không cần xuống xe.",
                                color = CarTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Quick Service shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(75.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CarSurface)
                        .border(1.dp, CarTextSecondary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToParking() }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🅿️ ĐẶT BÃI ĐỖ XE NGẦM", color = CarTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(75.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CarSurface)
                        .border(1.dp, CarTextSecondary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToFood() }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "☕ GỌI MÓN Highlands / Circle K", color = CarTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Bảng vẽ Speedometer dạng bán nguyệt cao cấp giống siêu xe
@Composable
fun SpeedometerDial(
    speed: Int,
    modifier: Modifier = Modifier
) {
    val dialColor = Color(0xFF1E2135)
    val maxSpeed = 160f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerOffset = Offset(w / 2f, h / 2f + 20f)
        val radius = w / 2.2f
        val strokeWidth = 10.dp.toPx()

        // Vẽ cung tròn mặt số chính (từ góc 140 độ đến 400 độ)
        drawArc(
            color = dialColor,
            startAngle = 140f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Vẽ cung tròn tốc độ hiện tại phát sáng neon
        val targetSweep = (speed.coerceAtMost(maxSpeed.toInt()) / maxSpeed) * 260f
        if (targetSweep > 0) {
            drawArc(
                brush = Brush.horizontalGradient(
                    colors = listOf(CarAccent, CarPrimary)
                ),
                startAngle = 140f,
                sweepAngle = targetSweep,
                useCenter = false,
                topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth + 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Vẽ các vạch chia tốc độ (Tick marks)
        val ticksCount = 9
        for (i in 0 until ticksCount) {
            val angleDegree = 140f + (i * (260f / (ticksCount - 1)))
            val angleRad = Math.toRadians(angleDegree.toDouble())
            
            // Điểm bắt đầu vạch chia
            val startRadius = radius - strokeWidth - 4.dp.toPx()
            val endRadius = startRadius - 10.dp.toPx()
            
            val startX = centerOffset.x + (startRadius * cos(angleRad)).toFloat()
            val startY = centerOffset.y + (startRadius * sin(angleRad)).toFloat()
            val endX = centerOffset.x + (endRadius * cos(angleRad)).toFloat()
            val endY = centerOffset.y + (endRadius * sin(angleRad)).toFloat()

            drawLine(
                color = if (angleDegree <= 140f + targetSweep) CarPrimary else CarTextSecondary.copy(alpha = 0.4f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}
