# Kula Kesho, Save Leo 🐽

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![Python / ML](https://img.shields.io/badge/AI%2FMl-Chaquopy%20%7C%20Python-orange.svg)](https://chaquopy.com)
[![Database](https://img.shields.io/badge/Database-Room%20SQLite-yellow.svg)](https://developer.android.com/training/data-storage/room)

**Kula Kesho, Save Leo** ("Eat tomorrow, save today") is an advanced, localized financial discipline and budgeting mobile application engineered specifically for African youth and students. It combines intelligent daily budgeting (**Safe-to-Spend**), impulse protection (**Locked Savings Vault**), community table banking (**Chamas**), and a robust **on-device machine learning engine** running entirely offline.

---

## 🎨 UI/UX Mockups & Design Link
* **Figma / Design Mockups Link**: [Interactive Mobile App Prototype](https://www.figma.com/make/G46O1Uww0wv5gouo4jNWzk/Interactive-Mobile-App-Prototype)

---

## 🧠 Deep Dive: The AI & Machine Learning Architecture

Unlike standard cloud-dependent apps, **Kula Kesho, Save Leo** embeds an **on-device machine learning inference pipeline** using **Chaquopy** (Python runtime on Android). This ensures lightning-fast classification, 100% data privacy, and zero internet dependency.

### **1. The Model & Datasets**
* **Model Serialization (`.joblib`)**: Pre-trained scikit-learn compatible classifiers and TF-IDF / keyword vectorizers are bundled locally inside the app assets (`app/src/main/python/`).
* **Local Datasets & Knowledge Bases**:
  * `categories_and_keywords.json`: Contains exhaustive rule-based and data-driven training keyword mappings for automated transaction categorisation (*Food, Groceries, Medical, Transport, Utilities, Entertainment, Savings*).
  * `kenya_benchmarks.json`: Aggregated household survey data (Kenya National Bureau of Statistics) providing baseline cost-of-living benchmarks across urban and rural residences.
* **Inference Script (`app.py`)**: A local Python script executed by the Android runtime that exposes two primary prediction APIs:
  1. `classify_note(note)`: Automatically classifies raw expense descriptions and M-Pesa SMS transaction text into standardized financial categories with confidence scores.
  2. `predict_overspend(...)`: Evaluates student/youth financial parameters (monthly income, fixed bills/tuition, major, payment methods) to compute an **overspend risk probability score**.

### **2. Kotlin-Python Bridge Workflow (`PredictionBridge.kt`)**
```mermaid
graph TD
    A[User Types Expense Note / Imports M-Pesa SMS] --> B[Kotlin PredictionBridge]
    B --> C[Chaquopy Android Python Runtime]
    C --> D[app.py Local Inference Engine]
    D --> E[joblib Model & Dataset Lookups]
    E --> F[JSON Prediction Response: Category & Confidence]
    F --> G[Real-Time UI Badge & Safe-to-Spend Integration]
```

---

## 📱 Detailed App Functionality & Modules

### **1. Daily Safe-to-Spend Budgeting & Overspending Guardrails**
* **Net Spendable Calculation**: When a user sets up their profile, the app automatically reserves essential fixed bills (Rent, Utilities, Tuition) from their monthly salary/allowance.
* **Daily Allowance**: Computes a strict daily limit (`Safe-to-Spend Today`), helping users pace their spending.
* **Transaction Guardrails**: If a user attempts to log an expense or transfer funds exceeding their available daily Safe-to-Spend balance, **the transaction is safely blocked**, enforcing strict financial discipline.

### **2. Locked Kesho Savings Vault**
* **Impulse Protection**: A secure vault where savings are sequestered away from everyday spending.
* **Interactive Access**: Users can tap the vault card on the dashboard to view details and securely unlock or withdraw funds back to their Safe-to-Spend wallet.

### **3. Savings Goals & Micro-Challenges**
* **Custom Savings Goals**: Users can define specific goals (e.g., *Mombasa Trip*, *Diet*, *New Phone*). Savings authorized via chat or deposits directly fund these goals and reflect in the **Rewards tab**.
* **Micro-Challenges**: Engaging daily discipline challenges (e.g., *"Pass on extra soda"*, *"Skip takeout coffee"*) that deduct from Safe-to-Spend and build active savings streaks.

### **4. Community Savings (Chamas)**
* **Table Banking & Merry-Go-Rounds**: Allows users to create or participate in group savings circles for shared goals and investments.
* **Zero-Base Member Tracking**: Newly added Chama members correctly start at `0%` progress until they log their first contribution.

### **5. Secure AI Chat Assistant & M-Pesa Workflow**
* **Text-Based Assistant**: Conversational interface for natural language financial commands (e.g., *"Save 500 for lunch"*, *"Put 1000 to Chama"*, *"Check my balance"*).
* **Informed Consent & PIN Authorization**: All AI-suggested financial actions require explicit 4-digit M-Pesa security PIN verification and CBK-regulated consent modals before execution.

---

## 🛠️ Tech Stack & Architecture

* **UI Framework**: Jetpack Compose & Material 3 (declarative UI, adaptive layouts, custom themes).
* **Architecture**: MVVM (Model-View-ViewModel) pattern with Kotlin Coroutines and reactive `StateFlow`.
* **Local Persistence**: Room Persistence Library (SQLite database with auto-migrations and DAOs).
* **AI & Machine Learning**: Chaquopy (Embedded Python 3.11/3.13 runtime with `numpy`, `pandas`, and `joblib`).
* **Navigation**: Jetpack Navigation Compose.

---

## 📦 Building and Running

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/mitchellchep/Kula-kesho-save-leo.git
   ```
2. **Open in Android Studio**:
   * Open Android Studio (Arctic Fox or newer) and select **Open an Existing Project**, pointing to the cloned folder.
3. **Sync Gradle**:
   * Let Gradle sync dependencies (`File > Sync Project with Gradle Files`).
4. **Run on Device / Emulator**:
   * Connect an Android device (API 24+) or start an emulator and click **Run (`Shift + F10`)**.
5. **Generate Standalone APK**:
   * Go to **Build > Build Bundle(s) / APK(s) > Build APK(s)** to export the debug/release APK.
