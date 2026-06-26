package com.incar.commerce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import com.incar.commerce.viewmodel.CommerceViewModel

@Composable
fun SettingsScreen(
    carViewModel: CarViewModel
) {
    val fuelLevel by carViewModel.fuelLevel.collectAsState()
    val batteryLevel by carViewModel.batteryLevel.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "⚙️ BẢNG ĐIỀU KHIỂN GIẢ LẬP XE (DEMO SYSTEM)",
            color = CarPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Sử dụng bảng này để thay đổi trạng thái xe nhằm dễ dàng trình chiếu và kiểm thử các tính năng cảnh báo tự động của ứng dụng.",
            color = CarTextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cấu hình Điện EV
            Card(
                colors = CardDefaults.cardColors(containerColor = CarSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "⚡ ĐIỀU CHỈNH PIN XE (EV)", color = CarSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Mức pin hiện tại: $batteryLevel%", color = CarTextPrimary, fontSize = 14.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { carViewModel.consumeResources(isEv = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF3D00)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Rút Pin Cực Thấp (15%)", color = Color(0xFFFF3D00), fontSize = 13.sp)
                        }

                        Text(
                            text = "-> Mức pin < 25% sẽ kích hoạt thẻ cảnh báo đỏ đề xuất tìm trạm sạc trên Trang chủ (Cockpit).",
                            color = CarTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Cấu hình Xăng dầu
            Card(
                colors = CardDefaults.cardColors(containerColor = CarSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "⛽ ĐIỀU CHỈNH XĂNG DẦU (GAS)", color = Color(0xFFFFB300), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Mức xăng hiện tại: $fuelLevel%", color = CarTextPrimary, fontSize = 14.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { carViewModel.consumeResources(isEv = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFB300)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Rút Xăng Thấp (10%)", color = Color(0xFFFFB300), fontSize = 13.sp)
                        }

                        Text(
                            text = "-> Mức xăng < 20% sẽ kích hoạt cảnh báo màu cam đề xuất tìm vòi bơm xăng trên Trang chủ (Cockpit).",
                            color = CarTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
