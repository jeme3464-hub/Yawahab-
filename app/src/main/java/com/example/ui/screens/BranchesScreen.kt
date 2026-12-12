package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Branch
import com.example.ui.components.PrimaryLargeButton
import com.example.ui.components.SampleTagBadge
import com.example.ui.components.SecondaryLargeButton
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.NavyContainerLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondarySlate
import com.example.ui.theme.WarningAmber
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.AccountingUiState
import com.example.ui.viewmodel.PreviewModalType

@Composable
fun BranchesScreen(
    uiState: AccountingUiState,
    onSelectBranch: (String?) -> Unit,
    onOpenModal: (PreviewModalType) -> Unit,
    modifier: Modifier = Modifier
) {
    val consolidatedCash = uiState.branches.sumOf { it.sampleCashBalanceSdg }
    val consolidatedInventory = uiState.branches.sumOf { it.sampleInventoryValueSdg }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("branches_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "شبكة فروع YA WAHAB (${uiState.branches.size} فروع)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        SampleTagBadge(text = "بيانات عرض")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إجمالي النقدية (عينة)",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = CurrencyFormatter.formatSdg(consolidatedCash),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إجمالي المخزون (عينة)",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = CurrencyFormatter.formatSdg(consolidatedInventory),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WarningAmber
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryLargeButton(
                    text = "إضافة فرع جديد",
                    icon = Icons.Filled.AddBusiness,
                    onClick = { onOpenModal(PreviewModalType.NEW_BRANCH) },
                    testTag = "btn_add_branch_preview",
                    modifier = Modifier.weight(1f)
                )
                if (uiState.selectedBranchId != null) {
                    SecondaryLargeButton(
                        text = "عرض كل الفروع",
                        icon = Icons.Filled.Store,
                        onClick = { onSelectBranch(null) },
                        testTag = "btn_reset_all_branches",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        items(uiState.branches, key = { it.id }) { branch ->
            val isActive = uiState.selectedBranchId == branch.id
            BranchCard(
                branch = branch,
                isActive = isActive,
                onActivate = { onSelectBranch(if (isActive) null else branch.id) }
            )
        }
    }
}

@Composable
private fun BranchCard(
    branch: Branch,
    isActive: Boolean,
    onActivate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) BrandGreen else OutlineMist
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) BrandGreen else NavyContainerLight,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Store,
                                contentDescription = branch.nameAr,
                                tint = if (isActive) PureWhite else NavyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = branch.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = TextSecondarySlate,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${branch.cityAr} • رمز ${branch.code}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondarySlate
                            )
                        }
                    }
                }
                SampleTagBadge(text = if (branch.isHeadquarters) "رئيسي • عينة" else "عينة")
            }

            Text(
                text = "${branch.managerLabel} • ${branch.phoneLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondarySlate
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftSlateSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "النقدية (عينة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondarySlate
                        )
                        Text(
                            text = CurrencyFormatter.formatSdg(branch.sampleCashBalanceSdg),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "المخزون (عينة)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondarySlate
                        )
                        Text(
                            text = CurrencyFormatter.formatSdg(branch.sampleInventoryValueSdg),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "هذا الفرع نشط حالياً (اضغط لإلغاء التحديد)",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            PrimaryLargeButton(
                text = if (isActive) "عرض جميع الفروع" else "تفعيل كفرع نشط",
                icon = Icons.Filled.Store,
                onClick = onActivate,
                testTag = "btn_activate_${branch.id}",
                containerColor = if (isActive) NavyContainerLight else NavyPrimary,
                contentColor = if (isActive) NavyPrimary else PureWhite,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
