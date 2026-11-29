package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.NewsArticle
import com.example.data.repository.MaxPayRepository
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCardGoldDivider
import com.example.ui.theme.MaxCardGoldSubText
import com.example.ui.theme.MaxCardGoldText
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

@Composable
fun HomeScreen(
    user: UserAccountEntity,
    upiAccounts: List<UpiAccountEntity>,
    onGoBuy: () -> Unit,
    onGoBuyHistory: () -> Unit,
    onGoSellHistory: () -> Unit,
    onGoLinkUpi: () -> Unit,
    onToggleAutoSelling: (Boolean) -> Unit,
    onCreateSellOrder: (Double, UpiAccountEntity, () -> Unit) -> Unit,
    onUpdateOrderSize: (Int, Int, () -> Unit) -> Unit,
    onOpenEventCenter: () -> Unit
) {
    var selectedArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var showAllNews by remember { mutableStateOf(false) }
    var showNightInfo by remember { mutableStateOf(false) }
    var showSellDialog by remember { mutableStateOf(false) }
    var showOrderSizeDialog by remember { mutableStateOf(false) }
    var bannerIndex by remember { mutableIntStateOf(0) }

    val bannerHeadlines = listOf(
        "UPI Native Third-Party Payment for Agents" to "Unlimited Orders, Unlimited Amount",
        "Night-Time Buy Ratio Boost 3.0%" to "Extra Rewards on Verified UPI Plus Deals",
        "Instant IToken Auto-Settlement" to "Link Multiple KYC Partners & Earn 2.5%+"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Promo Banner matching Screenshot 11
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { bannerIndex = (bannerIndex + 1) % bannerHeadlines.size }
                    .testTag("home_promo_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_banner),
                    contentDescription = "MaxPay UPI Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xCC062E73), Color(0x33062E73), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_maxpay_icon),
                                contentDescription = "MaxPay Emblem",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MAXPAY",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Surface(
                            color = Color(0xCC0B2E6B),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "UPI NATIVE",
                                color = Color(0xFF93C5FD),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.62f)) {
                        Text(
                            text = bannerHeadlines[bannerIndex].first,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = bannerHeadlines[bannerIndex].second,
                            color = Color(0xFFDBEAFE),
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        bannerHeadlines.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(width = if (idx == bannerIndex) 16.dp else 6.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (idx == bannerIndex) Color.White else Color(0x66FFFFFF))
                            )
                        }
                    }
                }
            }
        }

        // 2. Gold My IToken Card matching Screenshot 9 & 11
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFFE5CFA4), RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gold_card_bg),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My IToken",
                            color = MaxCardGoldText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "1 Rs = 1 IToken, 1 USDT ≈ 108.2 IToken",
                            color = MaxCardGoldSubText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IndianFlagBadge()
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = String.format(Locale.US, "%.2f", user.itokenBalance),
                                color = MaxCardGoldText,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily,
                                modifier = Modifier.testTag("home_itoken_balance")
                            )
                        }

                        Button(
                            onClick = onGoBuy,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("home_buy_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A192F)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CurrencyRupee,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buy",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaxCardGoldDivider)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 2: Today Profit | Reward | Buy History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Today Profit", color = MaxCardGoldSubText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.2f", user.todayProfit),
                                color = MaxCardGoldText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reward", color = MaxCardGoldSubText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${user.rewardRate}%",
                                color = MaxCardGoldText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        OutlinedButton(
                            onClick = onGoBuyHistory,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaxCardGoldSubText),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_buy_history_button")
                        ) {
                            Text("Buy History", color = MaxCardGoldText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaxCardGoldDivider)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 3: Auto Selling / Sell Set | Sell Faster / Link Upi | Sell History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { onToggleAutoSelling(!user.autoSelling) }
                                    .testTag("home_auto_selling_toggle")
                            ) {
                                Text(
                                    text = if (user.autoSelling) "Auto Selling: ON" else "Auto Selling",
                                    color = if (user.autoSelling) Color(0xFF15803D) else MaxCardGoldText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { showOrderSizeDialog = true }
                                    .testTag("home_sell_set_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = MaxCardGoldSubText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Sell Set",
                                    color = MaxCardGoldText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { showSellDialog = true }
                                    .testTag("home_sell_faster_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Sell Faster",
                                    color = MaxCardGoldText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { onGoLinkUpi() }
                                    .testTag("home_link_upi_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = MaxCardGoldSubText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Link Upi",
                                    color = MaxCardGoldText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onGoSellHistory,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaxCardGoldSubText),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_sell_history_button")
                        ) {
                            Text("Sell History", color = MaxCardGoldText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 3. Notice Bar
        item {
            Surface(
                onClick = { showNightInfo = true },
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Announcement",
                        tint = MaxTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Night-Time Buy Ratio Increased to 3.0%",
                        color = MaxTextPrimary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Notice Info",
                        tint = MaxTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 4. News Section
        item {
            Surface(
                color = MaxSurfaceDark,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaxDividerDark, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "News",
                            color = MaxTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showAllNews = true }
                                .padding(vertical = 4.dp)
                        ) {
                            Text("More", color = MaxTextSecondary, fontSize = 14.sp)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "More News",
                                tint = MaxTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    MaxPayRepository.newsArticles.forEachIndexed { idx, article ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedArticle = article }
                                .padding(vertical = 12.dp)
                                .testTag("news_item_${article.id}")
                        ) {
                            Text(
                                text = article.title,
                                color = MaxTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.date,
                                color = MaxTextMuted,
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        if (idx < MaxPayRepository.newsArticles.lastIndex) {
                            HorizontalDivider(color = MaxDividerDark)
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
            containerColor = MaxSurfaceElevated,
            title = {
                Column {
                    Text(article.category.uppercase(), color = MaxBluePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(article.title, color = MaxTextPrimary, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(article.date, color = MaxTextMuted, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(article.content, color = MaxTextSecondary, fontSize = 14.sp, lineHeight = 21.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedArticle = null }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showAllNews) {
        AlertDialog(
            onDismissRequest = { showAllNews = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Bulletins & Events", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MaxPayRepository.newsArticles.forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAllNews = false
                                    selectedArticle = item
                                }
                        ) {
                            Text(item.title, color = MaxTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(item.summary, color = MaxTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAllNews = false
                    onOpenEventCenter()
                }) {
                    Text("Event Center", color = MaxBluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAllNews = false }) {
                    Text("Close", color = MaxTextSecondary)
                }
            }
        )
    }

    if (showNightInfo) {
        AlertDialog(
            onDismissRequest = { showNightInfo = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Night-Time Buy Ratio Boost", color = MaxTextPrimary) },
            text = {
                Text(
                    "From 22:00 to 06:00 IST, MaxPay increases the base buy reward ratio from 2.5% to 3.0% on all verified UPI & UPI Plus orders.",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showNightInfo = false }) {
                    Text("Got it", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showSellDialog) {
        SellItokenDialog(
            user = user,
            upiAccounts = upiAccounts,
            onDismiss = { showSellDialog = false },
            onLinkUpi = {
                showSellDialog = false
                onGoLinkUpi()
            },
            onConfirmSell = { amount, upi ->
                onCreateSellOrder(amount, upi) { showSellDialog = false }
            }
        )
    }

    if (showOrderSizeDialog) {
        OrderSizeDialog(
            currentMin = user.minOrderSize,
            currentMax = user.maxOrderSize,
            onDismiss = { showOrderSizeDialog = false },
            onSave = { min, max ->
                onUpdateOrderSize(min, max) { showOrderSizeDialog = false }
            }
        )
    }
}

@Composable
fun IndianFlagBadge() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(1.dp, Color(0x44000000), CircleShape)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFFFF9933)))
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF000080))
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF138808)))
        }
    }
}

@Composable
fun SellItokenDialog(
    user: UserAccountEntity,
    upiAccounts: List<UpiAccountEntity>,
    onDismiss: () -> Unit,
    onLinkUpi: () -> Unit,
    onConfirmSell: (Double, UpiAccountEntity) -> Unit
) {
    val activeUpis = upiAccounts.filter { it.isActive }
    var selectedUpi by remember { mutableStateOf(activeUpis.firstOrNull { it.mode == "SELL" } ?: activeUpis.firstOrNull()) }
    var amountText by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Sell Faster (IToken → INR)", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available: ${String.format(Locale.US, "%.2f", user.itokenBalance)} IToken",
                    color = MaxBluePrimary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("IToken Amount (Min 50)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (activeUpis.isEmpty()) {
                    Text(
                        text = "No active UPI linked. Link a UPI account first.",
                        color = Color(0xFFFF6B6B),
                        fontSize = 13.sp
                    )
                } else {
                    Text("Receive via UPI:", color = MaxTextSecondary, fontSize = 12.sp)
                    activeUpis.forEach { acc ->
                        val isSel = selectedUpi?.id == acc.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0x220B84FF) else MaxSurfaceDark)
                                .border(1.dp, if (isSel) MaxBluePrimary else MaxBorderDark, RoundedCornerShape(8.dp))
                                .clickable { selectedUpi = acc }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(acc.partnerName, color = MaxTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(acc.upiId, color = MaxTextSecondary, fontSize = 12.sp, fontFamily = JetBrainsMonoFamily)
                            }
                            if (isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaxSuccessGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (activeUpis.isEmpty()) {
                TextButton(onClick = onLinkUpi) {
                    Text("Link UPI", color = MaxBluePrimary)
                }
            } else {
                TextButton(onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val upi = selectedUpi
                    if (upi != null) onConfirmSell(amt, upi)
                }) {
                    Text("Sell Now", color = MaxBluePrimary)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}

@Composable
fun OrderSizeDialog(
    currentMin: Int,
    currentMax: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var minText by remember { mutableStateOf(currentMin.toString()) }
    var maxText by remember { mutableStateOf(currentMax.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Set Order Size Range", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minText,
                    onValueChange = { minText = it.filter { c -> c.isDigit() } },
                    label = { Text("Min Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = { maxText = it.filter { c -> c.isDigit() } },
                    label = { Text("Max Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(minText.toIntOrNull() ?: 100, maxText.toIntOrNull() ?: 10000)
            }) {
                Text("Save", color = MaxBluePrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}
