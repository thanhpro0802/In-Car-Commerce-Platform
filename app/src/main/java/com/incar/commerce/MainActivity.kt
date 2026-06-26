package com.incar.commerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.incar.commerce.ui.components.LeftNavigationRail
import com.incar.commerce.ui.components.TopStatusPanel
import com.incar.commerce.ui.screens.ChargingScreen
import com.incar.commerce.ui.screens.DashboardScreen
import com.incar.commerce.ui.screens.FoodScreen
import com.incar.commerce.ui.screens.FuelScreen
import com.incar.commerce.ui.screens.ParkingScreen
import com.incar.commerce.ui.screens.PaymentQrDialog
import com.incar.commerce.ui.screens.SettingsScreen
import com.incar.commerce.ui.theme.CarBackground
import com.incar.commerce.ui.theme.CarCommerceTheme
import org.maplibre.android.MapLibre
import com.incar.commerce.viewmodel.CarViewModel
import com.incar.commerce.viewmodel.CommerceViewModel

class MainActivity : ComponentActivity() {
    private var tileServer: com.incar.commerce.api.LocalTileServer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Khởi tạo thư viện bản đồ MapLibre
        MapLibre.getInstance(this)
        
        // Khởi động máy chủ bản đồ offline cục bộ
        tileServer = com.incar.commerce.api.LocalTileServer(this)
        tileServer?.startServer()

        setContent {
            CarCommerceTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CarBackground
                ) {
                    CarCommerceInfotainmentCockpit()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Dừng máy chủ bản đồ khi tắt app
        tileServer?.stopServer()
    }
}

@Composable
fun CarCommerceInfotainmentCockpit() {
    // Khởi tạo các ViewModels chính
    val carViewModel: CarViewModel = viewModel()
    val commerceViewModel: CommerceViewModel = viewModel()

    // Quản lý việc chuyển màn hình bằng state đơn giản, ổn định tuyệt đối
    var currentRoute by remember { mutableStateOf("dashboard") }

    // Dialog thanh toán hiển thị tự động dựa trên trạng thái đơn hàng của CommerceViewModel
    val checkoutState by commerceViewModel.checkoutState.collectAsState()

    if (checkoutState == com.incar.commerce.viewmodel.CheckoutState.SCAN_QR || 
        checkoutState == com.incar.commerce.viewmodel.CheckoutState.PROCESSING) {
        
        PaymentQrDialog(
            commerceViewModel = commerceViewModel,
            onDismissRequest = {
                commerceViewModel.resetCheckout()
            },
            onSimulateSuccess = {
                // Khi thanh toán thành công:
                // Nếu đang sạc pin -> kích hoạt sạc pin giả lập trên CarViewModel
                if (commerceViewModel.selectedPlug.value != null) {
                    carViewModel.startCharging()
                }
                // Nếu đang đổ xăng -> kích hoạt đổ xăng giả lập trên CarViewModel
                else if (commerceViewModel.selectedPump.value != null) {
                    carViewModel.startRefueling()
                }
            }
        )
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // 1. Sidebar điều hướng bên trái cố định
        LeftNavigationRail(
            currentRoute = currentRoute,
            onNavigate = { route ->
                currentRoute = route
                // Reset đơn hàng cũ khi chuyển màn hình
                commerceViewModel.resetCheckout()
                commerceViewModel.selectStation(null)
            }
        )

        // 2. Nội dung hiển thị chính (Bao gồm thanh Topbar và Màn hình chi tiết)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            // Thanh trạng thái xe phía trên cùng
            TopStatusPanel(carViewModel = carViewModel)

            // Khu vực chuyển màn hình chính
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (currentRoute) {
                    "dashboard" -> {
                        DashboardScreen(
                            carViewModel = carViewModel,
                            onNavigateToFuel = { currentRoute = "fuel" },
                            onNavigateToEv = { currentRoute = "ev" },
                            onNavigateToParking = { currentRoute = "parking" },
                            onNavigateToFood = { currentRoute = "food" }
                        )
                    }
                    "fuel" -> {
                        FuelScreen(
                            commerceViewModel = commerceViewModel,
                            carViewModel = carViewModel,
                            onStartRefuel = {
                                // callback kích hoạt khi dùng Auto-pay thanh toán xăng
                                carViewModel.startRefueling()
                            }
                        )
                    }
                    "ev" -> {
                        ChargingScreen(
                            commerceViewModel = commerceViewModel,
                            carViewModel = carViewModel,
                            onStartCharging = {
                                // callback kích hoạt khi dùng Auto-pay thanh toán điện
                                carViewModel.startCharging()
                            }
                        )
                    }
                    "parking" -> {
                        ParkingScreen(
                            commerceViewModel = commerceViewModel,
                            onSuccess = {
                                // Giao dịch đỗ xe thành công
                            }
                        )
                    }
                    "food" -> {
                        FoodScreen(
                            commerceViewModel = commerceViewModel,
                            onSuccess = {
                                // Giao dịch gọi món thành công -> xóa giỏ hàng
                                commerceViewModel.clearCart()
                            }
                        )
                    }
                    "settings" -> {
                        SettingsScreen(
                            carViewModel = carViewModel
                        )
                    }
                }
            }
        }
    }
}
