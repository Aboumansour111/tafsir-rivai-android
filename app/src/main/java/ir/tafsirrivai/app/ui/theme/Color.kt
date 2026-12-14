package ir.tafsirrivai.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * رنگ‌های طراحی ترکیبی «تذهیب + اپ لوکس مدرن» (قانون طراحی جدید، ۲۰۲۶-۱۲-۱۴):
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
)

val LightTafsirColors = TafsirColors(
    paper = Color(0xFFF4EEE1),
    paperRaised = Color(0xFFFBF7EE),
    paperSunken = Color(0xFFECE3D0),
    ink = Color(0xFF18213A),
    inkSoft = Color(0xFF4A5068),
    inkFaint = Color(0xFF646878),
    rule = Color(0xFFDCCFB4),
    vermilion = Color(0xFFAE3620),
    vermilionWash = Color(0x1FAE3620),
    isDark = false,
)

val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF0C1327),
    paperRaised = Color(0xFF141D37),
    paperSunken = Color(0xFF1A2544),
    ink = Color(0xFFEEE6D2),
    inkSoft = Color(0xFFC3BAA4),
    inkFaint = Color(0xFF9D978A),
    rule = Color(0xFF2B3658),
    vermilion = Color(0xFFE8806A),
    vermilionWash = Color(0x2EE8806A),
    isDark = true,
    gold = Color(0xFFCFAE5E),
    goldBright = Color(0xFFE9CB7E),
    goldText = Color(0xFFDDBB6A),
    lapis = Color(0xFF223F86),
    lapisDeep = Color(0xFF070D1E),
    turquoise = Color(0xFF145E68),
    onLapis = Color(0xFFF3E6C4),
    cartouche = Color(0xFF0E1834),
    cartoucheInk = Color(0xFFE9CB7E),
    bronze = Color(0xFF7A4C12),
    shadow = Color(0xFF000000),
)
