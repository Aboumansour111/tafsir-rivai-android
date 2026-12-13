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

## فونت‌ها
- Vazirmatn (OFL) برای رابط کاربری.
- متن قرآن: یک فونت با مجوز آزاد (مثل Amiri Quran، OFL) یا فونت حفص مجمع ملک فهد با رعایت شرایطش.
