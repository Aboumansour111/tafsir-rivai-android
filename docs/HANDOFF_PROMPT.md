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

## وضعیت فعلی / Current state (به‌روز: ۲۰۲۶-۱۲-۱۴، بعد از مرحله ۴٫۱)

**انجام‌شده / Done:** مراحل ۱–۴ + بازطراحی بصری ۴٫۱. فهرست سوره‌ها (سرصفحه با عنوان و آمار، جزء، مکی/مدنی)، صفحه خواندن (نوار بالا با پیشرفت، سرلوح گره‌چینی مویی، گل هشت‌پر شماره آیه)، نگه داشتن روی آیه ← برگه روایات (کنترل بخش‌بندی منابع، روایت‌های شماره‌دار به سبک حاشیه‌نویسی)، حالت شب از سیستم، آیکون تطبیقی وکتوری. جزئیات و SHAها: `docs/PROGRESS.md`.

**نقشه‌ی کد / Code map** (`app/src/main/java/ir/tafsirrivai/app/`):
- `MainActivity.kt` — ناوبری state-based (`openSurah`)، `AnimatedContent` با لغزش RTL.
- `QuranDb.kt` — SQLite از assets (`surahs()`, `ayahs()`, `narrations()`); `QuranMeta.kt` — `juzOf(surah, ayah)`.
- `ui/theme/` — رنگ‌ها `TafsirTheme.colors.*`، سبک‌ها `TafsirTheme.type.*` (Vazirmatn رابط، Amiri Quran فقط قرآن، Noto Naskh Arabic روایات/نام سوره).
- `ui/components/Ornament.kt` — `paperBackground()`, `khatamPath()`, `GirihBand`, `StarRule`, `RevelationGlyph`, `Hairline`; `Components.kt` — `AyahNumberMarker`, `ayahParagraph`, `Sarlowh`, `SurahNumberBadge`, `NarrationCard`, `toFaDigits/toFaGrouped`.
- `ui/screens/` — `SurahListScreen`, `ReadingScreen` (+`ReadingTopBar`), `NarrationSheet` (+`SourceSegments`, `RangeNote`).
- آیکون: `res/drawable/ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `drawable-v26/ic_launcher.xml` (adaptive), `drawable/ic_launcher.xml` (API 24–25).
- اسکرین‌شات: Actions ← **screenshots** ← Run workflow؛ `tools/screenshots.sh` گره‌ها را با متن پیدا می‌کند (اگر برچسب‌ها عوض شد، selectorها را به‌روز کن).

**قوانین زبان طراحی / Design rules (ثابت):** کاغذ `#F3ECDD`، جوهر `#1C2433`، فقط یک تأکید شنگرفی `#B4331F`؛ شب `#1B1A18` / `#E8DFCB` / `#E2735A`. بدون سبز/طلایی، بدون سایه‌ی سنگین، بدون قاب و تذهیب شلوغ؛ تزئین فقط خط مویی گره‌چینی/خاتم با Canvas. کنتراست متن ≥ ۴٫۵:۱. متن قرآن و روایات هرگز تغییر نکند. بدون کتابخانه‌ی سنگین جدید؛ APK زیر ۲۵ مگ (اکنون ≈۱۷٫۴ مگ). ساخت فقط با GitHub Actions؛ کامیت کوچک از طریق REST API؛ هیچ فایلی بدون اجازه پاک نشود؛ بعد از هر کامیت `docs/PROGRESS.md` به‌روز شود. هیچ‌چیز هنوز روی گوشی واقعی آزمایش نشده — ادعا نکن.

**قدم‌های بعدی / Next steps:**
1. **مرحله ۴٫۵ — ترجمه‌های فارسی با ذکر منبع:**
   - «ترجمه تفسیر روایی البرهان» (ناظمیان، گنجیان، خورشا): https://www.ghaemiyeh.com/show-book/502511
   - ترجمه تفسیر قمی (جابر رضوانی): https://ghaemiyeh.com/fa/library/front/507274
   - اسکریپت جدا در `tools/` (هم‌ترازی روایت فارسی با روایت عربی + تست)، جدول جدید در دیتابیس (مثلاً `narration_translation(narration_id, source_id, text)`)، نمایش زیر متن عربی در `NarrationCard` با برچسب منبع ترجمه، و ذکر صریح مترجم/ناشر در صفحه‌ی منابع. چالش‌ها و حق نشر: `docs/DATA_SOURCES.md` و بخش «کارهای بعدی» در PROGRESS.
2. **مرحله ۵:** صفحه «منابع» (Tanzil، altafsir/آل‌البیت، ThaqalaynTafsirData، مترجمان، مجوز فونت‌ها از `assets/licenses`)؛ تنظیمات: حالت شب (سیستم/روز/شب → پارامتر `darkTheme` در `TafsirRivaiTheme`) و اندازه قلم (`LocalTafsirType` مقیاس‌شده + مقیاس Placeholder در `ayahParagraph`)؛ نشانک آیه؛ ادامه از آخرین آیه (ذخیره در SharedPreferences، بدون DataStore سنگین).
3. مرحله ۶ جستجو (FTS4)، مرحله ۷ release امضاشده با Secrets.

**English summary:** Persian RTL Quran narrative-tafsir reader (Kotlin/Compose, minSdk 24, targetSdk 35, offline, no ads/analytics). Steps 1–4 and the 4.1 visual redesign are done and verified only by CI builds and emulator screenshots (not on a physical phone). Next: step 4.5 Persian translations (Ghaemiyeh links above, with attribution), then step 5 (sources screen, night-mode/font-size settings, bookmarks, resume last ayah). Keep the "modern manuscript" design language and all rules above.
