package com.incar.commerce.model

// Loại trạm: Xăng hoặc Điện
enum class StationType {
    FUEL, EV
}

// Đối tượng trạm xăng/trạm sạc
data class Station(
    val id: String,
    val name: String,
    val type: StationType,
    val address: String,
    val distanceKm: Double,
    val priceDescription: String,
    val latitude: Double,
    val longitude: Double,
    val isAvailable: Boolean = true
)

// Đối tượng vòi bơm xăng
data class FuelPump(
    val id: String,
    val pumpNumber: String,
    val fuelTypes: List<String>, // RON 95-V, RON 95-III, E5 RON 92
    val pricePerLiter: Int // VNĐ
)

// Đối tượng trụ sạc EV
data class ChargingPlug(
    val id: String,
    val plugNumber: String,
    val connectorType: String, // CCS2 (DC), Type 2 (AC)
    val maxPowerKw: Int, // 60kW, 150kW, 250kW, 11kW
    val pricePerKwh: Int, // VNĐ
    val status: PlugStatus
)

enum class PlugStatus {
    AVAILABLE, BUSY, OFFLINE
}

// Đối tượng Bãi đỗ xe
data class ParkingLot(
    val id: String,
    val name: String,
    val address: String,
    val pricePerHour: Int,
    val availableSlots: Int,
    val totalSlots: Int,
    val distanceKm: Double
)

// Đối tượng Đồ ăn / Thức uống (Drive-Thru)
data class FoodItem(
    val id: String,
    val name: String,
    val price: Int,
    val category: String,
    val description: String
)

data class CartItem(
    val foodItem: FoodItem,
    val quantity: Int
)
