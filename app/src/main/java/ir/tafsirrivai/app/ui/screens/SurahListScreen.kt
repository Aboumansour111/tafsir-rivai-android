package ir.tafsirrivai.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.tafsirrivai.app.QuranDb
import ir.tafsirrivai.app.QuranMeta
import ir.tafsirrivai.app.ui.components.GirihBand
import ir.tafsirrivai.app.ui.components.Hairline
import ir.tafsirrivai.app.ui.components.RevelationGlyph
import ir.tafsirrivai.app.ui.components.StarRule
import ir.tafsirrivai.app.ui.components.SurahNumberBadge
import ir.tafsirrivai.app.ui.components.ThinRule
import ir.tafsirrivai.app.ui.components.khatamPath
import ir.tafsirrivai.app.ui.components.paperBackground
import ir.tafsirrivai.app.ui.components.toFaDigits
import ir.tafsirrivai.app.ui.components.toFaGrouped
import ir.tafsirrivai.app.ui.theme.TafsirTheme
import kotlin.math.sqrt

/**
 * فهرست سوره‌ها مثل فهرست مطالب یک کتاب خطی: سرصفحه با عنوان اپ و نوار گره‌چینی،
 * آمار کوتاه، و ردیف‌ها با شماره در ستاره‌ی خاتم، نام عربی، «فارسی · مکی/مدنی · آیه · جزء»
 * و نوار روایات. با اسکرول، نوار بالای کوچک با عنوان اپ ظاهر می‌شود.
 */
@Composable
fun SurahListScreen(
    surahs: List<QuranDb.SurahInfo>,
    listState: LazyListState,
    onOpen: (QuranDb.SurahInfo) -> Unit,
) {
    val c = TafsirTheme.colors
    // ریشه‌ی دوم تا سوره‌های کوتاه هم نوار دیدنی داشته باشند و بقره همه‌چیز را نبلعد.
    val maxRoot = sqrt((surahs.maxOfOrNull { it.narrationCount } ?: 1).coerceAtLeast(1).toFloat())
    val totalAyahs = remember(surahs) { surahs.sumOf { it.ayahCount } }
    val totalNarrations = remember(surahs) { surahs.sumOf { it.narrationCount } }
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val ld = LocalLayoutDirection.current
    // نوار کوچک بالا وقتی عنوان سرصفحه از دید خارج شد (نه فقط بعد از کل سرصفحه).
    val threshold = with(LocalDensity.current) { 210.dp.roundToPx() }
    val showBar by remember(threshold) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > threshold }
    }

    Box(Modifier.fillMaxSize().paperBackground()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = insets.calculateStartPadding(ld) + 20.dp,
                end = insets.calculateEndPadding(ld) + 20.dp,
                top = insets.calculateTopPadding() + 28.dp,
                bottom = insets.calculateBottomPadding() + 32.dp,
            ),
        ) {
            item(key = "hero") {
                Hero(surahs.size, totalAyahs, totalNarrations)
            }
            itemsIndexed(surahs, key = { _, s -> s.id }) { i, s ->
                SurahRow(s, barFraction = sqrt(s.narrationCount.toFloat()) / maxRoot, onClick = { onOpen(s) })
                if (i < surahs.lastIndex) ThinRule(Modifier.padding(start = 54.dp))
            }
            item(key = "colophon") {
                StarRule(Modifier.padding(top = 28.dp))
            }
        }
        // محافظ نوار وضعیت: محتوا زیر ساعت و آیکون‌ها دیده نشود.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(insets.calculateTopPadding())
                .paperBackground(vignette = false),
        )
        AnimatedVisibility(
            visible = showBar,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Column(Modifier.fillMaxWidth().paperBackground(vignette = false)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = insets.calculateTopPadding())
                        .height(48.dp)
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Canvas(Modifier.width(12.dp).height(12.dp)) {
                        drawPath(
                            khatamPath(size.width / 2, size.height / 2, size.minDimension / 2 - 1f),
                            c.vermilion,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(Hairline.toPx() * 1.2f),
                        )
                    }
                    Text("تفسیر روایی", style = TafsirTheme.type.barTitle, color = c.vermilion)
                    Box(Modifier.weight(1f))
                    Text("فهرست سوره‌ها", style = TafsirTheme.type.sectionLabel, color = c.inkFaint)
                }
                ThinRule()
            }
        }
    }
}

@Composable
private fun Hero(surahCount: Int, ayahCount: Int, narrationCount: Int) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GirihBand(height = 22.dp)
        Text(
            "تفسیر روایی",
            style = t.display,
            color = c.vermilion,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 22.dp),
        )
        Text(
            "قرآن کریم با روایات اهل‌بیت علیهم‌السلام",
            style = t.surahMeta,
            color = c.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            "از تفسیر البرهان و تفسیر قمی",
            style = t.sectionLabel,
            color = c.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 22.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Stat(surahCount.toFaGrouped(), "سوره")
            StatDivider()
            Stat(ayahCount.toFaGrouped(), "آیه")
            StatDivider()
            Stat(narrationCount.toFaGrouped(), "روایت")
        }
        StarRule(Modifier.padding(top = 20.dp))
        Text(
            "فهرست سوره‌ها",
            style = t.sectionLabel,
            color = c.vermilion,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}

@Composable
private fun Stat(value: String, label: String) {
    val c = TafsirTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = TafsirTheme.type.statNumber, color = c.ink)
        Text(label, style = TafsirTheme.type.sectionLabel, color = c.inkFaint)
    }
}

@Composable
private fun StatDivider() {
    val c = TafsirTheme.colors
    Canvas(Modifier.width(Hairline).height(28.dp)) {
        drawLine(c.rule, Offset(0f, 0f), Offset(0f, size.height), Hairline.toPx())
    }
}

@Composable
private fun SurahRow(s: QuranDb.SurahInfo, barFraction: Float, onClick: () -> Unit) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val rev = if (s.meccan) "مکی" else "مدنی"
    val juz = remember(s.id) { QuranMeta.juzOf(s.id) }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.vermilion),
                onClick = onClick,
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SurahNumberBadge(s.id)
        Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(s.nameAr, style = t.barTitle.copy(fontSize = t.barTitle.fontSize * 1.08f), color = c.ink, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(s.nameFa, style = t.sectionLabel, color = c.inkSoft, maxLines = 1)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                RevelationGlyph(s.meccan)
                Text(rev, style = t.sectionLabel, color = c.inkSoft)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                Text("${s.ayahCount.toFaDigits()} آیه", style = t.sectionLabel, color = c.inkSoft, maxLines = 1)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                Text("جزء ${juz.toFaDigits()}", style = t.sectionLabel, color = c.inkFaint, maxLines = 1)
            }
        }
        NarrationBar(s.narrationCount, barFraction)
    }
}

/** عدد روایات + نوار نازک شنگرفی روی خط پایه‌ی مویی. */
@Composable
private fun NarrationBar(count: Int, fraction: Float) {
    val c = TafsirTheme.colors
    Column(
        Modifier
            .width(64.dp)
            .semantics { contentDescription = "${count.toFaDigits()} روایت" },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(count.toFaDigits(), style = TafsirTheme.type.narrationMarker, color = if (count > 0) c.ink else c.inkFaint)
            Text("روایت", style = TafsirTheme.type.sectionLabel.copy(fontSize = TafsirTheme.type.sectionLabel.fontSize * 0.85f), color = c.inkFaint)
        }
        Canvas(Modifier.fillMaxWidth().height(3.dp)) {
            val y = size.height / 2
            val rtl = layoutDirection == LayoutDirection.Rtl
            // خط پایه از کل عرض؛ پُرشدگی از سمت شروع (راست در RTL) به سمت پایان.
            drawLine(c.rule, Offset(0f, y), Offset(size.width, y), strokeWidth = Hairline.toPx())
            val w = size.width * fraction.coerceIn(0f, 1f)
            if (w > 0f) {
                val (x0, x1) = if (rtl) size.width - w to size.width else 0f to w
                drawLine(c.vermilion, Offset(x0, y), Offset(x1, y), strokeWidth = size.height)
            }
        }
    }
}
