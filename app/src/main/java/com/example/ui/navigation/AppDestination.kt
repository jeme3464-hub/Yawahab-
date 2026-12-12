package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Store
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val titleAr: String,
    val subtitleAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DASHBOARD(
        route = "dashboard",
        titleAr = "لوحة التحكم",
        subtitleAr = "الملخص المالي والأرصدة",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    INVENTORY(
        route = "inventory",
        titleAr = "المخزون",
        subtitleAr = "الألواح والمحولات والبطاريات",
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_inventory"
    ),
    SALES(
        route = "sales",
        titleAr = "المبيعات",
        subtitleAr = "فواتير البيع والتحصيل",
        selectedIcon = Icons.Filled.PointOfSale,
        unselectedIcon = Icons.Outlined.PointOfSale,
        testTag = "nav_sales"
    ),
    PURCHASES(
        route = "purchases",
        titleAr = "المشتريات",
        subtitleAr = "توريدات الموردين والشحن",
        selectedIcon = Icons.Filled.LocalShipping,
        unselectedIcon = Icons.Outlined.LocalShipping,
        testTag = "nav_purchases"
    ),
    EXPENSES(
        route = "expenses",
        titleAr = "المصروفات",
        subtitleAr = "المصروفات التشغيلية والإدارية",
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_expenses"
    ),
    BRANCHES(
        route = "branches",
        titleAr = "الفروع",
        subtitleAr = "إدارة فروع الشركة",
        selectedIcon = Icons.Filled.Store,
        unselectedIcon = Icons.Outlined.Store,
        testTag = "nav_branches"
    ),
    REPORTS(
        route = "reports",
        titleAr = "التقارير",
        subtitleAr = "مؤشرات الأداء والمخزون",
        selectedIcon = Icons.Filled.Assessment,
        unselectedIcon = Icons.Outlined.Assessment,
        testTag = "nav_reports"
    );

    companion object {
        val bottomBarPrimaryDestinations = listOf(DASHBOARD, INVENTORY, SALES, REPORTS)

        fun fromRoute(route: String?): AppDestination {
            return entries.firstOrNull { it.route == route } ?: DASHBOARD
        }
    }
}
