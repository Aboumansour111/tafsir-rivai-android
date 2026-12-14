تو برنامه‌نویس ارشد اندروید هستی و ادامه ساخت این پروژه با توئه.

مخزن: https://github.com/Aboumansour111/tafsir-rivai-android (شاخه main، عمومی)
اول این فایل‌ها رو بخون: README.md، docs/PROGRESS.md، docs/DATA_SOURCES.md

هدف اپ
یه اپ اندروید فارسی که متن کامل قرآن رو نشون میده. کاربر انگشتش رو روی هر آیه نگه می‌داره و یه برگه باز میشه با روایات اهل بیت (ع) درباره همون آیه، از تفاسیر روایی. نسخه اول: البرهان (بحرانی) و تفسیر قمی. بعداً نور الثقلین و بقیه.

قوانین ثابت
• کاملاً غیرتجاری: هیچ تبلیغ، SDK تبلیغاتی، پرداخت، آنالیتیکس یا ردیاب نباشه.
• Kotlin + Jetpack Compose، minSdk 24، targetSdk 35، کاملاً راست‌به‌چپ.
• آفلاین. حجم APK تا حد ممکن کم (هدف زیر ۲۵ مگ).
• ساخت فقط با GitHub Actions. هیچ keystore، رمز یا کلیدی داخل مخزن نره؛ فقط GitHub Secrets.
• کامیت‌های کوچک و جدا. هیچ فایلی رو بدون اجازه پاک نکن.
• بعد از هر کامیت docs/PROGRESS.md و در صورت نیاز همین فایل رو به‌روز کن.
• متن قرآن از Tanzil بدون هیچ تغییری. متن روایات رو ویرایش یا خلاصه نکن؛ فقط HTML رو تمیز کن.
• صفحه «منابع» با نام Tanzil.net، altafsir.com (مؤسسه آل‌البیت)، ThaqalaynTafsirData و مجوز فونت‌ها.
• جواب‌ها و متن رابط کاربری فارسی.

داده
• تفسیرها: https://raw.githubusercontent.com/narmafraz/ThaqalaynTafsirData/main/ar.burhan/{1..114}.json و همین برای ar.qummi
  قالب: {"edition","surah","blocks":[html...],"ayahs":[{"ayah":n,"block":i}]}. چند آیه ممکنه به یه block اشاره کنن؛ تو برگه بگو «این روایات درباره آیات x تا y است».
• یه اسکریپت tools/build_db.py بنویس که این‌ها و متن Tanzil رو بگیره و یه SQLite بسازه (surah، ayah، tafsir_source، tafsir_block، ayah_block، و FTS برای جستجو). این اسکریپت توی workflow اجرا بشه و خروجی بره توی assets؛ خود دیتابیس کامیت نشه.
• هر روایت رو جدا کن (پاراگراف‌هایی که با شماره مثل «268/ [1]-» شروع میشن) تا تو برگه به‌شکل کارت جدا نمایش داده بشن، با نام منبع اولیه (مثلاً «العیاشی»، «محمد بن یعقوب») اگه اول متن اومده.

طراحی (مهم‌ترین بخش؛ باید کاملاً با اپ‌های قرآن بازار فرق داشته باشه)
اپ‌های رایج سبز و طلایی‌ان، با قاب اسلیمی، گنبد، تذهیب شلوغ و دکمه‌های براق. هیچ‌کدوم از این‌ها رو استفاده نکن.
جهت پیشنهادی: «نسخه خطی مدرن»
• پس‌زمینه کاغذی گرم و مات (نه سفید خالص)، متن به رنگ جوهر تیره‌ی آبی‌مشکی، و فقط یه رنگ تأکیدی: قرمز شنگرفی که تو نسخه‌های خطی برای سرفصل‌ها به کار می‌رفت. حالت شب: کاغذ تیره‌ی زغالی با جوهر کرم.
• تایپوگرافی بزرگ و نفس‌دار. نام سوره خیلی بزرگ و ساده، نه داخل کادر تزئینی. شماره آیه به‌شکل یه نقطه یا دایره‌ی کوچک شنگرفی، نه گل‌های تذهیب.
• فهرست سوره‌ها مثل فهرست یه کتاب: خط‌های نازک، شماره، نام، تعداد آیات، و یه نوار کوچک که نشون میده چند روایت برای اون سوره هست.
• برگه روایات: از پایین بالا میاد، مثل یه برگه کاغذ روی کتاب. بالاش آیه کوتاه‌شده، زیرش «چیپ» منابع (البرهان، قمی) با تعداد روایت. هر روایت یه کارت با حاشیه‌ی شنگرفی سمت راست، سلسله سند کم‌رنگ‌تر و کوچک‌تر، و متن حدیث پررنگ‌تر.
• نشانگر کوچک کنار آیه‌هایی که روایت دارن، تا کاربر بدونه کجا نگه داره.
• انیمیشن‌ها آرام و کم. بدون سایه‌های سنگین؛ فقط خط و فاصله.
• فونت رابط: Vazirmatn. فونت قرآن: یه فونت آزاد مثل Amiri Quran. فونت روایات: یه فونت نسخ خوانا با مجوز آزاد.
• اگه پیشنهاد بهتری داری که همین‌قدر متفاوت باشه، اول توضیح بده و بعد پیاده کن.

مراحل (هر مرحله یه یا چند کامیت کوچک)
۱. tools/build_db.py و تست اینکه همه‌ی ۶۲۳۶ آیه و همه‌ی blockها درست وصل شدن.
۲. اسکلت پروژه Compose + workflow بیلد debug APK به‌عنوان artifact.
۳. تم و تایپوگرافی طبق بخش طراحی.
۴. فهرست سوره‌ها، صفحه خواندن، نگه داشتن روی آیه ← برگه روایات.
۵. صفحه منابع، تنظیمات (حالت شب، اندازه قلم)، نشانک، ادامه از آخرین آیه.
۶. جستجو در آیات و روایات.
۷. workflow نسخه release با امضا از Secrets.

بعد از هر مرحله کوتاه گزارش بده چی انجام شد، لینک کامیت، و قدم بعدی.


---

## وضعیت فعلی / Current state (به‌روز: ۲۰۲۶-۱۲-۱۴، بعد از ۴٫۵ (بخش اصلی) و مرحله ۵)

> **توجه: بخش «طراحی» بالای این فایل (نسخه‌ی خطی مدرن، بدون طلایی/قاب) لغو شده است.** قانون طراحی معتبر همان «قوانین زبان طراحی» در همین بخش است.

**انجام‌شده / Done:** مراحل ۱–۵ (۵ = منابع، تنظیمات، نشانک)، ترجمه‌ی فارسی البرهان (۴٫۵، جلدهای ۲–۹، ۳٬۹۹۹ روایت)، بازطراحی ۴٫۱، **۴٫۲ فضایل سوره** (جدول `surah_virtue` از بخش «فضلها»ی البرهان؛ برگه‌ی `VirtuesSheet` با نگه داشتن روی نام سوره در فهرست یا سرلوح) و **۴٫۳ بازطراحی ترکیبی تذهیب + لوکس مدرن** و **۴٫۴ بازطراحی نئوپرشین مدرن فلت** (جایگزین ۴٫۳). جزئیات، SHAها و نتیجه‌ی CI: `docs/PROGRESS.md`.

**نقشه‌ی کد / Code map** (`app/src/main/java/ir/tafsirrivai/app/`):
- `MainActivity.kt` — ناوبری state-based: `tab` (۰ فهرست، ۱ نشانک، ۲ تنظیمات، ۳ منابع)، `openSurah`/`openAyah`، `virtueSurah`؛ `AnimatedContent` با لغزش RTL؛ نوار وضعیت با آیکون روشن.
- `QuranDb.kt` — `surahs()` (با `virtueCount`)، `ayahs()`، `narrations()` (+ `translation`/`translationLabel`)، `virtues()`، `translationSources()`، `tafsirCounts()`، `ayahsByIds()`؛ `AppSettings.kt` (حالت نمایش، اندازه‌ی قلم)، `Bookmarks.kt` (نشانک)؛ `ReadingPrefs.kt` — آخرین سوره/آیه (SharedPreferences)؛ `QuranMeta.kt` — `juzOf`.
- `ui/theme/` — `TafsirTheme.colors.*` (paper, ink…, vermilion, gold, goldBright, goldText, lapis, lapisDeep, turquoise, onLapis, cartouche, cartoucheInk, bronze, shadow)، `TafsirTheme.type.*`.
- `ui/components/Illumination.kt` — تذهیب برداری: `drawSarlowh`, `cartouchePath`, `drawShamseh`, `scallopPath`, `starPath`, `archPath`, `leafPath`, `drawEslimi`, `gerehLatticePath`/`drawGerehLattice`, `PageBorder`, `GoldRule`, `BarIcon`/`drawBarIcon`؛ `Ornament.kt` — `paperBackground()`, `khatamPath()` (+ قدیمی‌های بی‌استفاده)؛ `Components.kt` — `AyahNumberMarker` (شمسه)، `ayahParagraph`، `Sarlowh` (تذهیب + `onShowVirtues`)، `SurahNumberBadge`، `VirtueBadge`، `NarrationCard(ref=)`.
- `ui/screens/` — `SurahListScreen` (سرلوح متحرک + پارالاکس، «ادامهٔ خواندن»، کارت سوره با نگه داشتن ← فضایل)، `ReadingScreen` (+`ReadingTopBar`، جدول صفحه، بازگشت به آخرین آیه)، `NarrationSheet`، `VirtuesSheet` (+`GoldHandle`)، `HomeShell` (`HomeBottomBar`، `TabHeader`، `PlaceholderTab` دیگر استفاده نمی‌شود)، `SourcesScreen`، `SettingsScreen`، `BookmarksScreen`.
- داده‌ی فضایل: `tools/extract_burhan_virtues.py` ← `tools/data/burhan_virtues.json` (کامیت‌شده؛ CI به سایت منبع وابسته نیست).
- داده‌ی ترجمه: `tools/extract_burhan_fa.py` ← `tools/data/burhan_fa.json` (کامیت‌شده) ← جدول‌های `translation_source` و `narration_translation` در `build_db.py` (schema_version=3). اجرای دوباره: HTML جلدهای ۲–۹ (`show-book/502512`…`502519`، دومین لینک `library/download/…` هر صفحه، curl با User-Agent مرورگر) و `python3 tools/extract_burhan_fa.py --html V2.html … --html V9.html --burhan-cache tools/.cache/ar.burhan --out tools/data/burhan_fa.json`.
- اسکرین‌شات: Actions ← **screenshots** ← Run workflow؛ `tools/screenshots.sh` (۱۴ تصویر) گره‌ها را با متن روی صفحه پیدا می‌کند («البقرة»، «آل عمران»، آیه‌ی ۲ بقره، «فضیلت سوره»، «منابع»). اگر برچسب‌ها عوض شد، selectorها را به‌روز کن.

**قوانین زبان طراحی / Design rules (از ۲۰۲۶-۱۲-۱۴، مرحله ۴٫۴؛ قانون «تذهیب + لوکس مدرن» ۴٫۳ لغو شد):**
- سبک **«نئوپرشین مدرن فلت»** (شبیه Material You): بلوک‌های رنگی تخت و پررنگ فیروزه‌ای، لاجوردی و شنگرفی ملایم (الهام از کاشی اصفهان)؛ شکل‌های گره‌ی ساده‌شده و تخت (ستاره‌ی هشت‌پر، لوزی، نیم‌دایره، مثلث) به‌عنوان هنر سرصفحه؛ کارت‌های گرد کرم پاستلی؛ کاشی‌های رنگی هندسی برای شماره‌ی سوره؛ نوار پایین مدرن. بدون گرادیان سنگین، بدون طلایی/اسلیمی/شمسه/کادر صفحه.
- رنگ‌های پررنگ فقط در فهرست، سرصفحه‌ها و سرلوح سوره. **صفحه‌ی خواندن آرام**: کاغذ کرم ساده، نشانگر آیه = ستاره‌ی هشت‌پر خطی آرام. برگه‌ی فضایل و کارت‌های حدیث تخت ولی آرام.
- شب: همان پالت، تیره‌تر و کم‌اشباع روی لاجوردی تیره (`#121A33`)؛ کنتراست متن ≥ ۴٫۵:۱.
- کد: `ui/components/NeoFlat.kt` (`drawGirihTiles`، `octagramPath`، `drawFlatStar`، `drawFlatAyahMarker`، `tileTone`، `flatBackground`، `FlatRule`، `FlatHandle`) و رنگ‌های `tile*`/`onTile` در `Color.kt`. نام‌های قدیمی `gold`/`goldBright`/`goldText` مانده‌اند ولی مقدارشان حالا فیروزه‌ای/کرم/فیروزه‌ای تیره است. `Illumination.kt` (تذهیب قدیم) بی‌استفاده مانده است.
- همه‌ی تزئینات با Canvas/Path یا وکتور؛ **هیچ تصویر بیت‌مپی**؛ APK زیر ۲۵ مگ.
- تزئین هرگز زیر یا روی متن آیه/حدیث نیفتد. انیمیشن‌ها ظریف (چرخش آرام ستاره‌های کاشی).
- فونت‌ها ثابت: Vazirmatn (رابط)، Amiri Quran (فقط قرآن)، Noto Naskh Arabic (روایات و نام سوره).
- متن قرآن و روایات هرگز تغییر یا خلاصه نشود. بدون کتابخانه‌ی سنگین جدید. ساخت فقط با GitHub Actions؛ کامیت کوچک از طریق REST API؛ هیچ فایلی بدون اجازه پاک نشود؛ بعد از هر کامیت `docs/PROGRESS.md` به‌روز شود. هیچ‌چیز هنوز روی گوشی واقعی آزمایش نشده — ادعا نکن.

**قدم‌های بعدی / Next steps:**
0. **ترجمه‌ی فارسی قرآن**: از tanzil.net/trans (متن بدون تغییر، ذکر منبع در منابع)، مترجم به انتخاب مالک (پیشنهاد فولادوند)؛ جدول `ayah_translation`، دکمه‌ی روشن/خاموش در سرصفحه‌ی خواندن، ذخیره در AppSettings. شماره‌ی صفحه‌ی مصحف مدینه (b97eaa4) و جستجو (39a94a7) انجام شده‌اند.
1. **باقی ۴٫۵ (ترجمه‌ی روایات)**: وضعیت در 69de779: استخراج ۴٬۵۱۸ ردیف (۸۵ سوره)، بعد از «بررسی محتوا» در build_db ‏۳٬۵۳۶ ردیف در دیتابیس (۹۸۲ کنار گذاشته شد چون نام‌ها/نقل‌قول‌هایش با روایت همسایه بیشتر می‌خواند؛ نمونه‌های غلط شناخته‌شده 2362 و 10099 در تست). کارهای مانده: (الف) جلد ۹ از سوره‌ی ۸۸ تا ۱۱۴: سرسوره‌ها پیدا می‌شوند ولی متن روایات به سوره‌ی ۱۱۴ می‌چسبد (۲۱۱ روایت فارسی برای ۱۱۴) ← ساختار HTML آخر جلد ۹ (/tmp/gh/V502519.html از ghaemiyeh show-book/502519) را بررسی کن؛ (ب) ترجمه‌ی تفسیر قمی (جابر رضوانی؛ https://ghaemiyeh.com/fa/library/front/507274) با تطبیق سرآیه + همین بررسی محتوا؛ (ج) ترجمه‌ی فضایل. هرگز حدس نزن؛ ردشده‌ها را در لاگ بنویس. اجازه‌ی کتبی ناشر/قائمیه پیش از انتشار (DATA_SOURCES.md).
2. **مرحله ۶** جستجو انجام شد (39a94a7). مانده: ایندکس ترجمه‌ها؛ اسکرین‌شات جستجو (adb input text فارسی/عربی را نمی‌نویسد).
3. **مرحله ۷** release امضاشده با Secrets.

**English summary:** Persian RTL Quran narrative-tafsir reader (Kotlin/Compose, minSdk 24, targetSdk 35, offline, no ads/analytics/payments, APK < 25 MB). Done: steps 1–4, 4.1, 4.2 (surah virtues «فضلها» from al-Burhan → `surah_virtue`, long-press surah name → VirtuesSheet; Qummi has no such section) and 4.3 (hybrid redesign: vector manuscript illumination — sarlowh, cartouche, gold shamseh ayah markers, eslimi/gereh, page border — plus modern luxury UI: rounded soft-shadow cards, lapis→turquoise / vermilion→bronze gradients, animated gereh hero with parallax, continue-reading card, floating bottom bar). Step 4.4 (2026-12-14) replaced the illumination look with a "neo-Persian modern flat" design: flat turquoise/lapis/soft-vermilion blocks, simplified flat girih tile header art (NeoFlat.kt), coloured geometric surah-number tiles, cream cards, Material-You-like bottom bar; calm cream reading page with quiet octagram ayah markers; night = dimmed dark-lapis palette. The 4.3 illumination rule is revoked. Verified only by CI builds and emulator screenshots, never on a physical phone. Step 4.5 (main part): verbatim Persian translation of al-Burhan (Nazemian, Ganjian, Khorsha; via Ghaemiyeh) for 3,999 narrations (vols 2–9), shown under the Arabic in NarrationCard with source label. Step 5: real Sources tab, Settings (system/day/night, 4 font sizes), ayah bookmarks. Next: rest of 4.5 (vol 9 short surahs, Qummi translation), step 6 search, step 7 signed release.
