package com.example.kksl.data.domain

import com.example.kksl.data.local.db.ExpenseCategory
import com.example.kksl.data.local.db.TransactionEntity
import java.util.Calendar
import java.util.UUID
import kotlin.random.Random

// Note: These parameters (merchant names, dates, amounts) are invented for demos, not survey data.
object DemoDataGenerator {

    fun generateDemoTransactions(nairobiRentP75: Double = 6500.0): List<TransactionEntity> {
        val random = Random(42) // Fixed seed for deterministic generator
        val result = mutableListOf<TransactionEntity>()

        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = now

        for (monthOffset in 2 downTo 0) {
            val monthCal = (calendar.clone() as Calendar).apply {
                add(Calendar.MONTH, -monthOffset)
            }

            // 1. Monthly Salary (around 1st of month)
            val salaryCal = (monthCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 9)
            }
            result.add(
                TransactionEntity(
                    id = "demo_salary_${monthOffset}_${UUID.randomUUID()}",
                    title = "Monthly Salary Deposit",
                    merchant = "EMPLOYER PAYROLL",
                    amount = 45000.0,
                    category = ExpenseCategory.SAVINGS,
                    timestamp = salaryCal.timeInMillis,
                    isAutoSaved = false,
                    categoryId = "income",
                    isDemo = true
                )
            )

            // 2. Rent on the 1st (use Nairobi p75 rent from benchmarks: 6500)
            val rentCal = (monthCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 10)
            }
            result.add(
                TransactionEntity(
                    id = "demo_rent_${monthOffset}_${UUID.randomUUID()}",
                    title = "House Rent Payment",
                    merchant = "LANDLORD RENT",
                    amount = nairobiRentP75,
                    category = ExpenseCategory.UTILITIES,
                    timestamp = rentCal.timeInMillis,
                    isAutoSaved = false,
                    categoryId = "rent_housing",
                    isDemo = true
                )
            )

            // 3. One Harambee contribution a month
            val harambeeCal = (monthCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 15)
                set(Calendar.HOUR_OF_DAY, 14)
            }
            result.add(
                TransactionEntity(
                    id = "demo_harambee_${monthOffset}_${UUID.randomUUID()}",
                    title = "Wedding Harambee Support",
                    merchant = "FRIEND WEDDING HARAMBEE",
                    amount = 1000.0,
                    category = ExpenseCategory.MISC,
                    timestamp = harambeeCal.timeInMillis,
                    isAutoSaved = false,
                    categoryId = "social",
                    isDemo = true
                )
            )

            // 4. KPLC Token purchases (2 times a month)
            listOf(5, 20).forEach { day ->
                val kplcCal = (monthCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 18)
                }
                result.add(
                    TransactionEntity(
                        id = "demo_kplc_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "KPLC Prepaid Tokens",
                        merchant = "KPLC PREPAID TOKEN",
                        amount = 1000.0,
                        category = ExpenseCategory.UTILITIES,
                        timestamp = kplcCal.timeInMillis,
                        isAutoSaved = false,
                        categoryId = "utilities",
                        isDemo = true
                    )
                )
            }

            // 5. Weekly Groceries (4 weeks)
            listOf(3, 10, 17, 24).forEach { day ->
                val groceryCal = (monthCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 16)
                }
                val merchant = if (day % 2 == 0) "NAIVAS SUPERMARKET" else "QUICKMART"
                result.add(
                    TransactionEntity(
                        id = "demo_groc_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "Supermarket Shopping",
                        merchant = merchant,
                        amount = 3500.0 + random.nextInt(1000),
                        category = ExpenseCategory.FOOD,
                        timestamp = groceryCal.timeInMillis,
                        isAutoSaved = false,
                        categoryId = "groceries",
                        isDemo = true
                    )
                )
            }

            // 6. Transport, Airtime, Fees
            listOf(2, 6, 8, 12, 14, 18, 22, 25, 27).forEach { day ->
                val dayCal = (monthCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 12)
                }

                result.add(
                    TransactionEntity(
                        id = "demo_trans_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "Ride / Fuel",
                        merchant = "UBER TRIP NAIROBI",
                        amount = 450.0 + random.nextInt(300),
                        category = ExpenseCategory.TRANSPORT,
                        timestamp = dayCal.timeInMillis,
                        isAutoSaved = false,
                        categoryId = "transport",
                        isDemo = true
                    )
                )

                result.add(
                    TransactionEntity(
                        id = "demo_airt_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "Safaricom Airtime",
                        merchant = "SAFARICOM AIRTIME TOPUP",
                        amount = 200.0,
                        category = ExpenseCategory.UTILITIES,
                        timestamp = dayCal.timeInMillis + 3600000,
                        isAutoSaved = false,
                        categoryId = "airtime_data",
                        isDemo = true
                    )
                )

                result.add(
                    TransactionEntity(
                        id = "demo_fee_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "M-Pesa Fee",
                        merchant = "M-PESA WITHDRAW CHARGE",
                        amount = 27.0,
                        category = ExpenseCategory.MISC,
                        timestamp = dayCal.timeInMillis + 7200000,
                        isAutoSaved = false,
                        categoryId = "fees",
                        isDemo = true
                    )
                )
            }

            // 7. Eating Out
            listOf(4, 11, 19, 26).forEach { day ->
                val eatCal = (monthCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 13)
                }
                result.add(
                    TransactionEntity(
                        id = "demo_eat_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "Lunch Out",
                        merchant = "JAVA HOUSE KILIMANI",
                        amount = 850.0 + random.nextInt(400),
                        category = ExpenseCategory.FOOD,
                        timestamp = eatCal.timeInMillis,
                        isAutoSaved = false,
                        categoryId = "eating_out",
                        isDemo = true
                    )
                )
            }

            // 8. Occasional small betting
            listOf(9, 23).forEach { day ->
                val betCal = (monthCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 20)
                }
                result.add(
                    TransactionEntity(
                        id = "demo_bet_${monthOffset}_${day}_${UUID.randomUUID()}",
                        title = "Betting Spend",
                        merchant = "SPORTPESA",
                        amount = 100.0,
                        category = ExpenseCategory.ENTERTAINMENT,
                        timestamp = betCal.timeInMillis,
                        isAutoSaved = false,
                        categoryId = "betting",
                        isDemo = true
                    )
                )
            }
        }

        return result
    }
}
