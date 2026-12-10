package com.example.kksl.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE transactions ADD COLUMN categoryId TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE transactions ADD COLUMN isDemo INTEGER NOT NULL DEFAULT 0")
        db.execSQL("CREATE TABLE IF NOT EXISTS user_merchant_categories (normalisedMerchant TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL)")
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE users ADD COLUMN fixedBills REAL NOT NULL DEFAULT 12000.0")
    }
}

@Database(
    entities = [
        UserEntity::class,
        AuditLogEntity::class,
        ChamaGroupEntity::class,
        MicroChallengeEntity::class,
        TransactionEntity::class,
        BillEntity::class,
        GoalEntity::class,
        ChamaMemberEntity::class,
        ContactEntity::class,
        UserMerchantCategoryEntity::class
    ],
    version = 11,
    exportSchema = false
)
abstract class KeshoDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun microChallengeDao(): MicroChallengeDao
    abstract fun transactionDao(): TransactionDao
    abstract fun userMerchantCategoryDao(): UserMerchantCategoryDao
    abstract fun billDao(): BillDao
    abstract fun goalDao(): GoalDao
    abstract fun chamaDao(): ChamaDao
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: KeshoDatabase? = null

        fun getDatabase(context: Context): KeshoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KeshoDatabase::class.java,
                    "kesho_database"
                )
                .addMigrations(MIGRATION_9_10, MIGRATION_10_11)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
