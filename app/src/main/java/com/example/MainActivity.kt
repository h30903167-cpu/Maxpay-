package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.FloatingSupportButton
import com.example.ui.components.MainTab
import com.example.ui.components.MaxPayBottomBar
import com.example.ui.screens.BuyHistoryScreen
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.CustomerServiceScreen
import com.example.ui.screens.EventCenterScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LinkNewUpiScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MineScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SellHistoryScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.screens.TransferHistoryScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.UpiScreen
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxPayTheme
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.viewmodel.MaxPayViewModel

private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val BUY = "buy"
    const val UPI = "upi"
    const val TEAM = "team"
    const val MINE = "mine"
    const val LINK_NEW_UPI = "link_new_upi"
    const val BUY_HISTORY = "buy_history"
    const val SELL_HISTORY = "sell_history"
    const val TRANSFER_HISTORY = "transfer_history"
    const val CUSTOMER_SERVICE = "customer_service"
    const val EVENT_CENTER = "event_center"
    const val TUTORIAL = "tutorial"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaxPayTheme {
                MaxPayApp()
            }
        }
    }
}

@Composable
fun MaxPayApp(viewModel: MaxPayViewModel = viewModel()) {
    val isInitializing by viewModel.isInitializing.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val prefilledCredentials by viewModel.prefilledCredentials.collectAsStateWithLifecycle()
    val availableOrders by viewModel.availableOrders.collectAsStateWithLifecycle()
    val orderHistory by viewModel.orderHistory.collectAsStateWithLifecycle()
    val upiAccounts by viewModel.upiAccounts.collectAsStateWithLifecycle()
    val transferHistory by viewModel.transferHistory.collectAsStateWithLifecycle()
    val supportChats by viewModel.supportChats.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (isInitializing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaxBgDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaxBluePrimary)
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.LOGIN

    val mainTabRoutes = remember {
        setOf(Routes.HOME, Routes.BUY, Routes.UPI, Routes.TEAM, Routes.MINE)
    }
    val showBottomBar = currentRoute in mainTabRoutes && currentUser != null

    val navigateToTab: (String) -> Unit = { tabRoute ->
        navController.navigate(tabRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val startDest = if (currentUser != null) Routes.HOME else Routes.LOGIN

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxBgDark)
    ) {
        NavHost(
            navController = navController,
            startDestination = startDest,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    prefilledPhone = prefilledCredentials.first,
                    prefilledPassword = prefilledCredentials.second,
                    onLogin = { phone, password, savePassword ->
                        viewModel.login(phone, password, savePassword) {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    },
                    onForgotPassword = { phone, newPass, onDone ->
                        viewModel.resetPassword(phone, newPass, onDone)
                    },
                    onGoRegister = {
                        navController.navigate(Routes.REGISTER)
                    },
                    onShowMessage = { viewModel.showMessage(it) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegister = { phone, password, confirm, inviter, captchaVerified ->
                        viewModel.register(phone, password, confirm, inviter, captchaVerified) {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    },
                    onGoLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.HOME) {
                val user = currentUser
                if (user != null) {
                    HomeScreen(
                        user = user,
                        upiAccounts = upiAccounts,
                        onGoBuy = { navigateToTab(Routes.BUY) },
                        onGoBuyHistory = { navController.navigate(Routes.BUY_HISTORY) },
                        onGoSellHistory = { navController.navigate(Routes.SELL_HISTORY) },
                        onGoLinkUpi = { navController.navigate(Routes.LINK_NEW_UPI) },
                        onToggleAutoSelling = { viewModel.toggleAutoSelling(it) },
                        onCreateSellOrder = { amount, upi, onDone ->
                            viewModel.createSellOrder(amount, upi, onDone)
                        },
                        onUpdateOrderSize = { min, max, onDone ->
                            viewModel.updateOrderSize(min, max, onDone)
                        },
                        onOpenEventCenter = { navController.navigate(Routes.EVENT_CENTER) }
                    )
                }
            }

            composable(Routes.BUY) {
                BuyScreen(
                    orders = availableOrders,
                    upiAccounts = upiAccounts,
                    onCompleteBuyOrder = { order, utr, wallet ->
                        viewModel.completeBuyOrder(order, utr, wallet)
                    },
                    onCancelBuyOrder = { order ->
                        viewModel.cancelBuyOrder(order)
                    },
                    onRefreshOrders = { viewModel.refreshMarketOrders() }
                )
            }

            composable(Routes.UPI) {
                UpiScreen(
                    upiAccounts = upiAccounts,
                    onOpenTutorial = { navController.navigate(Routes.TUTORIAL) },
                    onOpenLinkNewUpi = { navController.navigate(Routes.LINK_NEW_UPI) },
                    onToggleUpiActive = { viewModel.toggleUpiActive(it) },
                    onDeleteUpi = { viewModel.deleteUpiAccount(it) }
                )
            }

            composable(Routes.TEAM) {
                val user = currentUser
                if (user != null) {
                    TeamScreen(
                        user = user,
                        onShowMessage = { viewModel.showMessage(it) }
                    )
                }
            }

            composable(Routes.MINE) {
                val user = currentUser
                if (user != null) {
                    MineScreen(
                        user = user,
                        onGoSellHistory = { navController.navigate(Routes.SELL_HISTORY) },
                        onGoBuyHistory = { navController.navigate(Routes.BUY_HISTORY) },
                        onGoTransferHistory = { navController.navigate(Routes.TRANSFER_HISTORY) },
                        onGoEventCenter = { navController.navigate(Routes.EVENT_CENTER) },
                        onGoTutorial = { navController.navigate(Routes.TUTORIAL) },
                        onGoOfficialService = { navController.navigate(Routes.CUSTOMER_SERVICE) },
                        onUpdateOrderSize = { min, max, onDone ->
                            viewModel.updateOrderSize(min, max, onDone)
                        },
                        onModifyPassword = { oldP, newP, onDone ->
                            viewModel.modifyPassword(oldP, newP, onDone)
                        },
                        onTransferItoken = { recipientId, amt, note, onDone ->
                            viewModel.transferItoken(recipientId, amt, note, onDone)
                        },
                        onSignOut = {
                            viewModel.signOut {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }

            composable(Routes.LINK_NEW_UPI) {
                LinkNewUpiScreen(
                    userPhone = currentUser?.phone ?: "9031290589",
                    onBack = { navController.popBackStack() },
                    onLinkUpi = { partner, upiId, mode, onDone ->
                        viewModel.linkUpiAccount(partner, upiId, mode, onDone)
                    },
                    onShowMessage = { viewModel.showMessage(it) }
                )
            }

            composable(Routes.BUY_HISTORY) {
                BuyHistoryScreen(
                    history = orderHistory,
                    onBack = { navController.popBackStack() },
                    onOpenSupport = { navController.navigate(Routes.CUSTOMER_SERVICE) }
                )
            }

            composable(Routes.SELL_HISTORY) {
                val user = currentUser
                if (user != null) {
                    SellHistoryScreen(
                        user = user,
                        history = orderHistory,
                        upiAccounts = upiAccounts,
                        onCreateSellOrder = { amount, upi, onDone ->
                            viewModel.createSellOrder(amount, upi, onDone)
                        },
                        onGoLinkUpi = { navController.navigate(Routes.LINK_NEW_UPI) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.TRANSFER_HISTORY) {
                val user = currentUser
                if (user != null) {
                    TransferHistoryScreen(
                        user = user,
                        transfers = transferHistory,
                        onTransferItoken = { recipientId, amt, note, onDone ->
                            viewModel.transferItoken(recipientId, amt, note, onDone)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.CUSTOMER_SERVICE) {
                CustomerServiceScreen(
                    supportChats = supportChats,
                    onSendMessage = { channelId, text ->
                        viewModel.sendSupportMessage(channelId, text)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.EVENT_CENTER) {
                EventCenterScreen(
                    onGoBuy = {
                        navController.popBackStack()
                        navigateToTab(Routes.BUY)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.TUTORIAL) {
                TutorialScreen(onBack = { navController.popBackStack() })
            }
        }

        // Persistent floating support headset & bottom nav on the 5 main tabs
        if (showBottomBar) {
            FloatingSupportButton(
                onClick = { navController.navigate(Routes.CUSTOMER_SERVICE) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 86.dp)
            )

            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                MaxPayBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { tab ->
                        navigateToTab(
                            when (tab) {
                                MainTab.HOME -> Routes.HOME
                                MainTab.BUY -> Routes.BUY
                                MainTab.UPI -> Routes.UPI
                                MainTab.TEAM -> Routes.TEAM
                                MainTab.MINE -> Routes.MINE
                            }
                        )
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showBottomBar) 74.dp else 20.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MaxSurfaceElevated,
                contentColor = MaxTextPrimary
            )
        }
    }
}
