# BUILD STATUS — অ্যাপ লকার v1

- **তারিখ:** 2026-12-03
- **অবস্থা:** কোড লেখা শেষ, static review করা হয়েছে। **এখনো কম্পাইল করা হয়নি।**
- **কেন কম্পাইল হয়নি:** এই VM-এ লোকাল Gradle build বন্ধ আছে (Gradle daemon IPC সমস্যা — সমবায় অ্যাপের সময়ও একই সমস্যা ছিল)। তাই "কম্পাইল হয়েছে" বলে দাবি করা যাবে না।
- **পরের ধাপ:** GitHub-এ repo বানিয়ে push করো (ব্যবহারকারীর সিদ্ধান্ত বাকি) → `.github/workflows/build-apk.yml` থেকে **Build APK** রান করো → Actions-এ সবুজ (success) হলে APK ডাউনলোড করো।

## Static review-এ যা যা যাচাই করা হয়েছে (2026-12-03)

- [x] সব ফাইল আছে: Gradle ফাইল, Manifest, ২টি XML কনফিগ, ৩টি values ফাইল, আইকন, ১৮টি Kotlin ফাইল, workflow, README, TESTING.md
- [x] package নাম সব জায়গায় একটাই: `com.nijer.applocker`
- [x] Manifest-এ উল্লেখ করা সব কম্পোনেন্টের Kotlin ফাইল আছে (MainActivity, LockActivity, AccessibilityService, ForegroundService, BootReceiver, DeviceAdminReceiver)
- [x] XML-এ উল্লেখ করা সব resource আছে (`@string/*`, `@xml/*`, `@drawable/ic_lock`, `@mipmap/ic_launcher`, `@style/Theme.AppLocker`, `@color/*`)
- [x] গুরুত্বপূর্ণ পথে কোনো TODO / placeholder নেই
- [x] কোনো নেটওয়ার্ক dependency নেই (শুধু Compose + Navigation + Lifecycle + security-crypto)
- [x] SettingsScreen-এর মাস্টার পিন বদলানোর প্রবাহে পুরনো পিন সংরক্ষণের বাগ ধরা পড়ে ঠিক করা হয়েছে
- [x] gradlew / gradlew.bat সমবায় অ্যাপের যাচাই করা wrapper থেকে নেওয়া (Gradle 8.7, AGP 8.5.2, Kotlin 2.0.20 — যে সংস্করণে Actions build আগেই সফল হয়েছে)

## প্রথম Actions build-এ যা দেখতে হবে

- `assembleDebug` সফল হলে artifact-এ `app-debug.apk` আসবে।
- ব্যর্থ হলে লগের প্রথম error-টা দেখে ঠিক করতে হবে (সাধারণ সন্দেহ: security-crypto alpha সংস্করণ, বা Compose BOM সংস্করণ)।
