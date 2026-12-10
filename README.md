# Kula Kesho, Save Leo 🐽

**Kula Kesho, Save Leo** ("Eat tomorrow, save today") is a smart, localized financial discipline and budgeting mobile application built specifically for African youth and students. It combines intelligent daily budgeting (Safe-to-Spend), impulse protection (Locked Savings Vault), community savings (**Chamas**), and on-device machine learning.

---

## 🎨 UI/UX Mockups & Design Link
* **Figma / Design Mockups Link**: https://www.figma.com/make/G46O1Uww0wv5gouo4jNWzk/Interactive-Mobile-App-Prototype

---

## 🚀 Key Features

1. **Daily Safe-to-Spend Budgeting**:
   * Automatically calculates net spendable income by reserving essential fixed bills (Rent, KPLC, Tuition) from total income/salary.
   * Computes a strict daily allowance (`Safe-to-Spend Today`), helping users avoid running out of cash before month-end.
   * **Overspending Guardrails**: Prevents transactions from going through if the amount exceeds today's available Safe-to-Spend balance.

2. **Locked Kesho Savings Vault**:
   * A dedicated vault protected from impulse spending.
   * Fully interactive: Users can tap the vault card on the dashboard to view details and securely unlock/withdraw funds back to their Safe-to-Spend wallet.

3. **Savings Goals & Micro-Challenges**:
   * Create custom savings goals (e.g. *Mombasa Trip*, *Diet*) that reflect directly in the Rewards tab.
   * Fun daily micro-challenges that encourage micro-savings, build discipline streaks, and deduct correctly from Safe-to-Spend.

4. **Group Savings (Chamas)**:
   * Table Banking & Merry-Go-Round group savings for trips, investments, and emergency funds.
   * Newly added members correctly start at `0%` progress until they contribute.

5. **On-Device Machine Learning Categorisation**:
   * Powered by a local Python integration (Chaquopy with `pandas` & `numpy`), the app automatically categorises typed expense notes and imported M-Pesa transaction texts in real-time without cloud servers.

6. **Secure AI Chat Assistant**:
   * Conversational assistant to help users save money, check balances, or allocate income, backed by explicit M-Pesa PIN authorization and informed consent workflows.

---

## 🛠️ Tech Stack

* **UI Framework**: Jetpack Compose & Material 3 (with adaptive design & custom themes).
* **Architecture**: MVVM (Model-View-ViewModel) with Kotlin Coroutines & StateFlow.
* **Local Database**: Room Persistence Library (SQLite).
* **AI / ML Integration**: Chaquopy (Embedded Python runtime with `numpy`, `pandas`, and `joblib`).
* **Navigation**: Jetpack Navigation Compose.

---

## 📦 Building and Running

1. Open the project in **Android Studio** (Arctic Fox or newer).
2. Sync project with Gradle files (`File > Sync Project with Gradle Files`).
3. Connect an Android device or start an Emulator (API 24+).
4. Click **Run** (`Shift + F10`) to build and deploy the app.
5. To build a standalone APK, go to **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
