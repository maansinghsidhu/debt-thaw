package io.appfactory.debtthaw.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DebtEntity::class,
        PaymentEntity::class,
        WindfallEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class DebtThawDatabase : RoomDatabase() {
    abstract fun debtDao(): DebtDao

    abstract fun paymentDao(): PaymentDao

    abstract fun windfallDao(): WindfallDao

    companion object {
        @Volatile
        private var INSTANCE: DebtThawDatabase? = null

        fun build(context: Context): DebtThawDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DebtThawDatabase::class.java,
                    "debt_thaw.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
