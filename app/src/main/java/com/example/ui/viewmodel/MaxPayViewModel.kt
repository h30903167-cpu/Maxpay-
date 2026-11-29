package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MaxPayDatabase
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.SupportChatMessage
import com.example.data.repository.MaxPayRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class MaxPayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaxPayRepository

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    private val _prefilledCredentials = MutableStateFlow("9031290589" to "123456")
    val prefilledCredentials: StateFlow<Pair<String, String>> = _prefilledCredentials.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _supportChats = MutableStateFlow<Map<String, List<SupportChatMessage>>>(emptyMap())
    val supportChats: StateFlow<Map<String, List<SupportChatMessage>>> = _supportChats.asStateFlow()

    val currentUser: StateFlow<UserAccountEntity?>
    val availableOrders: StateFlow<List<MarketOrderEntity>>
    val orderHistory: StateFlow<List<OrderHistoryEntity>>
    val upiAccounts: StateFlow<List<UpiAccountEntity>>
    val transferHistory: StateFlow<List<TransferHistoryEntity>>

    init {
        val dao = MaxPayDatabase.getInstance(application).maxPayDao()
        repository = MaxPayRepository(dao)

        currentUser = repository.loggedInUser.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        availableOrders = repository.availableOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orderHistory = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeOrderHistory(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        upiAccounts = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeUpiAccounts(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        transferHistory = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeTransferHistory(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial database & prefill login
        viewModelScope.launch {
            repository.ensureSeededData()
            _prefilledCredentials.value = repository.getPrefilledLogin()
            initSupportChats()
            _isInitializing.value = false
        }
    }

    private fun initSupportChats() {
        val now = timeNow()
        val initial = MaxPayRepository.supportChannels.associate { channel ->
            channel.id to listOf(
                SupportChatMessage(
                    id = System.currentTimeMillis() + channel.id.hashCode(),
                    channelId = channel.id,
                    text = channel.welcomeReply,
                    isFromUser = false,
                    timestamp = now
                )
            )
        }
        _supportChats.value = initial
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun login(phone: String, password: String, savePassword: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.login(phone, password, savePassword)
                .onSuccess {
                    _prefilledCredentials.value = if (savePassword) phone to password else phone to ""
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Login failed"
                }
        }
    }

    fun register(
        phone: String,
        password: String,
        confirmPassword: String,
        inviterCode: String,
        captchaVerified: Boolean,
        onSuccess: () -> Unit
    ) {
        if (!captchaVerified) {
            _snackbarMessage.value = "Please complete the slider verification puzzle first."
            return
        }
        if (password != confirmPassword) {
            _snackbarMessage.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            repository.register(phone, password, inviterCode)
                .onSuccess {
                    _prefilledCredentials.value = phone to password
                    _snackbarMessage.value = "Registration successful! Welcome to MaxPay."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Registration failed"
                }
        }
    }

    fun resetPassword(phone: String, newPassword: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.resetPassword(phone, newPassword)
                .onSuccess {
                    _snackbarMessage.value = "Password updated successfully."
                    onDone()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Reset failed"
                }
        }
    }

    fun modifyPassword(oldPass: String, newPass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.modifyPassword(oldPass, newPass)
                .onSuccess {
                    _snackbarMessage.value = "Password modified successfully."
                    onDone()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Failed to update password"
                }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            repository.signOut()
            _prefilledCredentials.value = repository.getPrefilledLogin()
            onSignedOut()
        }
    }

    fun refreshMarketOrders() {
        viewModelScope.launch {
            repository.refreshMarketOrders()
            _snackbarMessage.value = "Latest market orders loaded."
        }
    }

    fun completeBuyOrder(order: MarketOrderEntity, utrNumber: String, walletUsed: String) {
        viewModelScope.launch {
            repository.completeBuyOrder(order, utrNumber, walletUsed)
                .onSuccess {
                    _snackbarMessage.value =
                        "Order completed! +${String.format(Locale.US, "%.2f", it.itokenAmount)} IToken credited."
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Order failed"
                }
        }
    }

    fun cancelBuyOrder(order: MarketOrderEntity) {
        viewModelScope.launch {
            repository.cancelBuyOrder(order)
                .onSuccess {
                    _snackbarMessage.value = "Order ${order.orderNo.takeLast(6)} cancelled and moved to INR(Cancel)."
                }
        }
    }

    fun createSellOrder(amountItoken: Double, upiAccount: UpiAccountEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.createSellOrder(amountItoken, upiAccount)
                .onSuccess {
                    _snackbarMessage.value =
                        "Sell order settled! ₹${String.format(Locale.US, "%.2f", it.priceInr)} sent to ${upiAccount.upiId}."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Sell order failed"
                }
        }
    }

    fun transferItoken(recipientId: String, amount: Double, note: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.transferItoken(recipientId, amount, note)
                .onSuccess {
                    _snackbarMessage.value =
                        "Transferred ${String.format(Locale.US, "%.2f", it.amount)} IToken to ID ${it.recipientAgentId}."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Transfer failed"
                }
        }
    }

    fun linkUpiAccount(partnerName: String, upiId: String, mode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.linkUpiAccount(partnerName, upiId, mode)
                .onSuccess {
                    _snackbarMessage.value = "$partnerName UPI linked successfully!"
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Failed to link UPI"
                }
        }
    }

    fun toggleUpiActive(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.toggleUpiActive(account)
            val status = if (!account.isActive) "Active" else "Paused"
            _snackbarMessage.value = "${account.upiId} is now $status."
        }
    }

    fun deleteUpiAccount(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.deleteUpiAccount(account.id)
            _snackbarMessage.value = "Removed ${account.upiId}."
        }
    }

    fun toggleAutoSelling(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAutoSelling(enabled)
            _snackbarMessage.value = if (enabled) "Auto Selling enabled." else "Auto Selling paused."
        }
    }

    fun updateOrderSize(minSize: Int, maxSize: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateOrderSize(minSize, maxSize)
                .onSuccess {
                    _snackbarMessage.value = "Order size updated to $minSize~$maxSize."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Invalid order range"
                }
        }
    }

    fun sendSupportMessage(channelId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val currentMap = _supportChats.value.toMutableMap()
        val list = (currentMap[channelId] ?: emptyList()).toMutableList()
        list.add(
            SupportChatMessage(
                id = System.currentTimeMillis(),
                channelId = channelId,
                text = clean,
                isFromUser = true,
                timestamp = timeNow()
            )
        )
        val autoReply = when {
            clean.contains("upi", ignoreCase = true) ->
                "To update your UPI, go to UPI -> Link New UPI, select an active partner like Phonepe or Mobikwik, and link your handle."
            clean.contains("order", ignoreCase = true) || clean.contains("buy", ignoreCase = true) ->
                "Buy orders credit IToken immediately after UTR confirmation. Check Mine -> Buy History for status."
            else ->
                "Ticket received! Our MaxPay support specialist has logged your request (Ref #MX${System.currentTimeMillis() % 10000})."
        }
        list.add(
            SupportChatMessage(
                id = System.currentTimeMillis() + 1,
                channelId = channelId,
                text = autoReply,
                isFromUser = false,
                timestamp = timeNow()
            )
        )
        currentMap[channelId] = list
        _supportChats.value = currentMap
    }

    private fun timeNow(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
