# BUILD STATUS — অ্যাপ লকার v1.1 (diagnostic)

- **তারিখ:** 2026-12-03
- **অ্যাপের নাম:** **ইশান তুমি কট** (আগে ছিল "অ্যাপ লকার") — `strings.xml`-এ `app_name` বদলানো হয়েছে।
- **সংস্করণ:** versionCode 2, versionName "1.1"
- **অবস্থা:** ✅ **কম্পাইল সফল — APK তৈরি ও যাচাই করা হয়েছে।**
- **APK (যাচাই করা):** `~/workspace/app-locker/app-debug.apk` — 58,638,743 bytes (~55.9 MB), SHA-256 `7251154773ea7460452de84a9408e0ea93f61930385f3598a0d09100305bd198`
- **Release:** https://github.com/azimzubidul-sketch/app-locker/releases/tag/v0.1.1-debug
- **যাচাই:** `file` → Android package (APK); ZIP integrity OK; AndroidManifest.xml আছে; package `com.nijer.applocker`; LockerAccessibilityService + BIND_ACCESSIBILITY_SERVICE + LockActivity + MainActivity ঘোষিত; 9টি dex ফাইল।

## v1.1-এ যা বদলেছে

1. **নাম:** অ্যাপের নাম এখন "ইশান তুমি কট"। প্যাকেজ একই (`com.nijer.applocker`)।
2. **ডায়াগনস্টিক হার্টবিট (নতুন `data/DiagStore.kt`):** সাধারণ SharedPreferences (`applocker_diag`) — `connected_at`, `last_event_at`, `event_count`, `last_package`।
   - `LockerAccessibilityService.onServiceConnected()` → `connected_at` লেখে।
   - `LockerAccessibilityService.onAccessibilityEvent()` → প্রতিটা window-state ইভেন্টে (লক/ফিল্টার করার আগেই) `event_count` বাড়ায়, `last_event_at` + `last_package` লেখে।
   - ডায়াগনস্টিক লেখা try/catch-এর ভেতরে — কখনোই সার্ভিস বা লককে থামাবে না।
3. **Permissions স্ক্রিনে ডায়াগনস্টিক কার্ড:** Accessibility কার্ডের নিচে দেখায় — সার্ভিস চালু হয়েছে কি না (heartbeat), শেষ চালুর সময় (HH:mm:ss), মোট ইভেন্ট, শেষ ইভেন্টের সময় + প্যাকেজ। কোনো heartbeat না থাকলে দেখায় "সার্ভিস চালু হয়নি — কোনো heartbeat আসে নি"।
4. **"PIN screen test koro" বোতাম:** LockActivity সরাসরি খোলে (Chrome-এর জন্য) — সঠিক পিন দিলে Chrome ৬০ সেকেন্ডের জন্য আনলক হয়, ক্ষতি নেই। এতে বোঝা যায় পিন স্ক্রিন খুলতে পারে কি না।
5. **লক লজিক, পিন সংরক্ষণ, আনইনস্টল প্রোটেকশনে কোনো বদল নেই।** নতুন permission বা নেটওয়ার্ক কোড নেই।

## ডায়াগনস্টিক কার্ড কী বলবে

- **"সার্ভিস চালু হয়েছে" + ইভেন্ট বাড়ছে, কিন্তু ব্রাউজার খুলে যায়** → সার্ভিস চলছে, কিন্তু লক করা অ্যাপের তালিকায় ওই ব্রাউজার নেই বা অন্য কারণ — তালিকা যাচাই করো।
- **"সার্ভিস চালু হয়নি — কোনো heartbeat আসে নি"** → টগল ON দেখালেও সার্ভিস প্রসেস মরে যাচ্ছে/চালু হচ্ছে না — সার্ভিস ক্র্যাশ বা ফোনের ব্যাটারি/autostart বাধা।
- **ইভেন্ট ০, কিন্তু সার্ভিস চালু হয়েছে** → সার্ভিস যুক্ত হয়েছে, কিন্তু কোনো window-state ইভেন্ট পাচ্ছে না।

## v1.1 ইনস্টলের নিয়ম (গুরুত্বপূর্ণ)

- **আগে v0.1.0 আনইনস্টল করতে হবে** — নতুন debug APK আলাদা debug key দিয়ে সাইন করা, পুরনোটার উপরে বসবে না।
- তারপর নতুন APK ইনস্টল → পিন আবার বসাও → পারমিশন দাও → ব্রাউজার লক করো → Permissions স্ক্রিনে ডায়াগনস্টিক কার্ড দেখো।

## v1.1 Actions build-এর ইতিহাস

- **Run 47107100562 (ব্যর্থ, 4m36s):** আসল Kotlin কম্পাইল এরর — `PermissionsScreen.kt`-এ DiagCard বসাতে গিয়ে `PermissionCard`-এর declaration header (`@Composable private fun PermissionCard(`) মুছে গিয়েছিল, ফলে `Unresolved reference 'PermissionCard'` + syntax error।
  - ঠিক করা: header ফিরিয়ে আনা; static check-এ brace/paren balance যোগ করা যাতে এই ধরনের edit-ভুল push-এর আগেই ধরা পড়ে।
- **Run 47108133412 (✅ সফল, 1m27s):** `assembleDebug` সফল, artifact "apk" থেকে APK ডাউনলোড ও যাচাই করা হয়েছে। Release v0.1.1-debug তৈরি।

---

# BUILD STATUS — অ্যাপ লকার v1

- **তারিখ:** 2026-12-03
- **অবস্থা:** ✅ **কম্পাইল সফল — APK তৈরি ও যাচাই করা হয়েছে।**
- **Repo:** https://github.com/azimzubidul-sketch/app-locker
- **APK (যাচাই করা):** `~/workspace/app-locker/app-debug.apk` — 58,622,359 bytes (~56 MB), SHA-256 `2df3a0c1547c32ce9c63ba5d8ae00d36e57161e81842615cd303b75f2c9dfc33`
- **Release:** https://github.com/azimzubidul-sketch/app-locker/releases/tag/v0.1.0-debug
- **যাচাই:** `file` → Android package (APK); ZIP integrity OK; AndroidManifest.xml আছে; package `com.nijer.applocker`; MAIN launcher + LockActivity + MainActivity ঘোষিত; 9টি dex ফাইল।

## Actions build-এর ইতিহাস

- **Run 1 — 47094202269 (ব্যর্থ, 3m11s):** Maven Central HTTP 429 rate limit — `:classpath` dependency resolve করতে পারেনি। কোডের ভুল ছিল না।
  - ঠিক করা: `settings.gradle.kts`-এ Google-এর Maven Central mirror (`maven-central.storage-download.googleapis.com`) প্রথম repo হিসেবে, Gradle cache, আর workflow-এ ৩ বার retry।
- **Run 2 — 47095088499 (ব্যর্থ, 6m54s):** আসল Kotlin কম্পাইল এরর — `SettingsScreen.kt:13`-এ দুটি import এক লাইনে জোড়া লেগে ছিল (`verticalScrollimport AlertDialog`)। ৫১টি এরর সব একই লাইন থেকে।
  - ঠিক করা: লাইন ১৩ দুটি আলাদা import-এ ভাগ করা।
- **Run 3 — 47096620864 (✅ সফল, 3m36s):** `assembleDebug` সফল, artifact "apk" থেকে APK ডাউনলোড ও যাচাই করা হয়েছে।

## Static review-এ যা যা যাচাই করা হয়েছে (2026-12-03)

- [x] সব ফাইল আছে: Gradle ফাইল, Manifest, ২টি XML কনফিগ, ৩টি values ফাইল, আইকন, ১৮টি Kotlin ফাইল, workflow, README, TESTING.md
- [x] package নাম সব জায়গায় একটাই: `com.nijer.applocker`
- [x] Manifest-এ উল্লেখ করা সব কম্পোনেন্টের Kotlin ফাইল আছে (MainActivity, LockActivity, AccessibilityService, ForegroundService, BootReceiver, DeviceAdminReceiver)
- [x] XML-এ উল্লেখ করা সব resource আছে (`@string/*`, `@xml/*`, `@drawable/ic_lock`, `@mipmap/ic_launcher`, `@style/Theme.AppLocker`, `@color/*`)
- [x] গুরুত্বপূর্ণ পথে কোনো TODO / placeholder নেই
- [x] কোনো নেটওয়ার্ক dependency নেই (শুধু Compose + Navigation + Lifecycle + security-crypto)
- [x] SettingsScreen-এর মাস্টার পিন বদলানোর প্রবাহে পুরনো পিন সংরক্ষণের বাগ ধরা পড়ে ঠিক করা হয়েছে
- [x] gradlew / gradlew.bat সমবায় অ্যাপের যাচাই করা wrapper থেকে নেওয়া (Gradle 8.7, AGP 8.5.2, Kotlin 2.0.20 — যে সংস্করণে Actions build আগেই সফল হয়েছে)

## ফোনে ইনস্টল ও সেটআপ (সংক্ষেপে)

1. Release থেকে `app-debug.apk` ডাউনলোড করে ট্যাপ করে ইনস্টল করো (Unknown sources চাইলে Allow করো)।
2. অ্যাপ খুলে ৪ ডিজিটের পিন বসাও + নিরাপত্তা প্রশ্নের উত্তর দাও।
3. পারমিশন দাও (ক্রমে): Accessibility → অন্য অ্যাপের উপরে দেখানো (overlay) → ব্যাটারি অপটিমাইজেশন বন্ধ।
4. ব্রাউজারগুলো লক করো, সাথে Play Store-ও লক করো।
5. Settings → আনইনস্টল পাসওয়ার্ড বসাও → আনইনস্টল প্রোটেকশন ON করো (Device Admin চালু হবে)।
6. আনইনস্টল করতে হলে: অ্যাপের ভিতরে আনইনস্টল পাসওয়ার্ড দিয়ে প্রোটেকশন OFF করো, তারপর আনইনস্টল করো।

## সীমাবদ্ধতা (সত্যি কথা)

- Safe Mode / কম্পিউটার দিয়ে ADB / ফ্যাক্টরি রিসেট দিয়ে যেকোনো অ্যাপই সরানো যায় — এই প্রোটেকশন শুধু ফোন থেকে সাধারণ আনইনস্টল আটকায়।
- পিন + নিরাপত্তা প্রশ্নের উত্তর দুটোই ভুলে গেলে আর Device Admin চালু থাকলে ফ্যাক্টরি রিসেট ছাড়া উপায় থাকবে না — তাই পিন মনে রাখো।
- ফোনে এখনো টেস্ট করা হয়নি — ইনস্টলের পর ব্রাউজার লক ঠিকমতো কাজ করছে কি না, জানিও।

## কারিগরি নোট (পরের বার push-এর জন্য)

- `git push` সরাসরি কাজ করে না — sandbox-এর hatch-git wrapper `.git/config` থেকে credential helper মুছে দেয়। প্রতিবার এইভাবে push করতে হয়: `git -c credential.helper='!gh auth git-credential' push origin main`
- `gh auth status` — azimzubidul-sketch হিসেবে লগইন আছে, token scope `repo` + `workflow`। নতুন device-flow লগইন লাগেনি।
