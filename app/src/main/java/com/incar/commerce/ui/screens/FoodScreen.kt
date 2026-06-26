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
import androidx.compose.foundation.layout.size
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
fun FoodScreen(
    commerceViewModel: CommerceViewModel,
    onSuccess: () -> Unit
) {
    val cartItems = commerceViewModel.cartItems
    val paymentMethod by commerceViewModel.paymentMethod.collectAsState()
    val checkoutState by commerceViewModel.checkoutState.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cột trái: Danh mục Đồ ăn uống Highlands Coffee
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = " Highlands Coffee Drive-Thru Menu",
                color = CarTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(MockApiService.foodMenu) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CarSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { commerceViewModel.addFoodToCart(item) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Món ăn/đồ uống icon
                                val icon = if (item.category == "Cà phê") "☕" else if (item.category == "Trà") "🍵" else "🥖"
                                Text(text = icon, fontSize = 26.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = item.name,
                                        color = CarTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.description,
                                        color = CarTextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "%,dđ".format(item.price),
                                    color = CarPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CarAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "+ Thêm", color = CarAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cột phải: Giỏ hàng và Thanh toán đơn hàng
        Column(
            modifier = Modifier
                .weight(1.7f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(CarSurface)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "🛒 GIỎ HÀNG CỦA BẠN",
                    color = CarPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Giỏ hàng rỗng. Bấm bên trái để đặt món.", color = CarTextSecondary, fontSize = 13.sp)
                    }
                } else {
                    // List items in cart
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(130.dp)
                    ) {
                        items(cartItems) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CarBackground)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = item.foodItem.name, color = CarTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "%,dđ x ${item.quantity}".format(item.foodItem.price), color = CarTextSecondary, fontSize = 11.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "-",
                                        color = Color.Red,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp)
                                            .clickable { commerceViewModel.removeFoodFromCart(item.foodItem) }
                                    )
                                    Text(text = "${item.quantity}", color = CarTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "+",
                                        color = CarSecondary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp)
                                            .clickable { commerceViewModel.addFoodToCart(item.foodItem) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Chọn phương thức thanh toán
                Column {
                    Text(text = "PHƯƠNG THỨC THANH TOÁN", color = CarTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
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
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isMethodSelected) CarAccent.copy(alpha = 0.3f) else CarBackground)
                                    .border(1.dp, if (isMethodSelected) CarPrimary else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { commerceViewModel.setPaymentMethod(method) },
                                contentAlignment = Alignment.Center
                            ) {
                                    Text(
                                        text = label,
                                        color = CarTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                            }
                        }
                    }
                }

                // Tổng tiền
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "TỔNG THANH TOÁN:", color = CarTextSecondary, fontSize = 13.sp)
                    Text(
                        text = "%,dđ".format(commerceViewModel.getCartTotal()),
                        color = CarSecondary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Nút Checkout
            Button(
                onClick = {
                    if (cartItems.isNotEmpty()) {
                        commerceViewModel.checkoutSimpleService(commerceViewModel.getCartTotal(), onSuccess)
                    }
                },
                enabled = cartItems.isNotEmpty() && checkoutState == CheckoutState.IDLE,
                colors = ButtonDefaults.buttonColors(containerColor = CarPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    text = "ĐẶT MÓN & GIAO HÀNG DRIVE-THRU",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
