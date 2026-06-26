package com.incar.commerce.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.incar.commerce.ui.theme.CarBackground
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSecondary
import com.incar.commerce.ui.theme.CarSurface
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary
import com.incar.commerce.viewmodel.CarViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun TopStatusPanel(
    carViewModel: CarViewModel,
    modifier: Modifier = Modifier
) {
    val fuelLevel by carViewModel.fuelLevel.collectAsState()
    val batteryLevel by carViewModel.batteryLevel.collectAsState()
    val speed by carViewModel.speed.collectAsState()
    val location by carViewModel.carLocation.collectAsState()
    val isCharging by carViewModel.isCharging.collectAsState()
    val isRefueling by carViewModel.isRefueling.collectAsState()

    var currentTime by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        while (true) {
            currentTime = sdf.format(Date())
            delay(1000)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(55.dp)
            .background(CarBackground)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Bên trái: Vị trí và thời gian
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "📍 $location",
                color = CarTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(24.dp))
            Text(
                text = "🕒 $currentTime",
                color = CarTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Ở giữa: Tốc độ xe giả lập
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$speed",
                color = if (speed > 0) CarPrimary else CarTextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "km/h",
                color = CarTextSecondary,
                fontSize = 12.sp
            )
        }

        // Bên phải: Nhiên liệu (Xăng & Điện)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // EV Battery
            Text(
                text = if (isCharging) "⚡ 🔋 $batteryLevel%" else "🔋 $batteryLevel%",
                color = if (batteryLevel < 25) Color.Red else CarSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(16.dp))
            // Gasoline Fuel
            Text(
                text = if (isRefueling) "⛽ 💧 $fuelLevel%" else "⛽ $fuelLevel%",
                color = if (fuelLevel < 20) Color.Red else Color(0xFFFFB300),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(20.dp))
            // Temp
            Text(
                text = "☀️ 32°C",
                color = CarTextPrimary,
                fontSize = 14.sp
            )
        }
    }
}
