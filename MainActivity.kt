package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.EnquiriesScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LargeQuickActionCard
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicProfileScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.theme.CraftTeal
import com.example.ui.theme.CraftTealLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueBg
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaLight
import com.example.ui.theme.TileMistriTheme
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberLight
import com.example.ui.viewmodel.MainViewModel
import com.example.util.AppLang
import com.example.util.AppStrings.tr

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TileMistriTheme {
                TileMistriAppRoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TileMistriAppRoot(vm: MainViewModel = viewModel()) {
    val isReady by vm.isReady.collectAsStateWithLifecycle()
    val lang by vm.lang.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val settings by vm.appSettings.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val stats by vm.dashboardStats.collectAsStateWithLifecycle()
    val rates by vm.rates.collectAsStateWithLifecycle()
    val customerSummaries by vm.customerSummaries.collectAsStateWithLifecycle()
    val customers by vm.customers.collectAsStateWithLifecycle()
    val bills by vm.bills.collectAsStateWithLifecycle()
    val gallery by vm.gallery.collectAsStateWithLifecycle()
    val enquiries by vm.enquiries.collectAsStateWithLifecycle()
    val calcState by vm.calcState.collectAsStateWithLifecycle()
    val pendingBillItems by vm.pendingBillItems.collectAsStateWithLifecycle()
    val preselectedCustomerId by vm.preselectedCustomerId.collectAsStateWithLifecycle()

    val allMasons by vm.allMasons.collectAsStateWithLifecycle()
    val plans by vm.plans.collectAsStateWithLifecycle()
    val totalBills by vm.totalBillCount.collectAsStateWithLifecycle()
    val totalCustomers by vm.totalCustomerCount.collectAsStateWithLifecycle()
    val totalEnquiries by vm.totalEnquiryCount.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by rememberSaveable { mutableStateOf("home") }
    var publicProfileSlug by rememberSaveable { mutableStateOf<String?>(null) }
    var showPublicPortal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    if (!isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Separate Public Customer Profile Website mode
    if (showPublicPortal) {
        PublicProfileScreen(
            initialSlug = publicProfileSlug,
            lang = lang,
            onToggleLang = vm::toggleLanguage,
            onBack = { showPublicPortal = false }
        )
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            appName = settings.appName,
            lang = lang,
            authError = authError,
            onToggleLang = vm::toggleLanguage,
            onLogin = vm::login,
            onRegister = vm::registerMason,
            onOpenCustomerWebsite = {
                publicProfileSlug = null
                showPublicPortal = true
            },
            onClearError = vm::clearAuthError
        )
        return
    }

    val isMason = user.role == "mason"
    val navItems = listOf(
        Triple("home", tr(lang, "होम", "Home"), Icons.Default.Home),
        Triple("calc", tr(lang, "हिसाब", "Calc"), Icons.Default.Calculate),
        Triple("customers", tr(lang, "ग्राहक", "Clients"), Icons.Default.People),
        Triple("bills", tr(lang, "बिल", "Bills"), Icons.Default.ReceiptLong),
        Triple("more", tr(lang, "मेनू", "More"), Icons.Default.Menu)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp && isMason

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = settings.appName,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        TextButton(
                            onClick = vm::toggleLanguage,
                            modifier = Modifier.testTag("topbar_lang_toggle")
                        ) {
                            Text(
                                text = if (lang == AppLang.HI) "English" else "हिंदी",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = {
                                activeTab = "home"
                                vm.logout()
                            },
                            modifier = Modifier.testTag("topbar_logout_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = tr(lang, "लॉगआउट", "Logout"),
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                if (isMason && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        navItems.forEach { (id, label, icon) ->
                            val selected = activeTab == id ||
                                (id == "more" && activeTab in listOf("rates", "gallery", "enquiries", "profile"))
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = id },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_$id")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navItems.forEach { (id, label, icon) ->
                            val selected = activeTab == id ||
                                (id == "more" && activeTab in listOf("rates", "gallery", "enquiries", "profile"))
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = id },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                    ) {
                        if (!isMason) {
                            AdminScreen(
                                settings = settings,
                                plans = plans,
                                masons = allMasons,
                                totalBills = totalBills,
                                totalCustomers = totalCustomers,
                                totalEnquiries = totalEnquiries,
                                lang = lang,
                                onSaveSettings = vm::saveAdminSettings,
                                onToggleMasonActive = vm::toggleMasonActive,
                                onToggleMasonVerified = vm::toggleMasonVerified,
                                onUpdatePlan = vm::updateSubscriptionPlan,
                                onOpenPublicProfile = { slug ->
                                    publicProfileSlug = slug
                                    showPublicPortal = true
                                }
                            )
                        } else {
                            when (activeTab) {
                                "home" -> HomeDashboardScreen(
                                    user = user,
                                    stats = stats,
                                    settings = settings,
                                    gallery = gallery,
                                    lang = lang,
                                    onNavigateTab = { activeTab = it },
                                    onOpenPublicPreview = { slug ->
                                        publicProfileSlug = slug
                                        showPublicPortal = true
                                    },
                                    onShowToast = vm::showToast
                                )

                                "calc" -> CalculatorScreen(
                                    calcState = calcState,
                                    rates = rates,
                                    lang = lang,
                                    onAddArea = vm::addCalcArea,
                                    onRemoveArea = vm::removeCalcArea,
                                    onAddDoorWindowEntry = vm::addDoorWindowEntry,
                                    onUpdateDoorWindowEntry = vm::updateDoorWindowEntry,
                                    onRemoveDoorWindowEntry = vm::removeDoorWindowEntry,
                                    onUpdateTileRate = vm::updateCalcRate,
                                    onUpdateBoxParams = vm::updateBoxParams,
                                    onAddExtra = vm::addCalcExtra,
                                    onRemoveExtra = vm::removeCalcExtra,
                                    onPushToBill = {
                                        if (vm.prepareBillFromCalculator()) {
                                            activeTab = "bills"
                                        }
                                    }
                                )

                                "customers" -> CustomersScreen(
                                    customers = customerSummaries,
                                    lang = lang,
                                    onSaveCustomer = vm::saveCustomer,
                                    onDeleteCustomer = vm::deleteCustomer,
                                    onCreateBillForCustomer = { custId ->
                                        vm.prepareBillForCustomer(custId)
                                        activeTab = "bills"
                                    }
                                )

                                "bills" -> BillsScreen(
                                    mason = user,
                                    bills = bills,
                                    customers = customers,
                                    rates = rates,
                                    pendingBillItems = pendingBillItems,
                                    preselectedCustomerId = preselectedCustomerId,
                                    consumePending = vm::consumePendingBillData,
                                    lang = lang,
                                    onCreateBill = vm::createBill,
                                    onUpdatePayment = vm::updateBillPayment,
                                    onDeleteBill = vm::deleteBill
                                )

                                "rates" -> RatesScreen(
                                    rates = rates,
                                    lang = lang,
                                    onSaveRate = vm::saveRate,
                                    onDeleteRate = vm::deleteRate,
                                    onBack = { activeTab = "more" }
                                )

                                "gallery" -> GalleryScreen(
                                    photos = gallery,
                                    lang = lang,
                                    onUploadPhoto = vm::uploadGalleryPhoto,
                                    onTogglePublic = vm::togglePhotoPublic,
                                    onDeletePhoto = vm::deleteGalleryPhoto,
                                    onBack = { activeTab = "more" }
                                )

                                "enquiries" -> EnquiriesScreen(
                                    enquiries = enquiries,
                                    lang = lang,
                                    onUpdateStatus = vm::updateEnquiryStatus,
                                    onConvertToCustomer = vm::convertEnquiryToCustomer,
                                    onDeleteEnquiry = vm::deleteEnquiry,
                                    onBack = { activeTab = "more" }
                                )

                                "profile" -> ProfileScreen(
                                    user = user,
                                    settings = settings,
                                    lang = lang,
                                    onSaveProfile = vm::updateProfile,
                                    onBack = { activeTab = "more" }
                                )

                                "more" -> MoreMenuScreen(
                                    lang = lang,
                                    newEnquiriesCount = stats.newEnquiriesCount,
                                    onSelect = { activeTab = it },
                                    onOpenPublicWebsite = {
                                        publicProfileSlug = user.slug
                                        showPublicPortal = true
                                    },
                                    onBack = { activeTab = "home" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuScreen(
    lang: AppLang,
    newEnquiriesCount: Int,
    onSelect: (String) -> Unit,
    onOpenPublicWebsite: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = tr(lang, "☰ अन्य सुविधाएं (More Tools)", "☰ More Tools"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LargeQuickActionCard(
                icon = Icons.Default.AttachMoney,
                title = tr(lang, "काम के रेट", "Work Rates"),
                subtitle = tr(lang, "रेट जोड़ें/बदलें", "Manage rates"),
                tint = Terracotta,
                bgTint = TerracottaLight,
                onClick = { onSelect("rates") },
                testTag = "more_rates",
                modifier = Modifier.weight(1f)
            )
            LargeQuickActionCard(
                icon = Icons.Default.PhotoLibrary,
                title = tr(lang, "फोटो गैलरी", "Photo Gallery"),
                subtitle = tr(lang, "काम के फोटो", "Upload & share"),
                tint = InfoBlue,
                bgTint = InfoBlueBg,
                onClick = { onSelect("gallery") },
                testTag = "more_gallery",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LargeQuickActionCard(
                icon = Icons.Default.MailOutline,
                title = tr(lang, "ग्राहक ऑर्डर", "Enquiries"),
                subtitle = tr(lang, "$newEnquiriesCount नई पूछताछ", "$newEnquiriesCount New"),
                tint = DangerRed,
                bgTint = Color(0xFFFEE2E2),
                onClick = { onSelect("enquiries") },
                testTag = "more_enquiries",
                modifier = Modifier.weight(1f)
            )
            LargeQuickActionCard(
                icon = Icons.Default.Person,
                title = tr(lang, "मेरी प्रोफाइल", "My Profile"),
                subtitle = tr(lang, "फोटो, नंबर, बायो", "Photo & bio"),
                tint = CraftTeal,
                bgTint = CraftTealLight,
                onClick = { onSelect("profile") },
                testTag = "more_profile",
                modifier = Modifier.weight(1f)
            )
        }

        LargeQuickActionCard(
            icon = Icons.Default.Public,
            title = tr(lang, "मेरी पब्लिक ग्राहक वेबसाइट देखें", "Open Public Customer Profile Website"),
            subtitle = tr(lang, "ग्राहक को क्या दिखता है (रेट व बिल छुपे रहेंगे)", "Customer view (rates & bills hidden)"),
            tint = WarmAmber,
            bgTint = WarmAmberLight,
            onClick = onOpenPublicWebsite,
            testTag = "more_public_website",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
