package ir.tafsirrivai.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.QuranDb
import ir.tafsirrivai.app.ui.components.ThinRule
import ir.tafsirrivai.app.ui.components.toFaDigits
import ir.tafsirrivai.app.ui.theme.TafsirTheme
import kotlin.math.sqrt

/**
 * فهرست سوره‌ها مثل فهرست مطالب یک کتاب: خط‌های نازک، شماره، نام عربی و فارسی،
 * تعداد آیات، مکی/مدنی و یک نوار کوچک که تعداد روایات سوره را نشان می‌دهد.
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
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val ld = LocalLayoutDirection.current
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().background(c.paper),
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(ld) + 24.dp,
            end = insets.calculateEndPadding(ld) + 24.dp,
            top = insets.calculateTopPadding() + 40.dp,
            bottom = insets.calculateBottomPadding() + 32.dp,
        ),
    ) {
        item(key = "title") {
            Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Text("فهرست", style = TafsirTheme.type.surahTitle.copy(fontSize = 44.sp, lineHeight = 64.sp), color = c.vermilion)
                Text(
                    "قرآن کریم · با روایات البرهان و تفسیر قمی",
                    style = TafsirTheme.type.surahMeta,
                    color = c.inkSoft,
                )
            }
            ThinRule()
        }
        items(surahs, key = { it.id }) { s ->
            SurahRow(s, barFraction = sqrt(s.narrationCount.toFloat()) / maxRoot, onClick = { onOpen(s) })
            ThinRule()
        }
    }
}

@Composable
private fun SurahRow(s: QuranDb.SurahInfo, barFraction: Float, onClick: () -> Unit) {
    val c = TafsirTheme.colors
    val rev = if (s.meccan) "مکی" else "مدنی"
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            s.id.toFaDigits(),
            style = TafsirTheme.type.narrationMarker,
            color = c.vermilion,
            textAlign = TextAlign.Start,
            modifier = Modifier.width(36.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                s.nameAr,
                style = TafsirTheme.type.matn.copy(fontSize = 21.sp, lineHeight = 34.sp),
                color = c.ink,
            )
            Text(
                "${s.nameFa} · $rev · ${s.ayahCount.toFaDigits()} آیه",
                style = MaterialTheme.typography.bodySmall,
                color = c.inkSoft,
            )
        }
        NarrationBar(s.narrationCount, barFraction)
    }
}

/** نوار نازک شنگرفی روی خط کم‌رنگ + عدد روایات. */
@Composable
private fun NarrationBar(count: Int, fraction: Float) {
    val c = TafsirTheme.colors
    Column(
        Modifier
            .width(72.dp)
            .semantics { contentDescription = "${count.toFaDigits()} روایت" },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(count.toFaDigits(), style = TafsirTheme.type.narrationMarker, color = c.inkFaint)
        Canvas(Modifier.fillMaxWidth().height(3.dp)) {
            val y = size.height / 2
            val rtl = layoutDirection == LayoutDirection.Rtl
            // خط پایه از کل عرض؛ پُرشدگی از سمت شروع (راست در RTL).
            drawLine(c.rule, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            val w = size.width * fraction.coerceIn(0f, 1f)
            if (w > 0f) {
                val (x0, x1) = if (rtl) size.width - w to size.width else 0f to w
                drawLine(c.vermilion, Offset(x0, y), Offset(x1, y), strokeWidth = size.height)
            }
        }
    }
}
