package io.appfactory.debtthaw.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val originalBalanceCents: Long,
    val currentBalanceCents: Long,
    val aprBasisPoints: Int,
    val minimumPaymentCents: Long,
    val dueDayOfMonth: Int,
    val customOrder: Int,
    val biweeklyEnabled: Boolean,
    val notes: String,
    val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("debtId")],
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val debtId: Long,
    val amountCents: Long,
    val isExtraPayment: Boolean,
    val paidAtEpochDay: Long,
    val note: String,
)

@Entity(tableName = "windfalls")
data class WindfallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val amountCents: Long,
    val monthOffset: Int,
    val targetDebtId: Long?,
)
