# رفع خطای GitHub Actions برای ساخت APK

مشکل مشاهده‌شده در لاگ:

```text
Warning: Failed to find package 'platforms;android-37'
Error: Process completed with exit code 1.
```

علت: بسته `platforms;android-37` در محیط GitHub Actions پیدا نشده است.

تغییرات انجام‌شده:

- `compileSdk` از 37 به 36 تغییر کرد.
- `targetSdk` از 37 به 36 تغییر کرد.
- در Workflow، نصب SDK از `platforms;android-37` به `platforms;android-36` تغییر کرد.
- پذیرش لایسنس‌ها به‌صورت non-interactive و کم‌خروجی انجام می‌شود:

```bash
yes | "$SDKMANAGER" --licenses > /dev/null || true
```

بعد از آپلود این نسخه در GitHub، از تب **Actions**، workflow با نام **Build Android APK** را دوباره اجرا کنید. خروجی APK در بخش **Artifacts** با نام `AbdolahiCementApp-apks` قرار می‌گیرد.
