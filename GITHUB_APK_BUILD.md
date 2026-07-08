# راهنمای گرفتن خروجی APK با GitHub Actions

این پروژه آماده آپلود در GitHub است و فایل Workflow در مسیر زیر قرار دارد:

```text
.github/workflows/build-apk.yml
```

## روش سریع با وب‌سایت GitHub

1. در GitHub یک Repository جدید بسازید. پیشنهاد: `private`.
2. فایل ZIP پروژه را در کامپیوتر خود Extract کنید.
3. داخل پوشه Extract شده بروید و همه فایل‌ها و پوشه‌ها را انتخاب کنید.
4. در Repository روی `Add file` و سپس `Upload files` بزنید.
5. همه فایل‌ها را آپلود کنید. دقت کنید پوشه مخفی `.github` هم آپلود شود.
6. روی `Commit changes` بزنید.
7. از تب `Actions`، Workflow با نام `Build Android APK` را باز کنید.
8. اگر خودکار اجرا نشد، روی `Run workflow` بزنید.
9. بعد از سبز شدن Build، پایین صفحه Run، بخش `Artifacts` را ببینید.
10. فایل `AbdolahiCementApp-apks` را دانلود کنید.

داخل Artifact معمولاً این خروجی‌ها وجود دارد:

```text
app-debug.apk
app-release-unsigned.apk
```

## روش با Git روی سیستم

```bash
git init
git add .
git commit -m "Initial Android app with GitHub APK build"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```

سپس در GitHub به تب `Actions` بروید و Artifact خروجی APK را دانلود کنید.

## نکته مهم درباره APKها

- `app-debug.apk` برای تست روی گوشی مناسب است و به صورت debug امضا می‌شود.
- `app-release-unsigned.apk` نسخه Release بدون امضای رسمی است و برای انتشار عمومی باید با Keystore اختصاصی شما امضا شود.
- کلیدها، توکن‌ها و اطلاعات اتصال کانال‌ها را داخل سورس قرار ندهید. این اطلاعات باید از بک‌اند یا GitHub Secrets مدیریت شوند.

## اگر Build خطا داد

اول این موارد را بررسی کنید:

1. پوشه `.github` واقعاً در Repository آپلود شده باشد.
2. فایل‌های `settings.gradle.kts`، `build.gradle.kts` و پوشه `app` در ریشه Repository باشند.
3. در تب `Actions`، خطای دقیق مرحله Build را باز کنید و متن خطا را بررسی کنید.


## رفع خطای platforms;android-37

در نسخه اصلاح‌شده، `compileSdk` و `targetSdk` روی 36 تنظیم شده‌اند و Workflow نیز بسته `platforms;android-36` را نصب می‌کند. اگر در Actions خطای `Failed to find package platforms;android-37` دیدید، مطمئن شوید همین نسخه جدید ZIP را آپلود کرده‌اید.

## رفع خطای Kotlin Android Plugin در AGP 9

اگر خطای زیر را دیدید:

```text
The 'org.jetbrains.kotlin.android' plugin is no longer required for Kotlin support since AGP 9.0.
```

این ZIP اصلاح شده را آپلود کنید. در این نسخه پلاگین Kotlin Android حذف شده و تنظیمات طبق AGP 9 اصلاح شده است. جزئیات در فایل `GITHUB_AGP9_KOTLIN_FIX.md` قرار دارد.
