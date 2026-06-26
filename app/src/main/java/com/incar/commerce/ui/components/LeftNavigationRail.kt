package com.incar.commerce.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.incar.commerce.ui.theme.CarAccent
import com.incar.commerce.ui.theme.CarPrimary
import com.incar.commerce.ui.theme.CarSurface
import com.incar.commerce.ui.theme.CarTextMuted
import com.incar.commerce.ui.theme.CarTextPrimary
import com.incar.commerce.ui.theme.CarTextSecondary

sealed class NavItem(val route: String, val title: String, val icon: String) {
    object Dashboard : NavItem("dashboard", "Cockpit", "🏠")
    object Fuel : NavItem("fuel", "Smart Gas", "⛽")
    object EV : NavItem("ev", "EV Charge", "⚡")
    object Parking : NavItem("parking", "Parking", "🅿️")
    object Food : NavItem("food", "Drive-Thru", "☕")
    object Settings : NavItem("settings", "Cài Đặt", "⚙️")
}

@Composable
fun LeftNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItem.Dashboard,
        NavItem.Fuel,
        NavItem.EV,
        NavItem.Parking,
        NavItem.Food,
        NavItem.Settings
    )

    Column(
        modifier = modifier
            .width(110.dp)
            .fillMaxHeight()
            .background(CarSurface)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo hoặc biểu tượng hệ thống xe
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "⚡CAR",
                color = CarPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = "COMMERCE",
                color = CarTextSecondary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        // Danh sách Menu
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).padding(vertical = 24.dp)
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(75.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CarAccent.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { onNavigate(item.route) }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = item.icon,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            color = if (isSelected) CarPrimary else CarTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Chữ ký thương hiệu
        Text(
            text = "v1.0.0",
            color = CarTextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
