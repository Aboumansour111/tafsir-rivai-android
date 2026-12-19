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
    paper = Color(0xFFF6F1E4),
    paperRaised = Color(0xFFFCF9F0),
    paperSunken = Color(0xFFECE4D0),
    ink = Color(0xFF1A1D19),
    inkSoft = Color(0xFF444A42),
    inkFaint = Color(0xFF5E6258),
    rule = Color(0xFFD8CDB0),
    vermilion = Color(0xFF9C3B23),
    vermilionWash = Color(0x1F9C3B23),
    isDark = false,
    gold = Color(0xFFC9A23A),
    goldBright = Color(0xFFF3E1A0),
    goldText = Color(0xFF6E5410),
    lapis = Color(0xFF0F5A4A),
    lapisDeep = Color(0xFF0A3F34),
    turquoise = Color(0xFF1E8F7A),
    onLapis = Color(0xFFF7EFD8),
    cartouche = Color(0xFFFCF7E8),
    cartoucheInk = Color(0xFF0D4A3D),
    bronze = Color(0xFF8A5716),
    shadow = Color(0xFF3A3020),
    tileLapis = Color(0xFF0E6B57),
    tileLapisDeep = Color(0xFF0A4F40),
    tileVermilion = Color(0xFFD8A23A),
    tileVermilionDeep = Color(0xFF9C6E12),
    tileTurquoise = Color(0xFF49B89A),
    tileTurquoiseDeep = Color(0xFF13715C),
    tileCream = Color(0xFFFFF6DD),
    onTile = Color(0xFFFFFFFF),
    playingWash = Color(0x2E49B89A),
)

/** شب: کاغذ تیره‌ی خنثی، جوهر کرم؛ کاشی‌ها کمی تیره‌تر ولی هنوز رنگی. همه‌ی متن‌ها ≥ ۴٫۵:۱. */
val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF0E1613),
    paperRaised = Color(0xFF15201C),
    paperSunken = Color(0xFF1C2A25),
    ink = Color(0xFFECE6D3),
    inkSoft = Color(0xFFC3BEAC),
    inkFaint = Color(0xFF9E9A8A),
    rule = Color(0xFF2D3B36),
    vermilion = Color(0xFFE6A07E),
    vermilionWash = Color(0x2EE6A07E),
    isDark = true,
    gold = Color(0xFFCDA954),
    goldBright = Color(0xFFF2DFA4),
    goldText = Color(0xFFD8C083),
    lapis = Color(0xFF0E4A3E),
    lapisDeep = Color(0xFF08332B),
    turquoise = Color(0xFF3BAA8F),
    onLapis = Color(0xFFF2E8CB),
    cartouche = Color(0xFF13201C),
    cartoucheInk = Color(0xFFF1E3B6),
    bronze = Color(0xFF8A3A2C),
    shadow = Color(0xFF000000),
    tileLapis = Color(0xFF125A4B),
    tileLapisDeep = Color(0xFF0B4237),
    tileVermilion = Color(0xFFB08A3A),
    tileVermilionDeep = Color(0xFF7E5E1C),
    tileTurquoise = Color(0xFF2E9A80),
    tileTurquoiseDeep = Color(0xFF146652),
    tileCream = Color(0xFFE6DAB8),
    onTile = Color(0xFFFFFBF2),
    playingWash = Color(0x332E9A80),
)
