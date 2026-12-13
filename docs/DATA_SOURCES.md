# منابع داده و مجوزها

## متن قرآن
- Tanzil.net، رسم عثمانی (Uthmani). شرط مجوز: متن بدون تغییر، ذکر منبع و لینک tanzil.net داخل اپ.
  - دریافت (استفاده‌شده در `tools/build_db.py`): `https://tanzil.net/pub/download/index.php?quranType=uthmani&outType=txt-2&agree=true` (قالب `سوره|آیه|متن`، خطوط `#` انتهای فایل متن مجوز است).
  - برای ایندکس جستجو (نه نمایش): `quranType=simple-clean` از همان آدرس.
  - اطلاعات سوره‌ها: `https://tanzil.net/res/text/metadata/quran-data.xml` (نام عربی، تعداد آیات، مکی/مدنی، ترتیب نزول).

## تفاسیر (نسخه اول)
- مخزن narmafraz/ThaqalaynTafsirData، پوشه‌های `ar.burhan` و `ar.qummi`
  - دریافت خام: `https://raw.githubusercontent.com/narmafraz/ThaqalaynTafsirData/main/ar.burhan/{1..114}.json`
  - (دامنه thaqalayntafsir.netlify.app در ۲۰۲۶-۱۲-۱۴ خطای usage_exceeded داد؛ از raw گیت‌هاب استفاده شود.)
  - قالب هر فایل: `{"edition","surah","blocks":[html...],"ayahs":[{"ayah":n,"block":i}]}` . چند آیه می‌توانند به یک block اشاره کنند (روایتِ بازه‌ای از آیات).
  - حجم کل البرهان: ۱۱٬۷۶۹٬۳۰۹ بایت JSON (۱۱۴ فایل). فشرده‌شده تخمیناً زیر ۴ مگ.
  - منبع اصلی: altafsir.com (مؤسسه آل‌البیت، اردن). شرط: استفاده آموزشی و غیرتجاری. متن اصلی کتاب‌ها (پیش از ۱۹۲۸) مالکیت عمومی است.
  - الزام: صفحه «منابع» داخل اپ با نام altafsir.com و مؤسسه آل‌البیت و مخزن ThaqalaynTafsirData.
  - پیشنهاد: ایمیل به altafsir.com و گرفتن تأیید صریح برای انتشار رایگان در کافه‌بازار و مایکت.

## بعدی‌ها (بررسی نشده)
- نور الثقلین: OpenITI (`1112IbnJumcaHuwayzi.TafsirNurThaqalayn`) — مجوز و نگاشت آیه‌ای هنوز بررسی نشده.
- تفاسیر دیگر: کتابخانه مدرسه فقاهت lib.eshia.ir (صفحه‌ای، نه آیه‌ای؛ شرایط استفاده بررسی نشده).

## فونت‌ها (همه SIL Open Font License 1.1، بدون Reserved Font Name)
دریافت از مخزن رسمی google/fonts، کامیت `97b86ff6f36da243cc5de16185f9e82eebec2970` (۲۰۲۶-۱۲-۱۴). ساخت دوباره: `python3 tools/subset_fonts.py` (sha256 منبع‌ها داخل اسکریپت بررسی می‌شود). متن مجوزها: `app/src/main/assets/licenses/OFL-*.txt` (برای صفحه «منابع» در مرحله ۵).

| کاربرد | فونت | نسخه | منبع | فایل‌های `res/font` |
|---|---|---|---|---|
| رابط کاربری | Vazirmatn (صابر راستی‌کردار) | 33.003 | `ofl/vazirmatn/Vazirmatn[wght].ttf` | `vazirmatn_regular/medium/bold.ttf` (وزن ۴۰۰/۵۰۰/۷۰۰) |
| متن قرآن | Amiri Quran (خالد حسنی، aliftype) | 1.003 | `ofl/amiriquran/AmiriQuran-Regular.ttf` | `amiri_quran.ttf` (بدون تغییر) |
| روایات و نام سوره | Noto Naskh Arabic (Noto Project) | 2.021 | `ofl/notonaskharabic/NotoNaskhArabic[wght].ttf` | `noto_naskh_arabic_regular/semibold.ttf` (۴۰۰/۶۰۰) |

- Vazirmatn و Noto Naskh از فونت متغیر به وزن‌های ثابت تبدیل و به محدوده‌های عربی/فارسی/لاتین پایه و فرم‌های نمایشی محدود شده‌اند (همه‌ی ویژگی‌های GSUB/GPOS حفظ شده). OFL تغییر را با حفظ مجوز مجاز می‌داند؛ چون Reserved Font Name ندارند، نام فونت‌ها می‌ماند.
- بررسی پوشش: همه‌ی نویسه‌های متن عثمانی Tanzil در Amiri Quran، و همه‌ی نویسه‌های روایات نمونه (البرهان/قمی سوره‌های ۱، ۲، ۳۶) در Noto Naskh موجودند.
- چرا Noto Naskh Arabic برای روایات: نسخ ساده و خوانا در اندازه‌ی کوچک صفحه‌ی گوشی، دو وزن واقعی (برای سند کم‌رنگ‌تر و متن حدیث پررنگ‌تر)، و ظاهرش با Amiri Quran متفاوت است تا متن قرآن و حدیث از هم تمیز داده شوند. Amiri (معمولی) خیلی شبیه Amiri Quran و خوشنویسانه‌تر است؛ Scheherazade New درشت‌تر و پرفاصله‌تر است و برای متن‌های طولانی روایت فضای زیادی می‌گیرد.
- حجم کل فونت‌ها: حدود ۶۵۷ کیلوبایت خام.
