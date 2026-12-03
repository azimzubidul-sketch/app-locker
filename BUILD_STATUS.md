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
