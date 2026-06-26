package com.incar.commerce.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.incar.commerce.api.MockApiService
import com.incar.commerce.model.CartItem
import com.incar.commerce.model.ChargingPlug
import com.incar.commerce.model.FoodItem
import com.incar.commerce.model.FuelPump
import com.incar.commerce.model.ParkingLot
import com.incar.commerce.model.Station
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class PaymentMethod {
    VIETQR, MOMO, AUTO_PAY
}

enum class CheckoutState {
    IDLE,
    PROCESSING,
    SCAN_QR,
    REFUELING_OR_CHARGING, // Trạng thái đang bơm xăng/sạc điện sau khi thanh toán
    COMPLETED
}

class CommerceViewModel : ViewModel() {

    // Trạm xăng hoặc sạc đang được chọn
    private val _selectedStation = MutableStateFlow<Station?>(null)
    val selectedStation: StateFlow<Station?> = _selectedStation.asStateFlow()

    // Vòi bơm được chọn (Cho Xăng)
    private val _selectedPump = MutableStateFlow<FuelPump?>(null)
    val selectedPump: StateFlow<FuelPump?> = _selectedPump.asStateFlow()

    // Trụ sạc được chọn (Cho EV)
    private val _selectedPlug = MutableStateFlow<ChargingPlug?>(null)
    val selectedPlug: StateFlow<ChargingPlug?> = _selectedPlug.asStateFlow()

    // Loại xăng được chọn
    private val _selectedFuelType = MutableStateFlow("")
    val selectedFuelType: StateFlow<String> = _selectedFuelType.asStateFlow()

    // Số tiền thanh toán được chọn (cho xăng/sạc)
    private val _selectedAmount = MutableStateFlow(100000) // mặc định 100,000 VNĐ
    val selectedAmount: StateFlow<Int> = _selectedAmount.asStateFlow()

    // Danh sách vòi bơm / trụ sạc của trạm đang chọn
    private val _pumps = MutableStateFlow<List<FuelPump>>(emptyList())
    val pumps: StateFlow<List<FuelPump>> = _pumps.asStateFlow()

    private val _plugs = MutableStateFlow<List<ChargingPlug>>(emptyList())
    val plugs: StateFlow<List<ChargingPlug>> = _plugs.asStateFlow()

    // Giỏ hàng đặt đồ ăn
    val cartItems = mutableStateListOf<CartItem>()

    // Bãi đỗ xe đang chọn
    private val _selectedParking = MutableStateFlow<ParkingLot?>(null)
    val selectedParking: StateFlow<ParkingLot?> = _selectedParking.asStateFlow()
    private val _parkingHours = MutableStateFlow(2) // mặc định 2 giờ
    val parkingHours: StateFlow<Int> = _parkingHours.asStateFlow()

    // Phương thức thanh toán
    private val _paymentMethod = MutableStateFlow(PaymentMethod.VIETQR)
    val paymentMethod: StateFlow<PaymentMethod> = _paymentMethod.asStateFlow()

    // Trạng thái đơn hàng
    private val _checkoutState = MutableStateFlow(CheckoutState.IDLE)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    // Link ảnh QR thanh toán
    private val _qrImageUrl = MutableStateFlow("")
    val qrImageUrl: StateFlow<String> = _qrImageUrl.asStateFlow()

    private var paymentStatusJob: Job? = null

    // Chọn trạm dịch vụ
    fun selectStation(station: Station?) {
        _selectedStation.value = station
        _selectedPump.value = null
        _selectedPlug.value = null
        if (station == null) {
            _pumps.value = emptyList()
            _plugs.value = emptyList()
            return
        }
        if (station.type == com.incar.commerce.model.StationType.FUEL) {
            _pumps.value = MockApiService.getPumpsForStation(station.id)
            _plugs.value = emptyList()
        } else {
            _plugs.value = MockApiService.getPlugsForStation(station.id)
            _pumps.value = emptyList()
        }
    }

    fun selectPump(pump: FuelPump) {
        _selectedPump.value = pump
        if (pump.fuelTypes.isNotEmpty()) {
            _selectedFuelType.value = pump.fuelTypes.first()
        }
    }

    fun selectPlug(plug: ChargingPlug) {
        _selectedPlug.value = plug
    }

    fun selectFuelType(type: String) {
        _selectedFuelType.value = type
    }

    fun setAmount(amount: Int) {
        _selectedAmount.value = amount
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
    }

    // Quản lý giỏ hàng đồ ăn
    fun addFoodToCart(foodItem: FoodItem) {
        val existing = cartItems.find { it.foodItem.id == foodItem.id }
        if (existing != null) {
            val index = cartItems.indexOf(existing)
            cartItems[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            cartItems.add(CartItem(foodItem, 1))
        }
    }

    fun removeFoodFromCart(foodItem: FoodItem) {
        val existing = cartItems.find { it.foodItem.id == foodItem.id }
        if (existing != null) {
            val index = cartItems.indexOf(existing)
            if (existing.quantity > 1) {
                cartItems[index] = existing.copy(quantity = existing.quantity - 1)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun getCartTotal(): Int {
        return cartItems.sumOf { it.foodItem.price * it.quantity }
    }

    // Quản lý đỗ xe
    fun selectParking(parking: ParkingLot) {
        _selectedParking.value = parking
    }

    fun setParkingHours(hours: Int) {
        _parkingHours.value = hours
    }

    fun getParkingTotal(): Int {
        val base = _selectedParking.value?.pricePerHour ?: 0
        return base * _parkingHours.value
    }

    // Bắt đầu thanh toán xăng / điện
    fun startPaymentFlow(type: String, amount: Int, onPaymentSuccess: () -> Unit) {
        _checkoutState.value = CheckoutState.PROCESSING
        _qrImageUrl.value = ""
        paymentStatusJob?.cancel()

        viewModelScope.launch {
            delay(1000) // Giả lập gọi API tạo đơn hàng

            if (_paymentMethod.value == PaymentMethod.AUTO_PAY) {
                // Luồng thanh toán 1 chạm tự động trừ tiền
                _checkoutState.value = CheckoutState.REFUELING_OR_CHARGING
                onPaymentSuccess()
            } else {
                // Luồng hiển thị mã QR (VietQR hoặc MoMo)
                val description = if (type == "FUEL") "Nap Xang Voi ${_selectedPump.value?.pumpNumber ?: "01"}"
                                 else "Sac Pin Tru ${_selectedPlug.value?.plugNumber ?: "01"}"
                
                if (_paymentMethod.value == PaymentMethod.VIETQR) {
                    _qrImageUrl.value = MockApiService.generateVietQrUrl(amount, description)
                } else {
                    // MoMo Sandbox QR code URL
                    // Dùng VietQR làm hình ảnh hiển thị sandbox hoặc link tĩnh momo
                    _qrImageUrl.value = "https://developers.momo.vn/v3/assets/images/payment-flow-5be54546487e416a5039239857947116.png"
                }
                
                _checkoutState.value = CheckoutState.SCAN_QR
                
                // Giả lập tự động nhận diện thanh toán thành công sau 6 giây
                // (Trong thực tế sẽ nhận qua Webhook/IPN API hoặc polling)
                paymentStatusJob = launch {
                    delay(7000)
                    simulatePaymentSuccess(onPaymentSuccess)
                }
            }
        }
    }

    // Thanh toán đỗ xe hoặc đồ ăn
    fun checkoutSimpleService(amount: Int, onComplete: () -> Unit) {
        _checkoutState.value = CheckoutState.PROCESSING
        viewModelScope.launch {
            delay(1000)
            if (_paymentMethod.value == PaymentMethod.AUTO_PAY) {
                _checkoutState.value = CheckoutState.COMPLETED
                onComplete()
            } else {
                _qrImageUrl.value = MockApiService.generateVietQrUrl(amount, "Thanh Toan Dich Vu Xe")
                _checkoutState.value = CheckoutState.SCAN_QR
                delay(6000)
                _checkoutState.value = CheckoutState.COMPLETED
                onComplete()
            }
        }
    }

    fun simulatePaymentSuccess(onPaymentSuccess: () -> Unit) {
        paymentStatusJob?.cancel()
        _checkoutState.value = CheckoutState.REFUELING_OR_CHARGING
        onPaymentSuccess()
    }

    fun resetCheckout() {
        paymentStatusJob?.cancel()
        _checkoutState.value = CheckoutState.IDLE
        _qrImageUrl.value = ""
    }

    fun completeTransaction() {
        _checkoutState.value = CheckoutState.COMPLETED
    }
}
