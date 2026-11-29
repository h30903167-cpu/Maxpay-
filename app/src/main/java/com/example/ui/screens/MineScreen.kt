package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserAccountEntity
import com.example.ui.components.MaxPayTopBar
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxGoldText
import com.example.ui.theme.MaxOrangeAccent
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import java.util.Locale

@Composable
fun MineScreen(
    user: UserAccountEntity,
    onGoSellHistory: () -> Unit,
    onGoBuyHistory: () -> Unit,
    onGoTransferHistory: () -> Unit,
    onGoEventCenter: () -> Unit,
    onGoTutorial: () -> Unit,
    onGoOfficialService: () -> Unit,
    onUpdateOrderSize: (Int, Int, () -> Unit) -> Unit,
    onModifyPassword: (String, String, () -> Unit) -> Unit,
    onTransferItoken: (String, Double, String, () -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    var showOrderSizeDialog by remember { mutableStateOf(false) }
    var showModifyPassDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showProfitDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showApkDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        MaxPayTopBar(title = "Mine")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp)
        ) {
            // Agent header matching Screenshot 13
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showProfileDialog = true }
                        .padding(bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatarBadge(sizeDp = 50)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "Reward:${user.rewardRate}%",
                        color = MaxTextSecondary,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "ID:${user.agentId}",
                        color = MaxTextSecondary,
                        fontSize = 15.sp,
                        fontFamily = JetBrainsMonoFamily
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaxTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                HorizontalDivider(color = MaxDividerDark)
            }

            // Menu rows matching Screenshots 13 & 14
            item {
                MineMenuRow(
                    customIcon = { IndianFlagBadge() },
                    title = "IToken",
                    trailingValue = String.format(Locale.US, "%.2f", user.itokenBalance),
                    trailingColor = MaxGoldText,
                    testTag = "mine_itoken_row",
                    onClick = { showTransferDialog = true }
                )
                MineMenuRow(
                    icon = Icons.Default.CardGiftcard,
                    iconTint = MaxGoldText,
                    title = "Today Profit",
                    trailingValue = String.format(Locale.US, "%.2f", user.todayProfit),
                    trailingColor = MaxGoldText,
                    testTag = "mine_today_profit_row",
                    onClick = { showProfitDialog = true }
                )
                MineMenuRow(
                    icon = Icons.Default.EditNote,
                    iconTint = MaxBluePrimary,
                    title = "Set order size",
                    trailingValue = "${user.minOrderSize}~${user.maxOrderSize}",
                    trailingColor = MaxOrangeAccent,
                    testTag = "mine_order_size_row",
                    onClick = { showOrderSizeDialog = true }
                )
                MineMenuRow(
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = MaxBluePrimary,
                    title = "UPI Sell History",
                    testTag = "mine_sell_history_row",
                    onClick = onGoSellHistory
                )
                MineMenuRow(
                    icon = Icons.Default.ReceiptLong,
                    iconTint = MaxBluePrimary,
                    title = "Buy History",
                    testTag = "mine_buy_history_row",
                    onClick = onGoBuyHistory
                )
                MineMenuRow(
                    icon = Icons.Default.ListAlt,
                    iconTint = MaxBluePrimary,
                    title = "Transfer IToken History",
                    testTag = "mine_transfer_history_row",
                    onClick = onGoTransferHistory
                )
                MineMenuRow(
                    icon = Icons.Default.ConfirmationNumber,
                    iconTint = MaxGoldText,
                    title = "Event Center",
                    testTag = "mine_event_center_row",
                    onClick = onGoEventCenter
                )
                MineMenuRow(
                    icon = Icons.Default.PlayArrow,
                    iconTint = Color(0xFFCBD5E1),
                    title = "Tutorial",
                    testTag = "mine_tutorial_row",
                    onClick = onGoTutorial
                )
                MineMenuRow(
                    icon = Icons.Default.HeadsetMic,
                    iconTint = MaxCyanAccent,
                    title = "Official Service",
                    testTag = "mine_official_service_row",
                    onClick = onGoOfficialService
                )
                MineMenuRow(
                    icon = Icons.Default.Lock,
                    iconTint = MaxBluePrimary,
                    title = "Modify Password",
                    testTag = "mine_modify_password_row",
                    onClick = { showModifyPassDialog = true }
                )
            }

            // Sign Out button & Version footer matching Screenshot 14
            item {
                Spacer(modifier = Modifier.height(26.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaxBorderDark)
                ) {
                    Text(
                        text = "Sign Out",
                        color = MaxTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "APP Version : 2.6.0",
                        color = MaxTextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MaxPay Official Native Build • Verified",
                        color = MaxBluePrimary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable { showApkDialog = true }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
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

    if (showModifyPassDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showModifyPassDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Modify Password", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = oldPass,
                        onValueChange = { oldPass = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onModifyPassword(oldPass, newPass) { showModifyPassDialog = false }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
                ) {
                    Text("Update", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showModifyPassDialog = false }) {
                    Text("Cancel", color = MaxTextSecondary)
                }
            }
        )
    }

    if (showTransferDialog) {
        TransferItokenDialog(
            balance = user.itokenBalance,
            onDismiss = { showTransferDialog = false },
            onConfirm = { recipientId, amount, note ->
                onTransferItoken(recipientId, amount, note) { showTransferDialog = false }
            }
        )
    }

    if (showProfitDialog) {
        AlertDialog(
            onDismissRequest = { showProfitDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("Profit Summary", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Today Profit: ${String.format(Locale.US, "%.2f", user.todayProfit)} IToken", color = MaxGoldText, fontFamily = JetBrainsMonoFamily)
                    Text("Total Profit: ${String.format(Locale.US, "%.2f", user.totalProfit)} IToken", color = MaxTextPrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Current Base Rate: ${user.rewardRate}% (+3.0% Night Boost)", color = MaxTextSecondary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfitDialog = false }) {
                    Text("Close", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay Agent Profile", color = MaxTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Agent ID: ${user.agentId}", color = MaxTextPrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Phone: ${user.phone}", color = MaxTextSecondary, fontFamily = JetBrainsMonoFamily)
                    Text("Invite Code: ${user.inviteCodeSelf}", color = MaxBluePrimary, fontFamily = JetBrainsMonoFamily)
                    Text("Reward Tier: ${user.rewardRate}%", color = MaxGoldText)
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }

    if (showApkDialog) {
        AlertDialog(
            onDismissRequest = { showApkDialog = false },
            containerColor = MaxSurfaceElevated,
            title = { Text("MaxPay App Info", color = MaxTextPrimary) },
            text = {
                Text(
                    "You are running MaxPay v2.6.0 native Android release. All features and security rules are up to date.",
                    color = MaxTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showApkDialog = false }) {
                    Text("OK", color = MaxBluePrimary)
                }
            }
        )
    }
}

@Composable
private fun MineMenuRow(
    icon: ImageVector? = null,
    iconTint: Color = MaxBluePrimary,
    customIcon: (@Composable () -> Unit)? = null,
    title: String,
    trailingValue: String? = null,
    trailingColor: Color = MaxTextSecondary,
    testTag: String,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 15.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                if (customIcon != null) {
                    customIcon()
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                color = MaxTextPrimary,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            if (trailingValue != null) {
                Text(
                    text = trailingValue,
                    color = trailingColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = JetBrainsMonoFamily
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaxTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = MaxDividerDark)
    }
}

@Composable
fun TransferItokenDialog(
    balance: Double,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var recipientId by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaxSurfaceElevated,
        title = { Text("Transfer IToken", color = MaxTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available Balance: ${String.format(Locale.US, "%.2f", balance)} IToken",
                    color = MaxGoldText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = recipientId,
                    onValueChange = { recipientId = it.filter { c -> c.isDigit() } },
                    label = { Text("Recipient Agent ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("IToken Amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Remark (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(recipientId, amountText.toDoubleOrNull() ?: 0.0, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaxBluePrimary)
            ) {
                Text("Send IToken", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaxTextSecondary)
            }
        }
    )
}
