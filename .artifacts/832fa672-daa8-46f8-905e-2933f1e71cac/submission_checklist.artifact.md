# Project Submission Checklist & Deliverables

To satisfy all project submission requirements, ensure you prepare the following three items:

---

## 1. The App's APK File
* **How to Build the APK in Android Studio:**
  1. Go to the top menu: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
  2. Once the build finishes successfully, click the notification popup ("Locate") or find it at:
     `app/build/outputs/apk/debug/app-debug.apk` (or `app/build/outputs/apk/release/app-release.apk`).
* **Play Store Publication:**
  * As noted earlier, submitting the app bundle (`.aab`) to the Google Play Console provides the added advantage of a live store link!

---

## 2. Link to Complete Mockups
* **Where to include:**
  * If you created UI mockups in Figma, Adobe XD, or Balsamiq for your class presentation, export the shareable link and include it in your submission README or report document.

---

## 3. All Development Files (Project Folder, Code, Resources)
* **What to include in your submission archive (.zip):**
  * **Source Code Folder:** The complete `kksl` project folder (including `app/src/`, `gradle/`, `build.gradle.kts`, `settings.gradle.kts`, etc.).
  * **Databases & Assets:** Room DB schema and packaged local assets (`app/src/main/assets/data/`, Python models/scripts in `app/src/main/python/`).
  * **Media Resources:** App icons, vector assets, and drawables located in `app/src/main/res/drawable/` and `mipmap/`.
* **Important Zipping Tip:**
  * Before zipping your project folder, exclude heavy build folders (`build/`, `.gradle/`, `.idea/caches/`) to keep the zip file size small and clean.
