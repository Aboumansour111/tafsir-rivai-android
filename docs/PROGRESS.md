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

- [x] **مرحله ۴: فهرست سوره‌ها، صفحه خواندن، برگه روایات** (۲۰۲۶-۱۲-۱۴)
  - کوئری‌های `QuranDb`: `surahs()`، `ayahs(surahId)`، `narrations(ayahId)` — کامیت 0c7cbe0
  - `ui/screens/SurahListScreen.kt` (فهرست مثل فهرست مطالب کتاب) — کامیت cc87c3a
  - `ui/screens/ReadingScreen.kt` + `ui/screens/NarrationSheet.kt` — کامیت 20f630a
  - شروع از فهرست با ناوبری state-based در `MainActivity`؛ `StylePreviewScreen` به فایل خودش `StylePreviewScreen.kt` منتقل شد (پاک نشد، دیگر صفحه‌ی شروع نیست) — کامیت 9150c41
  - رفع import‌های `calculateStartPadding/EndPadding` (اجرای اول CI روی 9150c41 شکست خورد) — کامیت 1dd42ed
  - workflow دستی `screenshots.yml` + `tools/screenshots.sh` (شبیه‌ساز API 34 + adb، artifact به نام `app-screenshots`) — کامیت‌های 6a4e0a2، 2df4b6d

### مرحله ۴ — جزئیات
- اجرای موفق workflow `android` روی 1dd42ed: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49168374751
- حجم debug APK: ‏18,220,900 بایت (۱۷٫۴ مگ)؛ نسبت به مرحله ۳ (18,155,306) فقط **+۶۶ کیلوبایت** (هیچ وابستگی جدیدی اضافه نشد؛ بدون Navigation-Compose، بدون icons).
- **ناوبری**: `AppRoot` در `MainActivity` با `rememberSaveable openSurah` (۰ = فهرست) و `Crossfade` ‏۲۲۰ms؛ `BackHandler` از صفحه خواندن به فهرست؛ برگه‌ی روایات با بازگشت سیستم خودش بسته می‌شود. وضعیت اسکرول فهرست در ریشه نگه داشته می‌شود. لینک «→ فهرست» بالای صفحه خواندن.
- **دیتابیس**: همه‌ی کوئری‌ها با `withContext(Dispatchers.IO)` داخل `produceState` (کوروتین‌ها از خود compose می‌آیند). کوئری روایات از ایندکس‌های موجود استفاده می‌کند (PK ‏ayah_block، ‏`narration_block`). تعداد روایات سوره از ستون `surah.narration_count` (پیش‌محاسبه در build_db) خوانده می‌شود. `narrations()` همه‌ی منابع را برمی‌گرداند (منبع بدون روایت با blocks خالی) و سرفصل‌ها (`kind='heading'`) را جدا علامت می‌زند؛ count فقط روایت‌ها.
- **فهرست**: ردیف = شماره (شنگرفی) · نام عربی (Noto Naskh) · «نام فارسی · مکی/مدنی · n آیه» · نوار ۳dp شنگرفی روی خط پایه + عدد روایات. طول نوار = √(تعداد)/√(بیشینه) تا سوره‌های کوتاه هم دیده شوند (بقره ۱۳۹۱ بیشینه است).
- **صفحه خواندن**: یک آیتم LazyColumn برای هر آیه (`key = ayah.id`) تا نگه داشتن دقیقاً روی همان آیه باشد؛ `detectTapGestures(onLongPress)` + `HapticFeedbackType.LongPress` + `semantics.onLongClick` برای TalkBack. آیه‌ی انتخاب‌شده زمینه‌ی `vermilionWash` با انیمیشن ۲۲۰ms می‌گیرد. شماره inline با `ayahParagraph` (نشانگر نقطه برای آیه‌های دارای روایت). بسمله‌ی آیه‌ی ۱ (سوره‌های `bismillah_prefixed`) فقط در نمایش جدا و وسط‌چین بالای سوره نشان داده می‌شود (۴ کلمه‌ی اول؛ متن Tanzil تغییر نکرده؛ دو گونه‌ی یونیکدی بسمله در داده هست و هر دو ۴ کلمه‌اند).
- **برگه روایات**: `ModalBottomSheet` (نیمه‌باز، قابل کشیدن)، زمینه `paperRaised`، گوشه ۸dp، بدون tonal elevation، scrim جوهری ۱۸٪، دستگیره = خط نازک. بالا: «سوره · آیه n» + آیه‌ی کوتاه‌شده (۱۴ کلمه / ۲ خط). چیپ منابع با تعداد روایت (منبع بی‌روایت کم‌رنگ و غیرفعال؛ پیش‌فرض اولین منبع دارای روایت). اگر block بازه‌ای است: «این روایات درباره آیات x تا y است» (شنگرفی). سرفصل‌ها متن کوچک inkSoft، روایت‌ها `NarrationCard`. حالت خالی: «برای این آیه در البرهان و تفسیر قمی روایتی ثبت نشده است.»
- **بررسی‌شده**: کامپایل و بیلد CI؛ وجود کلاس‌های جدید در dex؛ کوئری‌ها روی `quran.db` محلی (FTS4) با sqlite3 (طرح اجرای کوئری روایات بدون اسکن کامل؛ بیشینه ۶۱ روایت برای یک آیه، طولانی‌ترین روایت ۱۹٬۱۹۷ نویسه).
- **اسکرین‌شات واقعی** (شبیه‌ساز API 34، pixel_6، ‏1080×2400): اجرای دستی `screenshots` موفق در اولین تلاش: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49168698987 ← artifact `app-screenshots`: ‏`01-surah-list.png`، `02-reading.png` (بقره)، `03-narrations-sheet.png` (نگه داشتن روی بقره ۲؛ چیپ البرهان ۱ / قمی ۱، «آیات ۱ تا ۲»، کارت با سند و متن)، `04-reading-night.png` (`cmd uimode night yes`). اجرای دوباره: Actions ← screenshots ← Run workflow. `tools/screenshots.sh` گره‌ها را با `uiautomator dump` پیدا می‌کند (بدون مختصات ثابت) و نگه داشتن را با `input swipe x y x y 1200` شبیه‌سازی می‌کند. هیچ وابستگی تستی به اپ اضافه نشد.
- **محدودیت‌ها**: روانی اسکرول روی دستگاه واقعی اندازه‌گیری نشده؛ موقعیت اسکرول صفحه خواندن پس از چرخش صفحه/مرگ فرایند ممکن است حفظ نشود (داخل Crossfade)؛ در مرحله ۵ با «ادامه از آخرین آیه» حل شود. روایت‌های خیلی طولانی یک آیتم واحدند. آیکون اپ هنوز پیش‌فرض است.

- [x] **مرحله ۴٫۱: بازطراحی بصری حرفه‌ای (همان زبان «نسخه خطی مدرن»)** (۲۰۲۶-۱۲-۱۴)
  - تم: `inkFaint` پررنگ‌تر برای کنتراست (روز `#676B7A` ≈۴٫۵:۱، شب `#9A9384` ≈۵٫۷:۱)؛ سبک‌های `display`، `barTitle`، `statNumber` — کامیت 715f14f
  - `ui/components/Ornament.kt` (جدید): بافت کاغذ رویه‌ای (`Modifier.paperBackground`: کاشی ۱۶۰px دانه + الیاف، ساخته در حافظه، بدون فایل تصویری؛ سایه‌روشن خیلی کم لبه‌ها)، `khatamPath` (ستاره‌ی هشت‌پر)، `GirihBand` (نوار گره‌چینی مویی = سرلوح مینیمال)، `StarRule`، `RevelationGlyph` (مکی ◇ / مدنی ◉)؛ `Components.kt`: شماره آیه = گل هشت‌پر مویی (دارای روایت: شنگرفی با زمینه‌ی کم‌رنگ؛ بدون روایت: جوهری کم‌رنگ)، `Sarlowh`، `SurahNumberBadge`، `NarrationCard(index=)` به سبک حاشیه‌نویسی، `toFaGrouped`؛ `QuranMeta.juzOf` (جدول آغاز ۳۰ جزء تنزیل) — کامیت 4c6d1fe
  - صفحه‌ها: فهرست با سرصفحه (عنوان «تفسیر روایی» با نسخ، آمار ۱۱۴ سوره / ۶٬۲۳۶ آیه / ۱۳٬۴۸۹ روایت، جزء و نماد مکی/مدنی در هر ردیف، ripple شنگرفی)؛ صفحه خواندن با نوار بالای ثابت (بازگشت، نام سوره، «جزء · آیه x از y»، خط پیشرفت شنگرفی) و سرلوح؛ برگه روایات با کنترل بخش‌بندی‌شده‌ی منابع، یادداشت بازه، روایت‌های شماره‌دار؛ انتقال صفحه با محو + لغزش کوتاه RTL (`AnimatedContent`) — کامیت b278e30
  - آیکون تطبیقی وکتوری (ستاره‌ی خاتم جوهری + ستاره‌ی درونی شنگرفی روی کاغذ) + monochrome (اندروید ۱۳+) + وکتور جایگزین برای API 24–25 (`drawable/ic_launcher.xml`، `drawable-v26/ic_launcher.xml`) — کامیت c707df9
  - `tools/screenshots.sh`: ۷ تصویر (برگه در شب، نوار بالا پس از اسکرول، فهرست شب) — کامیت 9776132
  - اصلاح پس از دیدن اسکرین‌شات: محافظ نوار وضعیت در فهرست و ظاهر شدن نوار کوچک وقتی عنوان سرصفحه رد شد — کامیت f800067

### مرحله ۴٫۱ — جزئیات
- CI موفق در اولین تلاش برای همه‌ی کامیت‌ها؛ آخرین: https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49171353993
- حجم debug APK: ‏18,273,838 بایت (۱۷٫۴ مگ)؛ نسبت به مرحله ۴ (18,220,900) فقط **+۵۳ کیلوبایت**. هیچ وابستگی، فونت یا تصویر بیت‌مپی اضافه نشد.
- اسکرین‌شات واقعی (شبیه‌ساز API 34، pixel_6): https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49171572604 ← artifact `app-screenshots` (۷ فایل: 01-surah-list، 02-reading، 03-narrations-sheet، 04-reading-night، 05-narrations-sheet-night، 06-reading-scrolled-night، 07-surah-list-night).
- متن قرآن و روایات دست نخورده؛ فقط نمایش.
- **محدودیت‌ها**: روی گوشی واقعی آزمایش نشده؛ آیکون فقط به‌صورت پیش‌نمایش رندرشده دیده شده (نه روی لانچر). بافت کاغذ روی صفحه‌های کم‌تراکم ممکن است کمی متفاوت دیده شود. ردیف فهرست در صفحه‌های خیلی باریک (<۳۴۰dp) ممکن است خط توضیح را فشرده کند. هزینه‌ی رسم `paperBackground` روی دستگاه ضعیف اندازه‌گیری نشده. `StylePreviewScreen` هنوز در کد هست (استفاده نمی‌شود).

- [x] **مرحله ۴٫۲: فضایل سوره (فضلها)** (۲۰۲۶-۱۲-۱۴)
  - داده: `tools/extract_burhan_virtues.py` + `tools/data/burhan_virtues.json` (۱۱۴ سوره، ۵۱۳ روایت) + جدول `surah_virtue` و ستون `surah.virtue_count` در `build_db.py` (schema_version=2) + تست‌ها (`tools/test_extract_virtues.py`، بخش virtues در `test_build_db.py`؛ CI هر دو را اجرا می‌کند) — کامیت 46ee5dd. منبع و پاک‌سازی: DATA_SOURCES.md.
  - `QuranDb.virtues()` و `SurahInfo.virtueCount` — کامیت 4fb2f12
  - `ui/screens/VirtuesSheet.kt` (سرلوح کوچک، چیپ منبع با تعداد، عنوان «فضلها»، کارت روایت با «مأخذ»، حالت خالی محترمانه) — کامیت b6edd48
  - باز شدن: نگه داشتن روی کارت سوره در فهرست، نگه داشتن روی سرلوح یا زدن چیپ «فضیلت سوره · n روایت» در صفحه‌ی خواندن؛ نشان «فضایل» کنار سوره‌های دارای روایت — کامیت f5c253f
  - بررسی داده: شماره‌ی محلی هر بخش ۱..k پیوسته، شماره‌ی سراسری پیوسته و بدون تداخل با روایات تفسیری؛ یس = 8883..8888، فاتحه از 222. برای سوره‌هایی که شماره‌ی هر دو طرف در داده هست، بازه دقیقاً همان شماره‌های جاافتاده‌ی ThaqalaynTafsirData است (چند استثنا = روایت‌های تفسیری که خود آن داده ندارد). **قمی بخش فضایل ندارد** ← فعلاً فقط چیپ البرهان. هر ۱۱۴ سوره در البرهان بخش «فضلها» دارند، پس نشان «فضایل» کنار همه هست و حالت خالی فعلاً دیده نمی‌شود (کدش هست).

- [x] **مرحله ۴٫۳: بازطراحی گرافیکی حرفه‌ای (ترکیبی: تذهیب نسخه خطی + اپ لوکس مدرن)** (۲۰۲۶-۱۲-۱۴) — قانون طراحی جدید (قانون قدیم «بدون طلایی/بدون قاب تزئینی» لغو شد؛ HANDOFF_PROMPT.md)
  - تم: کاغذ عاجی / لاجوردی شب، طلایی، لاجوردی، فیروزه‌ای، شنگرفی؛ `goldText` برای متن طلایی روی کاغذ (کنتراست ≥۴٫۵) — کامیت f97bd6d
  - `ui/components/Illumination.kt` (جدید، همه Canvas/Path): سرلوح کامل (کنگره و تاج، لوح لاجوردی گرادیانی، گره کم‌رنگ، جدول طلایی + شنگرفی، دو اسلیمی، کتیبه با دو شمسه)، شمسه‌ی طلایی، ستاره/کنگره/طاق/برگ، شبکه‌ی گره «ستاره و چلیپا»، `PageBorder` (جدول صفحه با شمسه‌ی گوشه‌ها)، `GoldRule`، آیکون‌های برداری نوار پایین؛ `Components.kt`: شماره‌ی آیه = شمسه‌ی طلایی (دارای روایت: حلقه و نقطه‌ی شنگرفی)، `NarrationCard` کارت گرد با سایه‌ی نرم و نوار شنگرفی، `Sarlowh` تذهیب‌شده، `VirtueBadge` — کامیت 4408a89
  - برگه‌ی روایات: دستگیره‌ی طلایی، انتخاب منبع لاجوردی با قاب طلایی، کارت‌ها، یادداشت بازه‌ی طلایی — کامیت b6edd48
  - فهرست: سرلوح بزرگ صفحه‌ی اول (گرادیان لاجوردی→فیروزه‌ای، گره طلایی متحرک ۲۶ ثانیه‌ای + پارالاکس با اسکرول، کتیبه‌ی «تفسیر روایی»، اسلیمی، آمار در چیپ‌های شیشه‌ای)، کارت «ادامهٔ خواندن» (گرادیان شنگرفی→مفرغی، روی لبه‌ی سرلوح؛ بدون سابقه: «آغاز خواندن · فاتحه»)، کارت‌های سوره؛ صفحه‌ی خواندن: نوار بالای لاجوردی با پیشرفت طلایی، جدول صفحه، بازگشت به آخرین آیه و ذخیره‌ی آن (`ReadingPrefs`، SharedPreferences)؛ نوار پایین شناور (فهرست، نشانک، تنظیمات، منابع) — کامیت f5c253f. **نشانک، تنظیمات و منابع فقط صفحه‌ی موقت‌اند** (مرحله ۵ شروع نشد).
  - `tools/screenshots.sh`: ۱۱ تصویر (فضایل از فهرست و از سرلوح، کارت حدیث، شب، زبانه‌ی منابع) — کامیت 4423cc9
  - اصلاح پس از دیدن اسکرین‌شات: متن آیات روی خطوط جدول صفحه می‌افتاد ← اسکرول فقط داخل کادر (clip) — کامیت d6ce166
  - CI موفق در اولین تلاش برای همه‌ی کامیت‌ها (46ee5dd: 49203144239، 4fb2f12: 49203398444، f97bd6d: 49203499917، 4408a89: 49203868623، b6edd48: 49204137108، f5c253f: 49204540804، 4423cc9: 49205068859، d6ce166: 49206109479).
  - اسکرین‌شات (شبیه‌ساز API 34، pixel_6): پیش از اصلاح https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49205078214 ، پس از اصلاح https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49206124951 (متن داخل کادر ماند؛ بقیه‌ی تصاویر بدون مشکل بریدگی/هم‌پوشانی).
  - حجم debug APK: ‏18,458,102 بایت (۱۷٫۶ مگ؛ +۱۸۴ کیلوبایت)، SHA-256 ‏2c6eb3e0…baeb2ba (مرحله ۴٫۱: 18,273,838). هیچ وابستگی، فونت یا تصویر بیت‌مپی اضافه نشد؛ فقط `burhan_virtues.json` داخل دیتابیس (~۳۰۰ کیلوبایت خام).
  - **محدودیت‌ها**: روی گوشی واقعی آزمایش نشده. هزینه‌ی رسم سرلوح/گره متحرک روی دستگاه ضعیف اندازه‌گیری نشده (حالت‌های انیمیشن فقط در مرحله‌ی رسم خوانده می‌شوند). سایه‌ها روی API < 28 بی‌رنگ‌اند. نام‌های خیلی بلند سوره در کتیبه یک‌خطی‌اند (همه‌ی ۱۱۴ نام کوتاه‌اند ولی روی صفحه‌ی خیلی باریک بررسی نشده). `StylePreviewScreen` و `GirihBand/StarRule` هنوز در کد هستند (استفاده نمی‌شوند؛ بدون اجازه پاک نشدند).

- **مرحله ۴٫۴ — بازطراحی «نئوپرشین مدرن فلت» (۲۰۲۶-۱۲-۱۴، تصمیم مالک؛ جایگزین تذهیب ۴٫۳)**
  - پالت تخت: فیروزه‌ای، لاجوردی و شنگرفی ملایم (کاشی اصفهان) روی کرم پاستلی؛ شب = همان پالت تیره‌تر و کم‌اشباع روی لاجوردی تیره (`#121A33`)، متن‌ها ≥ ۴٫۵:۱ (محاسبه‌شده). نام‌های قدیمی `gold*` برای سازگاری مانده‌اند ولی مقدارشان تخت است؛ رنگ‌های جدید `tile*` و `onTile` — کامیت 00e7598
  - `ui/components/NeoFlat.kt` (جدید): `drawGirihTiles` (نوار کاشی گره‌ی تخت با شش نقش ساده و چرخش آرام ستاره‌ها)، `octagramPath`، `drawFlatStar` (جای شمسه)، `drawFlatAyahMarker` (شماره‌ی آیه‌ی آرام: ستاره‌ی هشت‌پر خطی؛ دارای روایت: شنگرفی + نقطه)، `tileTone`، `flatBackground`، `FlatRule`، `FlatHandle`. `Components.kt`: کاشی رنگی شماره‌ی سوره، سرلوح تخت (نوار کاشی + بلوک لاجوردی، نگه داشتن ← فضایل حفظ شد)، کارت روایت تخت (بدون سایه، نوار شنگرفی ساده) — کامیت 1efde3f
  - صفحه‌ها: سرلوح فهرست (کاشی‌های گره‌ی تخت متحرک + بلوک لاجوردی، آمار در چیپ‌های تخت)، کارت «ادامهٔ خواندن» شنگرفی تخت، کارت‌های کرم سوره با کاشی رنگی، نوار بالای خواندن لاجوردی تخت با پیشرفت فیروزه‌ای، **کادر صفحه‌ی خواندن (PageBorder) دیگر کشیده نمی‌شود** (صفحه‌ی خواندن آرام، کرم ساده)، برگه‌ها با `FlatHandle`، سرلوح تخت برگه‌ی فضایل، نوار پایین سبک Material You (کرم، زبانه‌ی فعال لاجوردی) — کامیت a165f20
  - CI: 00e7598 → 49217180536 ✅، 1efde3f → 49217199707 ✅، a165f20 → 49217384136 ✅ (همه در اولین تلاش).
  - اسکرین‌شات (شبیه‌ساز، workflow screenshots): https://github.com/Aboumansour111/tafsir-rivai-android/actions/runs/49217564360 — ۱۱ تصویر؛ فهرست، خواندن، برگه‌ی روایت، برگه‌ی فضایل و حالت شب بررسی شد: بدون بریدگی/هم‌پوشانی، متن آیه و حدیث روی کرم ساده خوانا. برچسب‌ها عوض نشد ← `tools/screenshots.sh` بدون تغییر.
  - debug APK: ‏18,458,102 بایت، SHA-256 ‏b8753f1e…9fce7baa. هیچ وابستگی، فونت یا بیت‌مپی اضافه نشد. `Illumination.kt`، `GoldHandle`، `paperBackground` و `StylePreviewScreen` در کد مانده‌اند (استفاده نمی‌شوند؛ بدون اجازه پاک نشدند).
  - **محدودیت‌ها**: روی گوشی واقعی آزمایش نشده. هزینه‌ی رسم انیمیشن کاشی‌ها روی دستگاه ضعیف اندازه‌گیری نشده. سایه‌ها روی API < 28 بی‌رنگ‌اند. خانه‌های کناری نوار کاشی در عرض‌های مختلف نیمه‌بریده‌اند (عمدی، متقارن).

## کارهای بعدی
- [ ] **مرحله ۴٫۵ (قدم بعدی، تصمیم مالک)**: ترجمه‌های فارسی با ذکر صریح منبع در برگه‌ی روایات و صفحه‌ی «منابع» — «ترجمه تفسیر روایی البرهان» (ناظمیان، گنجیان، خورشا؛ کتاب صبح/نهاد کتابخانه‌ها ۱۳۸۸–۱۳۸۹، ۹ جلد؛ https://www.ghaemiyeh.com/show-book/502511) و ترجمه تفسیر قمی (جابر رضوانی؛ بنی الزهراء، قم ۱۳۸۸، ۵ جلد؛ https://ghaemiyeh.com/fa/library/front/507274). ترجمه‌ی البرهان سند را بیشتر حذف کرده، شماره‌گذاری روایت‌ها در هر صفحه از نو است، روایت‌ها در شکست صفحه دو تکه‌اند و پاورقی‌ها بین متن‌اند ← هم‌ترازی با روایت‌های عربی یک مرحله‌ی جداگانه (اسکریپت + تست) لازم دارد. حق نشر با ناشران است؛ پیشنهاد: اجازه گرفته شود. جزئیات: DATA_SOURCES.md. **هنوز پیاده نشده.**
- [ ] مرحله ۵: صفحه منابع و مجوزها، حالت شب، اندازه قلم، نشانک، ادامه از آخرین آیه
- [ ] مرحله ۶: جستجو در آیات و روایات (به هشدار FTS5 بالا توجه شود)
- [ ] مرحله ۷: نسخه release و امضا (keystore فقط در Secrets)
