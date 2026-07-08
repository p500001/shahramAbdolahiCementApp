# Abdolahi Cement Android App / اپلیکیشن عبدالهی سمنت

این پروژه یک MVP اندروید برای مدیریت، تولید، و انتشار محتوای شبکه‌های اجتماعی برند **عبدالهی سمنت** است.

## تکنولوژی‌ها

- Kotlin
- Jetpack Compose با چیدمان راست‌چین فارسی
- MVVM
- StateFlow
- DataStore برای ذخیره توکن ورود
- Room برای تاریخچه پست‌های تولیدشده
- REST API contract با `AbdolahiBackendApi`
- Mock implementation با `MockBackendApi`
- Image Picker برای انتخاب تصویر از گالری

## قابلیت‌های پیاده‌سازی‌شده

1. صفحه ورود و ذخیره توکن
2. داشبورد وضعیت محتوا
3. مدیریت کانال‌های رقیب
4. نمایش و ورود دستی پست‌های رقیب
5. Wizard شش‌مرحله‌ای:
   - انتخاب پست رقیب
   - تولید متن با Mock GPT
   - ویرایش متن، قیمت، شماره تماس، محصول و هشتگ
   - تولید/ویرایش Mock تصویر AI یا انتخاب از گالری
   - پیش‌نمایش
   - انتشار Mock و نمایش وضعیت هر پلتفرم
6. مدیریت کانال‌های خروجی برند
7. تاریخچه پست‌ها در Room
8. تنظیمات برند عبدالهی سمنت
9. هشدار حقوقی/محتوایی برای عدم کپی مستقیم از رقیب

## اجرای پروژه

1. پروژه را در Android Studio باز کنید.
2. Gradle Sync را اجرا کنید.
3. اپ را روی Emulator یا دستگاه Android نصب کنید.
4. با هر نام کاربری/شماره موبایل و هر رمز عبور وارد شوید؛ احراز هویت فعلاً Mock است.

## اتصال به API واقعی

برای اتصال به سرور واقعی، فقط `MockBackendApi` را با یک پیاده‌سازی Retrofit/Ktor جایگزین کنید که همین متدهای `AbdolahiBackendApi` را پیاده‌سازی می‌کند.

Endpointهای مورد انتظار در `ApiPaths` ثبت شده‌اند، از جمله:

- `POST /auth/login`
- `GET /dashboard`
- `GET|POST /competitor-channels`
- `POST /competitor-posts/manual`
- `POST /ai/generate-text`
- `POST /ai/rewrite-text`
- `POST /ai/generate-image`
- `POST /ai/edit-image`
- `GET|PUT /brand-settings`
- `GET|POST /outgoing-channels`
- `POST /posts/{id}/publish`

## نکته امنیتی مهم

کلید OpenAI یا هر API حساس را داخل اپ اندروید قرار ندهید. اپ باید درخواست تولید متن/تصویر را به بک‌اند خودتان بفرستد و بک‌اند با کلید امن به OpenAI یا سرویس AI متصل شود.

## فایل‌های مهم

- `data/remote/AbdolahiBackendApi.kt`: قرارداد REST و مدل‌های Request
- `data/remote/MockBackendApi.kt`: داده و رفتار Mock
- `data/local/AppDatabase.kt`: Room برای تاریخچه
- `data/local/TokenStore.kt`: DataStore برای توکن
- `ui/wizard/PostWizardScreen.kt`: جریان اصلی تولید تا انتشار
- `ui/wizard/PostWizardViewModel.kt`: منطق Wizard
- `domain/model/Models.kt`: مدل‌های اصلی دامنه

---

## خروجی APK با GitHub Actions

این نسخه برای گرفتن APK در GitHub آماده شده است. Workflow در مسیر زیر قرار دارد:

```text
.github/workflows/build-apk.yml
```

بعد از آپلود پروژه در GitHub، از تب `Actions`، Workflow با نام `Build Android APK` را اجرا کنید. خروجی در بخش `Artifacts` با نام زیر قابل دانلود است:

```text
AbdolahiCementApp-apks
```

راهنمای کامل‌تر در فایل زیر آمده است:

```text
GITHUB_APK_BUILD.md
```

## رفع خطای AGP 9 / Kotlin در GitHub Actions

این نسخه برای Android Gradle Plugin 9 اصلاح شده است. پلاگین قدیمی `org.jetbrains.kotlin.android` حذف شده و برای Room از `com.android.legacy-kapt` استفاده می‌شود. جزئیات در `GITHUB_AGP9_KOTLIN_FIX.md` آمده است.
