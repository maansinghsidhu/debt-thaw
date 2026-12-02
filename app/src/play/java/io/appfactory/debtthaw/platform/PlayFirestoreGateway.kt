package io.appfactory.debtthaw.platform

import android.content.Context
import kotlinx.coroutines.tasks.await

internal data class FirestoreBackupDocument(
    val updatedAtMs: Long,
    val payloadJson: String,
    val itemCount: Int,
)

internal interface PlayFirestoreGateway {
    fun isReady(): Boolean

    suspend fun writeBackupAndPreferences(
        uid: String,
        updatedAtMs: Long,
        payloadJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    )

    suspend fun readLatestBackup(uid: String): FirestoreBackupDocument?

    suspend fun deleteUserDocuments(uid: String)
}

internal class LivePlayFirestoreGateway(private val context: Context) : PlayFirestoreGateway {
    override fun isReady(): Boolean = PlayFirebaseEnv.isFirebaseInitialized(context)

    override suspend fun writeBackupAndPreferences(
        uid: String,
        updatedAtMs: Long,
        payloadJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ) {
        val db = PlayFirebaseEnv.isolatedFirestore()
        val userRef = db.collection("users").document(uid)
        val backupData =
            mapOf(
                "updatedAtMs" to updatedAtMs,
                "payloadJson" to payloadJson,
                "itemCount" to itemCount.coerceIn(0, MAX_ITEM_COUNT),
            )
        val prefsData = preferencesMap + ("updatedAtMs" to updatedAtMs)

        val batch = db.batch()
        batch.set(userRef.collection("backups").document("latest"), backupData)
        batch.set(userRef.collection("preferences").document("app"), prefsData)
        batch.commit().await()
    }

    override suspend fun readLatestBackup(uid: String): FirestoreBackupDocument? {
        val snapshot =
            PlayFirebaseEnv
                .isolatedFirestore()
                .collection("users")
                .document(uid)
                .collection("backups")
                .document("latest")
                .get()
                .await()
        if (!snapshot.exists()) return null
        val payloadJson = snapshot.getString("payloadJson") ?: return null
        val updatedAtMs = snapshot.getLong("updatedAtMs") ?: 0L
        val itemCount = (snapshot.getLong("itemCount") ?: 0L).toInt()
        return FirestoreBackupDocument(
            updatedAtMs = updatedAtMs,
            payloadJson = payloadJson,
            itemCount = itemCount,
        )
    }

    override suspend fun deleteUserDocuments(uid: String) {
        val db = PlayFirebaseEnv.isolatedFirestore()
        val userRef = db.collection("users").document(uid)
        val backups = userRef.collection("backups").get().await()
        val prefs = userRef.collection("preferences").get().await()
        if (backups.isEmpty && prefs.isEmpty) return

        val batch = db.batch()
        backups.documents.forEach { batch.delete(it.reference) }
        prefs.documents.forEach { batch.delete(it.reference) }
        batch.commit().await()
    }

    private companion object {
        const val MAX_ITEM_COUNT = 100_000
    }
}
