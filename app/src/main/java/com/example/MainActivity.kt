package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SatuStrings
import com.example.ui.AppViewModel
import com.example.ui.components.SatuText
import com.example.ui.components.SatuTopBar
import com.example.ui.satu.*
import com.example.ui.theme.SatuTheme
import com.example.ui.theme.SurfaceIvory
import kotlinx.coroutines.delay

private data class PrimaryNavItem(
    val route: String,
    val labelKey: String,
    val icon: ImageVector
)

private val PRIMARY_NAV_ITEMS = listOf(
    PrimaryNavItem("home", "nav_home", Icons.Default.Home),
    PrimaryNavItem("notes", "nav_notes", Icons.Default.EditNote),
    PrimaryNavItem("calc", "nav_calc", Icons.Default.Calculate),
    PrimaryNavItem("design", "nav_design", Icons.Default.Palette),
    PrimaryNavItem("jual", "nav_jual", Icons.Default.Storefront)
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
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                delay(750)
                showSplash = false
            }

            LaunchedEffect(state.statusBanner) {
                val msg = state.statusBanner
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearBanner()
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                SatuTheme(
                    language = state.language,
                    themeMode = state.themeMode
                ) {
                    var currentRoute by remember { mutableStateOf("home") }
                    var aiPrefillPrompt by remember { mutableStateOf("") }
                    val navigate: (String) -> Unit = { currentRoute = it }

                    BackHandler(enabled = currentRoute != "home") { currentRoute = "home" }

                    Box(modifier = Modifier.fillMaxSize()) {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 600.dp
                            val showBack = currentRoute in setOf("docs", "ai", "settings")

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                                    ) {
                                        PRIMARY_NAV_ITEMS.forEach { item ->
                                            val label = SatuStrings.get(item.labelKey, state.language)
                                            NavigationRailItem(
                                                selected = currentRoute == item.route,
                                                onClick = { navigate(item.route) },
                                                icon = { Icon(item.icon, contentDescription = label) },
                                                label = { SatuText(label, maxLines = 1) },
                                                modifier = Modifier.testTag("rail_${item.route}")
                                            )
                                        }
                                    }
                                }

                                Scaffold(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    containerColor = MaterialTheme.colorScheme.background,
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
                                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                                PRIMARY_NAV_ITEMS.forEach { item ->
                                                    val label = SatuStrings.get(item.labelKey, state.language)
                                                    NavigationBarItem(
                                                        selected = currentRoute == item.route,
                                                        onClick = { navigate(item.route) },
                                                        icon = { Icon(item.icon, contentDescription = label) },
                                                        label = { SatuText(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                                        modifier = Modifier.testTag("nav_${item.route}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    val contentModifier = Modifier.fillMaxSize().padding(innerPadding)
                                    when (currentRoute) {
                                        "home" -> SatuHomeScreen(state, navigate, contentModifier)
                                        "notes" -> SatuNotesScreen(
                                            state.language, state.notes,
                                            onAddNote = { viewModel.addNote(it) },
                                            onUpdateNote = { id, fn -> viewModel.updateNote(id, fn) },
                                            onDeleteNote = { viewModel.deleteNote(it) },
                                            onCreateInvoice = { note -> if (viewModel.createInvoiceFromNote(note) > 0) navigate("docs") },
                                            onAiAnalyzeNote = { prompt -> aiPrefillPrompt = prompt; navigate("ai") },
                                            modifier = contentModifier
                                        )
                                        "calc" -> SatuCalcScreen(
                                            state.language, state.calculator, state.expenses,
                                            onUpdateCalc = { viewModel.updateCalculator(it) },
                                            onCreateDoc = { type -> if (viewModel.createDocumentFromCalculator(type) > 0) navigate("docs") },
                                            onAddExpense = { cat, desc, amt -> viewModel.addExpense(cat, desc, amt) },
                                            onDeleteExpense = { viewModel.deleteExpense(it) },
                                            modifier = contentModifier
                                        )
                                        "design" -> SatuDesignScreen(
                                            state.language, state.profile, state.flags,
                                            onSetBanner = { viewModel.setBanner(it) },
                                            modifier = contentModifier
                                        )
                                        "jual" -> SatuJualScreen(
                                            state.language, state.profile, state.customers, state.products, state.orders,
                                            onAddCustomer = { n, p, a, r -> viewModel.addCustomer(n, p, a, r) },
                                            onDeleteCustomer = { viewModel.deleteCustomer(it) },
                                            onAddProduct = { n, v, pr, c, s -> viewModel.addProduct(n, v, pr, c, s) },
                                            onAdjustStock = { id, d -> viewModel.adjustProductStock(id, d) },
                                            onDeleteProduct = { viewModel.deleteProduct(it) },
                                            onAddOrder = { c, p, i, q, pr, n -> viewModel.addSalesOrder(c, p, i, q, pr, n) },
                                            onUpdateOrderStatus = { id, st -> viewModel.updateOrderStatus(id, st) },
                                            onConvertOrderToInvoice = { order -> viewModel.convertOrderToInvoice(order); navigate("docs") },
                                            onDeleteOrder = { viewModel.deleteOrder(it) },
                                            modifier = contentModifier
                                        )
                                        "docs" -> SatuDocsScreen(
                                            state.language, state.profile, state.invoices,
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
                                            state.language, state.flags, state.aiUsage, state.aiBusy, state.lastAiResponse,
                                            initialPrompt = aiPrefillPrompt,
                                            onRunAi = { p, t -> viewModel.runAiAssistant(p, t) },
                                            onSaveDraftOrder = { viewModel.saveExtractedOrderDraft(it); navigate("jual") },
                                            modifier = contentModifier
                                        )
                                        "settings" -> SatuSettingsScreen(
                                            state.language, state.themeMode, state.profile, state.flags,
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
                                        else -> SatuHomeScreen(state, navigate, contentModifier)
                                    }
                                }
                            }
                        }

                        // Branded Launch Splash using exact original approved img_satu_logo.png
                        AnimatedVisibility(
                            visible = showSplash,
                            exit = fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(SurfaceIvory),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_satu_logo),
                                    contentDescription = stringResource(R.string.cd_satu_logo),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .widthIn(max = 280.dp)
                                        .padding(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
