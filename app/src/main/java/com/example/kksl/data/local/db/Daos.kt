package com.example.kksl.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 'current_user'")
    fun getUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 'current_user'")
    suspend fun getUserDirect(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity)
}

@Dao
interface MicroChallengeDao {
    @Query("SELECT * FROM micro_challenges")
    fun getAllChallenges(): Flow<List<MicroChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: MicroChallengeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChallenges(challenges: List<MicroChallengeEntity>)

    @Query("UPDATE micro_challenges SET isCompleted = 1 WHERE id = :challengeId")
    suspend fun markCompleted(challengeId: String)

    @Query("UPDATE micro_challenges SET isCompleted = 0")
    suspend fun resetAllChallenges()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE timestamp >= :startOfDayTimestamp AND category != 'SAVINGS'")
    fun getTodayExpensesSum(startOfDayTimestamp: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE isDemo = 1")
    suspend fun deleteDemoTransactions()

    @Query("SELECT * FROM transactions WHERE isDemo = 0 ORDER BY timestamp DESC")
    fun getNonDemoTransactions(): Flow<List<TransactionEntity>>
}

@Dao
interface UserMerchantCategoryDao {
    @Query("SELECT * FROM user_merchant_categories")
    fun getAllUserMerchantCategories(): Flow<List<UserMerchantCategoryEntity>>

    @Query("SELECT * FROM user_merchant_categories")
    suspend fun getAllUserMerchantCategoriesDirect(): List<UserMerchantCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserMerchantCategory(entity: UserMerchantCategoryEntity)
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills")
    fun getAllBills(): Flow<List<BillEntity>>

    @Query("SELECT SUM(amount) FROM bills WHERE isReserved = 1")
    fun getTotalReservedBillsSum(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBills(bills: List<BillEntity>)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGoals(goals: List<GoalEntity>)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: String)

    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()

    @Query("UPDATE goals SET currentAmount = currentAmount + :amount WHERE id = :goalId")
    suspend fun depositToGoal(goalId: String, amount: Double)
}

@Dao
interface ChamaDao {
    @Query("SELECT * FROM chama_groups")
    fun getAllChamaGroups(): Flow<List<ChamaGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChamaGroup(chama: ChamaGroupEntity)

    @Query("UPDATE chama_groups SET currentSavedAmount = currentSavedAmount + :amount WHERE id = :id")
    suspend fun contributeToChama(id: String, amount: Double)

    @Query("SELECT * FROM chama_members")
    fun getAllMembers(): Flow<List<ChamaMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: ChamaMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMembers(members: List<ChamaMemberEntity>)

    @Query("DELETE FROM chama_members WHERE id = :memberId")
    suspend fun deleteMemberById(memberId: String)
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM trusted_contacts")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllContacts(contacts: List<ContactEntity>)

    @Query("DELETE FROM trusted_contacts WHERE id = :contactId")
    suspend fun deleteContactById(contactId: String)
}
