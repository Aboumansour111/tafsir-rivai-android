package ir.tafsirrivai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.ui.theme.TafsirTheme

/** ارقام فارسی (۰–۹). */
fun Int.toFaDigits(): String = toString().toFaDigits()

fun String.toFaDigits(): String = buildString(length) {
    for (c in this@toFaDigits) append(if (c in '0'..'9') '۰' + (c - '0') else c)
}

/** خط افقی نازک (حداقل یک پیکسل). جای قاب و سایه. */
@Composable
fun ThinRule(modifier: Modifier = Modifier) {
    val color = TafsirTheme.colors.rule
    val px = with(LocalDensity.current) { 1f.toDp() }
    val thickness = max(px, 0.5.dp)
    Canvas(modifier.fillMaxWidth().height(thickness)) {
        drawLine(color, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = size.height)
    }
}

/** نقطه‌ی کوچک شنگرفی: «این آیه/سوره روایت دارد». */
@Composable
fun NarrationDot(modifier: Modifier = Modifier, size: Dp = 5.dp) {
    val color = TafsirTheme.colors.vermilion
    Canvas(modifier.size(size)) { drawCircle(color) }
}

/**
 * شماره آیه: دایره‌ی نازک شنگرفی با رقم فارسی، بدون گل و تذهیب.
 * اگر [hasNarrations] باشد، یک نقطه‌ی کوچک شنگرفی بالای دایره نشان می‌دهد که آیه روایت دارد.
 */
@Composable
fun AyahNumberMarker(number: Int, hasNarrations: Boolean, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 1.dp.toPx()
            val dot = if (hasNarrations) 2.2.dp.toPx() else 0f
            // دایره کمی پایین‌تر تا جای نقطه بالای آن بماند.
            val r = (minOf(size.width, size.height) - stroke) / 2 - dot
            val center = Offset(size.width / 2, size.height / 2 + dot)
            drawCircle(c.vermilion, radius = r, center = center, style = Stroke(stroke))
            if (hasNarrations) drawCircle(c.vermilion, radius = dot, center = Offset(center.x, center.y - r - dot * 0.6f))
        }
        Text(
            number.toFaDigits(),
            style = TafsirTheme.type.ayahNumber,
            color = c.vermilion,
            modifier = Modifier.padding(top = if (hasNarrations) 4.dp else 0.dp),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** یک آیه برای نمایش پیوسته. */
data class AyahLine(val number: Int, val text: String, val hasNarrations: Boolean)

/**
 * متن پیوسته‌ی چند آیه (مثل مصحف) با شماره‌ی هر آیه به‌صورت inline در انتهای آن.
 * خروجی را به `Text(text, inlineContent = …)` بدهید.
 */
fun ayahParagraph(ayahs: List<AyahLine>): Pair<AnnotatedString, Map<String, InlineTextContent>> {
    val inline = HashMap<String, InlineTextContent>()
    val text = buildAnnotatedString {
        ayahs.forEachIndexed { i, a ->
            if (i > 0) append(' ')
            append(a.text)
            append('\u00A0')
            val id = "ayah-${a.number}"
            appendInlineContent(id, "(${a.number})")
            val digits = a.number.toString().length
            inline[id] = InlineTextContent(
                Placeholder(width = (16 + 6 * digits).sp, height = 26.sp, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter),
            ) { AyahNumberMarker(a.number, a.hasNarrations, Modifier.fillMaxSize()) }
        }
    }
    return text to inline
}

/** سرفصل سوره: نام خیلی بزرگ و ساده به شنگرفی، یک خط توضیح، و یک خط نازک. بدون کادر. */
@Composable
fun SurahHeader(name: String, meta: String, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    Column(modifier.fillMaxWidth()) {
        Text(name, style = TafsirTheme.type.surahTitle, color = c.vermilion)
        Text(meta, style = TafsirTheme.type.surahMeta, color = c.inkSoft)
        ThinRule(Modifier.padding(top = 16.dp))
    }
}

/** برچسب کوچک بخش (مثلاً «البرهان · ۱۲ روایت»). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = TafsirTheme.type.sectionLabel, color = TafsirTheme.colors.inkFaint, modifier = modifier)
}

/**
 * کارت روایت: بدون زمینه و سایه، فقط حاشیه‌ی شنگرفی سمت راست (سمت شروع در RTL).
 * سند کم‌رنگ‌تر و کوچک‌تر، متن حدیث پررنگ‌تر. اگر سند جدا نشده باشد، [isnad] خالی است.
 */
@Composable
fun NarrationCard(
    source: String?,
    marker: String?,
    isnad: String,
    matn: String,
    modifier: Modifier = Modifier,
) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    Column(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val w = 2.dp.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w / 2 else w / 2
                drawLine(c.vermilion, Offset(x, 0f), Offset(x, size.height), strokeWidth = w)
            }
            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!source.isNullOrBlank() || !marker.isNullOrBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!source.isNullOrBlank()) Text(source, style = t.narrationSource, color = c.vermilion)
                if (!marker.isNullOrBlank() && marker != "-") Text(marker.toFaDigits(), style = t.narrationMarker, color = c.inkFaint)
            }
        }
        if (isnad.isNotBlank()) Text(isnad, style = t.isnad, color = c.inkSoft)
        if (matn.isNotBlank()) Text(matn, style = t.matn, color = c.ink)
    }
}
