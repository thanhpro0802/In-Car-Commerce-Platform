package com.incar.commerce.ui.screens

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
import androidx.compose.ui.graphics.Color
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

@Composable
fun ParkingScreen(
    commerceViewModel: CommerceViewModel,
    onSuccess: () -> Unit
) {
    val selectedParking by commerceViewModel.selectedParking.collectAsState()
    val parkingHours by commerceViewModel.parkingHours.collectAsState()
    val paymentMethod by commerceViewModel.paymentMethod.collectAsState()
    val checkoutState by commerceViewModel.checkoutState.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cột trái: Danh sách bãi đỗ xe
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Bãi Đỗ Xe Tiêu Biểu",
                color = CarTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(MockApiService.parkingLots) { lot ->
                    val isSelected = selectedParking?.id == lot.id
                    val isFull = lot.availableSlots == 0
                    
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) CarAccent.copy(alpha = 0.15f) else CarSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isFull) { commerceViewModel.selectParking(lot) }
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CarAccent else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🅿️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lot.name,
                                    color = CarTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${lot.distanceKm} km • ${lot.address}",
                                    color = CarTextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Đơn giá: %,dđ/giờ".format(lot.pricePerHour),
                                    color = CarPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isFull) "HẾT CHỖ 🔴" else "${lot.availableSlots}/${lot.totalSlots} Trống",
                                    color = if (isFull) Color.Red else CarSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cột phải: Cấu hình đặt chỗ đỗ xe & thanh toán
        Column(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(CarSurface)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (selectedParking == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "👈 Mời chọn một bãi đỗ xe trống bên danh sách", color = CarTextSecondary, fontSize = 16.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(
                        text = selectedParking!!.name,
                        color = CarAccent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Vị trí: ${selectedParking!!.address}",
                        color = CarTextSecondary,
                        fontSize = 12.sp
                    )

                    // 1. Chọn thời gian đỗ xe
                    Column {
                        Text(text = "1. CHỌN THỜI GIAN GỬI XE (GIỜ)", color = CarTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(1, 2, 4, 8).forEach { hrs ->
                                val isHrsSelected = parkingHours == hrs
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(45.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isHrsSelected) CarPrimary else CarBackground)
                                        .clickable { commerceViewModel.setParkingHours(hrs) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$hrs giờ",
                                        color = if (isHrsSelected) Color.Black else CarTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    // 2. Chọn phương thức thanh toán
                    Column {
                        Text(text = "2. PHƯƠNG THỨC THANH TOÁN", color = CarTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                PaymentMethod.VIETQR to "VietQR 🏦",
                                PaymentMethod.MOMO to "MoMo 🔴",
                                PaymentMethod.AUTO_PAY to "1 chạm (Auto) ⚡"
                            ).forEach { (method, label) ->
                                val isMethodSelected = paymentMethod == method
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(45.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isMethodSelected) CarAccent.copy(alpha = 0.3f) else CarBackground)
                                        .border(1.dp, if (isMethodSelected) CarAccent else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { commerceViewModel.setPaymentMethod(method) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = CarTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Tổng cộng hóa đơn
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CarBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "TỔNG TIỀN GỬI XE:", color = CarTextSecondary, fontSize = 14.sp)
                            Text(
                                text = "%,dđ".format(commerceViewModel.getParkingTotal()),
                                color = CarSecondary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Nút Xác nhận và Đặt bãi đỗ
                Button(
                    onClick = {
                        commerceViewModel.checkoutSimpleService(commerceViewModel.getParkingTotal(), onSuccess)
                    },
                    enabled = checkoutState == CheckoutState.IDLE,
                    colors = ButtonDefaults.buttonColors(containerColor = CarPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(55.dp)
                ) {
                    Text(
                        text = "ĐẶT CHỖ & THANH TOÁN NGAY",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
