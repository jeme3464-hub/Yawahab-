package com.example.data.remote

import com.example.data.local.PendingSyncOperation

/**
 * Contract prepared for Stage 2 Firebase Cloud Firestore multi-branch synchronization.
 * In Stage 1 (UI Prototype), the offline stub runs locally with zero network dependency.
 */
interface CloudSyncGateway {
    val isConfigured: Boolean
    suspend fun pushPendingOperations(operations: List<PendingSyncOperation>): CloudSyncResult
    suspend fun pullBranchSnapshot(branchId: String): CloudSyncResult
}

sealed class CloudSyncResult {
    data class NotConfiguredStageOne(val messageAr: String) : CloudSyncResult()
    data class Success(val syncedCount: Int, val syncedAtEpochMs: Long) : CloudSyncResult()
    data class OfflineDeferred(val pendingCount: Int) : CloudSyncResult()
}

object FirestoreCollectionPaths {
    const val COMPANIES = "companies"
    const val COMPANY_ID = "ya_wahab_solar"
    const val BRANCHES = "branches"
    const val INVENTORY = "inventory"
    const val SALES = "sales"
    const val PURCHASES = "purchases"
    const val EXPENSES = "expenses"
}

class StageOneOfflineSyncStub : CloudSyncGateway {
    override val isConfigured: Boolean = false

    override suspend fun pushPendingOperations(operations: List<PendingSyncOperation>): CloudSyncResult {
        return CloudSyncResult.NotConfiguredStageOne(
            messageAr = "المزامنة السحابية مهيأة للمرحلة الثانية عبر Cloud Firestore"
        )
    }

    override suspend fun pullBranchSnapshot(branchId: String): CloudSyncResult {
        return CloudSyncResult.NotConfiguredStageOne(
            messageAr = "التطبيق يعمل حالياً ببيانات العرض المحلية دون اتصال"
        )
    }
}
