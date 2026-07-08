# اصلاح خطای AGP 9 و Kotlin Android Plugin

اگر GitHub Actions این خطا را بدهد:

```text
The 'org.jetbrains.kotlin.android' plugin is no longer required for Kotlin support since AGP 9.0.
Solution: Remove the 'org.jetbrains.kotlin.android' plugin from this project's build file.
```

دلیلش این است که از Android Gradle Plugin 9 به بعد، Kotlin داخل AGP فعال است و دیگر نباید پلاگین `org.jetbrains.kotlin.android` در ماژول Android اعمال شود.

در این نسخه اصلاح شده:

- پلاگین `org.jetbrains.kotlin.android` از `build.gradle.kts` ریشه و `app/build.gradle.kts` حذف شد.
- پلاگین `org.jetbrains.kotlin.kapt` با `com.android.legacy-kapt` جایگزین شد تا Room compiler همچنان کار کند.
- تنظیم `android.kotlinOptions` حذف شد و به‌جای آن `compileOptions` با Java 17 تنظیم شد.
- خطای escape در Regex قیمت در `MockBackendApi.kt` هم اصلاح شد.

فایل APK بعد از اجرای Workflow از مسیر زیر در Artifact ساخته می‌شود:

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release-unsigned.apk
```
