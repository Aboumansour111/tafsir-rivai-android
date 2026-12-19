package ir.tafsirrivai.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.R

/** رابط کاربری (فارسی). */
val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

/** فقط متن قرآن (عثمانی Tanzil). */
val AmiriQuran = FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))

/** روایات و نام سوره. */
val NotoNaskhArabic = FontFamily(
    Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_semibold, FontWeight.SemiBold),
)

val ScheherazadeNew = FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal))

val Sahel = FontFamily(
    Font(R.font.sahel_regular, FontWeight.Normal),
    Font(R.font.sahel_medium, FontWeight.Medium),
    Font(R.font.sahel_bold, FontWeight.Bold),
)
val Shabnam = FontFamily(
    Font(R.font.shabnam_regular, FontWeight.Normal),
    Font(R.font.shabnam_medium, FontWeight.Medium),
    Font(R.font.shabnam_bold, FontWeight.Bold),
)
val Samim = FontFamily(
    Font(R.font.samim_regular, FontWeight.Normal),
    Font(R.font.samim_medium, FontWeight.Medium),
    Font(R.font.samim_bold, FontWeight.Bold),
)

/** قلم‌های قابل انتخاب در تنظیمات. [sizeFactor] اندازه‌ی ظاهری قلم‌ها را هم‌تراز می‌کند. */
data class FontChoice(val id: String, val nameFa: String, val family: FontFamily, val sizeFactor: Float = 1f)

object FontChoices {
    val quran = listOf(
        FontChoice("amiri_quran", "امیری قرآن", AmiriQuran),
        FontChoice("scheherazade", "شهرزاد", ScheherazadeNew, 1.12f),
        FontChoice("naskh", "نسخ (نوتو)", NotoNaskhArabic, 0.92f),
    )
    val persian = listOf(
        FontChoice("vazirmatn", "وزیرمتن", Vazirmatn),
        FontChoice("sahel", "ساحل", Sahel),
        FontChoice("shabnam", "شبنم", Shabnam),
        FontChoice("samim", "صمیم", Samim),
    )
    fun quranById(id: String?) = quran.firstOrNull { it.id == id } ?: quran.first()
    fun persianById(id: String?) = persian.firstOrNull { it.id == id } ?: persian.first()
}

/** قلم متن قرآن و قلم فارسی انتخاب‌شده را روی سبک‌ها می‌گذارد (پیش‌فرض‌ها بدون تغییر). */
fun TafsirType.withFonts(quran: FontChoice, fa: FontChoice): TafsirType {
    if (quran.family == AmiriQuran && fa.family == Vazirmatn) return this
    fun TextStyle.f(): TextStyle = if (fontFamily == Vazirmatn) copy(fontFamily = fa.family) else this
    val q = if (quran.family == AmiriQuran) ayah else ayah.copy(
        fontFamily = quran.family,
        fontSize = (ayah.fontSize.value * quran.sizeFactor).sp,
    )
    return copy(
        surahMeta = surahMeta.f(), ayah = q, ayahNumber = ayahNumber.f(), narrationSource = narrationSource.f(),
        narrationMarker = narrationMarker.f(), sectionLabel = sectionLabel.f(), statNumber = statNumber.f(),
        ayahTranslation = ayahTranslation.f(), narrationTranslation = narrationTranslation.f(),
    )
}

private val Centered = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

/** سبک‌های مخصوص اپ (جدا از Typography متریال). رنگ‌ها در کامپوننت‌ها داده می‌شوند. */
@Immutable
data class TafsirType(
    val surahTitle: TextStyle,   // نام سوره: خیلی بزرگ و ساده، بدون کادر
    val surahMeta: TextStyle,    // «مکی · ۷ آیه»
    val ayah: TextStyle,         // متن آیه
    val ayahNumber: TextStyle,   // رقم داخل دایره‌ی شماره آیه
    val isnad: TextStyle,        // سلسله سند: کوچک‌تر و سبک‌تر
    val matn: TextStyle,         // متن حدیث: پررنگ‌تر
    val narrationSource: TextStyle, // نام منبع اولیه بالای کارت (العیاشی، …)
    val narrationMarker: TextStyle, // شماره اصلی روایت (۲۶۸/ [۱])
    val sectionLabel: TextStyle, // برچسب‌های کوچک بخش‌ها
    val display: TextStyle,      // عنوان اپ در سرصفحه‌ی فهرست (حروف‌چینی خوشنویسانه با نسخ)
    val barTitle: TextStyle,     // نام سوره در نوار بالا و ردیف فهرست
    val statNumber: TextStyle,   // عددهای آمار سرصفحه
    val ayahTranslation: TextStyle = DefaultAyahTranslation, // ترجمه‌ی فارسی زیر آیه (Vazirmatn)
    val narrationTranslation: TextStyle = DefaultNarrationTranslation, // ترجمه‌ی فارسی زیر روایت
)

/** ترجمه‌ی فارسی روایت (چاپی یا ماشینی) زیر متن عربی. */
val DefaultNarrationTranslation = TextStyle(
    fontFamily = Vazirmatn, fontWeight = FontWeight.Normal,
    fontSize = 14.sp, lineHeight = 26.sp, textDirection = TextDirection.Rtl,
)

/** ترجمه‌ی فارسی آیه: Vazirmatn، کوچک‌تر از متن عربی و با فاصله‌ی خط فارسی. */
val DefaultAyahTranslation = TextStyle(
    fontFamily = Vazirmatn, fontWeight = FontWeight.Normal,
    fontSize = 15.sp, lineHeight = 28.sp, textDirection = TextDirection.Rtl,
)

val DefaultTafsirType = TafsirType(
    surahTitle = TextStyle(
        fontFamily = NotoNaskhArabic, fontWeight = FontWeight.SemiBold,
        fontSize = 56.sp, lineHeight = 84.sp, textDirection = TextDirection.Rtl, lineHeightStyle = Centered,
    ),
    surahMeta = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    ayah = TextStyle(
        fontFamily = AmiriQuran, fontWeight = FontWeight.Normal,
        fontSize = 26.sp, lineHeight = 58.sp, textDirection = TextDirection.Rtl, lineHeightStyle = Centered,
    ),
    ayahNumber = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 11.sp),
    isnad = TextStyle(
        fontFamily = NotoNaskhArabic, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 28.sp, textDirection = TextDirection.Rtl,
    ),
    matn = TextStyle(
        fontFamily = NotoNaskhArabic, fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp, lineHeight = 36.sp, textDirection = TextDirection.Rtl,
    ),
    narrationSource = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 20.sp),
    narrationMarker = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 20.sp),
    sectionLabel = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    display = TextStyle(
        fontFamily = NotoNaskhArabic, fontWeight = FontWeight.SemiBold,
        fontSize = 50.sp, lineHeight = 78.sp, textDirection = TextDirection.Rtl, lineHeightStyle = Centered,
    ),
    barTitle = TextStyle(
        fontFamily = NotoNaskhArabic, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 30.sp, textDirection = TextDirection.Rtl, lineHeightStyle = Centered,
    ),
    statNumber = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 24.sp),
)

/**
 * سبک‌ها با دو ضریب جدا (تنظیمات): [ar] برای متن عربی (آیه، سند و متن روایت، نام سوره در سرلوح) و
 * [fa] برای متن فارسی (ترجمه‌ها و برچسب‌ها)؛ ۱ = پیش‌فرض.
 */
fun TafsirType.scaled(ar: Float, fa: Float = ar): TafsirType {
    if (ar == 1f && fa == 1f) return this
    fun TextStyle.s(f: Float) = if (f == 1f) this else copy(fontSize = (fontSize.value * f).sp, lineHeight = (lineHeight.value * f).sp)
    return TafsirType(
        surahTitle = surahTitle.s(ar), surahMeta = surahMeta.s(fa), ayah = ayah.s(ar), ayahNumber = ayahNumber,
        isnad = isnad.s(ar), matn = matn.s(ar), narrationSource = narrationSource.s(fa), narrationMarker = narrationMarker.s(fa),
        sectionLabel = sectionLabel.s(fa), display = display, barTitle = barTitle, statNumber = statNumber,
        ayahTranslation = ayahTranslation.s(fa), narrationTranslation = narrationTranslation.s(fa),
    )
}

/** Typography متریال: همه با Vazirmatn و فاصله‌ی خط بیشتر برای فارسی. */
val TafsirMaterialTypography: Typography = materialTypography(Vazirmatn)

fun materialTypography(fa: FontFamily): Typography = Typography().run {
    fun TextStyle.v(lh: Float = 1.55f) = copy(fontFamily = fa, letterSpacing = 0.sp, lineHeight = (fontSize.value * lh).sp)
    Typography(
        displayLarge = displayLarge.v(1.3f), displayMedium = displayMedium.v(1.3f), displaySmall = displaySmall.v(1.3f),
        headlineLarge = headlineLarge.v(1.4f), headlineMedium = headlineMedium.v(1.4f), headlineSmall = headlineSmall.v(1.4f),
        titleLarge = titleLarge.v(1.45f), titleMedium = titleMedium.v(), titleSmall = titleSmall.v(),
        bodyLarge = bodyLarge.v(1.7f), bodyMedium = bodyMedium.v(1.7f), bodySmall = bodySmall.v(1.7f),
        labelLarge = labelLarge.v(), labelMedium = labelMedium.v(), labelSmall = labelSmall.v(),
    )
}
