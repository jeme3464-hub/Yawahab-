package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.EditInventoryItemModal
import com.example.ui.components.NavigationHubModalSheet
import com.example.ui.components.NewBranchPreviewModal
import com.example.ui.components.NewExpensePreviewModal
import com.example.ui.components.NewInventoryPreviewModal
import com.example.ui.components.NewPurchasePreviewModal
import com.example.ui.components.NewSalePreviewModal
import com.example.ui.components.StockMovementModal
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.BranchesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.PurchasesScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SalesScreen
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AccountingViewModel
import com.example.ui.viewmodel.PreviewModalType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YaWahabApp(
    viewModel: AccountingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = AppDestination.fromRoute(backStackEntry?.destination?.route)

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var branchMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.previewNoticeMessage) {
        val message = uiState.previewNoticeMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearNotice()
        }
    }

    val navigateTo: (AppDestination) -> Unit = { dest ->
        if (dest.route != currentDestination.route) {
            navController.navigate(dest.route) {
                popUpTo(AppDestination.DASHBOARD.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = PureWhite,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                // Drawer Official Brand Header
                Surface(
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PureWhite,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_yawahab_official_logo),
                                        contentDescription = "شعار YA WAHAB الرسمي",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "YA WAHAB",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "للأنشطة المتعددة والإستثمار المحدودة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = WarningAmber
                                ) {
                                    Text(
                                        text = "TEST VERSION",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "الفرع: ${uiState.selectedBranchNameAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(BrandGreen)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppDestination.entries.forEach { dest ->
                        val selected = dest == currentDestination
                        NavigationDrawerItem(
                            selected = selected,
                            onClick = {
                                navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.titleAr
                                )
                            },
                            label = {
                                Text(
                                    text = dest.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = NavyPrimary,
                                selectedIconColor = PureWhite,
                                selectedTextColor = PureWhite,
                                unselectedContainerColor = Color.Transparent,
                                unselectedIconColor = NavyPrimary,
                                unselectedTextColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("drawer_${dest.testTag}")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "نسخة اختبارية (TEST VERSION) • تخزين محلي (SDG)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondarySlate,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 840.dp

            Scaffold(
                containerColor = PureWhite,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyPrimary,
                            titleContentColor = PureWhite,
                            navigationIconContentColor = PureWhite,
                            actionIconContentColor = PureWhite
                        ),
                        navigationIcon = {
                            if (!isExpandedScreen) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("btn_open_drawer")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = "فتح قائمة التنقل"
                                    )
                                }
                            }
                        },
                        title = {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = currentDestination.titleAr,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = WarningAmber
                                    ) {
                                        Text(
                                            text = "TEST",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "YA WAHAB ACCOUNTING • نسخة اختبارية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.82f),
                                    maxLines = 1
                                )
                            }
                        },
                        actions = {
                            Box {
                                Surface(
                                    onClick = { branchMenuExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = PureWhite.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .testTag("btn_topbar_branch_selector")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Store,
                                            contentDescription = "اختيار الفرع",
                                            tint = WarningAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = uiState.selectedBranchId?.let { id ->
                                                uiState.branches.firstOrNull { it.id == id }?.cityAr
                                            } ?: "كل الفروع",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            maxLines = 1
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = branchMenuExpanded,
                                    onDismissRequest = { branchMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("جميع الفروع (الموحد)") },
                                        onClick = {
                                            viewModel.selectBranch(null)
                                            branchMenuExpanded = false
                                        }
                                    )
                                    uiState.branches.forEach { branch ->
                                        DropdownMenuItem(
                                            text = { Text(branch.nameAr) },
                                            onClick = {
                                                viewModel.selectBranch(branch.id)
                                                branchMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isExpandedScreen) {
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 6.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppDestination.bottomBarPrimaryDestinations.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.titleAr
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        selectedTextColor = NavyPrimary,
                                        indicatorColor = NavyContainerLight,
                                        unselectedIconColor = NavyPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = TextSecondarySlate
                                    ),
                                    modifier = Modifier.testTag("bottom_${dest.testTag}")
                                )
                            }

                            val isSecondaryActive = currentDestination in listOf(
                                AppDestination.PURCHASES,
                                AppDestination.EXPENSES,
                                AppDestination.BRANCHES
                            )
                            NavigationBarItem(
                                selected = isSecondaryActive,
                                onClick = { viewModel.openModal(PreviewModalType.NAVIGATION_HUB) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Apps,
                                        contentDescription = "القائمة الكاملة"
                                    )
                                },
                                label = {
                                    Text(
                                        text = "الأقسام",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = NavyContainerLight,
                                    unselectedIconColor = NavyPrimary.copy(alpha = 0.6f),
                                    unselectedTextColor = TextSecondarySlate
                                ),
                                modifier = Modifier.testTag("bottom_nav_hub")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpandedScreen) {
                        NavigationRail(
                            containerColor = PureWhite,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.titleAr
                                        )
                                    },
                                    label = { Text(dest.titleAr) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        selectedTextColor = NavyPrimary,
                                        indicatorColor = NavyContainerLight
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppDestination.DASHBOARD.route,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                        ) {
                            composable(AppDestination.DASHBOARD.route) {
                                DashboardScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onNavigate = navigateTo,
                                    onOpenModal = viewModel::openModal
                                )
                            }
                            composable(AppDestination.INVENTORY.route) {
                                InventoryScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onSearchQueryChange = viewModel::updateInventorySearch,
                                    onSelectCategory = viewModel::selectSolarCategory,
                                    onOpenModal = viewModel::openModal,
                                    onEditItem = viewModel::openEditProduct,
                                    onRecordMovement = viewModel::openStockMovement
                                )
                            }
                            composable(AppDestination.SALES.route) {
                                SalesScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onSelectPaymentFilter = viewModel::selectPaymentFilter,
                                    onOpenModal = viewModel::openModal
                                )
                            }
                            composable(AppDestination.PURCHASES.route) {
                                PurchasesScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onOpenModal = viewModel::openModal
                                )
                            }
                            composable(AppDestination.EXPENSES.route) {
                                ExpensesScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onSelectExpenseCategory = viewModel::selectExpenseCategory,
                                    onOpenModal = viewModel::openModal
                                )
                            }
                            composable(AppDestination.BRANCHES.route) {
                                BranchesScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch,
                                    onOpenModal = viewModel::openModal
                                )
                            }
                            composable(AppDestination.REPORTS.route) {
                                ReportsScreen(
                                    uiState = uiState,
                                    onSelectBranch = viewModel::selectBranch
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    when (uiState.activeModal) {
        PreviewModalType.NONE -> Unit
        PreviewModalType.NAVIGATION_HUB -> {
            NavigationHubModalSheet(
                currentDestination = currentDestination,
                onNavigate = navigateTo,
                onDismiss = viewModel::closeModal
            )
        }
        PreviewModalType.NEW_SALE -> {
            NewSalePreviewModal(
                branches = uiState.branches,
                inventoryItems = uiState.allInventoryItems,
                selectedBranchId = uiState.selectedBranchId,
                onSubmit = viewModel::submitPreviewSale,
                onDismiss = viewModel::closeModal
            )
        }
        PreviewModalType.NEW_PURCHASE -> {
            NewPurchasePreviewModal(
                branches = uiState.branches,
                inventoryItems = uiState.allInventoryItems,
                selectedBranchId = uiState.selectedBranchId,
                onSubmit = viewModel::submitPreviewPurchase,
                onDismiss = viewModel::closeModal
            )
        }
        PreviewModalType.NEW_EXPENSE -> {
            NewExpensePreviewModal(
                branches = uiState.branches,
                selectedBranchId = uiState.selectedBranchId,
                onSubmit = viewModel::submitPreviewExpense,
                onDismiss = viewModel::closeModal
            )
        }
        PreviewModalType.NEW_INVENTORY_ITEM -> {
            NewInventoryPreviewModal(
                branches = uiState.branches,
                selectedBranchId = uiState.selectedBranchId,
                onSubmit = viewModel::submitPreviewInventoryItem,
                onDismiss = viewModel::closeModal
            )
        }
        PreviewModalType.EDIT_INVENTORY_ITEM -> {
            val item = uiState.activeInventoryItem
            if (item != null) {
                EditInventoryItemModal(
                    item = item,
                    branches = uiState.branches,
                    onSubmit = viewModel::submitEditInventoryItem,
                    onDismiss = viewModel::closeModal
                )
            }
        }
        PreviewModalType.STOCK_MOVEMENT -> {
            val item = uiState.activeInventoryItem
            if (item != null) {
                StockMovementModal(
                    item = item,
                    onSubmit = viewModel::submitStockMovement,
                    onDismiss = viewModel::closeModal
                )
            }
        }
        PreviewModalType.NEW_BRANCH -> {
            NewBranchPreviewModal(
                onSubmit = viewModel::submitPreviewBranch,
                onDismiss = viewModel::closeModal
            )
        }
    }
}
