package com.incar.commerce.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

class CarViewModel : ViewModel() {

    // Trạng thái giả lập của xe
    private val _fuelLevel = MutableStateFlow(18) // % xăng còn lại
    val fuelLevel: StateFlow<Int> = _fuelLevel.asStateFlow()

    private val _batteryLevel = MutableStateFlow(24) // % pin xe điện còn lại
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _speed = MutableStateFlow(0) // km/h
    val speed: StateFlow<Int> = _speed.asStateFlow()

    private val _carLocation = MutableStateFlow("Quận 1, TP. Hồ Chí Minh")
    val carLocation: StateFlow<String> = _carLocation.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _isRefueling = MutableStateFlow(false)
    val isRefueling: StateFlow<Boolean> = _isRefueling.asStateFlow()

    // Tọa độ GPS & Góc hướng của xe phục vụ định vị hành trình
    private val _latitude = MutableStateFlow(10.7769)
    val latitude: StateFlow<Double> = _latitude.asStateFlow()

    private val _longitude = MutableStateFlow(106.7009)
    val longitude: StateFlow<Double> = _longitude.asStateFlow()

    private val _bearing = MutableStateFlow(0.0)
    val bearing: StateFlow<Double> = _bearing.asStateFlow()

    private val _isNavigating = MutableStateFlow(false)
    val isNavigating: StateFlow<Boolean> = _isNavigating.asStateFlow()

    private val _routePoints = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val routePoints: StateFlow<List<Pair<Double, Double>>> = _routePoints.asStateFlow()

    // Trạng thái lấy GPS: IDLE | LOADING | SUCCESS | ERROR
    enum class LocationFetchState { IDLE, LOADING, SUCCESS, ERROR }
    private val _locationFetchState = MutableStateFlow(LocationFetchState.IDLE)
    val locationFetchState: StateFlow<LocationFetchState> = _locationFetchState.asStateFlow()

    private var simulationJob: Job? = null
    private var navigationJob: Job? = null

    init {
        // Khởi động luồng giả lập thay đổi tốc độ ngẫu nhiên khi xe đang đỗ (0 km/h)
        // và thỉnh thoảng đổi địa điểm để bản đồ động đậy
        viewModelScope.launch {
            while (true) {
                delay(8000)
                if (!_isCharging.value && !_isRefueling.value && !_isNavigating.value) {
                    // Mô phỏng xe di chuyển nhẹ khi đỗ
                    _speed.value = (3..8).random()
                    delay(1500)
                    _speed.value = 0
                }
            }
        }
    }

    // Lấy vị trí GPS thật bằng FusedLocationProviderClient
    // (giống project Places, hỗ trợ mock location của Android Studio emulator)
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(context: Context) {
        if (_locationFetchState.value == LocationFetchState.LOADING) return
        _locationFetchState.value = LocationFetchState.LOADING
        android.util.Log.d("GPS_TRACKING", "Bắt đầu fetchCurrentLocation (Bỏ qua lastLocation, lấy trực tiếp)")

        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            // Luôn lấy vị trí mới trực tiếp từ Emulator thay vì đọc cache cũ
            requestFreshLocation(context, fusedClient)
        } catch (se: SecurityException) {
            android.util.Log.e("GPS_TRACKING", "Lỗi bảo mật (Thiếu quyền truy cập vị trí): ${se.message}", se)
            _locationFetchState.value = LocationFetchState.ERROR
            viewModelScope.launch {
                delay(3000)
                _locationFetchState.value = LocationFetchState.IDLE
            }
        } catch (e: Exception) {
            android.util.Log.e("GPS_TRACKING", "Lỗi không xác định: ${e.message}", e)
            _locationFetchState.value = LocationFetchState.ERROR
            viewModelScope.launch {
                delay(3000)
                _locationFetchState.value = LocationFetchState.IDLE
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestFreshLocation(
        context: Context,
        fusedClient: com.google.android.gms.location.FusedLocationProviderClient
    ) {
        android.util.Log.d("GPS_TRACKING", "Bắt đầu requestFreshLocation")
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000L  // cập nhật mỗi 2 giây
        ).apply {
            setMinUpdateIntervalMillis(1000L)
            setMaxUpdates(1)  // chỉ lấy 1 lần rồi dừng
        }.build()

        var received = false
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                android.util.Log.d("GPS_TRACKING", "Nhận được vị trí mới từ LocationCallback: ${loc.latitude}, ${loc.longitude}")
                if (!received) {
                    received = true
                    _latitude.value  = loc.latitude
                    _longitude.value = loc.longitude
                    _carLocation.value = "GPS: %.5f, %.5f".format(loc.latitude, loc.longitude)
                    _locationFetchState.value = LocationFetchState.SUCCESS
                    fusedClient.removeLocationUpdates(this)
                    viewModelScope.launch {
                        delay(3000)
                        _locationFetchState.value = LocationFetchState.IDLE
                    }
                }
            }
        }

        try {
            fusedClient.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()  // đúng Looper, tránh crash
            )
        } catch (se: SecurityException) {
            android.util.Log.e("GPS_TRACKING", "Lỗi bảo mật trong requestFreshLocation: ${se.message}", se)
            _locationFetchState.value = LocationFetchState.ERROR
            return
        }

        // Timeout 6 giây nếu vẫn không nhận được
        viewModelScope.launch {
            delay(6000)
            if (!received) {
                android.util.Log.w("GPS_TRACKING", "Hết thời gian chờ (Timeout) lấy vị trí GPS tươi")
                fusedClient.removeLocationUpdates(callback)
                _locationFetchState.value = LocationFetchState.ERROR
                delay(3000)
                _locationFetchState.value = LocationFetchState.IDLE
            }
        }
    }

    // Tính toán góc hướng giữa hai tọa độ (Bearing)
    private fun calculateBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val y = Math.sin(dLon) * Math.cos(rLat2)
        val x = Math.cos(rLat1) * Math.sin(rLat2) - Math.sin(rLat1) * Math.cos(rLat2) * Math.cos(dLon)
        val azimut = Math.atan2(y, x)
        return (Math.toDegrees(azimut) + 360) % 360
    }

    // Bắt đầu giả lập hành trình di chuyển GPS thực tế (Lộ trình vòng tròn Quận 1)
    fun startNavigation() {
        if (_isNavigating.value) return
        stopSimulation() // Dừng sạc/đổ xăng nếu đang chạy
        _isNavigating.value = true
        
        val route = listOf(
            Pair(10.7756, 106.7025), // Nguyễn Huệ
            Pair(10.7766, 106.7018), // Góc Nguyễn Huệ - Lê Lợi
            Pair(10.7774, 106.7010), // Góc Lê Lợi - Pasteur
            Pair(10.7765, 106.7001), // Lê Lợi (trước Saigon Centre)
            Pair(10.7757, 106.6993), // Lê Lợi - Nam Kỳ Khởi Nghĩa
            Pair(10.7748, 106.6983), // Vòng xoay Bến Thành
            Pair(10.7738, 106.6974), // Hàm Nghi
            Pair(10.7745, 106.6961), // Huỳnh Thúc Kháng
            Pair(10.7755, 106.6970), // Pasteur
            Pair(10.7764, 106.6980), // Nam Kỳ Khởi Nghĩa
            Pair(10.7772, 106.6989), // Gần Lê Lợi
            Pair(10.7780, 106.7000), // Quay lại Pasteur / Lê Lợi
            Pair(10.7756, 106.7025)  // Khép kín vòng
        )
        _routePoints.value = route
        
        navigationJob = viewModelScope.launch {
            var index = 0
            while (isActive) {
                val currentPoint = route[index]
                val nextPoint = route[(index + 1) % route.size]
                
                // Tính toán góc hướng xe chạy để xoay camera bản đồ
                val heading = calculateBearing(currentPoint.first, currentPoint.second, nextPoint.first, nextPoint.second)
                _bearing.value = heading
                
                // Cập nhật tốc độ xe di chuyển (ví dụ 40 - 55 km/h)
                _speed.value = (40..55).random()
                _carLocation.value = when(index) {
                    0, 1 -> "Đường Nguyễn Huệ, Quận 1"
                    2, 3, 4 -> "Đường Lê Lợi, Quận 1"
                    5 -> "Vòng xoay Bến Thành, Quận 1"
                    6 -> "Đường Hàm Nghi, Quận 1"
                    else -> "Đường Huỳnh Thúc Kháng, Quận 1"
                }

                // Chia nhỏ chặng đi thành 20 bước để xe di chuyển mượt mà (Interpolation)
                val steps = 20
                for (step in 0..steps) {
                    if (!isActive) break
                    val alpha = step.toDouble() / steps
                    _latitude.value = currentPoint.first + alpha * (nextPoint.first - currentPoint.first)
                    _longitude.value = currentPoint.second + alpha * (nextPoint.second - currentPoint.second)
                    delay(100) // 100ms mỗi bước -> tổng cộng 2 giây cho mỗi chặng
                }
                index = (index + 1) % route.size
            }
            _speed.value = 0
            _carLocation.value = "Quận 1, TP. Hồ Chí Minh"
        }
    }

    // Bắt đầu dẫn đường đến một trạm cụ thể (Tạo lộ trình có khúc cua thực tế)
    fun startNavigationTo(targetLat: Double, targetLon: Double) {
        if (_isNavigating.value) {
            stopNavigation()
        }
        stopSimulation()
        _isNavigating.value = true

        val startLat = _latitude.value
        val startLon = _longitude.value

        // Tạo lộ trình với các khúc cua thực tế bám theo đường phố Quận 1
        val route = mutableListOf<Pair<Double, Double>>()
        route.add(Pair(startLat, startLon))

        // So khớp tọa độ trạm để sinh lộ trình bám đường cực kỳ chuẩn xác
        if (Math.abs(targetLat - 10.7785) < 0.001) {
            // Petrolimex Lê Thánh Tôn: Lê Lợi -> Nguyễn Huệ -> Lê Thánh Tôn
            route.add(Pair(10.7766, 106.7018)) // Góc Lê Lợi - Nguyễn Huệ
            route.add(Pair(10.7785, 106.7020)) // Góc Nguyễn Huệ - Lê Thánh Tôn
        } else if (Math.abs(targetLat - 10.7798) < 0.001) {
            // PVOil Nguyễn Du: Lê Lợi -> Pasteur -> Nguyễn Du
            route.add(Pair(10.7774, 106.7010)) // Góc Lê Lợi - Pasteur
            route.add(Pair(10.7798, 106.6990)) // Góc Pasteur - Nguyễn Du
        } else if (Math.abs(targetLat - 10.7983) < 0.001) {
            // Petrolimex Hàng Xanh: Lê Lợi -> Nguyễn Huệ -> Tôn Đức Thắng -> Nguyễn Hữu Cảnh -> Điện Biên Phủ
            route.add(Pair(10.7766, 106.7018))
            route.add(Pair(10.7725, 106.7065))
            route.add(Pair(10.7795, 106.7095))
            route.add(Pair(10.7983, 106.7042))
        } else if (Math.abs(targetLat - 10.7948) < 0.001) {
            // VinFast Landmark 81: Lê Lợi -> Nguyễn Huệ -> Tôn Đức Thắng -> Nguyễn Hữu Cảnh -> Landmark 81
            route.add(Pair(10.7766, 106.7018))
            route.add(Pair(10.7725, 106.7065))
            route.add(Pair(10.7795, 106.7095))
            route.add(Pair(10.7948, 106.7218))
        } else if (Math.abs(targetLat - 10.8016) < 0.001) {
            // EBoost Vista: Tôn Đức Thắng -> Nguyễn Hữu Cảnh -> Cầu Sài Gòn -> Vista
            route.add(Pair(10.7725, 106.7065))
            route.add(Pair(10.7795, 106.7095))
            route.add(Pair(10.7948, 106.7218))
            route.add(Pair(10.8016, 106.7514))
        } else if (Math.abs(targetLat - 10.7745) < 0.001) {
            // VinFast Saigon Centre: Đi dọc Lê Lợi đến Pasteur / Saigon Centre
            route.add(Pair(10.7745, 106.7010))
        } else {
            // Lộ trình chung rẽ ngã tư
            val p1 = Pair(startLat + (targetLat - startLat) * 0.3, startLon)
            val p2 = Pair(startLat + (targetLat - startLat) * 0.3, startLon + (targetLon - startLon) * 0.7)
            val p3 = Pair(targetLat, startLon + (targetLon - startLon) * 0.7)
            route.add(p1)
            route.add(p2)
            route.add(p3)
            route.add(Pair(targetLat, targetLon))
        }

        _routePoints.value = route

        navigationJob = viewModelScope.launch {
            var index = 0
            while (isActive && index < route.size - 1) {
                val currentPoint = route[index]
                val nextPoint = route[index + 1]

                val heading = calculateBearing(currentPoint.first, currentPoint.second, nextPoint.first, nextPoint.second)
                _bearing.value = heading
                _speed.value = (35..50).random()
                _carLocation.value = "Đang đi tới điểm hẹn"

                val steps = 30
                for (step in 0..steps) {
                    if (!isActive) break
                    val alpha = step.toDouble() / steps
                    _latitude.value = currentPoint.first + alpha * (nextPoint.first - currentPoint.first)
                    _longitude.value = currentPoint.second + alpha * (nextPoint.second - currentPoint.second)
                    delay(100)
                }
                index++
            }

            // Đến nơi
            if (isActive) {
                _latitude.value = targetLat
                _longitude.value = targetLon
                _speed.value = 0
                _isNavigating.value = false
                _routePoints.value = emptyList()
                _carLocation.value = "Đã đến điểm hẹn"
            }
        }
    }

    fun stopNavigation() {
        _isNavigating.value = false
        navigationJob?.cancel()
        _speed.value = 0
        _routePoints.value = emptyList()
    }

    // Bắt đầu giả lập sạc pin
    fun startCharging() {
        stopNavigation() // Tự động dừng xe khi sạc pin
        _isCharging.value = true
        _speed.value = 0
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (_batteryLevel.value < 100) {
                delay(300) // Tăng nhanh để demo (300ms lên 1%)
                _batteryLevel.value += 1
            }
            _isCharging.value = false
        }
    }

    // Bắt đầu giả lập bơm xăng
    fun startRefueling() {
        stopNavigation() // Tự động dừng xe khi nạp xăng
        _isRefueling.value = true
        _speed.value = 0
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (_fuelLevel.value < 100) {
                delay(200) // Bơm xăng nhanh (200ms lên 1%)
                _fuelLevel.value += 1
            }
            _isRefueling.value = false
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        _isCharging.value = false
        _isRefueling.value = false
        stopNavigation()
    }

    fun consumeResources(isEv: Boolean) {
        if (isEv) {
            _batteryLevel.value = 15 // Đặt lại mức pin thấp để sạc tiếp
        } else {
            _fuelLevel.value = 10 // Đặt lại mức xăng thấp để đổ tiếp
        }
    }
}
