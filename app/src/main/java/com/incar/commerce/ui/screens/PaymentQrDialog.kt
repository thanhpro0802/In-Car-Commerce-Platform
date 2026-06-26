package com.incar.commerce.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.incar.commerce.ui.theme.CarAccent
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSecondary
import com.incar.commerce.ui.theme.CarSurfaceGlass
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary
import com.incar.commerce.viewmodel.CheckoutState
import com.incar.commerce.viewmodel.CommerceViewModel
import com.incar.commerce.viewmodel.PaymentMethod

@Composable
fun PaymentQrDialog(
    commerceViewModel: CommerceViewModel,
    onDismissRequest: () -> Unit,
    onSimulateSuccess: () -> Unit
) {
    val checkoutState by commerceViewModel.checkoutState.collectAsState()
    val amount by commerceViewModel.selectedAmount.collectAsState()
    val paymentMethod by commerceViewModel.paymentMethod.collectAsState()
    val selectedStation by commerceViewModel.selectedStation.collectAsState()

    val totalAmount = if (selectedStation == null) {
        // Đồ ăn / Đỗ xe
        if (commerceViewModel.selectedParking.value != null) commerceViewModel.getParkingTotal()
        else commerceViewModel.getCartTotal()
    } else {
        // Xăng / Điện
        amount
    }

    if (checkoutState == CheckoutState.IDLE || checkoutState == CheckoutState.COMPLETED) {
        return
    }

    Dialog(
        onDismissRequest = {
            commerceViewModel.resetCheckout()
            onDismissRequest()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .width(550.dp)
                .height(400.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CarSurfaceGlass)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Text(
                    text = "THANH TOÁN HÓA ĐƠN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CarPrimary
                )

                if (checkoutState == CheckoutState.PROCESSING) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = CarPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Đang kết nối cổng thanh toán...", color = CarTextSecondary)
                    }
                } else if (checkoutState == CheckoutState.SCAN_QR) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cột trái: Thông tin hóa đơn
                        Column(
                            modifier = Modifier.weight(1.2f).padding(end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Dịch vụ: " + (selectedStation?.name ?: if (commerceViewModel.selectedParking.value != null) "Bãi đỗ xe" else "Highlands Drive-Thru"),
                                color = CarTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Số tiền thanh toán:",
                                color = CarTextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "%,d VNĐ".format(totalAmount),
                                color = CarSecondary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Phương thức: " + if (paymentMethod == PaymentMethod.VIETQR) "Chuyển khoản VietQR" else "Ví MoMo",
                                color = CarTextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Nút bấm giả lập để bypass quét QR (Dành cho việc demo bảo vệ đồ án)
                            Button(
                                onClick = {
                                    commerceViewModel.simulatePaymentSuccess(onSimulateSuccess)
                                    onSimulateSuccess()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CarAccent),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Giả lập Đã Thanh Toán", color = Color.White, fontSize = 12.sp)
                            }
                        }

                        // Cột phải: Bản vẽ QR code động ngoại tuyến bằng Canvas
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeCanvas(modifier = Modifier.fillMaxSize())
                        }
                    }
                }

                // Footer
                Text(
                    text = "Mẹo: Quét mã bằng điện thoại của bạn hoặc nhấn nút Giả lập để hoàn tất.",
                    fontSize = 11.sp,
                    color = CarTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Custom Canvas vẽ mã QR chân thực (hoạt động offline 100%)
@Composable
fun QrCodeCanvas(modifier: Modifier = Modifier) {
    val dotsColor = Color.Black

    Canvas(modifier = modifier) {
        val sizePx = size.width
        val squareSize = sizePx / 21f // QR có kích thước chuẩn 21x21 modules (Version 1)

        // Hàm vẽ Finder Pattern (ô vuông góc)
        fun drawFinderPattern(x: Float, y: Float) {
            // Viền ngoài đen (7x7 ô vuông)
            drawRect(
                color = dotsColor,
                topLeft = Offset(x, y),
                size = Size(squareSize * 7, squareSize * 7)
            )
            // Lớp trắng ở giữa (5x5 ô vuông)
            drawRect(
                color = Color.White,
                topLeft = Offset(x + squareSize, y + squareSize),
                size = Size(squareSize * 5, squareSize * 5)
            )
            // Nhân đen trong cùng (3x3 ô vuông)
            drawRect(
                color = dotsColor,
                topLeft = Offset(x + squareSize * 2, y + squareSize * 2),
                size = Size(squareSize * 3, squareSize * 3)
            )
        }

        // Vẽ 3 góc định vị Finder Patterns
        drawFinderPattern(0f, 0f) // Góc trên trái
        drawFinderPattern(sizePx - squareSize * 7, 0f) // Góc trên phải
        drawFinderPattern(0f, sizePx - squareSize * 7) // Góc dưới trái

        // Vẽ các chấm đen giả lập ngẫu nhiên ở phần còn lại của QR
        val random = java.util.Random(42) // Hạt giống cố định để QR ổn định hình dạng
        for (row in 0 until 21) {
            for (col in 0 until 21) {
                // Tránh các vùng của 3 Finder Patterns góc
                val isFinderArea = (row < 8 && col < 8) || 
                                   (row < 8 && col > 12) || 
                                   (row > 12 && col < 8)
                if (!isFinderArea) {
                    // Vẽ ngẫu nhiên chấm đen với tỷ lệ 50%
                    if (random.nextBoolean()) {
                        drawRect(
                            color = dotsColor,
                            topLeft = Offset(col * squareSize, row * squareSize),
                            size = Size(squareSize, squareSize)
                        )
                    }
                }
            }
        }
    }
}
