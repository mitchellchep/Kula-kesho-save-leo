package com.example.kksl

import com.example.kksl.data.local.db.MIGRATION_9_10
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class RoomMigrationTest {

    @Test
    fun testMigration9To10SqlStatements() {
        val executedSql = mutableListOf<String>()
        val dbProxy = Proxy.newProxyInstance(
            androidx.sqlite.db.SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(androidx.sqlite.db.SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0].toString())
            }
            null
        } as androidx.sqlite.db.SupportSQLiteDatabase

        MIGRATION_9_10.migrate(dbProxy)

        assertEquals(3, executedSql.size)
        assertTrue(executedSql[0].contains("categoryId"))
        assertTrue(executedSql[1].contains("isDemo"))
        assertTrue(executedSql[2].contains("user_merchant_categories"))
    }
}
