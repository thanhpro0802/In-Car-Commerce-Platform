package com.incar.commerce.api

import com.incar.commerce.model.ChargingPlug
import com.incar.commerce.model.FoodItem
import com.incar.commerce.model.FuelPump
import com.incar.commerce.model.ParkingLot
import com.incar.commerce.model.PlugStatus
import com.incar.commerce.model.Station
import com.incar.commerce.model.StationType
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object MockApiService {

    // Danh sách cây xăng giả lập
    val fuelStations = listOf(
        Station("petro_01", "Petrolimex Lê Thánh Tôn", StationType.FUEL, "12 Lê Thánh Tôn, Bến Nghé, Quận 1, TP. HCM", 0.5, "RON 95-V: 23,500đ/L", 10.7785, 106.7020),
        Station("petro_02", "PVOil Nguyễn Du", StationType.FUEL, "45 Nguyễn Du, Bến Nghé, Quận 1, TP. HCM", 0.8, "RON 95-III: 22,900đ/L", 10.7798, 106.6990),
        Station("petro_03", "Petrolimex Hàng Xanh", StationType.FUEL, "178 Điện Biên Phủ, Phường 21, Bình Thạnh, TP. HCM", 2.2, "E5 RON 92: 21,400đ/L", 10.7983, 106.7042)
    )

    // Danh sách trạm sạc EV giả lập
    val evStations = listOf(
        Station("ev_vin_01", "VinFast Landmark 81 Charging Station", StationType.EV, "720A Điện Biên Phủ, Phường 22, Bình Thạnh, TP. HCM", 1.1, "DC Siêu nhanh: 3,858đ/kWh", 10.7948, 106.7218),
        Station("ev_eboost_01", "EBoost Trạm Sạc Vista", StationType.EV, "628C Xa lộ Hà Nội, An Phú, Quận 2, TP. HCM", 2.6, "AC Sạc thường: 4,200đ/kWh", 10.8016, 106.7514),
        Station("ev_vin_02", "VinFast Saigon Centre Charging Hub", StationType.EV, "65 Lê Lợi, Bến Nghé, Quận 1, TP. HCM", 0.2, "DC Nhanh 60kW: 3,858đ/kWh", 10.7745, 106.7010)
    )

    // Danh sách Bãi đỗ xe giả lập
    val parkingLots = listOf(
        ParkingLot("park_01", "Bãi Đỗ Xe Công Viên Tao Đàn", "Trương Định, Phường Bến Thành, Quận 1, TP. HCM", 15000, 12, 50, 0.4),
        ParkingLot("park_02", "Nhà Khách Quốc Hội (Bãi đỗ ngầm)", "Hoàng Diệu, Điện Biên, Ba Đình, Hà Nội", 25000, 3, 30, 1.2),
        ParkingLot("park_03", "Bãi đỗ xe thông minh Nguyễn Huệ", "Nguyễn Huệ, Quận 1, TP. HCM", 30000, 0, 80, 1.8) // Full
    )

    // Danh sách Đồ ăn uống Highlands Coffee
    val foodMenu = listOf(
        FoodItem("f_01", "Phin Sữa Đá (Cỡ Vừa)", 39000, "Cà phê", "Cà phê phin đậm đà kết hợp sữa đặc béo ngậy."),
        FoodItem("f_02", "Bạc Xỉu Đá", 35000, "Cà phê", "Hương vị cà phê nhẹ nhàng hòa quyện nhiều sữa."),
        FoodItem("f_03", "Trà Sen Vàng (Cỡ Vừa)", 49000, "Trà", "Trà oolong thơm ngát kết hợp hạt sen bùi và kem sữa béo."),
        FoodItem("f_04", "Bánh Mì Que Pate", 19000, "Thức ăn", "Bánh mì que giòn tan với nhân pate béo ngậy."),
        FoodItem("f_05", "Bánh Mì Thịt Nướng", 35000, "Thức ăn", "Bánh mì Việt Nam truyền thống với nhân thịt nướng thơm phức.")
    )

    // Giả lập vòi bơm xăng cho từng cây xăng
    fun getPumpsForStation(stationId: String): List<FuelPump> {
        return listOf(
            FuelPump("${stationId}_pump_1", "Vòi số 01", listOf("RON 95-V", "RON 95-III"), 23500),
            FuelPump("${stationId}_pump_2", "Vòi số 02", listOf("RON 95-III", "E5 RON 92"), 22900),
            FuelPump("${stationId}_pump_3", "Vòi số 03", listOf("RON 95-V", "E5 RON 92"), 23500),
            FuelPump("${stationId}_pump_4", "Vòi số 04", listOf("Diesel 0.001S"), 19800)
        )
    }

    // Giả lập cổng sạc EV cho từng trạm sạc
    fun getPlugsForStation(stationId: String): List<ChargingPlug> {
        return listOf(
            ChargingPlug("${stationId}_plug_1", "Trụ DC-250kW - Cổng 1", "CCS2 (Super Fast)", 250, 3858, PlugStatus.AVAILABLE),
            ChargingPlug("${stationId}_plug_2", "Trụ DC-150kW - Cổng 2", "CCS2 (Fast)", 150, 3858, PlugStatus.AVAILABLE),
            ChargingPlug("${stationId}_plug_3", "Trụ DC-60kW - Cổng 3", "CCS2 (Medium)", 60, 3858, PlugStatus.BUSY),
            ChargingPlug("${stationId}_plug_4", "Trụ AC-11kW - Cổng 4", "Type 2 (AC)", 11, 4200, PlugStatus.AVAILABLE)
        )
    }

    // Sinh mã VietQR tĩnh/động thật cho mục đích demo chuyển khoản
    // Sử dụng ngân hàng MB Bank làm tài khoản nhận giả lập (hoặc bất kỳ cấu hình nào)
    fun generateVietQrUrl(amount: Int, addInfo: String): String {
        val bankId = "MB" // Ngân hàng Quân Đội
        val accountNo = "999999999999" // Số tài khoản đẹp giả định nhận demo
        val template = "qr_only"
        val cleanInfo = addInfo.replace(" ", "%20")
        return "https://img.vietqr.io/image/$bankId-$accountNo-$template.png?amount=$amount&addInfo=$cleanInfo"
    }

    // Mã hóa HmacSHA256 phục vụ MoMo Signature
    fun hmacSha256(data: String, key: String): String {
        val algorithm = "HmacSHA256"
        val secretKeySpec = SecretKeySpec(key.toByteArray(), algorithm)
        val mac = Mac.getInstance(algorithm)
        mac.init(secretKeySpec)
        val bytes = mac.doFinal(data.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
