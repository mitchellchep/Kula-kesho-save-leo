# Guide: Publishing Your Android App to the Google Play Store

To publish **Kula Kesho, Save Leo** to the Google Play Store, follow this step-by-step release pipeline.

---

## Step 1: Prepare Your App for Release (`app/build.gradle.kts`)
Before generating a release build, ensure your versioning and package settings are configured in `app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        applicationId = "com.example.kksl"
        minSdk = 24
        targetSdk = 35
        versionCode = 1 // Increment this for every new update (e.g. 2, 3...)
        versionName = "1.0" // User-facing version string
        ...
    }
}
```

---

## Step 2: Generate a Signed Android App Bundle (.AAB)
Google Play requires apps to be submitted as **Android App Bundles (.aab)**.

1. In Android Studio, go to the top menu: **Build > Generate Signed Bundle / APK...**
2. Choose **Android App Bundle** and click **Next**.
3. Create or select a **Key Store**:
   * Click **Create new...** if you don't have one.
   * Choose a secure file path for your `.jks` keystore file.
   * Enter strong passwords for the keystore and key.
   * Fill in your name/organization details. **(Keep your keystore file and passwords safe! If you lose them, you cannot publish updates to your app).**
4. Click **Next**, select the **release** build variant, and click **Finish**.
5. Android Studio will compile and generate the signed `.aab` file (usually located in `app/release/app-release.aab`).

---

## Step 3: Set Up Your Google Play Console Account
1. Go to the [Google Play Console](https://play.google.com/console/).
2. Sign in with your Google account and pay the one-time **$25 developer registration fee**.
3. Click **Create App**:
   * App name: *Kula Kesho, Save Leo*
   * Default language: *English*
   * App type: *App*
   * Category: *Finance*
   * Pricing: *Free*

---

## Step 4: Fill Out Store Listing & Compliance Forms
In the Play Console dashboard for your app, complete the required sections:
1. **Store Listing**:
   * Short description (up to 80 chars): *Smart daily budgeting, Chamas & locked savings for African youth.*
   * Full description of features (Safe-to-Spend, AI categorization, Chama savings).
   * App Icon (512x512px PNG) and Feature Graphic (1024x500px PNG).
   * Phone and 7-inch/10-inch tablet screenshots.
2. **Privacy Policy**:
   * Provide a public URL explaining how user data (like M-Pesa phone number and budget data stored locally in Room DB) is handled.
3. **Data Safety Form**:
   * Declare what data is collected (e.g., financial/budget preferences stored locally).
4. **App Content & Content Rating**:
   * Fill out the questionnaire to receive your IARC content rating.
   * Declare target audience (e.g., ages 18+ for finance).

---

## Step 5: Upload and Publish Your App
1. In the Play Console, navigate to **Production** (or **Testing > Closed testing** first).
2. Click **Create new release**.
3. Upload your signed `app-release.aab` file.
4. Review release details, enter release notes (e.g., *"Initial Release of Kula Kesho, Save Leo"*), and click **Save**.
5. Click **Send for review**.

Once reviewed and approved by Google (usually within 24–48 hours), your app will be live on the Google Play Store!
