package com.example.kksl.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kksl.CategoryResult
import com.example.kksl.OverspendResult
import com.example.kksl.PredictionBridge
import com.example.kksl.data.domain.ParsedMpesa
import com.example.kksl.data.model.AchievementItem
import com.example.kksl.data.model.ChamaGroup
import com.example.kksl.data.model.ChatMessage
import com.example.kksl.data.model.EnforcementMode
import com.example.kksl.data.model.FinancialProviderStatus
import com.example.kksl.data.model.LeaderboardItem
import com.example.kksl.data.model.MicroChallenge
import com.example.kksl.data.model.SavingsGoal
import com.example.kksl.data.model.SpareChangeTransaction
import com.example.kksl.data.model.TrustedContact
import com.example.kksl.data.model.UpcomingBill
import com.example.kksl.data.model.UserProfile
import com.example.kksl.data.model.json.BenchmarkQuartiles
import com.example.kksl.data.model.json.EnterpriseRow
import com.example.kksl.data.model.json.SocialGivingQuartiles
import com.example.kksl.data.repository.KeshoRepository
import com.example.kksl.data.repository.RentBenchmarkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel @JvmOverloads constructor(
    application: Application = Application(),
    private val repository: KeshoRepository = run {
        val appCtx = try { application.applicationContext } catch (_: Exception) { null }
        KeshoRepository(appCtx)
    }
) : AndroidViewModel(application) {

    // Registration state holder
    var registrationName by mutableStateOf("James Mwangi")
    var registrationPhone by mutableStateOf("")
    var registrationPin by mutableStateOf("")
    var registrationSalary by mutableStateOf("45000")
    var registrationBills by mutableStateOf("12000")

    val userProfile: StateFlow<UserProfile> = repository.userProfile
    val isDemoLoaded: StateFlow<Boolean> = repository.isDemoLoaded
    val enforcementMode: StateFlow<EnforcementMode> = repository.enforcementMode
    val providerStatus: StateFlow<FinancialProviderStatus> = repository.providerStatus
    val upcomingBill: StateFlow<UpcomingBill> = repository.upcomingBill
    val microChallenge: StateFlow<MicroChallenge> = repository.microChallenge
    val microChallengeList: StateFlow<List<MicroChallenge>> = repository.microChallengeList
    val achievements: StateFlow<List<AchievementItem>> = repository.achievements
    val spareChange: StateFlow<SpareChangeTransaction> = repository.spareChange
    val trustedContacts: StateFlow<List<TrustedContact>> = repository.trustedContacts
    val chamaList: StateFlow<List<ChamaGroup>> = repository.chamaList
    val selectedChamaId: StateFlow<String> = repository.selectedChamaId
    val chamaGroup: StateFlow<ChamaGroup> = repository.chamaGroup
    val goals: StateFlow<List<SavingsGoal>> = repository.goals
    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
    val leaderboard: StateFlow<List<LeaderboardItem>> = repository.leaderboard

    // --- Offline ML Prediction States ---
    private val _predictedCategory = MutableStateFlow<CategoryResult?>(null)
    val predictedCategory: StateFlow<CategoryResult?> = _predictedCategory.asStateFlow()

    private val _overspendPrediction = MutableStateFlow<OverspendResult?>(null)
    val overspendPrediction: StateFlow<OverspendResult?> = _overspendPrediction.asStateFlow()

    // --- Offline ML Prediction Actions ---
    fun classifyExpenseNote(note: String) {
        if (note.isBlank()) {
            _predictedCategory.value = null
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _predictedCategory.value = PredictionBridge.classifyNote(note)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun checkOverspendRisk(
        age: Double = 21.0,
        monthlyIncome: Double = userProfile.value.monthlyBudget,
        financialAid: Double = 0.0,
        tuition: Double = userProfile.value.fixedBills,
        gender: String = "",
        yearInSchool: String = "Junior",
        major: String = "Computer Science",
        preferredPaymentMethod: String = "M-Pesa"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _overspendPrediction.value = PredictionBridge.predictOverspend(
                    age = age,
                    monthlyIncome = monthlyIncome,
                    financialAid = financialAid,
                    tuition = tuition,
                    gender = gender,
                    yearInSchool = yearInSchool,
                    major = major,
                    preferredPaymentMethod = preferredPaymentMethod
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Chatbot Actions
    fun addChatMessage(message: ChatMessage) {
        repository.addChatMessage(message)
    }

    fun markChatMessageAuthorized(messageId: String) {
        repository.markChatMessageAuthorized(messageId)
    }

    // Benchmark Queries
    suspend fun getAllCounties(): List<String> = repository.benchmarkRepository.getAllCounties()

    suspend fun rentFor(county: String, residence: String): RentBenchmarkResult =
        repository.benchmarkRepository.rentFor(county, residence)

    suspend fun getPayTv(residence: String): BenchmarkQuartiles =
        repository.benchmarkRepository.getPayTv(residence)

    suspend fun getSocialGiving(residence: String): SocialGivingQuartiles =
        repository.benchmarkRepository.getSocialGiving(residence)

    suspend fun getEnterpriseRows(): List<EnterpriseRow> =
        repository.benchmarkRepository.getEnterpriseRows()

    // Demo Mode Actions
    fun loadDemoData() {
        repository.loadDemoData()
    }

    fun removeDemoData() {
        repository.removeDemoData()
    }

    // M-Pesa SMS Parser / Import Action
    suspend fun importMpesaText(text: String): List<ParsedMpesa> {
        return repository.importMpesaText(text)
    }

    // Mode Selection
    fun setEnforcementMode(mode: EnforcementMode) {
        repository.setEnforcementMode(mode)
    }

    fun resetRewardsOnLogin() {
        repository.resetRewardsOnLogin()
    }

    // User Profile & Registration
    fun registerUser(name: String, phone: String, pin: String, biometricsEnabled: Boolean) {
        val salaryVal = registrationSalary.toDoubleOrNull() ?: 45000.0
        val billsVal = registrationBills.toDoubleOrNull() ?: 12000.0
        repository.updateUserProfile(name, phone, salaryVal, billsVal)
        repository.registerUser(name, phone, pin, biometricsEnabled)
        checkOverspendRisk(monthlyIncome = salaryVal, tuition = billsVal)
    }

    fun updateUserProfile(name: String, phone: String, monthlyBudget: Double, fixedBills: Double = userProfile.value.fixedBills) {
        repository.updateUserProfile(name, phone, monthlyBudget, fixedBills)
        checkOverspendRisk(monthlyIncome = monthlyBudget, tuition = fixedBills)
    }

    fun updatePin(oldPin: String, newPin: String): Boolean {
        return repository.updatePin(oldPin, newPin)
    }

    fun updateBiometricsEnabled(enabled: Boolean) {
        repository.updateBiometricsEnabled(enabled)
    }

    fun updateVoiceLimit(limit: Double) {
        repository.updateVoiceLimit(limit)
    }

    fun addTrustedContact(name: String, phone: String) {
        repository.addTrustedContact(name, phone)
    }

    fun removeTrustedContact(contactId: String) {
        repository.removeTrustedContact(contactId)
    }

    // Chama Operations
    fun selectChamaGroup(chamaId: String) {
        repository.selectChamaGroup(chamaId)
    }

    fun createChamaGroup(title: String, destination: String, targetAmount: Double) {
        repository.createChamaGroup(title, destination, targetAmount)
    }

    fun contributeToChama(chamaId: String, amount: Double) {
        repository.contributeToChama(chamaId, amount)
    }

    fun addChamaMember(name: String) {
        repository.addChamaMember(name)
    }

    fun removeChamaMember(memberId: String) {
        repository.removeChamaMember(memberId)
    }

    // Income Allocation Operations
    fun allocateIncome(
        totalIncome: Double,
        billsAllocation: Double,
        vaultAllocation: Double,
        source: String = "Income Deposit"
    ): Boolean {
        val success = repository.allocateIncome(totalIncome, billsAllocation, vaultAllocation, source)
        if (success) {
            checkOverspendRisk(monthlyIncome = totalIncome, tuition = billsAllocation)
        }
        return success
    }

    // Financial & M-Pesa STK Push
    fun depositFunds(amount: Double, source: String = "M-Pesa"): Boolean {
        return repository.depositFunds(amount, source)
    }

    fun saveToVault(amount: Double, source: String, isMpesaDirect: Boolean = true): Boolean {
        return repository.saveToVault(amount, source, isMpesaDirect)
    }

    fun unlockVault(amount: Double): Boolean {
        return repository.unlockVault(amount)
    }

    fun logExpense(amount: Double, title: String): Boolean {
        val success = repository.logExpense(amount, title)
        if (success) {
            classifyExpenseNote(title)
        }
        return success
    }

    fun withdrawOrSendFunds(amount: Double, recipient: String): Boolean {
        return repository.withdrawOrSendFunds(amount, recipient)
    }

    fun executeMpesaStkPush(phoneNumber: String, amount: Double, purpose: String): Boolean {
        return repository.executeMpesaStkPush(phoneNumber, amount, purpose)
    }

    fun saveSpareChange(billAmount: Double, spareAmount: Double, merchant: String = "M-Pesa Purchase"): Boolean {
        return repository.saveSpareChange(billAmount, spareAmount, merchant)
    }

    fun completeMicroChallenge(challengeId: String): Boolean {
        return repository.completeMicroChallenge(challengeId)
    }

    fun addCustomMicroChallenge(title: String, emoji: String, saveAmount: Double, category: String) {
        repository.addCustomMicroChallenge(title, emoji, saveAmount, category)
    }

    // Goal Operations
    fun addGoal(title: String, emoji: String, targetAmount: Double, estimatedDate: String) {
        repository.addGoal(title, emoji, targetAmount, estimatedDate)
    }

    fun depositToGoal(goalId: String, amount: Double): Boolean {
        return repository.depositToGoal(goalId, amount)
    }

    fun deleteGoal(goalId: String) {
        repository.deleteGoal(goalId)
    }
}