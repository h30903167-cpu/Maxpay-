package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MarketOrderEntity
import com.example.data.local.UpiAccountEntity
import com.example.ui.components.MaxPayTopBar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxOrangeAccent
import com.example.ui.theme.MaxPriceRed
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

private data class PriceChip(val label: String, val min: Int, val max: Int)

private val priceChips = listOf(
    PriceChip("All", 0, 1000000),
    PriceChip("0~999", 0, 999),
    PriceChip("1000~2999", 1000, 2999),
    PriceChip("3000~4999", 3000, 4999),
    PriceChip("5000~7999", 5000, 7999),
    PriceChip("8000~9999", 8000, 9999),
    PriceChip("Over 10000", 10000, 1000000)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyScreen(
    orders: List<MarketOrderEntity>,
    upiAccounts: List<UpiAccountEntity>,
    onCompleteBuyOrder: (MarketOrderEntity, String, String) -> Unit,
    onCancelBuyOrder: (MarketOrderEntity) -> Unit,
    onRefreshOrders: () -> Unit
) {
    val subTabs = listOf("UPI Plus", "UPI", "USDT")
    var selectedTabIndex by remember { mutableIntStateOf(1) } // Default to UPI or UPI Plus
    var minText by remember { mutableStateOf("100") }
    var maxText by remember { mutableStateOf("100000") }
    var selectedChipIndex by remember { mutableIntStateOf(0) }
    var filtersExpanded by remember { mutableStateOf(true) }
    var selectedWallet by remember { mutableStateOf("Wallet") }
    var walletMenuExpanded by remember { mutableStateOf(false) }
    var activeOrderForBuy by remember { mutableStateOf<MarketOrderEntity?>(null) }

    val selectedCategory = when (selectedTabIndex) {
        0 -> "UPI_PLUS"
        1 -> "UPI"
        else -> "USDT"
    }

    val minVal = minText.toDoubleOrNull() ?: 0.0
    val maxVal = maxText.toDoubleOrNull() ?: 1000000.0
    val chip = priceChips[selectedChipIndex]

    val filteredOrders = remember(orders, selectedCategory, minVal, maxVal, chip, selectedWallet) {
        orders.filter { order ->
            val catMatch = order.category == selectedCategory
            val rangeMatch = order.priceInr in minVal..maxVal
            val chipMatch = order.priceInr >= chip.min && order.priceInr <= chip.max
            val walletMatch = if (selectedCategory == "UPI_PLUS" && selectedWallet != "Wallet" && selectedWallet != "All") {
                order.walletType.equals(selectedWallet, ignoreCase = true)
            } else true
            catMatch && rangeMatch && chipMatch && walletMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(
            title = "Buy",
            trailing = {
                IconButton(onClick = onRefreshOrders) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh orders",
                        tint = MaxTextSecondary
                    )
                }
            }
        )

        // Sub-tabs: UPI Plus | UPI | USDT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaxBgDark)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            subTabs.forEachIndexed { idx, label ->
                val isSelected = selectedTabIndex == idx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTabIndex = idx }
                        .padding(top = 12.dp)
                        .testTag("buy_subtab_$idx"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) MaxBluePrimary else MaxTextSecondary,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(2.5.dp)
                            .background(
                                if (isSelected) MaxBluePrimary else Color.Transparent,
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = MaxDividerDark)

        // Filter bar matching Screenshots 4 & 7
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111318))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { filtersExpanded = !filtersExpanded },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (filtersExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle filters",
                        tint = Color(0xFFD946EF)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                Text("Min", color = MaxTextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(8.dp))
                SmallNumberBox(
                    value = minText,
                    onValueChange = { minText = it.filter { c -> c.isDigit() } },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Max", color = MaxTextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(8.dp))
                SmallNumberBox(
                    value = maxText,
                    onValueChange = { maxText = it.filter { c -> c.isDigit() } },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = onRefreshOrders,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search orders",
                        tint = MaxOrangeAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (selectedTabIndex == 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    Surface(
                        onClick = { walletMenuExpanded = true },
                        color = MaxSurfaceDark,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(1.dp, MaxBorderDark, RoundedCornerShape(6.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedWallet, color = MaxTextPrimary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaxTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = walletMenuExpanded,
                        onDismissRequest = { walletMenuExpanded = false },
                        containerColor = MaxSurfaceElevated
                    ) {
                        listOf("Wallet", "PhonePe", "Mobikwik", "Paytm", "Amazon").forEach { w ->
                            DropdownMenuItem(
                                text = { Text(w, color = MaxTextPrimary) },
                                onClick = {
                                    selectedWallet = w
                                    walletMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = filtersExpanded) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    priceChips.forEachIndexed { idx, item ->
                        val active = selectedChipIndex == idx
                        Text(
                            text = if (idx < priceChips.lastIndex) "${item.label}  |" else item.label,
                            color = if (active) MaxBluePrimary else MaxTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { selectedChipIndex = idx }
                                .padding(vertical = 3.dp)
                                .testTag("buy_chip_$idx")
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaxDividerDark)

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No matching orders in this range",
                        color = MaxTextSecondary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            selectedChipIndex = 0
                            minText = "100"
                            maxText = "100000"
                            selectedWallet = "Wallet"
                            onRefreshOrders()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                    ) {
                        Text("Reset Filters & Reload", color = Color.White)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(filteredOrders, key = { it.orderNo }) { order ->
                    BuyOrderRow(
                        order = order,
                        onBuyClick = { activeOrderForBuy = order }
                    )
                    HorizontalDivider(
                        color = MaxDividerDark,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    activeOrderForBuy?.let { order ->
        BuyOrderConfirmDialog(
            order = order,
            upiAccounts = upiAccounts,
            onDismiss = { activeOrderForBuy = null },
            onConfirm = { utr, wallet ->
                onCompleteBuyOrder(order, utr, wallet)
                activeOrderForBuy = null
            },
            onCancelOrder = {
                onCancelBuyOrder(order)
                activeOrderForBuy = null
            }
        )
    }
}

@Composable
private fun SmallNumberBox(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaxSurfaceDark)
            .border(1.dp, MaxDividerDark, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = MaxTextPrimary,
                fontSize = 13.sp,
                fontFamily = JetBrainsMonoFamily
            ),
            cursorBrush = SolidColor(MaxBluePrimary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BuyOrderRow(
    order: MarketOrderEntity,
    onBuyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "No:${order.orderNo}",
                color = MaxTextSecondary,
                fontSize = 13.sp,
                fontFamily = JetBrainsMonoFamily
            )
            Text(
                text = if (order.category == "UPI_PLUS") "${order.rewardLabel} (${order.walletType})" else order.rewardLabel,
                color = MaxTextSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Column {
                    Text("Price", color = MaxPriceRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (order.category == "USDT") {
                            "${order.usdtAmount.toInt()} USDT"
                        } else {
                            "₹ ${order.priceInr.toInt()}"
                        },
                        color = MaxPriceRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Text(
                    text = " + ",
                    color = MaxTextSecondary,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )

                Column {
                    Text("Reward", color = MaxTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", order.rewardAmount),
                        color = MaxTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                Text(
                    text = " = ",
                    color = MaxTextSecondary,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )

                Column {
                    Text("Itoken", color = MaxBluePrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f", order.itokenTotal),
                        color = MaxBluePrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFamily
                    )
                }
            }

            Button(
                onClick = onBuyClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier.testTag("buy_order_btn_${order.orderNo}")
            ) {
                Text("Buy", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BuyOrderConfirmDialog(
    order: MarketOrderEntity,
    upiAccounts: List<UpiAccountEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
    onCancelOrder: () -> Unit
) {
    val activeBuyUpis = upiAccounts.filter { it.isActive }
    var selectedWallet by remember {
        mutableStateOf(activeBuyUpis.firstOrNull()?.let { "${it.partnerName} (${it.upiId})" } ?: order.walletType)
    }
    var utrInput by remember { mutableStateOf("428910394812") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = {
            Column {
                Text("Confirm MaxPay Order", color = MaxTextPrimary, fontSize = 18.sp)
                Text(
                    text = "No:${order.orderNo}",
                    color = MaxTextMuted,
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMonoFamily
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaxSurfaceDark,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pay Amount:", color = MaxTextSecondary, fontSize = 13.sp)
                            Text("₹ ${String.format(Locale.US, "%.2f", order.priceInr)}", color = MaxPriceRed, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bonus Reward:", color = MaxTextSecondary, fontSize = 13.sp)
                            Text("+${String.format(Locale.US, "%.2f", order.rewardAmount)}", color = MaxTextPrimary, fontWeight = FontWeight.SemiBold, fontFamily = JetBrainsMonoFamily)
                        }
                        HorizontalDivider(color = MaxDividerDark, modifier = Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Credit IToken:", color = MaxBluePrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("${String.format(Locale.US, "%.2f", order.itokenTotal)} IToken", color = MaxBluePrimary, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                        }
                    }
                }

                if (activeBuyUpis.isNotEmpty()) {
                    Text("Paying From:", color = MaxTextSecondary, fontSize = 12.sp)
                    activeBuyUpis.take(2).forEach { upi ->
                        val label = "${upi.partnerName} (${upi.upiId})"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedWallet == label) Color(0x220B84FF) else MaxSurfaceDark)
                                .border(1.dp, if (selectedWallet == label) MaxBluePrimary else MaxBorderDark, RoundedCornerShape(8.dp))
                                .clickable { selectedWallet = label }
                                .padding(10.dp)
                        ) {
                            Text(label, color = MaxTextPrimary, fontSize = 13.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = utrInput,
                    onValueChange = { if (it.length <= 16) utrInput = it.filter { c -> c.isDigit() } },
                    label = { Text("12-Digit UPI UTR Reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(utrInput, selectedWallet) },
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
            ) {
                Text("Confirm Payment", color = Color.White)
            }
        },
        dismissButton = {
            Row {
                OutlinedButton(onClick = onCancelOrder) {
                    Text("Cancel Order", color = MaxPriceRed)
                }
                Spacer(modifier = Modifier.width(6.dp))
                TextButton(onClick = onDismiss) {
                    Text("Close", color = MaxTextSecondary)
                }
            }
        }
    )
}
