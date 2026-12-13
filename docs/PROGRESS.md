# پیشرفت پروژه

## تصمیم‌ها (۲۰۲۶-۱۲-۱۴)
- اپ اندروید، Kotlin + Jetpack Compose، minSdk 24، targetSdk 35.
- غیرتجاری کامل: بدون تبلیغ، بدون SDK تبلیغاتی، بدون پرداخت، بدون آنالیتیکس.
- آفلاین. داده‌ها در زمان بیلد به یک دیتابیس SQLite فشرده تبدیل و داخل assets قرار می‌گیرند.
- ساخت فقط در GitHub Actions. هیچ کلید یا keystore داخل مخزن نباشد.
- مخزن فعلاً عمومی.
- گرافیک باید کاملاً متفاوت از اپ‌های قرآنی رایج بازار باشد (جزئیات در HANDOFF_PROMPT.md، بخش طراحی).
- نسخه اول: البرهان + قمی. سپس نور الثقلین.

## انجام شده
- [x] ساخت مخزن و مستندات اولیه
- [x] **مرحله ۱: ساخت دیتابیس** (۲۰۲۶-۱۲-۱۴)
  - `tools/build_db.py` — کامیت 2c5eb1b
  - `tools/test_build_db.py` — کامیت 094990b
  - `.github/workflows/build-db.yml` — کامیت 9e83f2e؛ اجرای موفق: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49165335327 (artifact به نام `quran-db`)

### مرحله ۱ — نحوه اجرا
```
python3 tools/build_db.py                 # خروجی پیش‌فرض: app/src/main/assets/quran.db
python3 tools/test_build_db.py            # بررسی؛ خروجی 0 یعنی همه‌چیز درست است
python3 tools/build_db.py OUT.db --fts 4  # اگر FTS5 روی اندروید در دسترس نبود
python3 tools/build_db.py --offline       # فقط از کش tools/.cache
```
فقط کتابخانه استاندارد پایتون ۳. دانلودها در `tools/.cache/` (gitignore شده). خود `quran.db` کامیت نمی‌شود.

### آمار واقعی (اجرای محلی و Actions یکسان)
- ۱۱۴ سوره، ۶۲۳۶ آیه.
- حجم `quran.db`: ‏22,188,032 بایت (۲۱٫۲ مگ)؛ با gzip -9: ‏7,045,521 بایت (۶٫۷ مگ). artifact زیپ‌شده: ۷٫۰ مگ. (assets داخل APK فشرده می‌شوند، پس سهم APK حدود ۷ مگ.)
- البرهان: ۱۸۴۰ block در JSON، ۱۳ block خالی کنار گذاشته شد ← ۱۸۲۷ block؛ ۱۰٬۹۲۴ روایت + ۱۰۸۹ سرفصل («قوله تعالی…»)؛ ۸۷۳۹ روایت با نام منبع؛ ۸۷۶۸ روایت با سند جداشده؛ ۵۱۲۶ آیه دارای روایت.
- قمی: ۲۶۲۹ block، ۶۴ block خالی کنار گذاشته شد ← ۲۵۶۵ block = ۲۵۶۵ روایت (هر block یک کارت)؛ ۳۹۲۸ آیه دارای روایت.
- هیچ ارجاع نامعتبر آیه→block نبود؛ همه‌ی blockهای غیرخالی به حداقل یک آیه وصل‌اند.

### ساختار دیتابیس (schema_version=1)
- `meta(key,value)` — منبع، تاریخ ساخت، نسخه FTS، قاعده نرمال‌سازی جستجو.
- `surah(id, name_ar, name_fa, name_translit, ayah_count, revelation['meccan'|'medinan'], revelation_order, first_ayah_id, bismillah_prefixed, narration_count)`
- `ayah(id 1..6236, surah_id, number, text, narration_count)` — متن عثمانی Tanzil بدون تغییر.
- `tafsir_source(id, code, name_ar, name_fa, author_fa, narration_count)` — 1=ar.burhan، 2=ar.qummi.
- `tafsir_block(id, source_id, surah_id, block_index, ayah_from, ayah_to, narration_count)` — برای جمله «این روایات درباره آیات x تا y است» از ayah_from/ayah_to استفاده شود (وقتی برابر نیستند).
- `ayah_block(ayah_id, block_id)` — چند آیه ← یک block.
- `narration(id, block_id, seq, kind['narration'|'heading'], marker, num_global, num_local, source_name, source_inherited, isnad_len, text)`
  - سند = `substr(text,1,isnad_len)`، متن حدیث = بقیه؛ `isnad_len=0` یعنی سند تشخیص داده نشد ← کل متن عادی نمایش داده شود.
  - `marker` شماره اصلی (مثل `268/ [1]-`) است که از ابتدای متن جدا شده (بدون حذف اطلاعات)؛ `-` یعنی روایت بدون شماره در منبع.
- `ayah_fts`, `narration_fts` — FTS5 بدون محتوا (contentless، rowid = id). جستجوی آیات روی متن «simple-clean» Tanzil ایندکس شده؛ نمایش همیشه از عثمانی. اپ باید پرس‌وجو را با همان تابع `normalize_search` (حذف اعراب، یکسان‌سازی ا/ي/ك/ه/و) نرمال کند.

### تصمیم‌ها و محدودیت‌های مرحله ۱
- متن روایات ویرایش نشده؛ فقط تگ‌های HTML و entityها حذف و فاصله‌ها یکی شدند؛ پاراگراف‌ها با `\n` جدا هستند.
- جداسازی روایت‌های البرهان با الگوهای شماره: `n/ [m]-`، `n/]-`، `n/m]-`، `[m]-`، `- ` (بدون شماره)، با پیشوند اختیاری شماره آیه مثل `[243] `. داخل پاراگراف فقط الگوی کامل `n/ [m]-` معتبر است. پاراگراف‌های بدون شماره به روایت قبلی می‌چسبند.
- قمی شماره‌گذاری ندارد: هر block یک روایت/کارت است (سند و منبع خالی).
- نام منبع اولیه و جداسازی سند **ابتکاری (heuristic)** است: «و عنه» ← منبع روایت قبلی (`source_inherited=1`). ممکن است چند مورد اشتباه باشد (مثلاً «زرارة» یا «في خبر آخر» به‌عنوان منبع). برای نمایش، اشتباه بی‌خطر است چون متن کامل حفظ شده.
- ۱۴ block البرهان فقط سرفصل دارند (narration_count=0)؛ اپ می‌تواند متن سرفصل را نشان دهد.
- متن Tanzil در آیه ۱ همه‌ی سوره‌ها (به‌جز ۱ و ۹) با «بسم الله» شروع می‌شود (`bismillah_prefixed=1`)؛ متن تغییر داده نشد. اگر رابط کاربری بخواهد بسمله را جدا نمایش دهد، فقط در نمایش جدا کند.
- **هشدار FTS5**: SQLite داخلی اندروید روی بسیاری از نسخه‌ها FTS5 ندارد (FTS3/4 دارد). در مرحله ۶ یا از کتابخانه `io.requery:sqlite-android` استفاده شود، یا دیتابیس با `--fts 4` ساخته شود (اسکریپت پشتیبانی می‌کند و تست با هر دو پاس می‌شود).
- نام فارسی سوره‌ها در خود اسکریپت (`NAMES_FA`) است؛ نام عربی، تعداد آیات، مکی/مدنی از `quran-data.xml` Tanzil.

- [x] **مرحله ۲: اسکلت Compose + بیلد debug APK** (۲۰۲۶-۱۲-۱۴)
  - Gradle wrapper 8.11.1 (jar رسمی، sha256 بررسی‌شده) + تنظیمات ریشه Gradle (Kotlin DSL + version catalog `gradle/libs.versions.toml`) — کامیت b866abb
  - ماژول `app` (پکیج `ir.tafsirrivai.app`)، `MainActivity` با صفحه موقت فارسی RTL که `quran.db` را از assets باز می‌کند و تعداد سوره/آیه/روایت را نشان می‌دهد؛ `QuranDb.kt` — کامیت ca65f9b
  - `.github/workflows/android.yml`: ساخت `quran.db` با `--fts 4` + تست، JDK 17، `gradle/actions/setup-gradle@v4`، `assembleDebug`، آپلود artifact `app-debug` — کامیت 6553c44

### مرحله ۲ — جزئیات
- اجرای موفق workflow `android`: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49165979259 (اولین تلاش موفق؛ artifact به نام `app-debug` شامل `app-debug.apk` و `build-stats.json`).
- حجم debug APK: ‏17,762,173 بایت (۱۶٫۹ مگ). سهم‌ها (فشرده داخل APK): `assets/quran.db` ‏8,688,846 بایت (خام 22,888,448 با FTS4)، dexها حدود ۸٫۹ مگ (debug، بدون R8). انتظار release با R8/shrinkResources: حدود ۱۰–۱۱ مگ.
- بررسی APK: `assets/quran.db` داخل APK است (Deflate)؛ استخراج و باز کردن آن: ۱۱۴ سوره، ۶۲۳۶ آیه، `ayah_fts` از نوع fts4. اجرای واقعی روی دستگاه/شبیه‌ساز هنوز انجام نشده.
- نسخه‌ها (`gradle/libs.versions.toml`): AGP 8.7.3، Gradle 8.11.1، Kotlin 2.0.21 (+ پلاگین compose)، Compose BOM 2024.12.01، activity-compose 1.9.3. وابستگی‌ها فقط: activity-compose، compose ui/foundation/material3 (+ ui-tooling فقط debug). بدون AppCompat و core-ktx.
- پکیج و applicationId: `ir.tafsirrivai.app`؛ versionCode=1، versionName=0.1.0؛ compileSdk/targetSdk 35، minSdk 24؛ JDK 17.
- RTL: `android:supportsRtl="true"`، `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` در `MainActivity`، `res/xml/locales_config.xml` (fa) و `resourceConfigurations += "fa"` (منابع زبان‌های دیگر کتابخانه‌ها حذف می‌شود). رشته‌های فارسی در `res/values/` پیش‌فرض. اعداد با `NumberFormat` لوکال fa (ارقام فارسی).
- تم XML: `android:Theme.Material.Light.NoActionBar` با پس‌زمینه کاغذی (`@color/paper`)؛ آیکون فعلاً آیکون پیش‌فرض سیستم (در مرحله ۳/۵ آیکون اختصاصی).
- بدون مجوز INTERNET یا هر مجوز دیگر. `dependenciesInfo` خاموش (بلاک متادیتای گوگل‌پلی داخل APK نیست).
- `QuranDb.kt`: کپی `assets/quran.db` به `databases/quran.db` در اولین اجرا یا هر بار که `PackageInfo.lastUpdateTime` عوض شود (هر نصب/آپدیت APK)؛ کپی اتمیک با فایل `.tmp`؛ باز کردن با `OPEN_READONLY | NO_LOCALIZED_COLLATORS` و `android.database.sqlite` معمولی. تابع `stats()` شمارش‌ها و یک MATCH آزمایشی روی `ayah_fts` را برمی‌گرداند (صفحه موقت نشان می‌دهد FTS در دسترس است یا نه).
- **دیتابیس داخل APK با `--fts 4` ساخته می‌شود** (در `android.yml`)، چون SQLite داخلی اندروید FTS5 ندارد. `build-db.yml` (FTS5) دست نخورده باقی مانده؛ فقط artifact دیتابیس می‌سازد. در مرحله ۶ تصمیم نهایی FTS گرفته شود.
- Gradle wrapper: jar رسمی 8.11.1 (sha256 `2db75c40…8448046` برابر با services.gradle.org)، `distributionSha256Sum` در `gradle-wrapper.properties`؛ `setup-gradle@v4` checksum wrapper را هم تأیید می‌کند. `gradlew` با mode 100755 کامیت شده.
- `android.yml` روی push به main (به‌جز تغییرات فقط docs/md)، PR و دستی اجرا می‌شود.
- release: `isMinifyEnabled`/`isShrinkResources` در `app/build.gradle.kts` فعال است ولی هنوز بیلد نشده (مرحله ۷).

- [x] **مرحله ۳: تم و تایپوگرافی «نسخهٔ خطی مدرن»** (۲۰۲۶-۱۲-۱۴)
  - فونت‌ها در `res/font` + مجوزها در `assets/licenses` + `tools/subset_fonts.py` (جزئیات در DATA_SOURCES.md) — کامیت 06c35c1
  - `ui/theme/Color.kt`، `Type.kt`، `Theme.kt` + `res/values-night` (کاغذ زغالی هنگام شروع) — کامیت dfc85be
  - `ui/components/Components.kt`: `AyahNumberMarker`، `ayahParagraph` (شماره inline)، `NarrationDot`، `ThinRule`، `SurahHeader`، `SectionLabel`، `NarrationCard`، `toFaDigits` — کامیت ae3ba06
  - صفحه‌ی موقت `StylePreviewScreen` در `MainActivity` (نام سوره فاتحه، آیات ۱–۷ از دیتابیس با شماره inline، یک روایت نمونه برای آیه ۲ با حاشیه شنگرفی، راهنمای نشانه‌ها، آمار دیتابیس) + `QuranDb.sample()` — کامیت 7110e07

### مرحله ۳ — جزئیات
- اجرای موفق workflow `android` روی 7110e07: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49167156809 (همه‌ی اجراهای کامیت‌های مرحله ۳ موفق، بدون هشدار Kotlin).
- حجم debug APK: ‏18,155,306 بایت (۱۷٫۳ مگ)؛ نسبت به مرحله ۲ (17,762,173) حدود **+۳۹۳ کیلوبایت**: فونت‌ها فشرده ≈ ۳۵۲ کیلوبایت (خام ۶۵۷)، بقیه کد. فونت‌ها: جدول DATA_SOURCES.md.
- پکیج‌ها: `ir.tafsirrivai.app.ui.theme` (Color/Type/Theme) و `ir.tafsirrivai.app.ui.components`.
- استفاده: همه‌ی صفحه‌ها داخل `TafsirRivaiTheme { … }` (RTL و رنگ محتوا را هم تنظیم می‌کند). رنگ‌ها: `TafsirTheme.colors.{paper, paperRaised, paperSunken, ink, inkSoft, inkFaint, rule, vermilion, vermilionWash}`؛ سبک‌ها: `TafsirTheme.type.{surahTitle, surahMeta, ayah, ayahNumber, isnad, matn, narrationSource, narrationMarker, sectionLabel}`؛ Typography متریال همه Vazirmatn. ColorScheme متریال از همین رنگ‌ها ساخته شده (primary=شنگرفی، surfaceTint شفاف ⇒ tonal elevation بی‌اثر؛ secondary/tertiary جوهری؛ بدون سبز/طلایی).
- رنگ‌ها (روز): کاغذ `#F3ECDD`، جوهر `#1C2433`، شنگرفی `#B4331F`، خط `#D6CAB1`. (شب): کاغذ زغالی `#1B1A18`، جوهر کرم `#E8DFCB`، شنگرفی روشن‌تر `#E2735A`، خط `#3B3833`. کنتراست روی کاغذ: جوهر ۱۳٫۲، سند (inkSoft) ۶٫۲/۸٫۵، شنگرفی ۵٫۲/۵٫۷، inkFaint ۳٫۳/۴٫۸ (فقط برای برچسب‌های کوچک غیرضروری).
- اندازه‌ها: نام سوره Noto Naskh 600 ‏56sp؛ آیه Amiri Quran ‏26sp با فاصله خط 58sp؛ سند Noto Naskh 400 ‏15sp (inkSoft)؛ متن حدیث Noto Naskh 600 ‏19sp (ink)؛ رابط Vazirmatn.
- کامپوننت‌ها: `AyahNumberMarker(number, hasNarrations)` = دایره‌ی نازک شنگرفی با رقم فارسی و نقطه‌ی کوچک بالای آن اگر آیه روایت دارد (نشانگر «اینجا نگه دار»)؛ `ayahParagraph(List<AyahLine>)` متن پیوسته با شماره inline (برای صفحه خواندن مرحله ۴، با `Text(text, inlineContent=…)`)؛ `NarrationCard(source, marker, isnad, matn)` بدون زمینه و سایه، فقط حاشیه‌ی ۲dp شنگرفی سمت راست؛ `ThinRule` (حداقل ۱ پیکسل)؛ `NarrationDot`؛ `SurahHeader`؛ `SectionLabel`.
- حالت شب فعلاً از سیستم پیروی می‌کند (`isSystemInDarkTheme`)؛ پارامتر `darkTheme` برای تنظیمات مرحله ۵ آماده است. `res/values-night` جلوی فلش سفید هنگام شروع را می‌گیرد.
- **محدودیت‌ها / بررسی‌نشده‌ها**: اجرای واقعی روی دستگاه/شبیه‌ساز و اسکرین‌شات انجام نشده (فقط بیلد CI و بررسی محتوای APK). جای‌گیری شماره inline (`Placeholder` با اندازه‌ی ثابت sp) و فاصله خط Amiri Quran باید روی دستگاه دیده و در صورت نیاز تنظیم شود. اندازه قلم کاربر (مرحله ۵) هنوز به `TafsirType` وصل نیست (باید `LocalTafsirType` را با نسخه‌ی مقیاس‌شده فراهم کرد و اندازه‌ی Placeholder را هم مقیاس داد). `isnad_len` بر حسب code point پایتون است و در Kotlin با UTF-16 بریده می‌شود (برای متن عربی BMP یکسان است؛ `coerceIn` برای ایمنی). آیکون اپ هنوز پیش‌فرض است.

## کارهای بعدی
- [ ] **مرحله ۴ (بعدی)**: فهرست سوره‌ها، صفحه خواندن سوره، نگه داشتن انگشت روی آیه ← برگه روایات. از کامپوننت‌های مرحله ۳ استفاده شود و `StylePreviewScreen` جایگزین شود (فایل پاک نشود؛ فقط محتوا عوض شود). آیکون اختصاصی هم می‌تواند اینجا یا مرحله ۵ بیاید.
- [ ] مرحله ۵: صفحه منابع و مجوزها، حالت شب، اندازه قلم، نشانک، ادامه از آخرین آیه
- [ ] مرحله ۶: جستجو در آیات و روایات (به هشدار FTS5 بالا توجه شود)
- [ ] مرحله ۷: نسخه release و امضا (keystore فقط در Secrets)
