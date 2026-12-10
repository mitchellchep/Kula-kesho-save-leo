package com.example.kksl

import com.example.kksl.data.domain.SafeToSpendCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class SafeToSpendCalculatorTest {

    @Test
    fun calculateSafeToSpend_standardBudget_returnsCorrectAmount() {
        // Monthly Budget: 45,000 KES -> Daily Limit: 1,500 KES
        // Reserved Bills Total: 12,000 KES -> Daily Reserved Share: 400 KES
        // Today Expenses: 300 KES
        // Expected Safe To Spend = 1,500 - 300 - 400 = 800 KES
        val safeToSpend = SafeToSpendCalculator.calculateSafeToSpend(
            monthlyBudget = 45000.0,
            todayExpenses = 300.0,
            reservedBillsTotal = 12000.0,
            daysInMonth = 30
        )

        assertEquals(800.0, safeToSpend, 0.01)
    }

    @Test
    fun calculateSafeToSpend_zeroBudget_returnsZero() {
        val safeToSpend = SafeToSpendCalculator.calculateSafeToSpend(
            monthlyBudget = 0.0,
            todayExpenses = 100.0,
            reservedBillsTotal = 5000.0
        )

        assertEquals(0.0, safeToSpend, 0.01)
    }

    @Test
    fun calculateSafeToSpend_expensesExceedBudget_returnsZeroNotNegative() {
        val safeToSpend = SafeToSpendCalculator.calculateSafeToSpend(
            monthlyBudget = 30000.0, // 1000 daily
            todayExpenses = 1200.0,   // exceeds daily
            reservedBillsTotal = 0.0
        )

        assertEquals(0.0, safeToSpend, 0.01)
    }

    @Test
    fun calculateDailyBudgetUsedPercent_calculatesCorrectRatio() {
        val percent = SafeToSpendCalculator.calculateDailyBudgetUsedPercent(
            todayExpenses = 780.0,
            dailyBudgetLimit = 1200.0
        )

        assertEquals(65, percent)
    }
}
