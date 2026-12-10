package com.example.kksl.data.domain

object SafeToSpendCalculator {

    /**
     * Calculates the daily safe-to-spend amount in KES based on user budget rules:
     * SafeToSpend = DailyBudgetLimit - TodayExpenses - DailyReservedBillsShare
     *
     * @param monthlyBudget Total monthly income/budget (e.g. 45000.0)
     * @param todayExpenses Sum of non-savings expenses logged for today (e.g. 370.0)
     * @param reservedBillsTotal Sum of reserved bill amounts due in month (e.g. 12000.0)
     * @param daysInMonth Number of days in current budget period (default 30)
     */
    fun calculateSafeToSpend(
        monthlyBudget: Double,
        todayExpenses: Double,
        reservedBillsTotal: Double,
        daysInMonth: Int = 30
    ): Double {
        if (monthlyBudget <= 0.0 || daysInMonth <= 0) return 0.0

        val dailyBudgetLimit = monthlyBudget / daysInMonth
        val dailyReservedShare = (reservedBillsTotal / daysInMonth).coerceAtLeast(0.0)
        val safeToSpend = dailyBudgetLimit - todayExpenses - dailyReservedShare

        return safeToSpend.coerceAtLeast(0.0)
    }

    /**
     * Calculates percentage of daily budget used
     */
    fun calculateDailyBudgetUsedPercent(
        todayExpenses: Double,
        dailyBudgetLimit: Double
    ): Int {
        if (dailyBudgetLimit <= 0.0) return 0
        val percent = ((todayExpenses / dailyBudgetLimit) * 100).toInt()
        return percent.coerceIn(0, 100)
    }
}
