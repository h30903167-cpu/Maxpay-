package com.example.data.repository

import com.example.data.local.MarketOrderEntity
import com.example.data.local.MaxPayDao
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.EventPromo
import com.example.data.model.KycPartner
import com.example.data.model.NewsArticle
import com.example.data.model.SupportChannel
import com.example.data.model.TutorialGuide
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

class MaxPayRepository(private val dao: MaxPayDao) {

    val loggedInUser: Flow<UserAccountEntity?> = dao.observeLoggedInUser()
    val availableOrders: Flow<List<MarketOrderEntity>> = dao.observeAvailableOrders()

    fun observeOrderHistory(phone: String): Flow<List<OrderHistoryEntity>> =
        dao.observeOrderHistory(phone)

    fun observeUpiAccounts(phone: String): Flow<List<UpiAccountEntity>> =
        dao.observeUpiAccounts(phone)

    fun observeTransferHistory(phone: String): Flow<List<TransferHistoryEntity>> =
        dao.observeTransferHistory(phone)

    suspend fun ensureSeededData() {
        val defaultPhone = "9031290589"
        if (dao.getUserByPhone(defaultPhone) == null) {
            val demoUser = UserAccountEntity(
                phone = defaultPhone,
                password = "123456",
                agentId = "880889012",
                rewardRate = 2.5,
                itokenBalance = 185.84,
                todayProfit = 0.0,
                totalProfit = 350.84,
                teamCount = 0,
                totalCommission = 0.0,
                todayDirectBuy = 0.0,
                todayDirectUsdt = 0.0,
                yesterdayCommission = 0.0,
                todayCommission = 0.0,
                minOrderSize = 100,
                maxOrderSize = 10000,
                autoSelling = false,
                savePassword = true,
                isLoggedIn = false,
                inviterCode = "DzuSw3NMN2",
                inviteCodeSelf = "MTC0ow88"
            )
            dao.insertUser(demoUser)
            seedUserRecords(defaultPhone)
        }

        if (dao.getAvailableOrderCount() < 6) {
            dao.insertMarketOrders(generateFreshMarketOrders())
        }
    }

    private suspend fun seedUserRecords(phone: String) {
        if (dao.getUpiCount(phone) == 0) {
            val masked = maskPhone(phone)
            dao.insertUpiAccount(
                UpiAccountEntity(
                    userPhone = phone,
                    partnerName = "Amazon",
                    upiId = "$masked@apl",
                    maskedPhone = masked,
                    mode = "BUY",
                    isActive = true,
                    dailyLimit = 50000,
                    usedToday = 11200.0
                )
            )
            dao.insertUpiAccount(
                UpiAccountEntity(
                    userPhone = phone,
                    partnerName = "Phonepe",
                    upiId = "$masked@ybl",
                    maskedPhone = masked,
                    mode = "SELL",
                    isActive = true,
                    dailyLimit = 100000,
                    usedToday = 4500.0
                )
            )
        }

        if (dao.getHistoryCount(phone) == 0) {
            val cancelledSamples = listOf(
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5908423513082885",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 500.0,
                    rewardAmount = 17.50,
                    itokenAmount = 517.50,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-23 16:30:58"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5877231392001029",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 500.0,
                    rewardAmount = 17.50,
                    itokenAmount = 517.50,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-18 14:52:35"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5879943140674565",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 627.0,
                    rewardAmount = 15.67,
                    itokenAmount = 642.67,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-18 14:49:57"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5863897840094213",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI Plus",
                    priceInr = 500.0,
                    rewardAmount = 20.00,
                    itokenAmount = 520.00,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-15 21:17:51"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5850840044604421",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 703.0,
                    rewardAmount = 22.57,
                    itokenAmount = 725.57,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-13 15:13:03"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5910293847561204",
                    orderType = "BUY_INR",
                    walletName = "Amazon",
                    priceInr = 1000.0,
                    rewardAmount = 30.00,
                    itokenAmount = 1030.00,
                    utrNumber = "426789103452",
                    status = "Completed",
                    timestampText = "2026-09-25 11:20:14"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5910293847560011",
                    orderType = "SELL_UPI",
                    walletName = "Phonepe",
                    priceInr = 850.0,
                    rewardAmount = 12.75,
                    itokenAmount = 850.00,
                    utrNumber = "426700192834",
                    status = "Settled",
                    timestampText = "2026-09-24 19:05:40"
                )
            )
            dao.insertOrderHistories(cancelledSamples)
        }
    }

    suspend fun getPrefilledLogin(): Pair<String, String> {
        val user = dao.getLastSavedUser()
        return if (user != null && user.savePassword) {
            user.phone to user.password
        } else if (user != null) {
            user.phone to ""
        } else {
            "9031290589" to "123456"
        }
    }

    suspend fun login(phone: String, password: String, savePassword: Boolean): Result<UserAccountEntity> {
        val cleanPhone = phone.trim()
        val user = dao.getUserByPhone(cleanPhone)
            ?: return Result.failure(IllegalArgumentException("Account not found. Please register first."))
        if (user.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        dao.clearAllLoggedIn()
        val updated = user.copy(isLoggedIn = true, savePassword = savePassword)
        dao.updateUser(updated)
        return Result.success(updated)
    }

    suspend fun register(
        phone: String,
        password: String,
        inviterCode: String
    ): Result<UserAccountEntity> {
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (dao.getUserByPhone(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("This phone number is already registered."))
        }
        dao.clearAllLoggedIn()
        val randomId = (100000000 + Random.nextInt(899999999)).toString()
        val selfCode = "MXP" + Random.nextInt(10000, 99999)
        val newUser = UserAccountEntity(
            phone = cleanPhone,
            password = password,
            agentId = randomId,
            rewardRate = 2.5,
            itokenBalance = 100.00,
            todayProfit = 0.0,
            totalProfit = 0.0,
            teamCount = 0,
            totalCommission = 0.0,
            todayDirectBuy = 0.0,
            todayDirectUsdt = 0.0,
            yesterdayCommission = 0.0,
            todayCommission = 0.0,
            minOrderSize = 100,
            maxOrderSize = 10000,
            autoSelling = false,
            savePassword = true,
            isLoggedIn = true,
            inviterCode = inviterCode.ifBlank { "DzuSw3NMN2" },
            inviteCodeSelf = selfCode
        )
        dao.insertUser(newUser)
        seedUserRecords(cleanPhone)
        return Result.success(newUser)
    }

    suspend fun resetPassword(phone: String, newPassword: String): Result<Unit> {
        val user = dao.getUserByPhone(phone.trim())
            ?: return Result.failure(IllegalArgumentException("No account registered with this phone number."))
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        dao.updateUser(user.copy(password = newPassword))
        return Result.success(Unit)
    }

    suspend fun modifyPassword(oldPass: String, newPass: String): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in."))
        if (user.password != oldPass) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        if (newPass.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        dao.updateUser(user.copy(password = newPass))
        return Result.success(Unit)
    }

    suspend fun signOut() {
        dao.clearAllLoggedIn()
    }

    suspend fun refreshMarketOrders() {
        dao.insertMarketOrders(generateFreshMarketOrders())
    }

    suspend fun completeBuyOrder(
        order: MarketOrderEntity,
        utrNumber: String,
        walletUsed: String
    ): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "COMPLETED")
        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance + order.itokenTotal),
            todayProfit = round2(user.todayProfit + order.rewardAmount),
            totalProfit = round2(user.totalProfit + order.rewardAmount),
            todayDirectBuy = if (order.category != "USDT") round2(user.todayDirectBuy + order.priceInr) else user.todayDirectBuy,
            todayDirectUsdt = if (order.category == "USDT") round2(user.todayDirectUsdt + order.usdtAmount) else user.todayDirectUsdt,
            todayCommission = round2(user.todayCommission + order.priceInr * 0.003),
            totalCommission = round2(user.totalCommission + order.priceInr * 0.003)
        )
        dao.updateUser(updatedUser)

        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = if (order.category == "USDT") "BUY_USDT" else "BUY_INR",
            walletName = walletUsed.ifBlank { order.walletType },
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = utrNumber.ifBlank { randomUtr() },
            status = "Completed",
            timestampText = nowFormatted()
        )
        dao.insertOrderHistory(history)

        // Replenish order pool so marketplace always feels alive
        if (dao.getAvailableOrderCount() < 8) {
            dao.insertMarketOrders(generateFreshMarketOrders().take(6))
        }
        return Result.success(history)
    }

    suspend fun cancelBuyOrder(order: MarketOrderEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "CANCELLED")
        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = "BUY_CANCEL",
            walletName = order.walletType,
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = "-",
            status = "Cancelled",
            timestampText = nowFormatted()
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun createSellOrder(amountItoken: Double, upiAccount: UpiAccountEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (amountItoken < 50.0) {
            return Result.failure(IllegalArgumentException("Minimum sell amount is 50 IToken."))
        }
        if (amountItoken > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Insufficient IToken balance."))
        }
        val bonus = round2(amountItoken * 0.015)
        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance - amountItoken),
            todayProfit = round2(user.todayProfit + bonus),
            totalProfit = round2(user.totalProfit + bonus)
        )
        dao.updateUser(updatedUser)

        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = randomOrderNo(),
            orderType = "SELL_UPI",
            walletName = "${upiAccount.partnerName} (${upiAccount.upiId})",
            priceInr = amountItoken,
            rewardAmount = bonus,
            itokenAmount = amountItoken,
            utrNumber = randomUtr(),
            status = "Settled",
            timestampText = nowFormatted()
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun transferItoken(recipientId: String, amount: Double, note: String): Result<TransferHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (recipientId.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Enter a valid MaxPay Agent ID."))
        }
        if (amount <= 0 || amount > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Enter a valid transfer amount within your balance."))
        }
        dao.updateUser(user.copy(itokenBalance = round2(user.itokenBalance - amount)))
        val record = TransferHistoryEntity(
            userPhone = user.phone,
            recipientAgentId = recipientId.trim(),
            amount = round2(amount),
            note = note.ifBlank { "Agent IToken Transfer" },
            timestampText = nowFormatted()
        )
        dao.insertTransferHistory(record)
        return Result.success(record)
    }

    suspend fun linkUpiAccount(partnerName: String, upiId: String, mode: String): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        val cleanUpi = upiId.trim()
        if (!cleanUpi.contains("@") || cleanUpi.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI ID (e.g. 9031290589@ybl)."))
        }
        val account = UpiAccountEntity(
            userPhone = user.phone,
            partnerName = partnerName,
            upiId = cleanUpi,
            maskedPhone = maskPhone(user.phone),
            mode = mode,
            isActive = true,
            dailyLimit = 50000,
            usedToday = 0.0
        )
        dao.insertUpiAccount(account)
        return Result.success(Unit)
    }

    suspend fun toggleUpiActive(account: UpiAccountEntity) {
        dao.updateUpiAccount(account.copy(isActive = !account.isActive))
    }

    suspend fun deleteUpiAccount(id: Long) {
        dao.deleteUpiAccount(id)
    }

    suspend fun toggleAutoSelling(enabled: Boolean) {
        val user = dao.getLoggedInUser() ?: return
        dao.updateUser(user.copy(autoSelling = enabled))
    }

    suspend fun updateOrderSize(minSize: Int, maxSize: Int): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (minSize < 100 || maxSize <= minSize) {
            return Result.failure(IllegalArgumentException("Min must be >= 100 and Max must be greater than Min."))
        }
        dao.updateUser(user.copy(minOrderSize = minSize, maxOrderSize = maxSize))
        return Result.success(Unit)
    }

    private fun generateFreshMarketOrders(): List<MarketOrderEntity> {
        val now = System.currentTimeMillis()
        val upiPlusPrices = listOf(
            Triple(500.0, "PhonePe", 22.50),
            Triple(500.0, "Mobikwik", 22.50),
            Triple(660.0, "Paytm", 26.50),
            Triple(1200.0, "Amazon", 40.00),
            Triple(3500.0, "PhonePe", 97.50),
            Triple(5500.0, "Mobikwik", 147.50),
            Triple(8500.0, "Paytm", 222.50),
            Triple(12000.0, "Amazon", 310.00)
        )
        val upiPrices = listOf(
            500.0 to 17.50,
            500.0 to 17.50,
            500.0 to 17.50,
            508.0 to 17.70,
            1500.0 to 42.50,
            3200.0 to 85.00,
            6000.0 to 155.00,
            9200.0 to 235.00,
            15000.0 to 380.00
        )
        val usdtDeals = listOf(
            10.0, 25.0, 50.0, 100.0, 250.0
        )

        val list = mutableListOf<MarketOrderEntity>()
        upiPlusPrices.forEachIndexed { idx, (price, wallet, reward) ->
            list.add(
                MarketOrderEntity(
                    orderNo = "628265${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI_PLUS",
                    walletType = wallet,
                    priceInr = price,
                    rewardLabel = "Reward 2.5%+10",
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - idx * 1000L
                )
            )
        }
        upiPrices.forEachIndexed { idx, (price, reward) ->
            list.add(
                MarketOrderEntity(
                    orderNo = "628516${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI",
                    walletType = "UPI",
                    priceInr = price,
                    rewardLabel = "Reward 2.5%+5",
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - (idx + 20) * 1000L
                )
            )
        }
        usdtDeals.forEachIndexed { idx, usdt ->
            val inr = round2(usdt * 108.2)
            val reward = round2(inr * 0.03)
            list.add(
                MarketOrderEntity(
                    orderNo = "628990${Random.nextLong(1000000000, 9999999999)}",
                    category = "USDT",
                    walletType = "USDT-TRC20",
                    priceInr = inr,
                    rewardLabel = "Reward 3.0%",
                    rewardAmount = reward,
                    itokenTotal = round2(inr + reward),
                    usdtAmount = usdt,
                    createdAt = now - (idx + 40) * 1000L
                )
            )
        }
        return list
    }

    private fun maskPhone(phone: String): String {
        return if (phone.length >= 6) {
            phone.take(3) + "****" + phone.takeLast(3)
        } else phone
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
    private fun randomOrderNo(): String = "6285" + Random.nextLong(100000000000, 999999999999)
    private fun randomUtr(): String = Random.nextLong(410000000000, 499999999999).toString()
    private fun nowFormatted(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    companion object {
        val newsArticles = listOf(
            NewsArticle(
                id = "tips",
                title = "Tips to Sell Tokens",
                date = "2025-09-06 19:43:12",
                category = "Guide",
                summary = "Maximize your daily settlement speed and avoid UPI holds.",
                content = "1. Keep your Sell UPI active and verify daily transaction limits before turning on Auto Selling.\n\n2. Enable Sell Faster during peak hours (10:00 AM - 10:00 PM) for instant agent matching.\n\n3. Always confirm incoming bank credit before tapping Release IToken."
            ),
            NewsArticle(
                id = "rules",
                title = "UPI Rules of Use",
                date = "2025-09-06 18:01:23",
                category = "Compliance",
                summary = "Important guidelines for linking and operating verified UPI handles.",
                content = "1. Only link UPI IDs registered under your own KYC-verified mobile number.\n\n2. If you change your UPI handle in your banking app, unlink the old handle and relink right away.\n\n3. Do not include crypto or exchange keywords in payment remarks."
            ),
            NewsArticle(
                id = "invite",
                title = "Invite User& Earn Reward",
                date = "2025-09-06 17:28:51",
                category = "Commission",
                summary = "Earn 0.3% Level-1 commission on every completed Buy order from your team.",
                content = "Share your personal MaxPay invitation link or QR code from the Team tab.\n\nWhenever a Level-1 invited agent completes a Buy order, you automatically receive 0.3% commission in real time, plus daily milestone bonuses up to 500 IToken!"
            ),
            NewsArticle(
                id = "welcome",
                title = "Welcome to MaxPay!",
                date = "2025-03-21 19:54:18",
                category = "Announcement",
                summary = "Next-generation UPI Native Third-Party Payment platform for agents.",
                content = "Welcome to MaxPay! Our platform connects verified payment agents with high-volume UPI, UPI Plus, and USDT liquidity pools.\n\nEnjoy 2.5% base buy rewards, extra +5 / +10 per-order bonuses, and 3.0% night-time boost."
            ),
            NewsArticle(
                id = "about",
                title = "About MaxPay",
                date = "2025-09-06 15:22:22",
                category = "Platform",
                summary = "Fast, transparent, and automated IToken settlement engine.",
                content = "MaxPay (v2.6.0) provides 24/7 native UPI settlement tools, smart order size filtering, multi-wallet KYC partner linking, and dedicated VIP Telegram & online support."
            )
        )

        val kycPartners = listOf(
            KycPartner("paytm_biz", "Paytm Business", "Fastest Transactions", null, 5, false, "@paytm", 0xFF00BAF2),
            KycPartner("phonepe_biz", "Phonepe Business", "PhonePe Business is an Indian digital payment platform.", null, 0, false, "@ybl", 0xFF5F259F),
            KycPartner("mobikwik", "Mobikwik", "MobiKwik is an Indian digital payment platform.", "Sell", 0, true, "@ikwik", 0xFF1D4ED8),
            KycPartner("paytm", "Paytm", "Paytm is an Indian digital payment platform.", null, 0, false, "@ptsbi", 0xFF002970),
            KycPartner("phonepe", "Phonepe", "Fastest Transactions", "Sell", 5, true, "@ybl", 0xFF6739B7),
            KycPartner("freecharge", "Freecharge", "Freecharge offers digital payment and mobile recharge services in India.", null, 0, false, "@freecharge", 0xFFE65100),
            KycPartner("airtel", "Airtel", "Airtel Payments Bank UPI handle.", null, 0, true, "@airtel", 0xFFD50000),
            KycPartner("amazon", "Amazon Pay", "Amazon Pay UPI verified merchant handle.", "Sell", 5, true, "@apl", 0xFFF59E0B)
        )

        val supportChannels = listOf(
            SupportChannel(
                id = "tg_sub",
                title = "MaxPay Online Service",
                subtitle = "TG - Subscription Channel",
                welcomeReply = "Welcome to MaxPay Official Announcement Channel! Night-time 3.0% bonus is active from 22:00 to 06:00 IST."
            ),
            SupportChannel(
                id = "vip",
                title = "Personal Customer Service",
                subtitle = "TG - VIP Service",
                welcomeReply = "Hello VIP Agent! Share your Order No or Agent ID and our priority desk will assist you within 2 minutes."
            ),
            SupportChannel(
                id = "csr",
                title = "MaxPay Online CSR",
                subtitle = "Official Customer Service",
                welcomeReply = "Hi! This is MaxPay Official Customer Service. How can we help with your Buy, Sell, or UPI linking today?"
            )
        )

        val eventPromos = listOf(
            EventPromo(
                id = "night_boost",
                title = "Night-Time Buy Ratio Boost",
                badge = "LIVE 3.0%",
                description = "Earn an increased 3.0% base reward on all UPI & UPI Plus orders placed at night.",
                rewardText = "+0.5% Extra Reward"
            ),
            EventPromo(
                id = "upi_plus_bonus",
                title = "UPI Plus Per-Order Bonus",
                badge = "HOT",
                description = "Complete verified wallet orders in UPI Plus to unlock +10 IToken bonus on top of 2.5%.",
                rewardText = "2.5% + 10 IToken"
            ),
            EventPromo(
                id = "daily_team",
                title = "Daily Team Commission Task",
                badge = "500 GOAL",
                description = "Invite active agents and hit 500 daily commission points to unlock VIP reward tier.",
                rewardText = "Up to 500 IToken"
            )
        )

        val tutorialGuides = listOf(
            TutorialGuide(
                id = "tut_link",
                title = "How to Link a New KYC UPI ID",
                duration = "2 min read",
                steps = listOf(
                    "Open the UPI tab from the bottom navigation bar.",
                    "Tap the blue 'Link New UPI' button below the relink notice.",
                    "Tap 'Partner: select the kyc partner' and choose an available partner like Phonepe, Mobikwik, or Amazon Pay.",
                    "Enter your active UPI handle (e.g., 903****589@ybl) and save."
                )
            ),
            TutorialGuide(
                id = "tut_buy",
                title = "How to Buy IToken & Earn Rewards",
                duration = "3 min read",
                steps = listOf(
                    "Open the Buy tab and choose UPI Plus, UPI, or USDT.",
                    "Filter orders by Min/Max amount or tap quick amount chips.",
                    "Tap 'Buy' on an order, complete payment to the shown handle, enter your 12-digit UTR, and confirm.",
                    "Your IToken balance and Today Profit update immediately."
                )
            ),
            TutorialGuide(
                id = "tut_sell",
                title = "How to Sell IToken & Use Auto Selling",
                duration = "2 min read",
                steps = listOf(
                    "Ensure you have at least one active UPI under UPI -> Sell.",
                    "Toggle 'Auto Selling' on Home or tap 'Sell Faster' / 'Sell Set'.",
                    "Enter the IToken amount to settle and confirm to receive INR directly to your linked UPI."
                )
            )
        )
    }
}
