# اتصال درگاه پرداخت مستقل به مانا

این سند اتصال محصول طب‌سوزنی مانا به Payment Gateway مستقل سداد را شرح می‌دهد. کد PHP ایجاد سفارش، idempotency، بررسی وضعیت، webhook و ثبت اتمیک اشتراک در بک‌اند موجود است و Flutter هم ساخت سفارش و بازگشت از درگاه را پشتیبانی می‌کند. فعال‌سازی Production همچنان وابسته به اعمال migrationها، تنظیم محرمانهٔ هاست و بررسی تنظیمات Gateway است؛ `payment.enabled` به‌صورت پیش‌فرض خاموش می‌ماند.

- `GET billing/access` وضعیت دسترسی و تنظیمات `AppPlan` را برمی‌گرداند.
- `POST billing/checkout` فقط وقتی پیکربندی کامل و `payment.enabled` روشن باشد لینک پرداخت می‌دهد؛ در غیر این صورت سفارش جدید ساخته/پرداخت نمی‌شود.
- Flutter کلید idempotency و شناسهٔ سفارش را محلی نگه می‌دارد، فقط لینک HTTPS برگشتی از مانا را باز می‌کند و پس از بازگشت، `billing/payment-status` را بررسی می‌کند.
- مسیرهای قدیمی Bazaar و Zarinpal غیرفعال‌اند و نباید مبنای فعال‌سازی اشتراک قرار بگیرند.

## معماری پیشنهادی

```text
Android Mana
  └─ درخواست احراز‌شده به PHP: billing/checkout
       └─ PHP قیمت و کاربر را از سرور/DB می‌خواند
            └─ POST به Payment Gateway با کلید محرمانهٔ کلاینت Mana
                 └─ Android کاربر را به checkoutUrl می‌برد
                      └─ Gateway → سداد → Callback و Verify سمت Gateway
                           ├─ بازگشت مرورگر به URL مانا
                           └─ Webhook امضاشده به PHP (پیشنهادی)
                                └─ ثبت نتیجه و فعال‌سازی AppEntitlements
```

Gateway مالک checkout بانکی، شمارهٔ سفارش سداد و Verify است. مانا مالک مبلغ پلن، هویت کاربر، تمدید و اعطای دسترسی می‌ماند. **بازگشت مرورگر به مانا به‌تنهایی اثبات پرداخت نیست.** دسترسی فقط پس از تطبیق نتیجهٔ معتبر Gateway با پرداخت محلی فعال می‌شود.

## تنظیم کلاینت Mana در Gateway

در `GATEWAY_CLIENTS_JSON` برای مانا یک کلاینت مستقل با API key جدا تعریف می‌شود؛ کلید ماشروم نباید در مانا استفاده شود. `clients.example.json` در ریپوی Gateway نمونهٔ این جداسازی را دارد. مقدار `returnUrl` مبدأ HTTPS مانا است، برای مثال:

```json
{
  "mana": {
    "apiKey": "<random-secret-at-least-32-characters>",
    "returnUrl": "https://www.mana-app.ir",
    "webhookUrl": "https://www.mana-app.ir/products/teb-soozani/billing/gateway-webhook",
    "webhookSecret": "<different-random-secret>"
  }
}
```

این فقط نمونه است؛ کلیدها نباید در Git یا برنامهٔ Android قرار بگیرند. Gateway در نسخهٔ فعلی سورس، مقصد هر پرداخت را از همان مبدأ HTTPS محدودشده می‌پذیرد. قبل از استفاده باید مطمئن شویم همین نسخهٔ Gateway روی سرور منتشر شده است؛ نسخهٔ قدیمی ممکن است فیلد `returnUrl` درخواست را رد کند.

API داخلی فعلی Gateway:

```text
POST http://87.248.156.103:38473/pay/api/v1/payments
GET  http://87.248.156.103:38473/pay/api/v1/payments/{paymentId}
```

این مسیر فعلاً HTTP است و پورت `38473` روی فایروال به IP سرور ماشروم محدود شده. IP خروجی سرور مانا هنوز باید مشخص و به‌صورت محدود به فایروال اضافه شود؛ پورت را برای همه باز نکنیم. مسیر checkout کاربر از HTTPS عمومی Gateway می‌آید و در پاسخ API داخل `checkoutUrl` است.

## ساخت درخواست پرداخت

`billing/checkout` باید توکن API مانا را الزام کند؛ Router فعلی این مسیر را از قبل در فهرست routeهای API قرار داده، اما خود متد هنوز پیاده نشده است. Backend باید قیمت و مدت اشتراک را از `AppPlan` بخواند، فعال‌بودن پلن را بررسی کند و برای هر تلاش یک `reference` تصادفی و پایدار بسازد. شماره تلفن یا اطلاعات شخصی را در reference یا description قرار ندهد.

نمونهٔ بدنه‌ای که **PHP سرور** به Gateway می‌فرستد:

```json
{
  "reference": "mana-plan-<opaque-random-id>",
  "amount": 2500000,
  "description": "اشتراک مانا",
  "returnUrl": "https://www.mana-app.ir/products/teb-soozani/billing/return?reference=mana-plan-<opaque-random-id>"
}
```

`amount` باید عدد صحیح ریال باشد. واحد `AppPlan.price` در کد/اسکیما مستند نشده است؛ پیش از پیاده‌سازی باید واحد فعلی قیمت در پنل و Android مشخص شود. اگر قیمت مانا تومان است، تبدیل به ریال فقط یک‌بار در Backend انجام شود. مبلغ را از درخواست Android نپذیریم.

نمونهٔ درخواست PHP با cURL:

```php
$payload = json_encode([
    'reference' => $attempt['reference'],
    'amount' => $attempt['amountRial'],
    'description' => 'اشتراک مانا',
    'returnUrl' => $attempt['returnUrl'],
], JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);

$curl = curl_init($config['payment']['gateway_api_url']);
curl_setopt_array($curl, [
    CURLOPT_POST => true,
    CURLOPT_POSTFIELDS => $payload,
    CURLOPT_HTTPHEADER => [
        'Authorization: Bearer ' . $config['payment']['gateway_api_key'],
        'Content-Type: application/json',
        'Accept: application/json',
    ],
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_CONNECTTIMEOUT => 5,
    CURLOPT_TIMEOUT => 15,
]);
$body = curl_exec($curl);
$httpStatus = curl_getinfo($curl, CURLINFO_RESPONSE_CODE);
$curlError = curl_error($curl);
curl_close($curl);
```

کلید API فقط در فایل تنظیمات خصوصی Backend (`system/config.php` یا Secret محیط سرور) قرار می‌گیرد؛ هیچ‌وقت در APK یا پاسخ `billing/checkout` ارسال نمی‌شود. Backend پس از پاسخ معتبر، `checkoutUrl` را به Android برمی‌گرداند؛ Android فقط همان URL را در مرورگر امن باز می‌کند و مستقیماً با API خصوصی Gateway تماس نمی‌گیرد.

### پاسخ و retry

Gateway در ایجاد جدید `201` و در retry دقیق همان پرداخت `200` می‌دهد. پاسخ شامل `paymentId`, `reference`, `amount`, `currency`, `status` و `checkoutUrl` است. Gateway همان reference را برای idempotency استفاده می‌کند؛ بنابراین اگر درخواست timeout شد، همان payload و همان reference را دوباره بفرستیم. reference تازه نسازیم و پرداخت جدیدی شروع نکنیم تا وضعیت قبلی روشن شود. `409 REFERENCE_CONFLICT` یعنی reference قبلی با مبلغ، شرح یا مقصد برگشت متفاوت استفاده شده است؛ آن را خودکار retry نکنیم.

`checkoutUrl` یک لینک حامل توکن است؛ آن را در log، analytics یا پیام عمومی ثبت نکنیم.

## بازگشت و تأیید نتیجه

`returnUrl` صرفاً مقصد مرورگر است؛ query آن را کاربر می‌تواند تغییر دهد. مسیر پیشنهادی `billing/return` باید یک صفحه/endpoint HTTPS مانا باشد که پرداخت محلی را با reference پیدا می‌کند و Backend از Gateway وضعیت را می‌خواند:

```text
GET http://87.248.156.103:38473/pay/api/v1/payments/{paymentId}
Authorization: Bearer <Mana Gateway API key>
```

فقط وقتی `status=PAID` است و `reference`, `amount` و `currency=IRR` با رکورد محلی تطبیق دارند، پرداخت برای اشتراک پذیرفته شود. `FAILED`, `PENDING` و `REQUIRES_RECONCILIATION` دسترسی نمی‌دهند. Redirect یا پارامترهایی مثل `success=1` هیچ‌وقت جای Verify سروری نیستند.

برای اینکه بستن مرورگر باعث گم‌شدن پرداخت نشود، Webhook امضاشدهٔ Gateway مسیر مطمئن‌تری برای ثبت نهایی است. Endpoint وب‌هوک باید در Router به‌صورت عمومی قابل دسترس باشد، اما امضای `X-Payment-Signature` را روی **بایت‌های خام body** بررسی کند: `HMAC-SHA256(secret, timestamp + "." + body)`. timestamp را به پنجرهٔ کوتاه زمانی محدود و مقایسهٔ امضا را constant-time انجام دهد. `event.id` را یکتا ذخیره کند؛ event تکراری باید بدون تمدید دوبارهٔ اشتراک پاسخ 2xx بگیرد. در صورت ابهام، Backend با API وضعیت Gateway تطبیق مجدد انجام دهد.

برای Android پس از بازگشت از مرورگر باید `billing/access` دوباره فراخوانی شود. بازگشت اپ می‌تواند با Android App Link به صفحهٔ مانا انجام شود؛ دامنه و `assetlinks.json` باید پیش از انتخاب این روش بررسی شوند. تا آن زمان یک صفحهٔ HTTPS نتیجه در مانا لازم است که وضعیت را از Backend بگیرد و به کاربر پیام درست نشان دهد.

## ثبت پرداخت و فعال‌سازی اشتراک

جدول فعلی `PaymentTransactions` برای جلوگیری از ثبت تکراری روی `(provider, providerTransactionId)` کلید یکتا دارد و `AppEntitlements` یک دسترسی به‌ازای شمارهٔ موبایل نگه می‌دارد. اما برای retry امن، `PaymentTransactions` فعلی reference پایدار Gateway یا لینک checkout را نگه نمی‌دارد. قبل از فعال‌کردن checkout باید با یک migration افزایشی، reference یکتا و دادهٔ کافی برای وضعیت تلاش پرداخت اضافه شود یا جدول تلاش‌های پرداخت جدا ساخته شود؛ حذف یا بازنویسی جداول legacy لازم نیست.

پردازش نتیجهٔ `PAID` باید در یک تراکنش DB انجام شود:

1. قفل/بررسی تلاش محلی و تطبیق reference، شمارهٔ کاربر و مبلغ ریالی.
2. ثبت شناسهٔ پرداخت Gateway در `PaymentTransactions.providerTransactionId` با `provider='payment_gateway'`؛ قید یکتا مانع ثبت دوباره می‌شود.
3. ثبت `verifiedAt` و وضعیت نهایی.
4. درج یا تمدید `AppEntitlements`. تمدید از بزرگ‌ترِ زمان فعلی و `expiresAt` قبلی شروع شود تا خرید زودتر، روزهای باقی‌مانده را نسوزاند.

این عملیات باید idempotent باشد: callback وب‌هوک، بازگشت مرورگر و retryهای تکراری نباید اشتراک را چند بار تمدید کنند.

## ترتیب پیاده‌سازی

1. مشخص‌کردن واحد قیمت `AppPlan.price` و IP خروجی Production مانا.
2. انتشار نسخهٔ Gateway دارای `returnUrl` پویا؛ افزودن کلاینت `mana` با API key و origin مجاز خودش؛ محدودکردن فایروال به IP مانا.
3. migration افزایشی برای نگهداری reference و وضعیت تلاش پرداخت.
4. پیاده‌سازی PHP برای ایجاد/retry تلاش، خواندن وضعیت Gateway، وب‌هوک امضاشده و ثبت اتمیک اشتراک.
5. تکمیل `billing/checkout` و افزودن متد Android؛ بازکردن `checkoutUrl` در مرورگر امن و مدیریت بازگشت.
6. ابتدا تست mock/غیرمالی، سپس یک تست عملیاتی که از قبل با مالک و سداد هماهنگ شده باشد. تست ناموفق یا timeout نباید با reference جدید به شارژ دوم منجر شود.
