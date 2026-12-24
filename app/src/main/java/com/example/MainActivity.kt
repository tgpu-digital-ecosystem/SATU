package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.components.SatuTopBar
import com.example.ui.satu.*
import com.example.ui.theme.SatuTheme

private data class PrimaryNavItem(
    val route: String,
    val labelMs: String,
    val labelEn: String,
    val labelAr: String,
    val icon: ImageVector
)

private val PRIMARY_NAV_ITEMS = listOf(
    PrimaryNavItem("home", "Utama", "Home", "الرئيسية", Icons.Default.Home),
    PrimaryNavItem("notes", "Nota", "Notes", "ملاحظات", Icons.Default.EditNote),
    PrimaryNavItem("calc", "Kira", "Calc", "الحاسبة", Icons.Default.Calculate),
    PrimaryNavItem("design", "Reka", "Design", "التصميم", Icons.Default.Palette),
    PrimaryNavItem("jual", "Jual", "Sell", "المبيعات", Icons.Default.Storefront)
)

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val layoutDir = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(state.statusBanner) {
                val msg = state.statusBanner
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearBanner()
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                SatuTheme(
                    isArabic = state.language.isRtl,
                    themeMode = state.themeMode
                ) {
                    var currentRoute by remember { mutableStateOf("home") }
                    var aiPrefillPrompt by remember { mutableStateOf("") }

                    val navigate: (String) -> Unit = { target ->
                        currentRoute = target
                    }

                    BackHandler(enabled = currentRoute != "home") {
                        currentRoute = "home"
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp
                        val showBack = currentRoute in setOf("docs", "ai", "settings")

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useRail) {
                                NavigationRail(
                                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                                ) {
                                    PRIMARY_NAV_ITEMS.forEach { item ->
                                        val label = when (state.language) {
                                            AppLanguage.MS -> item.labelMs
                                            AppLanguage.EN -> item.labelEn
                                            AppLanguage.AR -> item.labelAr
                                        }
                                        NavigationRailItem(
                                            selected = currentRoute == item.route,
                                            onClick = { navigate(item.route) },
                                            icon = { Icon(item.icon, contentDescription = label) },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("rail_${item.route}")
                                        )
                                    }
                                }
                            }

                            Scaffold(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    SatuTopBar(
                                        language = state.language,
                                        showBack = showBack,
                                        onBack = { navigate("home") },
                                        onLanguageChange = { viewModel.setLanguage(it) },
                                        onOpenAi = { navigate("ai") },
                                        onOpenSettings = { navigate("settings") }
                                    )
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar {
                                            PRIMARY_NAV_ITEMS.forEach { item ->
                                                val label = when (state.language) {
                                                    AppLanguage.MS -> item.labelMs
                                                    AppLanguage.EN -> item.labelEn
                                                    AppLanguage.AR -> item.labelAr
                                                }
                                                NavigationBarItem(
                                                    selected = currentRoute == item.route,
                                                    onClick = { navigate(item.route) },
                                                    icon = { Icon(item.icon, contentDescription = label) },
                                                    label = { Text(label, maxLines = 1) },
                                                    modifier = Modifier.testTag("nav_${item.route}")
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                val contentModifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                when (currentRoute) {
                                    "home" -> SatuHomeScreen(
                                        state = state,
                                        onNavigate = navigate,
                                        modifier = contentModifier
                                    )
                                    "notes" -> SatuNotesScreen(
                                        language = state.language,
                                        notes = state.notes,
                                        onAddNote = { viewModel.addNote(it) },
                                        onUpdateNote = { id, fn -> viewModel.updateNote(id, fn) },
                                        onDeleteNote = { viewModel.deleteNote(it) },
                                        onCreateInvoice = { note ->
                                            viewModel.createInvoiceFromNote(note)
                                            navigate("docs")
                                        },
                                        onAiAnalyzeNote = { prompt ->
                                            aiPrefillPrompt = prompt
                                            navigate("ai")
                                        },
                                        modifier = contentModifier
                                    )
                                    "calc" -> SatuCalcScreen(
                                        language = state.language,
                                        calc = state.calculator,
                                        expenses = state.expenses,
                                        onUpdateCalc = { viewModel.updateCalculator(it) },
                                        onCreateDoc = { type ->
                                            viewModel.createDocumentFromCalculator(type)
                                            navigate("docs")
                                        },
                                        onAddExpense = { cat, desc, amt -> viewModel.addExpense(cat, desc, amt) },
                                        onDeleteExpense = { viewModel.deleteExpense(it) },
                                        modifier = contentModifier
                                    )
                                    "design" -> SatuDesignScreen(
                                        language = state.language,
                                        profile = state.profile,
                                        flags = state.flags,
                                        onSetBanner = { viewModel.setBanner(it) },
                                        modifier = contentModifier
                                    )
                                    "jual" -> SatuJualScreen(
                                        language = state.language,
                                        profile = state.profile,
                                        customers = state.customers,
                                        products = state.products,
                                        orders = state.orders,
                                        onAddCustomer = { n, p, a, r -> viewModel.addCustomer(n, p, a, r) },
                                        onDeleteCustomer = { viewModel.deleteCustomer(it) },
                                        onAddProduct = { n, v, pr, c, s -> viewModel.addProduct(n, v, pr, c, s) },
                                        onAdjustStock = { id, d -> viewModel.adjustProductStock(id, d) },
                                        onDeleteProduct = { viewModel.deleteProduct(it) },
                                        onAddOrder = { c, p, i, q, pr, n -> viewModel.addSalesOrder(c, p, i, q, pr, n) },
                                        onUpdateOrderStatus = { id, st -> viewModel.updateOrderStatus(id, st) },
                                        onConvertOrderToInvoice = { order ->
                                            viewModel.convertOrderToInvoice(order)
                                            navigate("docs")
                                        },
                                        onDeleteOrder = { viewModel.deleteOrder(it) },
                                        modifier = contentModifier
                                    )
                                    "docs" -> SatuDocsScreen(
                                        language = state.language,
                                        profile = state.profile,
                                        invoices = state.invoices,
                                        onAddDocument = { viewModel.addDocument(it) },
                                        onUpdateInvoice = { id, fn -> viewModel.updateInvoice(id, fn) },
                                        onAddLineItem = { viewModel.addLineItem(it) },
                                        onUpdateLineItem = { invId, itemId, fn -> viewModel.updateLineItem(invId, itemId, fn) },
                                        onRemoveLineItem = { invId, itemId -> viewModel.removeLineItem(invId, itemId) },
                                        onConvertQuotation = { viewModel.convertQuotationToInvoice(it) },
                                        onMarkPaid = { viewModel.markInvoicePaid(it) },
                                        onDeleteInvoice = { viewModel.deleteInvoice(it) },
                                        modifier = contentModifier
                                    )
                                    "ai" -> SatuAiScreen(
                                        language = state.language,
                                        flags = state.flags,
                                        usage = state.aiUsage,
                                        aiBusy = state.aiBusy,
                                        lastResponse = state.lastAiResponse,
                                        initialPrompt = aiPrefillPrompt,
                                        onRunAi = { p, t -> viewModel.runAiAssistant(p, t) },
                                        onSaveDraftOrder = {
                                            viewModel.saveExtractedOrderDraft(it)
                                            navigate("jual")
                                        },
                                        modifier = contentModifier
                                    )
                                    "settings" -> SatuSettingsScreen(
                                        language = state.language,
                                        themeMode = state.themeMode,
                                        profile = state.profile,
                                        flags = state.flags,
                                        onLanguageChange = { viewModel.setLanguage(it) },
                                        onThemeModeChange = { viewModel.setThemeMode(it) },
                                        onUpdateProfile = { viewModel.updateProfile(it) },
                                        onUpdateFlags = { viewModel.updateFlags(it) },
                                        onBuildBackupJson = { viewModel.buildBackupJson() },
                                        onBuildSalesCsv = { viewModel.buildSalesCsv() },
                                        onRestoreBackupJson = { viewModel.restoreBackupJson(it) },
                                        onWipeSatuLocalData = { viewModel.wipeSatuLocalDataOnly() },
                                        onSetBanner = { viewModel.setBanner(it) },
                                        modifier = contentModifier
                                    )
                                    else -> SatuHomeScreen(state = state, onNavigate = navigate, modifier = contentModifier)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
