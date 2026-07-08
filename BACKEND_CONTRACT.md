# Backend Contract for Abdolahi Cement

این فایل خلاصه قرارداد سمت سرور است. اپ اندروید فعلاً با Mock کار می‌کند، اما پیاده‌سازی واقعی باید این endpointها را فراهم کند.

## Auth

### POST /auth/login
Request:
```json
{ "usernameOrPhone": "0912...", "password": "..." }
```
Response:
```json
{ "token": "jwt-or-session-token" }
```

## AI

### POST /ai/generate-text
Request:
```json
{
  "competitorPostId": 1,
  "originalText": "...",
  "brandSettings": { "brandName": "عبدالهی سمنت", "phone": "..." }
}
```
Response: `GeneratedPost`

### POST /ai/rewrite-text
Request:
```json
{ "text": "...", "mode": "SHORTER|FORMAL|SELLING|REGENERATE" }
```
Response:
```json
{ "text": "..." }
```

### POST /ai/generate-image
Request:
```json
{ "prompt": "...", "postText": "..." }
```
Response:
```json
{ "imageUrl": "https://..." }
```

### POST /ai/edit-image
Request:
```json
{ "imageUrl": "https://...", "editPrompt": "..." }
```
Response:
```json
{ "imageUrl": "https://..." }
```

## Publishing

### POST /posts/{id}/publish
Request:
```json
{ "outgoingChannelIds": [1,2,3] }
```
Response:
```json
[
  { "platform": "TELEGRAM", "status": "PUBLISHED", "errorMessage": null, "publishedAt": "2026/07/08 12:00" }
]
```

برای پلتفرم‌هایی که API رسمی/پایدار ندارند، سرور باید وضعیت `NEEDS_MANUAL_SEND` برگرداند تا اپ کاربر را به ارسال دستی راهنمایی کند.
