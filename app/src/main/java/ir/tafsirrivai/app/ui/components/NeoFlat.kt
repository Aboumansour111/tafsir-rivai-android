package ir.tafsirrivai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.tafsirrivai.app.ui.theme.TafsirColors
import ir.tafsirrivai.app.ui.theme.TafsirTheme

/*
 * «نئوپرشین مدرن فلت» (قانون طراحی از ۲۰۲۶-۱۲-۱۴، جایگزین تذهیب):
 * شکل‌های گره‌ی ساده‌شده و تخت (ستاره‌ی هشت‌پر، لوزی، نیم‌دایره، مثلث) در بلوک‌های رنگی
 * فیروزه‌ای، لاجوردی و شنگرفی ملایم، الهام از کاشی اصفهان. بدون گرادیان، بدون خط طلایی، بدون بیت‌مپ.
 * Illumination.kt (تذهیب قدیم) دست‌نخورده مانده و دیگر استفاده نمی‌شود.
 */

/** یک رنگ‌بندی کاشی: زمینه، ستاره‌ی تیره‌تر زیر رقم، رنگ رقم (کنتراست ≥ ۴٫۵ روی [deep]). */
data class TileTone(val bg: Color, val deep: Color, val on: Color)

/** رنگ کاشی بر اساس شماره (چرخه‌ی لاجوردی، شنگرفی، فیروزه‌ای). */
fun TafsirColors.tileTone(index: Int): TileTone = when (Math.floorMod(index - 1, 3)) {
    0 -> TileTone(tileLapis, tileLapisDeep, onTile)
    1 -> TileTone(tileVermilion, tileVermilionDeep, onTile)
    else -> TileTone(tileTurquoise, tileTurquoiseDeep, onTile)
}

/** ستاره‌ی هشت‌پر تخت (خاتم ساده). */
fun octagramPath(cx: Float, cy: Float, r: Float, inner: Float = 0.78f, path: Path = Path()): Path =
    starPath(cx, cy, r, r * inner, 8, path)

/**
 * جایگزین تخت شمسه: ستاره‌ی هشت‌پر فیروزه‌ای کم‌رنگ با مرکز کرم برای رقم.
 * [accent] (مثلاً شنگرفی، برای «روایت دارد»): ستاره با همان رنگ و نقطه‌ی کوچک بالای آن.
 * امضا مثل drawShamseh تا جایگزینی ساده باشد؛ [petals] نادیده گرفته می‌شود.
 */
@Suppress("UNUSED_PARAMETER")
fun DrawScope.drawFlatStar(center: Offset, r: Float, c: TafsirColors, accent: Color?, petals: Int = 8) {
    val tone = accent ?: c.gold
    drawPath(octagramPath(center.x, center.y, r * 0.96f, 0.8f), tone.copy(alpha = if (accent != null) 0.9f else 0.85f))
    drawCircle(c.paperRaised, radius = r * 0.6f, center = center)
    if (accent != null) {
        drawCircle(accent, radius = r * 0.1f, center = Offset(center.x, center.y - r * 1.08f))
    }
}

/**
 * نشانگر شماره‌ی آیه (آرام، برای صفحه‌ی خواندن): ستاره‌ی هشت‌پر خطی نازک روی زمینه‌ی کرم.
 * دارای روایت: خط و زمینه‌ی شنگرفی کم‌رنگ و نقطه‌ی کوچک بالای آن.
 */
fun DrawScope.drawFlatAyahMarker(center: Offset, r: Float, c: TafsirColors, hasNarrations: Boolean) {
    val line = if (hasNarrations) c.vermilion else c.goldText
    val star = octagramPath(center.x, center.y, r * 0.94f, 0.8f)
    drawPath(star, if (hasNarrations) c.vermilionWash else c.paperSunken)
    drawPath(star, line.copy(alpha = 0.85f), style = Stroke((r * 0.075f).coerceAtLeast(1f)))
    if (hasNarrations) drawCircle(c.vermilion, radius = r * 0.1f, center = Offset(center.x, center.y - r * 1.1f))
}

/**
 * نوار کاشی‌های گره‌ی تخت: شبکه‌ی خانه‌های مربعی [cell]، هر خانه یکی از شش نقش ساده.
 * [phase] ۰..۱: چرخش آرام ستاره‌های وسط (انیمیشن ظریف). رنگ‌ها از پالت (شب کم‌اشباع‌تر).
 */
fun DrawScope.drawGirihTiles(c: TafsirColors, cell: Float, phase: Float = 0f, area: Rect = Rect(Offset.Zero, size)) {
    val cols = kotlin.math.ceil(area.width / cell).toInt().coerceAtLeast(1)
    val rows = kotlin.math.ceil(area.height / cell).toInt().coerceAtLeast(1)
    // ستون‌ها از وسط چیده می‌شوند تا نقش متقارن باشد.
    val x0 = area.left + (area.width - cols * cell) / 2f
    val p = Path()
    clipRect(area.left, area.top, area.right, area.bottom) {
        for (row in 0 until rows) for (col in 0 until cols) {
            val l = x0 + col * cell
            val t = area.top + row * cell
            val cx = l + cell / 2
            val cy = t + cell / 2
            when (Math.floorMod(col * 2 + row * 3 + cols / 2, 6)) {
                0 -> { // فیروزه‌ای با ستاره‌ی شنگرفی چرخان
                    drawRect(c.tileTurquoise, Offset(l, t), Size(cell, cell))
                    rotate(phase * 45f, Offset(cx, cy)) { drawPath(octagramPath(cx, cy, cell * 0.36f, 0.74f, p), c.tileVermilion) }
                    drawCircle(c.tileCream, radius = cell * 0.08f, center = Offset(cx, cy))
                }
                1 -> { // کرم با مثلث لاجوردی و ربع‌دایره‌ی فیروزه‌ای
                    drawRect(c.tileCream, Offset(l, t), Size(cell, cell))
                    p.reset(); p.moveTo(l, t + cell); p.lineTo(l + cell, t + cell); p.lineTo(l, t); p.close()
                    drawPath(p, c.tileLapis)
                    drawArc(c.tileTurquoise, 90f, 90f, true, Offset(l + cell * 0.5f, t - cell * 0.5f), Size(cell, cell))
                }
                2 -> { // لاجوردی با لوزی کرم و ستاره‌ی کوچک فیروزه‌ای
                    drawRect(c.tileLapis, Offset(l, t), Size(cell, cell))
                    p.reset(); p.moveTo(cx, t + cell * 0.1f); p.lineTo(l + cell * 0.9f, cy); p.lineTo(cx, t + cell * 0.9f); p.lineTo(l + cell * 0.1f, cy); p.close()
                    drawPath(p, c.tileCream)
                    rotate(-phase * 45f, Offset(cx, cy)) { drawPath(octagramPath(cx, cy, cell * 0.2f, 0.72f, Path()), c.tileTurquoise) }
                }
                3 -> { // فیروزه‌ای با نیم‌دایره‌ی لاجوردی و مثلث کرم
                    drawRect(c.tileTurquoise, Offset(l, t), Size(cell, cell))
                    drawArc(c.tileLapis, 180f, 180f, true, Offset(l + cell * 0.1f, t + cell * 0.5f), Size(cell * 0.8f, cell * 0.8f))
                    p.reset(); p.moveTo(l + cell, t); p.lineTo(l + cell, t + cell * 0.45f); p.lineTo(l + cell * 0.55f, t); p.close()
                    drawPath(p, c.tileCream)
                }
                4 -> { // شنگرفی با ستاره‌ی کرم و مرکز لاجوردی
                    drawRect(c.tileVermilion, Offset(l, t), Size(cell, cell))
                    rotate(phase * 45f, Offset(cx, cy)) { drawPath(octagramPath(cx, cy, cell * 0.36f, 0.74f, p), c.tileCream) }
                    drawCircle(c.tileLapis, radius = cell * 0.12f, center = Offset(cx, cy))
                }
                else -> { // کرم با دو ربع‌دایره‌ی فیروزه‌ای (عدسی) و مربع لاجوردی
                    drawRect(c.tileCream, Offset(l, t), Size(cell, cell))
                    drawArc(c.tileTurquoise, 0f, 90f, true, Offset(l - cell * 0.5f, t - cell * 0.5f), Size(cell, cell))
                    drawArc(c.tileTurquoise, 180f, 90f, true, Offset(l + cell * 0.5f, t + cell * 0.5f), Size(cell, cell))
                    rotate(45f, Offset(cx, cy)) { drawRect(c.tileLapis, Offset(cx - cell * 0.1f, cy - cell * 0.1f), Size(cell * 0.2f, cell * 0.2f)) }
                }
            }
        }
    }
}

/** زمینه‌ی تخت (بدون بافت کاغذ و سایه‌روشن). امضا مثل paperBackground. */
@Suppress("UNUSED_PARAMETER")
fun Modifier.flatBackground(color: Color? = null, vignette: Boolean = false): Modifier = composed {
    background(color ?: TafsirTheme.colors.paper)
}

/** جداکننده‌ی آرام (مثل پایان بخش در کتاب چاپی): دو خط مویی کوتاه و یک ستاره‌ی هشت‌پر خطی ریز طلایی. */
@Composable
fun FlatRule(modifier: Modifier = Modifier, height: Dp = 14.dp) {
    val c = TafsirTheme.colors
    Canvas(modifier.fillMaxWidth().height(height)) {
        val cy = size.height / 2
        val cx = size.width / 2
        val r = 4.5.dp.toPx()
        val s = 1.dp.toPx()
        val gap = r + 7.dp.toPx()
        val len = (size.width * 0.2f).coerceAtMost(72.dp.toPx())
        drawLine(c.rule, Offset(cx - gap - len, cy), Offset(cx - gap, cy), s)
        drawLine(c.rule, Offset(cx + gap, cy), Offset(cx + gap + len, cy), s)
        drawPath(octagramPath(cx, cy, r, 0.72f), c.gold, style = Stroke(s))
        drawCircle(c.vermilion, radius = 1.1.dp.toPx(), center = Offset(cx, cy))
    }
}

/** دستگیره‌ی برگه‌ها: یک خط کوتاه و آرام. */
@Composable
fun FlatHandle(modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    Canvas(modifier.size(width = 40.dp, height = 16.dp)) {
        val y = size.height / 2
        drawLine(c.inkFaint.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), cap = StrokeCap.Round)
    }
}

/**
 * قاب سرلوح آرام، به شیوه‌ی جدول‌کشی مصحف چاپی: دو خط مویی طلایی موازی، و در وسط دو لبه‌ی کناری
 * یک ستاره‌ی هشت‌پر خطی کوچک. بدون رنگ پر و بدون گرادیان.
 */
fun DrawScope.drawCalmFrame(c: TafsirColors) {
    val s = 1.dp.toPx()
    val gap = 4.dp.toPx()
    val w = size.width
    val h = size.height
    drawRect(c.gold, topLeft = Offset(s / 2, s / 2), size = Size(w - s, h - s), style = Stroke(s))
    drawRect(c.gold.copy(alpha = 0.55f), topLeft = Offset(gap, gap), size = Size(w - 2 * gap, h - 2 * gap), style = Stroke(s * 0.8f))
    val r = (h * 0.13f).coerceIn(5.dp.toPx(), 9.dp.toPx())
    for (x in listOf(gap + r * 2.4f, w - gap - r * 2.4f)) {
        drawPath(octagramPath(x, h / 2, r, 0.72f), c.gold, style = Stroke(s))
        drawCircle(c.vermilion, radius = r * 0.22f, center = Offset(x, h / 2))
    }
}
