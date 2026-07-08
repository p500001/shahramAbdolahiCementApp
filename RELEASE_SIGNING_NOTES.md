# یادداشت امضای نسخه Release

Workflow فعلی دو خروجی می‌سازد:

- Debug APK: مناسب تست نصب روی گوشی
- Release unsigned APK: نسخه Release بدون امضای رسمی

برای انتشار در مارکت‌ها یا نصب عمومی، باید Release APK یا AAB با Keystore اختصاصی برند امضا شود. اطلاعات Keystore را هرگز داخل Repository قرار ندهید؛ از GitHub Secrets یا بک‌اند امن استفاده کنید.
