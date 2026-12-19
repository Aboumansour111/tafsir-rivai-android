package ir.tafsirrivai.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * رنگ‌های «نئوپرشین مدرن فلت» (قانون طراحی از ۲۰۲۶-۱۲-۱۴، جایگزین تذهیب):
 * بلوک‌های تخت فیروزه‌ای، لاجوردی و شنگرفی ملایم (کاشی اصفهان) روی کرم پاستلی؛ صفحه‌ی خواندن آرام.
 * نام‌های قدیمی (gold، goldBright، goldText…) برای سازگاری مانده‌اند ولی مقدارشان حالا تخت است:
 * gold = فیروزه‌ای تزئینی، goldBright = کرم روی لاجوردی، goldText = فیروزه‌ای تیره‌ی متن (≥ ۴٫۵:۱).
 *
 * (توضیح قدیمی، فقط برای سابقه:) «تذهیب + اپ لوکس مدرن»:
 * کاغذ عاجی گرم، جوهر لاجوردی‌ـمشکی، تذهیب طلایی، لاجوردی و شنگرفی، و فیروزه‌ای برای گرادیان‌ها.
 * طلایی فقط برای تزئین (خط، شمسه، گره) و متن‌های کوچک روی زمینه‌ی لاجوردی؛ متن روی کاغذ با
 * [goldText] (تیره‌تر) تا کنتراست ≥ ۴٫۵:۱ بماند. حالت شب: لاجوردی شب با طلایی.
 */
@Immutable
data class TafsirColors(
    val paper: Color,        // پس‌زمینه اصلی (کاغذ عاجی / لاجوردی شب)
    val paperRaised: Color,  // کارت‌ها و برگه‌ی پایین
    val paperSunken: Color,  // زمینه‌ی چیپ و بخش‌های فرورفته
    val ink: Color,          // متن اصلی (آیه، متن حدیث)
    val inkSoft: Color,      // سلسله سند، توضیحات
    val inkFaint: Color,     // شماره‌ها و برچسب‌های کم‌اهمیت (کنتراست ≥ ۴٫۵)
    val rule: Color,         // خط‌های نازک
    val vermilion: Color,    // شنگرفی: سرفصل، حاشیه کارت روایت، نشانگر روایت
    val vermilionWash: Color,// شنگرفی بسیار کم‌رنگ برای حالت انتخاب/فشردن
    val isDark: Boolean,
    // ── تذهیب و گرادیان‌ها ──
    val gold: Color = Color(0xFFC29A45),        // طلای تزئین (خط، شمسه، گره)
    val goldBright: Color = Color(0xFFE6C877),  // طلای روشن روی لاجوردی
    val goldText: Color = Color(0xFF7C5A17),    // متن طلایی روی کاغذ
    val lapis: Color = Color(0xFF1E3A7A),       // لاجوردی
    val lapisDeep: Color = Color(0xFF0E1A3E),   // لاجوردی شب (آغاز گرادیان)
    val turquoise: Color = Color(0xFF16707A),   // فیروزه‌ای (پایان گرادیان)
    val onLapis: Color = Color(0xFFF3E6C4),     // متن کرم روی لاجوردی
    val cartouche: Color = Color(0xFFFBF5E6),   // زمینه‌ی کتیبه‌ی نام سوره
    val cartoucheInk: Color = Color(0xFF12245A),// نام سوره داخل کتیبه
    val bronze: Color = Color(0xFF8A5716),      // پایان گرادیان شنگرفی→طلایی کارت «ادامهٔ خواندن»
    val shadow: Color = Color(0xFF3A2A10),      // رنگ سایه‌ی نرم کارت‌ها
    // ── کاشی‌های تخت نئوپرشین (زمینه / ستاره‌ی تیره‌تر زیر رقم / رقم) ──
    val tileLapis: Color = Color(0xFF3346B8),
    val tileLapisDeep: Color = Color(0xFF26339A),
    val tileVermilion: Color = Color(0xFFF08A72),
    val tileVermilionDeep: Color = Color(0xFFB83B26),
    val tileTurquoise: Color = Color(0xFF3CC6C0),
    val tileTurquoiseDeep: Color = Color(0xFF0B7373),
    val tileCream: Color = Color(0xFFFFF1D6),
    val onTile: Color = Color(0xFFFFFFFF),
    /** زمینه‌ی بسیار کم‌رنگ آیه‌ی در حال پخش (متن روی آن همان کنتراست کاغذ را دارد). */
    val playingWash: Color = Color(0x24B0904F),
)

val LightTafsirColors = TafsirColors(
    // کاشی مسجد (۲۰۲۶-۱۲-۱۵): کاغذ گرم، جوهر تقریباً سیاه؛ لاجوردی، فیروزه‌ای و طلای زعفرانی برای کاشی و تذهیب.
    paper = Color(0xFFF8F4EA),
    paperRaised = Color(0xFFFDFBF5),
    paperSunken = Color(0xFFEEE7D6),
    ink = Color(0xFF15201F),
    inkSoft = Color(0xFF3F4A49),
    inkFaint = Color(0xFF586362),
    rule = Color(0xFFD6D0BE),
    vermilion = Color(0xFFB0452A),
    vermilionWash = Color(0x1FB0452A),
    isDark = false,
    gold = Color(0xFFE09A2E),
    goldBright = Color(0xFFFBE3A8),
    goldText = Color(0xFF7A4E0C),
    lapis = Color(0xFF0B6E7A),
    lapisDeep = Color(0xFF074E57),
    turquoise = Color(0xFF2BA3A8),
    onLapis = Color(0xFFFBF3DE),
    cartouche = Color(0xFFFDF9EE),
    cartoucheInk = Color(0xFF0A5560),
    bronze = Color(0xFF8A5716),
    shadow = Color(0xFF3A3020),
    tileLapis = Color(0xFF0F7F8C),
    tileLapisDeep = Color(0xFF0A5E68),
    tileVermilion = Color(0xFFE59A3C),
    tileVermilionDeep = Color(0xFFA8661A),
    tileTurquoise = Color(0xFF5CC8D0),
    tileTurquoiseDeep = Color(0xFF16848C),
    tileCream = Color(0xFFFFF7E2),
    onTile = Color(0xFFFFFFFF),
    playingWash = Color(0x2E5CC8D0),
)

/** شب: کاغذ تیره‌ی خنثی، جوهر کرم؛ کاشی‌ها کمی تیره‌تر ولی هنوز رنگی. همه‌ی متن‌ها ≥ ۴٫۵:۱. */
val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF0D1719),
    paperRaised = Color(0xFF142124),
    paperSunken = Color(0xFF1B2B2E),
    ink = Color(0xFFEAE6DA),
    inkSoft = Color(0xFFC1BDB1),
    inkFaint = Color(0xFF9C998E),
    rule = Color(0xFF2C3C3F),
    vermilion = Color(0xFFEDA588),
    vermilionWash = Color(0x2EEDA588),
    isDark = true,
    gold = Color(0xFFD9A04A),
    goldBright = Color(0xFFF6DFA8),
    goldText = Color(0xFFE0BD80),
    lapis = Color(0xFF0A525B),
    lapisDeep = Color(0xFF063A41),
    turquoise = Color(0xFF3FB0B4),
    onLapis = Color(0xFFF4EBD2),
    cartouche = Color(0xFF122023),
    cartoucheInk = Color(0xFFF3E4BE),
    bronze = Color(0xFF8A3A2C),
    shadow = Color(0xFF000000),
    tileLapis = Color(0xFF0F606A),
    tileLapisDeep = Color(0xFF0A464E),
    tileVermilion = Color(0xFFB87E36),
    tileVermilionDeep = Color(0xFF80551F),
    tileTurquoise = Color(0xFF2E9CA3),
    tileTurquoiseDeep = Color(0xFF146A70),
    tileCream = Color(0xFFE5DCC0),
    onTile = Color(0xFFFFFBF2),
    playingWash = Color(0x332E9CA3),
)
