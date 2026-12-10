package com.example.kksl.data.repository

import android.content.Context
import com.example.kksl.data.domain.Categoriser
import com.example.kksl.data.domain.CategoryMatch
import com.example.kksl.data.domain.DemoDataGenerator
import com.example.kksl.data.domain.KeywordNormaliser
import com.example.kksl.data.domain.MpesaMessageParser
import com.example.kksl.data.domain.MpesaTxType
import com.example.kksl.data.domain.ParsedMpesa
import com.example.kksl.data.domain.PasteMpesaImportSource
import com.example.kksl.data.local.AndroidAssetReader
import com.example.kksl.data.local.AssetReader
import com.example.kksl.data.local.db.KeshoDatabase
import com.example.kksl.data.local.db.UserEntity
import com.example.kksl.data.local.db.ChamaGroupEntity
import com.example.kksl.data.local.db.UserMerchantCategoryEntity
import com.example.kksl.data.local.db.MicroChallengeEntity
import com.example.kksl.data.local.db.GoalEntity
import com.example.kksl.data.local.db.ChamaMemberEntity
import com.example.kksl.data.local.db.ContactEntity
import com.example.kksl.data.local.db.TransactionEntity
import com.example.kksl.data.local.db.ExpenseCategory
import com.example.kksl.data.model.AchievementItem
import com.example.kksl.data.model.ChamaGroup
import com.example.kksl.data.model.ChamaMember
import com.example.kksl.data.model.ChatMessage
import com.example.kksl.data.model.ChatSender
import com.example.kksl.data.model.EnforcementMode
import com.example.kksl.data.model.FinancialProviderStatus
import com.example.kksl.data.model.LeaderboardItem
import com.example.kksl.data.model.MicroChallenge
import com.example.kksl.data.model.SavingsGoal
import com.example.kksl.data.model.SpareChangeTransaction
import com.example.kksl.data.model.TrustedContact
import com.example.kksl.data.model.UpcomingBill
import com.example.kksl.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class KeshoRepository(
    context: Context? = null,
    val assetReader: AssetReader = context?.applicationContext?.let { AndroidAssetReader(it) }
        ?: object : AssetReader {
            override fun readAsset(path: String): String = throw IllegalArgumentException("No asset reader context")
        }
) {

    private val db = try {
        context?.applicationContext?.let { KeshoDatabase.getDatabase(it) }
    } catch (_: Exception) {
        null
    }
    private val scope = CoroutineScope(Dispatchers.IO)

    val categoryRepository = CategoryRepository(assetReader)
    val benchmarkRepository = BenchmarkRepository(assetReader)
    private var categoriser: Categoriser? = null

    private val defaultReservedBills = 12000.0

    private val _isDemoLoaded = MutableStateFlow(false)
    val isDemoLoaded: StateFlow<Boolean> = _isDemoLoaded.asStateFlow()

    private val _enforcementMode = MutableStateFlow(EnforcementMode.MODE_B_PROVIDER_INTEGRATED)
    val enforcementMode: StateFlow<EnforcementMode> = _enforcementMode.asStateFlow()

    private val _providerStatus = MutableStateFlow(FinancialProviderStatus())
    val providerStatus: StateFlow<FinancialProviderStatus> = _providerStatus.asStateFlow()

    private val _userProfile = MutableStateFlow(
        UserProfile(
            name = "James Mwangi",
            phone = "+254 712 345 678",
            pin = "1234",
            badge = "New Saver 🌱",
            safeToSpendToday = 1100.0,
            vaultSavingsTotal = 0.0,
            initialDepositMade = false,
            todayExpensesTotal = 0.0,
            dailyBudgetUsedPercent = 0,
            monthlyBudget = 45000.0,
            fixedBills = 12000.0,
            score = 0,
            streakDays = 0,
            voiceLimit = 5000.0,
            biometricsEnabled = true,
            enforcementMode = EnforcementMode.MODE_B_PROVIDER_INTEGRATED
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _upcomingBill = MutableStateFlow(
        UpcomingBill(
            title = "Rent + KPLC Tokens",
            dueDaysText = "Bills Due in 3 Days!",
            reservedAmount = defaultReservedBills
        )
    )
    val upcomingBill: StateFlow<UpcomingBill> = _upcomingBill.asStateFlow()

    private val initialChallenges = listOf(
        MicroChallenge("1", "Pass on Extra Soda — grow your savings!", "🥤", 150.0, "Impulse Control", false),
        MicroChallenge("2", "Coffee Saver Streak — Skip takeout coffee!", "☕", 100.0, "Daily Streaks", false),
        MicroChallenge("3", "Zero-Spend Weekend — Save impulse money", "🚫", 500.0, "Discipline Challenge", false),
        MicroChallenge("4", "Walk & Save — Skip matatu for short distance", "🚶", 70.0, "Daily Streaks", false),
        MicroChallenge("5", "Cook at home — Skip fast food dinner", "🍳", 250.0, "Impulse Control", false)
    )

    private val _microChallengeList = MutableStateFlow(initialChallenges)
    val microChallengeList: StateFlow<List<MicroChallenge>> = _microChallengeList.asStateFlow()

    private val _microChallenge = MutableStateFlow(_microChallengeList.value.first())
    val microChallenge: StateFlow<MicroChallenge> = _microChallenge.asStateFlow()

    private val _achievements = MutableStateFlow(
        listOf(
            AchievementItem("1", "🔥", "0-Day", "Streak", false, 0),
            AchievementItem("2", "🏆", "Impulse Hero", "0/15 pts", false, 0),
            AchievementItem("3", "⭐", "New Saver 🌱", "Badge", true, 100)
        )
    )
    val achievements: StateFlow<List<AchievementItem>> = _achievements.asStateFlow()

    private val _spareChange = MutableStateFlow(
        SpareChangeTransaction(
            spentAmount = 0.0,
            merchant = "Naivas Supermarket",
            roundedTo = 100,
            autoSavedAmount = 0.0
        )
    )
    val spareChange: StateFlow<SpareChangeTransaction> = _spareChange.asStateFlow()

    private val _trustedContacts = MutableStateFlow(
        listOf(
            TrustedContact("1", "John Mwangi", "+254 712345678"),
            TrustedContact("2", "Mama Jane", "+254 722456789")
        )
    )
    val trustedContacts: StateFlow<List<TrustedContact>> = _trustedContacts.asStateFlow()

    private val initialChamaList = listOf(
        ChamaGroup(
            id = "1",
            title = "Weekend Chama Trip",
            destination = "Diani Beach",
            memberCount = 5,
            currentSavedAmount = 45000.0,
            targetAmount = 60000.0,
            progressPercent = 75,
            members = listOf(
                ChamaMember("1", "You", isCurrentUser = true, progressPercent = 90, rank = 1),
                ChamaMember("2", "Wanjiru K.", isCurrentUser = false, progressPercent = 85, rank = 2),
                ChamaMember("3", "Aisha N.", isCurrentUser = false, progressPercent = 72, rank = 3),
                ChamaMember("4", "Otieno M.", isCurrentUser = false, progressPercent = 60, rank = 4),
                ChamaMember("5", "Njeri W.", isCurrentUser = false, progressPercent = 38, rank = 5)
            )
        )
    )

    private val _chamaList = MutableStateFlow(initialChamaList)
    val chamaList: StateFlow<List<ChamaGroup>> = _chamaList.asStateFlow()

    private val _selectedChamaId = MutableStateFlow("1")
    val selectedChamaId: StateFlow<String> = _selectedChamaId.asStateFlow()

    private val _chamaGroup = MutableStateFlow(initialChamaList.first())
    val chamaGroup: StateFlow<ChamaGroup> = _chamaGroup.asStateFlow()

    private val _goals = MutableStateFlow(emptyList<SavingsGoal>())
    val goals: StateFlow<List<SavingsGoal>> = _goals.asStateFlow()

    private val initialChatMessages = listOf(
        ChatMessage(
            sender = ChatSender.ASSISTANT,
            text = "Hujambo! I'm Shilly, your Kula Kesho AI assistant 🤖. Type a query or tap the mic to speak natural commands like:\n• 'Received 20000 salary, allocate 6000 to bills and 4000 to vault'\n• 'Spent 150 on lunch'\n• 'Save KES 300'\n• 'What is my balance?'"
        )
    )

    private val _chatMessages = MutableStateFlow(initialChatMessages)
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    fun addChatMessage(message: ChatMessage) {
        _chatMessages.value = _chatMessages.value + message
    }

    fun markChatMessageAuthorized(messageId: String) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.id == messageId) {
                msg.copy(isAuthorized = true)
            } else msg
        }
    }

    private val _leaderboard = MutableStateFlow(
        listOf(
            LeaderboardItem(1, "Wanjiku M.", "Strathmore CS", 8500.0, medalEmoji = "🥇"),
            LeaderboardItem(2, "Kevin K.", "Strathmore Law", 7200.0, medalEmoji = "🥈"),
            LeaderboardItem(3, "Mercy A.", "Strathmore BCOM", 6800.0, medalEmoji = "🥉"),
            LeaderboardItem(4, "Lilian O.", "Strathmore IT", 5900.0),
            LeaderboardItem(5, "James M.", "Strathmore CS", 5400.0),
            LeaderboardItem(6, "Amina H.", "Strathmore Law", 5100.0)
        )
    )
    val leaderboard: StateFlow<List<LeaderboardItem>> = _leaderboard.asStateFlow()

    init {
        scope.launch {
            try {
                val cats = categoryRepository.getCategoriesAndKeywords()
                categoriser = Categoriser(cats)
            } catch (e: Exception) {
                println("Failed to initialize categoriser: ${e.message}")
            }
        }

        if (db != null) {
            scope.launch {
                val existingUser = db.userDao().getUserDirect()
                if (existingUser == null) {
                    val initialSalary = _userProfile.value.monthlyBudget
                    val initialBills = _userProfile.value.fixedBills
                    val netMonthly = (initialSalary - initialBills).coerceAtLeast(0.0)
                    val dailyLimit = netMonthly / 30.0

                    db.userDao().insertOrUpdateUser(
                        UserEntity(
                            id = "current_user",
                            name = _userProfile.value.name,
                            phone = _userProfile.value.phone,
                            pin = _userProfile.value.pin,
                            badge = _userProfile.value.badge,
                            safeToSpendToday = dailyLimit,
                            vaultSavingsTotal = 0.0,
                            initialDepositMade = true,
                            todayExpensesTotal = 0.0,
                            dailyBudgetUsedPercent = 0,
                            monthlyBudget = initialSalary,
                            fixedBills = initialBills,
                            score = 0,
                            streakDays = 0,
                            voiceLimit = _userProfile.value.voiceLimit,
                            biometricsEnabled = _userProfile.value.biometricsEnabled,
                            enforcementModeName = _enforcementMode.value.name
                        )
                    )
                } else if (existingUser.name == "Brian Kamau") {
                    db.userDao().insertOrUpdateUser(existingUser.copy(name = "James Mwangi"))
                }

                launch {
                    db.userDao().getUser().collect { userEntity ->
                        if (userEntity != null) {
                            val mode = try { EnforcementMode.valueOf(userEntity.enforcementModeName) } catch (_: Exception) { EnforcementMode.MODE_B_PROVIDER_INTEGRATED }
                            _enforcementMode.value = mode
                            val currentName = if (userEntity.name == "Brian Kamau") "James Mwangi" else userEntity.name

                            val netSpendable = (userEntity.monthlyBudget - userEntity.fixedBills).coerceAtLeast(0.0)
                            val dailyLimit = netSpendable / 30.0
                            val calcSafeToday = (dailyLimit - userEntity.todayExpensesTotal).coerceAtLeast(0.0)

                            val loadedUser = UserProfile(
                                name = currentName,
                                phone = userEntity.phone,
                                pin = userEntity.pin,
                                badge = userEntity.badge,
                                safeToSpendToday = calcSafeToday,
                                vaultSavingsTotal = userEntity.vaultSavingsTotal,
                                initialDepositMade = true,
                                todayExpensesTotal = userEntity.todayExpensesTotal,
                                dailyBudgetUsedPercent = userEntity.dailyBudgetUsedPercent,
                                monthlyBudget = userEntity.monthlyBudget,
                                fixedBills = userEntity.fixedBills,
                                score = userEntity.score,
                                streakDays = userEntity.streakDays,
                                voiceLimit = userEntity.voiceLimit,
                                biometricsEnabled = userEntity.biometricsEnabled,
                                enforcementMode = mode
                            )
                            _userProfile.value = loadedUser
                            updateAchievements(loadedUser)
                            _providerStatus.value = _providerStatus.value.copy(
                                reconciledBalance = loadedUser.safeToSpendToday + loadedUser.vaultSavingsTotal,
                                lastSyncTimestamp = System.currentTimeMillis()
                            )
                        }
                    }
                }

                launch {
                    db.chamaDao().getAllChamaGroups().collect { list ->
                        if (list.isNotEmpty()) {
                            _chamaList.value = list.map { entity ->
                                ChamaGroup(
                                    id = entity.id,
                                    title = entity.title,
                                    destination = entity.destination,
                                    memberCount = 1,
                                    currentSavedAmount = entity.currentSavedAmount,
                                    targetAmount = entity.targetAmount,
                                    progressPercent = ((entity.currentSavedAmount / entity.targetAmount) * 100).toInt().coerceIn(0, 100)
                                )
                            }
                        }
                    }
                }

                launch {
                    db.microChallengeDao().getAllChallenges().collect { list ->
                        if (list.isEmpty()) {
                            val entities = initialChallenges.map {
                                MicroChallengeEntity(it.id, it.title, it.emoji, it.saveAmount, it.category, it.isCompleted)
                            }
                            db.microChallengeDao().insertAllChallenges(entities)
                        } else {
                            _microChallengeList.value = list.map {
                                MicroChallenge(it.id, it.title, it.emoji, it.saveAmount, it.category, it.isCompleted)
                            }
                            if (list.isNotEmpty()) {
                                val firstUncompleted = list.firstOrNull { !it.isCompleted } ?: list.first()
                                _microChallenge.value = MicroChallenge(
                                    firstUncompleted.id, firstUncompleted.title, firstUncompleted.emoji,
                                    firstUncompleted.saveAmount, firstUncompleted.category, firstUncompleted.isCompleted
                                )
                            }
                        }
                    }
                }

                launch {
                    db.goalDao().getAllGoals().collect { list ->
                        _goals.value = list.map {
                            SavingsGoal(it.id, it.title, it.emoji, it.estimatedDate, it.currentAmount, it.targetAmount)
                        }
                    }
                }

                launch {
                    db.contactDao().getAllContacts().collect { list ->
                        if (list.isEmpty()) {
                            val contactEntities = _trustedContacts.value.map {
                                ContactEntity(it.id, it.name, it.phone)
                            }
                            db.contactDao().insertAllContacts(contactEntities)
                        } else {
                            _trustedContacts.value = list.map {
                                TrustedContact(it.id, it.name, it.phone)
                            }
                        }
                    }
                }
            }
        }
    }

    suspend fun categoriseMerchant(rawMerchant: String): CategoryMatch? {
        val cat = categoriser ?: run {
            val cats = categoryRepository.getCategoriesAndKeywords()
            val c = Categoriser(cats)
            categoriser = c
            c
        }
        val userMappings = if (db != null) {
            try {
                db.userMerchantCategoryDao().getAllUserMerchantCategoriesDirect()
                    .associate { it.normalisedMerchant to it.categoryId }
            } catch (_: Exception) {
                emptyMap()
            }
        } else emptyMap()

        return cat.categorise(rawMerchant, userMappings)
    }

    suspend fun saveUserCategoryCorrection(rawMerchant: String, categoryId: String) {
        val norm = KeywordNormaliser.normalise(rawMerchant)
        if (norm.isNotBlank() && db != null) {
            db.userMerchantCategoryDao().insertUserMerchantCategory(
                UserMerchantCategoryEntity(norm, categoryId)
            )
        }
    }

    suspend fun importMpesaText(text: String): List<ParsedMpesa> {
        val importer = PasteMpesaImportSource()
        val parsedList = importer.importMessages(text)

        parsedList.forEach { parsed ->
            val match = categoriseMerchant(parsed.counterparty)
            val categoryId = match?.categoryId

            val catItem = if (categoryId != null) categoryRepository.getCategoryById(categoryId) else null
            val isInternal = catItem?.kind == "internal"

            val legacyCategory = when (catItem?.id) {
                "groceries", "eating_out" -> ExpenseCategory.FOOD
                "utilities", "airtime_data" -> ExpenseCategory.UTILITIES
                "transport", "travel" -> ExpenseCategory.TRANSPORT
                "entertainment", "betting" -> ExpenseCategory.ENTERTAINMENT
                "savings_locked", "chama", "roundup" -> ExpenseCategory.SAVINGS
                else -> ExpenseCategory.MISC
            }

            if (parsed.type == MpesaTxType.RECEIVED_FROM) {
                depositFunds(parsed.amount, "M-Pesa (${parsed.counterparty})")
            } else if (parsed.type == MpesaTxType.PAID_TO || parsed.type == MpesaTxType.SENT_TO || parsed.type == MpesaTxType.WITHDRAWN || parsed.type == MpesaTxType.AIRTIME) {
                if (!isInternal) {
                    logExpense(parsed.amount, parsed.counterparty, legacyCategory)
                }
                if (parsed.fee != null && parsed.fee > 0.0) {
                    logExpense(parsed.fee, "M-Pesa Fee", ExpenseCategory.MISC)
                }
            }
        }
        return parsedList
    }

    fun loadDemoData() {
        scope.launch {
            val nairobiRent = try {
                benchmarkRepository.rentFor("Nairobi City", "urban").quartiles.p75
            } catch (_: Exception) { 6500.0 }

            val demoTxns = DemoDataGenerator.generateDemoTransactions(nairobiRent)
            if (db != null) {
                db.transactionDao().insertAllTransactions(demoTxns)
            }
            _isDemoLoaded.value = true

            val current = _userProfile.value
            val updated = current.copy(
                safeToSpendToday = (current.safeToSpendToday + 5000.0).coerceAtLeast(0.0),
                initialDepositMade = true
            )
            persistUser(updated)
        }
    }

    fun removeDemoData() {
        scope.launch {
            if (db != null) {
                db.transactionDao().deleteDemoTransactions()
            }
            _isDemoLoaded.value = false
        }
    }

    private fun updateAchievements(user: UserProfile) {
        val streakItem = AchievementItem(
            id = "1",
            emoji = "🔥",
            title = "${user.streakDays}-Day",
            subtitle = if (user.streakDays > 0) "Streak Active!" else "Streak",
            isUnlocked = user.streakDays > 0,
            progressPercent = ((user.streakDays / 7f) * 100).toInt().coerceIn(0, 100)
        )

        val trophyItem = AchievementItem(
            id = "2",
            emoji = "🏆",
            title = if (user.score >= 15) "Zero-Spend" else "Impulse Hero",
            subtitle = if (user.score >= 15) "Trophy Unlocked!" else "${user.score}/15 pts",
            isUnlocked = user.score >= 15,
            progressPercent = ((user.score / 15f) * 100).toInt().coerceIn(0, 100)
        )

        val badgeItem = AchievementItem(
            id = "3",
            emoji = "⭐",
            title = user.badge,
            subtitle = if (user.score >= 50) "Master Badge!" else "Discipline Badge",
            isUnlocked = true,
            progressPercent = ((user.score / 100f) * 100).toInt().coerceIn(0, 100)
        )

        _achievements.value = listOf(streakItem, trophyItem, badgeItem)
    }

    private fun persistUser(user: UserProfile) {
        val calculatedBadge = when {
            user.score >= 100 -> "Kesho Master 👑"
            user.score >= 50 -> "Savings Champ 🏆"
            user.score >= 15 -> "Discipline Starter ⭐"
            else -> "New Saver 🌱"
        }
        val updatedUser = user.copy(badge = calculatedBadge)

        _userProfile.value = updatedUser
        updateAchievements(updatedUser)
        _providerStatus.value = _providerStatus.value.copy(
            reconciledBalance = updatedUser.safeToSpendToday + updatedUser.vaultSavingsTotal,
            lastSyncTimestamp = System.currentTimeMillis()
        )
        if (db != null) {
            scope.launch {
                db.userDao().insertOrUpdateUser(
                    UserEntity(
                        id = "current_user",
                        name = updatedUser.name,
                        phone = updatedUser.phone,
                        pin = updatedUser.pin,
                        badge = updatedUser.badge,
                        safeToSpendToday = updatedUser.safeToSpendToday,
                        vaultSavingsTotal = updatedUser.vaultSavingsTotal,
                        initialDepositMade = updatedUser.initialDepositMade,
                        todayExpensesTotal = updatedUser.todayExpensesTotal,
                        dailyBudgetUsedPercent = updatedUser.dailyBudgetUsedPercent,
                        monthlyBudget = updatedUser.monthlyBudget,
                        fixedBills = updatedUser.fixedBills,
                        score = updatedUser.score,
                        streakDays = updatedUser.streakDays,
                        voiceLimit = updatedUser.voiceLimit,
                        biometricsEnabled = updatedUser.biometricsEnabled,
                        enforcementModeName = updatedUser.enforcementMode.name
                    )
                )
            }
        }
    }

    fun setEnforcementMode(mode: EnforcementMode) {
        _enforcementMode.value = mode
        persistUser(_userProfile.value.copy(enforcementMode = mode))
    }

    fun resetRewardsOnLogin() {
        _goals.value = emptyList()
        _microChallengeList.value = initialChallenges.map { it.copy(isCompleted = false) }
        val current = _userProfile.value
        val netSpendable = (current.monthlyBudget - current.fixedBills).coerceAtLeast(0.0)
        val dailyLimit = netSpendable / 30.0
        val resetUser = current.copy(
            vaultSavingsTotal = 0.0,
            todayExpensesTotal = 0.0,
            safeToSpendToday = dailyLimit,
            dailyBudgetUsedPercent = 0
        )
        persistUser(resetUser)
        if (db != null) {
            scope.launch {
                db.goalDao().deleteAllGoals()
                db.microChallengeDao().resetAllChallenges()
            }
        }
    }

    fun registerUser(name: String, phone: String, pin: String, biometricsEnabled: Boolean) {
        val current = _userProfile.value
        val cleanName = name.ifBlank { "James Mwangi" }
        val formattedPhone = if (phone.isNotBlank()) {
            if (phone.startsWith("+")) phone else "+254 ${phone.removePrefix("0")}"
        } else current.phone

        val netSpendable = (current.monthlyBudget - current.fixedBills).coerceAtLeast(0.0)
        val dailyLimit = netSpendable / 30.0

        val updated = current.copy(
            name = cleanName,
            phone = formattedPhone,
            pin = pin.ifBlank { "1234" },
            safeToSpendToday = dailyLimit,
            vaultSavingsTotal = 0.0,
            todayExpensesTotal = 0.0,
            dailyBudgetUsedPercent = 0,
            initialDepositMade = true,
            biometricsEnabled = biometricsEnabled
        )
        persistUser(updated)

        _goals.value = emptyList()
        _microChallengeList.value = initialChallenges.map { it.copy(isCompleted = false) }
        if (db != null) {
            scope.launch {
                db.goalDao().deleteAllGoals()
                db.microChallengeDao().resetAllChallenges()
            }
        }
    }

    fun updateUserProfile(name: String, phone: String, monthlyBudget: Double, fixedBills: Double = _userProfile.value.fixedBills) {
        val current = _userProfile.value
        val newSalary = if (monthlyBudget > 0) monthlyBudget else current.monthlyBudget
        val newBills = if (fixedBills >= 0) fixedBills else current.fixedBills

        val netSpendable = (newSalary - newBills).coerceAtLeast(0.0)
        val dailyLimit = netSpendable / 30.0
        val calcSafeToday = (dailyLimit - current.todayExpensesTotal).coerceAtLeast(0.0)

        val updated = current.copy(
            name = name.ifBlank { current.name },
            phone = if (phone.isNotBlank()) (if (phone.startsWith("+")) phone else "+254 ${phone.removePrefix("0")}") else current.phone,
            monthlyBudget = newSalary,
            fixedBills = newBills,
            safeToSpendToday = calcSafeToday
        )
        persistUser(updated)
    }

    fun updatePin(oldPin: String, newPin: String): Boolean {
        val current = _userProfile.value
        if (current.pin == oldPin) {
            persistUser(current.copy(pin = newPin))
            return true
        }
        return false
    }

    fun updateBiometricsEnabled(enabled: Boolean) {
        persistUser(_userProfile.value.copy(biometricsEnabled = enabled))
    }

    fun updateVoiceLimit(limit: Double) {
        persistUser(_userProfile.value.copy(voiceLimit = limit))
    }

    fun addTrustedContact(name: String, phone: String) {
        val newId = System.currentTimeMillis().toString()
        val newContact = TrustedContact(newId, name, phone)
        _trustedContacts.value = _trustedContacts.value + newContact
        if (db != null) {
            scope.launch {
                db.contactDao().insertContact(ContactEntity(newId, name, phone))
            }
        }
    }

    fun removeTrustedContact(id: String) {
        _trustedContacts.value = _trustedContacts.value.filterNot { it.id == id }
        if (db != null) {
            scope.launch {
                db.contactDao().deleteContactById(id)
            }
        }
    }

    fun selectChamaGroup(chamaId: String) {
        _selectedChamaId.value = chamaId
        val found = _chamaList.value.firstOrNull { it.id == chamaId }
        if (found != null) {
            _chamaGroup.value = found
        }
    }

    fun createChamaGroup(title: String, destination: String, targetAmount: Double) {
        val newId = System.currentTimeMillis().toString()
        val newChama = ChamaGroup(
            id = newId,
            title = title.ifBlank { "Custom Chama Group" },
            destination = destination.ifBlank { "Group Goal" },
            memberCount = 1,
            currentSavedAmount = 0.0,
            targetAmount = if (targetAmount > 0) targetAmount else 50000.0,
            progressPercent = 0,
            members = listOf(
                ChamaMember("1", "You", isCurrentUser = true, progressPercent = 0, rank = 1)
            )
        )
        _chamaList.value = _chamaList.value + newChama
        _selectedChamaId.value = newId
        _chamaGroup.value = newChama

        if (db != null) {
            scope.launch {
                db.chamaDao().insertChamaGroup(
                    ChamaGroupEntity(
                        id = newId,
                        title = newChama.title,
                        destination = newChama.destination,
                        currentSavedAmount = 0.0,
                        targetAmount = newChama.targetAmount
                    )
                )
            }
        }
    }

    fun contributeToChama(chamaId: String, amount: Double): Boolean {
        val current = _userProfile.value
        if (amount > current.safeToSpendToday) {
            return false
        }
        val success = logExpense(amount, "Chama Contribution", ExpenseCategory.SAVINGS)
        if (!success) return false

        val updatedList = _chamaList.value.map { chama ->
            if (chama.id == chamaId) {
                val newSaved = chama.currentSavedAmount + amount
                val newPct = ((newSaved / chama.targetAmount) * 100).toInt().coerceIn(0, 100)
                chama.copy(
                    currentSavedAmount = newSaved,
                    progressPercent = newPct
                )
            } else chama
        }
        _chamaList.value = updatedList
        val updatedChama = updatedList.firstOrNull { it.id == chamaId }
        if (updatedChama != null) {
            _chamaGroup.value = updatedChama
        }
        if (db != null) {
            scope.launch {
                db.chamaDao().contributeToChama(chamaId, amount)
            }
        }
        return true
    }

    fun allocateIncome(
        totalIncome: Double,
        billsAllocation: Double,
        vaultAllocation: Double,
        source: String = "Income Deposit"
    ): Boolean {
        val current = _userProfile.value

        _upcomingBill.value = UpcomingBill(
            title = "Rent + KPLC Tokens",
            dueDaysText = "Bills Due in 3 Days!",
            reservedAmount = billsAllocation
        )

        val netMonthly = (totalIncome - billsAllocation).coerceAtLeast(0.0)
        val dailyLimit = netMonthly / 30.0

        val updatedUser = current.copy(
            safeToSpendToday = dailyLimit,
            vaultSavingsTotal = current.vaultSavingsTotal + vaultAllocation,
            initialDepositMade = true,
            monthlyBudget = totalIncome,
            fixedBills = billsAllocation,
            todayExpensesTotal = 0.0,
            dailyBudgetUsedPercent = 0,
            score = current.score + 20
        )
        persistUser(updatedUser)

        if (db != null) {
            scope.launch {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        title = "Income Allocation ($source)",
                        merchant = source,
                        amount = totalIncome,
                        category = ExpenseCategory.SAVINGS,
                        timestamp = System.currentTimeMillis(),
                        isAutoSaved = false
                    )
                )
            }
        }
        return true
    }

    fun depositFunds(amount: Double, source: String = "M-Pesa"): Boolean {
        val current = _userProfile.value
        val updated = current.copy(
            safeToSpendToday = current.safeToSpendToday + amount,
            initialDepositMade = true,
            score = current.score + 10
        )
        persistUser(updated)

        if (db != null) {
            scope.launch {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        title = "Deposit via $source",
                        merchant = source,
                        amount = amount,
                        category = ExpenseCategory.SAVINGS,
                        timestamp = System.currentTimeMillis(),
                        isAutoSaved = false
                    )
                )
            }
        }
        return true
    }

    fun saveToVault(amount: Double, source: String, isMpesaDirect: Boolean = false): Boolean {
        val current = _userProfile.value
        if (amount > current.safeToSpendToday) {
            return false
        }

        val newSafe = (current.safeToSpendToday - amount).coerceAtLeast(0.0)
        val newVault = current.vaultSavingsTotal + amount
        val newSpentToday = current.todayExpensesTotal + amount
        val netMonthly = (current.monthlyBudget - current.fixedBills).coerceAtLeast(0.0)
        val dailyLimit = if (netMonthly > 0) netMonthly / 30.0 else 1100.0
        val usedPercent = ((newSpentToday / dailyLimit) * 100).toInt().coerceIn(0, 100)

        val updated = current.copy(
            safeToSpendToday = newSafe,
            vaultSavingsTotal = newVault,
            todayExpensesTotal = newSpentToday,
            dailyBudgetUsedPercent = usedPercent,
            initialDepositMade = true,
            score = current.score + 15
        )
        persistUser(updated)

        if (db != null) {
            scope.launch {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        title = "Saved to Vault ($source)",
                        merchant = source,
                        amount = amount,
                        category = ExpenseCategory.SAVINGS,
                        timestamp = System.currentTimeMillis(),
                        isAutoSaved = true
                    )
                )
            }
        }
        return true
    }

    fun logExpense(amount: Double, title: String, category: ExpenseCategory = ExpenseCategory.MISC): Boolean {
        val current = _userProfile.value
        if (amount > current.safeToSpendToday) {
            return false
        }
        val newSpentToday = current.todayExpensesTotal + amount

        val netMonthly = (current.monthlyBudget - current.fixedBills).coerceAtLeast(0.0)
        val dailyLimit = if (netMonthly > 0) netMonthly / 30.0 else 1100.0
        val remainingBalance = (dailyLimit - newSpentToday).coerceAtLeast(0.0)
        val usedPercent = ((newSpentToday / dailyLimit) * 100).toInt().coerceIn(0, 100)

        val updated = current.copy(
            todayExpensesTotal = newSpentToday,
            safeToSpendToday = remainingBalance,
            dailyBudgetUsedPercent = usedPercent
        )
        persistUser(updated)

        if (db != null) {
            scope.launch {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        title = title.ifBlank { "Daily Expense" },
                        merchant = "Expense Tracker",
                        amount = amount,
                        category = category,
                        timestamp = System.currentTimeMillis(),
                        isAutoSaved = false
                    )
                )
            }
        }
        return true
    }

    fun withdrawOrSendFunds(amount: Double, recipient: String): Boolean {
        val current = _userProfile.value
        if (current.safeToSpendToday >= amount) {
            logExpense(amount, "Transfer to $recipient", ExpenseCategory.MISC)
            return true
        }
        return false
    }

    fun executeMpesaStkPush(phoneNumber: String, amount: Double, purpose: String): Boolean {
        depositFunds(amount, "M-Pesa STK Push ($purpose)")
        return true
    }

    fun saveSpareChange(billAmount: Double, spareAmount: Double, merchant: String = "M-Pesa Purchase"): Boolean {
        val totalAmount = billAmount + spareAmount
        val current = _userProfile.value
        if (totalAmount > current.safeToSpendToday) {
            return false
        }

        val newSafe = (current.safeToSpendToday - totalAmount).coerceAtLeast(0.0)
        val newVault = current.vaultSavingsTotal + spareAmount
        val newSpentToday = current.todayExpensesTotal + totalAmount
        val netMonthly = (current.monthlyBudget - current.fixedBills).coerceAtLeast(0.0)
        val dailyLimit = if (netMonthly > 0) netMonthly / 30.0 else 1100.0
        val usedPercent = ((newSpentToday / dailyLimit) * 100).toInt().coerceIn(0, 100)

        val updated = current.copy(
            safeToSpendToday = newSafe,
            vaultSavingsTotal = newVault,
            todayExpensesTotal = newSpentToday,
            dailyBudgetUsedPercent = usedPercent,
            initialDepositMade = true,
            score = current.score + 15
        )
        persistUser(updated)

        val spare = _spareChange.value
        val updatedAutoSaved = spare.autoSavedAmount + spareAmount
        _spareChange.value = spare.copy(
            merchant = merchant,
            autoSavedAmount = updatedAutoSaved
        )

        if (db != null) {
            scope.launch {
                db.transactionDao().insertTransaction(
                    TransactionEntity(
                        id = UUID.randomUUID().toString(),
                        title = "Store Purchase (KES ${billAmount.toInt()}) + Spare Change (KES ${spareAmount.toInt()})",
                        merchant = merchant,
                        amount = totalAmount,
                        category = ExpenseCategory.MISC,
                        timestamp = System.currentTimeMillis(),
                        isAutoSaved = true
                    )
                )
            }
        }
        return true
    }

    fun completeMicroChallenge(challengeId: String): Boolean {
        val currentList = _microChallengeList.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == challengeId }
        if (index != -1) {
            val challenge = currentList[index]
            if (!challenge.isCompleted) {
                val success = saveToVault(challenge.saveAmount, "Challenge: ${challenge.title}", isMpesaDirect = false)
                if (!success) return false

                currentList[index] = challenge.copy(isCompleted = true)
                _microChallengeList.value = currentList

                val user = _userProfile.value
                val updatedUser = user.copy(
                    score = user.score + 15,
                    streakDays = user.streakDays + 1
                )
                persistUser(updatedUser)

                if (db != null) {
                    scope.launch {
                        db.microChallengeDao().markCompleted(challengeId)
                    }
                }
                return true
            }
        }
        return false
    }

    fun addCustomMicroChallenge(title: String, emoji: String, saveAmount: Double, category: String) {
        val newId = System.currentTimeMillis().toString()
        val newChallenge = MicroChallenge(
            id = newId,
            title = title,
            emoji = emoji.ifBlank { "⚡" },
            saveAmount = saveAmount,
            category = category.ifBlank { "Custom Challenge" },
            isCompleted = false
        )
        _microChallengeList.value = _microChallengeList.value + newChallenge

        if (db != null) {
            scope.launch {
                db.microChallengeDao().insertChallenge(
                    MicroChallengeEntity(
                        id = newId,
                        title = newChallenge.title,
                        emoji = newChallenge.emoji,
                        saveAmount = newChallenge.saveAmount,
                        category = newChallenge.category,
                        isCompleted = false
                    )
                )
            }
        }
    }

    fun addChamaMember(name: String) {
        val current = _chamaGroup.value
        val newId = System.currentTimeMillis().toString()
        val newMember = ChamaMember(
            id = newId,
            name = name,
            isCurrentUser = false,
            progressPercent = 0,
            rank = current.members.size + 1
        )
        val updatedMembers = current.members + newMember
        _chamaGroup.value = current.copy(
            memberCount = updatedMembers.size,
            members = updatedMembers
        )
        if (db != null) {
            scope.launch {
                db.chamaDao().insertMember(
                    ChamaMemberEntity(newId, name, false, 0, updatedMembers.size)
                )
            }
        }
    }

    fun removeChamaMember(memberId: String) {
        val current = _chamaGroup.value
        val updatedMembers = current.members.filterNot { it.id == memberId }
        _chamaGroup.value = current.copy(
            memberCount = updatedMembers.size,
            members = updatedMembers
        )
        if (db != null) {
            scope.launch {
                db.chamaDao().deleteMemberById(memberId)
            }
        }
    }

    fun addGoal(title: String, emoji: String, targetAmount: Double, estimatedDate: String) {
        val newId = System.currentTimeMillis().toString()
        val newGoal = SavingsGoal(
            id = newId,
            title = title,
            emoji = emoji.ifBlank { "🎯" },
            estimatedDate = if (estimatedDate.startsWith("Est.")) estimatedDate else "Est. $estimatedDate",
            currentAmount = 0.0,
            targetAmount = targetAmount
        )
        _goals.value = _goals.value + newGoal

        if (db != null) {
            scope.launch {
                db.goalDao().insertGoal(
                    GoalEntity(
                        id = newId,
                        title = newGoal.title,
                        emoji = newGoal.emoji,
                        estimatedDate = newGoal.estimatedDate,
                        currentAmount = 0.0,
                        targetAmount = targetAmount
                    )
                )
            }
        }
    }

    fun depositToGoal(goalId: String, amount: Double): Boolean {
        val current = _userProfile.value
        if (amount > current.safeToSpendToday) {
            return false
        }
        val success = logExpense(amount, "Goal Deposit", ExpenseCategory.SAVINGS)
        if (!success) return false

        val currentList = _goals.value.map { goal ->
            if (goal.id == goalId) {
                goal.copy(currentAmount = goal.currentAmount + amount)
            } else goal
        }
        _goals.value = currentList
        if (db != null) {
            scope.launch {
                db.goalDao().depositToGoal(goalId, amount)
            }
        }
        return true
    }

    fun unlockVault(amount: Double): Boolean {
        val current = _userProfile.value
        if (current.vaultSavingsTotal >= amount && amount > 0) {
            val newVault = current.vaultSavingsTotal - amount
            val newSafe = current.safeToSpendToday + amount
            val updated = current.copy(
                vaultSavingsTotal = newVault,
                safeToSpendToday = newSafe
            )
            persistUser(updated)
            if (db != null) {
                scope.launch {
                    db.transactionDao().insertTransaction(
                        TransactionEntity(
                            id = UUID.randomUUID().toString(),
                            title = "Unlocked Kesho Vault Withdrawal",
                            merchant = "Vault Access",
                            amount = amount,
                            category = ExpenseCategory.SAVINGS,
                            timestamp = System.currentTimeMillis(),
                            isAutoSaved = false
                        )
                    )
                }
            }
            return true
        }
        return false
    }

    fun deleteGoal(goalId: String) {
        _goals.value = _goals.value.filterNot { it.id == goalId }
        if (db != null) {
            scope.launch {
                db.goalDao().deleteGoalById(goalId)
            }
        }
    }
}
