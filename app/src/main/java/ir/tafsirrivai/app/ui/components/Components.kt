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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
 * شماره آیه: گل هشت‌پر مویی (ستاره‌ی خاتم) با رقم فارسی؛ بدون تذهیب.
 * آیه‌ی دارای روایت: خط شنگرفی و زمینه‌ی بسیار کم‌رنگ شنگرفی (نشانگر «اینجا نگه دار»)؛
 * آیه‌ی بدون روایت: خط و رقم جوهری کم‌رنگ.
 */
@Composable
fun AyahNumberMarker(number: Int, hasNarrations: Boolean, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val line = if (hasNarrations) c.vermilion else c.inkFaint
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Hairline.toPx() * 1.15f
            val r = minOf(size.width, size.height) / 2 - stroke
            val cx = size.width / 2
            val cy = size.height / 2
            val star = khatamPath(cx, cy, r)
            if (hasNarrations) drawPath(star, c.vermilionWash)
            drawPath(star, line, style = Stroke(stroke))
            drawCircle(line.copy(alpha = 0.45f), radius = r * 0.66f, center = Offset(cx, cy), style = Stroke(stroke * 0.7f))
        }
        Text(
            number.toFaDigits(),
            style = TafsirTheme.type.ayahNumber.let { if (number >= 100) it.copy(fontSize = 9.5.sp) else it },
            color = if (hasNarrations) c.vermilion else c.inkSoft,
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
            val side = if (a.number >= 100) 31.sp else 28.sp
            inline[id] = InlineTextContent(
                Placeholder(width = side, height = side, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter),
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
 * کارت روایت به سبک «حاشیه‌نویسی»: شماره‌ی روایت در یک دایره‌ی مویی شنگرفی در حاشیه‌ی شروع (راست)
 * و یک رشته‌ی مویی که تا پایان روایت پایین می‌آید؛ نام منبع اولیه شنگرفی، سند کوچک‌تر و کم‌رنگ،
 * متن حدیث پررنگ. بدون زمینه و سایه. اگر [index] خالی باشد، فقط رشته‌ی شنگرفی کشیده می‌شود.
 */
@Composable
fun NarrationCard(
    source: String?,
    marker: String?,
    isnad: String,
    matn: String,
    modifier: Modifier = Modifier,
    index: Int? = null,
) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val gutter = 30.dp
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val s = Hairline.toPx()
                val g = gutter.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - g / 2 else g / 2
                val top = if (index != null) g + 4.dp.toPx() else 0f
                if (index == null) {
                    drawLine(c.vermilion, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
                } else if (size.height > top) {
                    drawLine(
                        Brush.verticalGradient(listOf(c.rule, c.rule, Color.Transparent), startY = top, endY = size.height),
                        Offset(x, top), Offset(x, size.height), strokeWidth = s,
                    )
                }
            },
    ) {
        if (index != null) {
            Box(Modifier.size(gutter), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(24.dp)) {
                    val s = Hairline.toPx()
                    drawCircle(c.vermilion, radius = size.minDimension / 2 - s, style = Stroke(s))
                }
                Text(index.toFaDigits(), style = t.ayahNumber, color = c.vermilion, maxLines = 1, softWrap = false)
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = gutter + 12.dp, top = 2.dp, bottom = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!source.isNullOrBlank() || !marker.isNullOrBlank()) {
                Row(
                    Modifier.height(26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!source.isNullOrBlank()) {
                        Text(source, style = t.narrationSource, color = c.vermilion, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    }
                    if (!marker.isNullOrBlank() && marker != "-") Text(marker.toFaDigits(), style = t.narrationMarker, color = c.inkFaint, maxLines = 1)
                }
            }
            if (isnad.isNotBlank()) Text(isnad, style = t.isnad, color = c.inkSoft)
            if (matn.isNotBlank()) Text(matn, style = t.matn, color = c.ink)
        }
    }
}

/** ارقام فارسی با جداکننده‌ی هزارگان «٬». */
fun Int.toFaGrouped(): String = "%,d".format(java.util.Locale.US, this).replace(',', '٬').toFaDigits()

/** شماره‌ی سوره در فهرست: ستاره‌ی خاتم مویی کم‌رنگ با رقم شنگرفی. */
@Composable
fun SurahNumberBadge(number: Int, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    Box(modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = Hairline.toPx()
            val r = size.minDimension / 2 - s
            drawPath(khatamPath(size.width / 2, size.height / 2, r), c.inkFaint.copy(alpha = 0.6f), style = Stroke(s))
        }
        Text(
            number.toFaDigits(),
            style = TafsirTheme.type.narrationMarker.copy(fontWeight = FontWeight.Medium),
            color = c.vermilion,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * سرلوح مینیمال سوره: نوار گره‌چینی مویی، نام سوره بزرگ و شنگرفی، خط توضیح با نماد مکی/مدنی،
 * و جداکننده‌ی ستاره. بدون قاب و تذهیب.
 */
@Composable
fun Sarlowh(
    nameAr: String,
    number: Int,
    nameFa: String,
    meccan: Boolean,
    ayahCount: Int,
    juz: Int,
    modifier: Modifier = Modifier,
) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        GirihBand(Modifier.padding(horizontal = 4.dp), height = 26.dp)
        Text(
            nameAr,
            style = t.surahTitle,
            color = c.vermilion,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        )
        Text(
            "سوره‌ی ${number.toFaDigits()} · $nameFa",
            style = t.surahMeta,
            color = c.inkSoft,
            textAlign = TextAlign.Center,
        )
        Row(
            Modifier.padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RevelationGlyph(meccan, color = c.vermilion)
            Text(if (meccan) "مکی" else "مدنی", style = t.sectionLabel, color = c.inkSoft)
            Text("·", style = t.sectionLabel, color = c.inkFaint)
            Text("${ayahCount.toFaDigits()} آیه", style = t.sectionLabel, color = c.inkSoft)
            Text("·", style = t.sectionLabel, color = c.inkFaint)
            Text("جزء ${juz.toFaDigits()}", style = t.sectionLabel, color = c.inkSoft)
        }
        StarRule(Modifier.padding(top = 18.dp))
    }
}
