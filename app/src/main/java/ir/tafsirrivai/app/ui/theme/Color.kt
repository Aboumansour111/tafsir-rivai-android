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
    // کاغذ گرم کتاب چاپی، جوهر تقریباً سیاه، شنگرفی سرفصل‌ها و یک لاجوردی آرام؛ طلایی فقط برای خط و نقش ریز.
    paper = Color(0xFFF8F3E8),
    paperRaised = Color(0xFFFCF9F2),
    paperSunken = Color(0xFFF0E9DA),
    ink = Color(0xFF1F1D1A),
    inkSoft = Color(0xFF4A453D),
    inkFaint = Color(0xFF68625A),
    rule = Color(0xFFE0D5BF),
    vermilion = Color(0xFFA53A23),
    vermilionWash = Color(0x1AA53A23),
    isDark = false,
    gold = Color(0xFFB0904F),
    goldBright = Color(0xFFF6EEDB),
    goldText = Color(0xFF75591F),
    lapis = Color(0xFF253B60),
    lapisDeep = Color(0xFF1C2D4A),
    turquoise = Color(0xFF3F7A76),
    onLapis = Color(0xFFF6EEDB),
    cartouche = Color(0xFFFCF9F2),
    cartoucheInk = Color(0xFF253B60),
    bronze = Color(0xFF8A5716),
    shadow = Color(0xFF3A3020),
    tileLapis = Color(0xFF2B4268),
    tileLapisDeep = Color(0xFF1F3152),
    tileVermilion = Color(0xFFC9846F),
    tileVermilionDeep = Color(0xFFA53A23),
    tileTurquoise = Color(0xFF5E938E),
    tileTurquoiseDeep = Color(0xFF2F6763),
    tileCream = Color(0xFFF6EEDB),
    onTile = Color(0xFFFFFCF5),
)

/** شب: کاغذ تیره‌ی خنثی (نه آبی پررنگ)، جوهر کرم؛ همه‌ی متن‌ها ≥ ۴٫۵:۱. */
val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF16181D),
    paperRaised = Color(0xFF1D2026),
    paperSunken = Color(0xFF24282F),
    ink = Color(0xFFEAE4D6),
    inkSoft = Color(0xFFC4BDAF),
    inkFaint = Color(0xFF9E978A),
    rule = Color(0xFF31353D),
    vermilion = Color(0xFFE3957F),
    vermilionWash = Color(0x2EE3957F),
    isDark = true,
    gold = Color(0xFF9C8658),
    goldBright = Color(0xFFEFE7D5),
    goldText = Color(0xFFCDB57E),
    lapis = Color(0xFF2C3954),
    lapisDeep = Color(0xFF212B42),
    turquoise = Color(0xFF4F8A85),
    onLapis = Color(0xFFEFE7D5),
    cartouche = Color(0xFF1D2026),
    cartoucheInk = Color(0xFFEFE7D5),
    bronze = Color(0xFF8A3A2C),
    shadow = Color(0xFF000000),
    tileLapis = Color(0xFF34466E),
    tileLapisDeep = Color(0xFF26355A),
    tileVermilion = Color(0xFF9C5A4A),
    tileVermilionDeep = Color(0xFF7E3B2D),
    tileTurquoise = Color(0xFF4F8A85),
    tileTurquoiseDeep = Color(0xFF2E5F5B),
    tileCream = Color(0xFFD9CCAE),
    onTile = Color(0xFFF3E9D6),
    playingWash = Color(0x2ACDB57E),
)
