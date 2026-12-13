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

- [ ] **مرحله ۲: اسکلت Compose + بیلد debug APK** (در حال انجام، ۲۰۲۶-۱۲-۱۴)
  - Gradle wrapper 8.11.1 (jar رسمی، sha256 بررسی‌شده) + تنظیمات ریشه Gradle (Kotlin DSL + version catalog `gradle/libs.versions.toml`) — کامیت b866abb
  - ماژول `app` (پکیج `ir.tafsirrivai.app`)، `MainActivity` با صفحه موقت فارسی RTL که `quran.db` را از assets باز می‌کند و تعداد سوره/آیه/روایت را نشان می‌دهد؛ `QuranDb.kt` — کامیت ca65f9b
  - `.github/workflows/android.yml`: ساخت `quran.db` با `--fts 4` + تست، JDK 17، `gradle/actions/setup-gradle@v4`، `assembleDebug`، آپلود artifact `app-debug` — کامیت COMMIT3

## کارهای بعدی
- [ ] **مرحله ۲ (بعدی)**: اسکلت پروژه Compose (Kotlin، minSdk 24، targetSdk 35، RTL) + گسترش همین workflow (`build-db.yml` یا workflow جدید) که اول `tools/build_db.py` و `tools/test_build_db.py` را اجرا کند، `quran.db` را در `app/src/main/assets/` بگذارد، و debug APK را به‌عنوان artifact آپلود کند. پیشنهاد: کپی دیتابیس از assets به حافظه داخلی در اولین اجرا و باز کردن فقط‌خواندنی.
- [ ] مرحله ۳: تم و تایپوگرافی طبق بخش طراحی HANDOFF_PROMPT.md
- [ ] مرحله ۴: فهرست سوره‌ها، صفحه خواندن سوره، نگه داشتن انگشت روی آیه ← برگه روایات
- [ ] مرحله ۵: صفحه منابع و مجوزها، حالت شب، اندازه قلم، نشانک، ادامه از آخرین آیه
- [ ] مرحله ۶: جستجو در آیات و روایات (به هشدار FTS5 بالا توجه شود)
- [ ] مرحله ۷: نسخه release و امضا (keystore فقط در Secrets)
