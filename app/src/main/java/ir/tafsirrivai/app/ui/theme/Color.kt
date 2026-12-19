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
    paper = Color(0xFFF5F1EC),
    paperRaised = Color(0xFFFBF9F6),
    paperSunken = Color(0xFFEAE4DC),
    ink = Color(0xFF1C1A22),
    inkSoft = Color(0xFF47434F),
    inkFaint = Color(0xFF625D69),
    rule = Color(0xFFD9D0C4),
    vermilion = Color(0xFF9A2F46),
    vermilionWash = Color(0x1F9A2F46),
    isDark = false,
    gold = Color(0xFFC9A86A),
    goldBright = Color(0xFFF1E2BC),
    goldText = Color(0xFF6F5426),
    lapis = Color(0xFF23264F),
    lapisDeep = Color(0xFF171936),
    turquoise = Color(0xFF4A4E8C),
    onLapis = Color(0xFFF4ECDB),
    cartouche = Color(0xFFFBF8F1),
    cartoucheInk = Color(0xFF23264F),
    bronze = Color(0xFF8A5716),
    shadow = Color(0xFF3A3020),
    tileLapis = Color(0xFF2E3270),
    tileLapisDeep = Color(0xFF21245A),
    tileVermilion = Color(0xFFB5485E),
    tileVermilionDeep = Color(0xFF7E2A3E),
    tileTurquoise = Color(0xFFC9A86A),
    tileTurquoiseDeep = Color(0xFF8A6A2E),
    tileCream = Color(0xFFFBF1DE),
    onTile = Color(0xFFFFFFFF),
    playingWash = Color(0x2EC9A86A),
)

/** شب: کاغذ تیره‌ی خنثی، جوهر کرم؛ کاشی‌ها کمی تیره‌تر ولی هنوز رنگی. همه‌ی متن‌ها ≥ ۴٫۵:۱. */
val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF111219),
    paperRaised = Color(0xFF181A24),
    paperSunken = Color(0xFF20222F),
    ink = Color(0xFFECE7DE),
    inkSoft = Color(0xFFC4BFB5),
    inkFaint = Color(0xFF9E9A92),
    rule = Color(0xFF30323F),
    vermilion = Color(0xFFE58A9C),
    vermilionWash = Color(0x2EE58A9C),
    isDark = true,
    gold = Color(0xFFCDB07A),
    goldBright = Color(0xFFF2E4C0),
    goldText = Color(0xFFDCC290),
    lapis = Color(0xFF1E2045),
    lapisDeep = Color(0xFF13142E),
    turquoise = Color(0xFF5A5FA0),
    onLapis = Color(0xFFF2EAD8),
    cartouche = Color(0xFF171926),
    cartoucheInk = Color(0xFFF1E4C2),
    bronze = Color(0xFF8A3A2C),
    shadow = Color(0xFF000000),
    tileLapis = Color(0xFF262A5E),
    tileLapisDeep = Color(0xFF1B1E48),
    tileVermilion = Color(0xFF94405A),
    tileVermilionDeep = Color(0xFF6A2A3E),
    tileTurquoise = Color(0xFFA88E5C),
    tileTurquoiseDeep = Color(0xFF74603A),
    tileCream = Color(0xFFE2D8C2),
    onTile = Color(0xFFFFFBF2),
    playingWash = Color(0x33A88E5C),
)
