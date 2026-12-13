package ir.tafsirrivai.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * رنگ‌های «نسخهٔ خطی مدرن»: کاغذ گرم و مات، جوهر آبی‌مشکی، و فقط یک رنگ تأکیدی شنگرفی.
 * بدون سبز و طلایی. سایه و رنگ‌آمیزی ارتفاع (tonal elevation) خاموش است؛ فقط خط و فاصله.
 */
@Immutable
data class TafsirColors(
    val paper: Color,        // پس‌زمینه اصلی
    val paperRaised: Color,  // برگه‌ای که روی کتاب می‌آید (bottom sheet، دیالوگ)
    val paperSunken: Color,  // زمینه‌ی چیپ و بخش‌های فرورفته
    val ink: Color,          // متن اصلی (آیه، متن حدیث)
    val inkSoft: Color,      // سلسله سند، توضیحات
    val inkFaint: Color,     // شماره‌ها و برچسب‌های کم‌اهمیت
    val rule: Color,         // خط‌های نازک
    val vermilion: Color,    // شنگرفی: سرفصل، شماره آیه، حاشیه کارت روایت
    val vermilionWash: Color,// شنگرفی بسیار کم‌رنگ برای حالت انتخاب/فشردن
    val isDark: Boolean,
)

val LightTafsirColors = TafsirColors(
    paper = Color(0xFFF3ECDD),
    paperRaised = Color(0xFFF8F3E8),
    paperSunken = Color(0xFFEAE1CD),
    ink = Color(0xFF1C2433),
    inkSoft = Color(0xFF4F5767),
    inkFaint = Color(0xFF676B7A), // کنتراست ≥۴٫۵ روی کاغذ
    rule = Color(0xFFD6CAB1),
    vermilion = Color(0xFFB4331F),
    vermilionWash = Color(0x1FB4331F),
    isDark = false,
)

val DarkTafsirColors = TafsirColors(
    paper = Color(0xFF1B1A18),
    paperRaised = Color(0xFF24221F),
    paperSunken = Color(0xFF2C2A26),
    ink = Color(0xFFE8DFCB),
    inkSoft = Color(0xFFBDB4A1),
    inkFaint = Color(0xFF9A9384), // کنتراست ≥۵ روی کاغذ زغالی
    rule = Color(0xFF3B3833),
    vermilion = Color(0xFFE2735A),
    vermilionWash = Color(0x29E2735A),
    isDark = true,
)
