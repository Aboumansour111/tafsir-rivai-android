package ir.tafsirrivai.app.ui.screens

import androidx.compose.ui.draw.drawBehind
import ir.tafsirrivai.app.ui.components.FlatRule
import ir.tafsirrivai.app.ui.components.drawGirihTiles
import ir.tafsirrivai.app.ui.components.flatBackground
import ir.tafsirrivai.app.ui.components.octagramPath
import ir.tafsirrivai.app.ui.components.tileTone
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.QuranDb
import ir.tafsirrivai.app.QuranMeta
import ir.tafsirrivai.app.ReadingPrefs
import ir.tafsirrivai.app.SurahSearch
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardActions
import ir.tafsirrivai.app.ui.components.GoldRule
import ir.tafsirrivai.app.ui.components.Hairline
import ir.tafsirrivai.app.ui.components.RevelationGlyph
import ir.tafsirrivai.app.ui.components.SurahNumberBadge
import ir.tafsirrivai.app.ui.components.VirtueBadge
import ir.tafsirrivai.app.ui.components.cartouchePath
import ir.tafsirrivai.app.ui.components.drawEslimi
import ir.tafsirrivai.app.ui.components.drawGerehLattice
import ir.tafsirrivai.app.ui.components.drawShamseh
import ir.tafsirrivai.app.ui.components.gerehLatticePath
import ir.tafsirrivai.app.ui.components.paperBackground
import ir.tafsirrivai.app.ui.components.toFaDigits
import ir.tafsirrivai.app.ui.components.toFaGrouped
import ir.tafsirrivai.app.ui.theme.TafsirTheme
import kotlin.math.sqrt

/**
 * فهرست سوره‌ها: سرلوح بزرگ صفحه‌ی اول (گرادیان لاجوردی→فیروزه‌ای با گره‌چینی متحرک و پارالاکس،
 * کتیبه‌ی عنوان، اسلیمی و آمار)، کارت «ادامهٔ خواندن»، و کارت‌های سوره با شمسه‌ی شماره، نشان
 * «فضایل» و نوار روایات. زدن ← صفحه‌ی خواندن؛ نگه داشتن روی سوره ← برگه‌ی فضیلت سوره.
 */
@Composable
fun SurahListScreen(
    surahs: List<QuranDb.SurahInfo>,
    listState: LazyListState,
    lastRead: ReadingPrefs.LastRead?,
    bottomPadding: Dp,
    onOpen: (QuranDb.SurahInfo, Int) -> Unit,
    onVirtues: (QuranDb.SurahInfo) -> Unit,
    query: String = "",
    onQuery: (String) -> Unit = {},
) {
    val c = TafsirTheme.colors
    val shown = remember(surahs, query) {
        SurahSearch.filter(surahs, query) { SurahSearch.Entry(it.id, it.nameFa, it.nameAr) }
    }
    val filtering = query.isNotBlank()
    val maxRoot = sqrt((surahs.maxOfOrNull { it.narrationCount } ?: 1).coerceAtLeast(1).toFloat())
    val totalAyahs = remember(surahs) { surahs.sumOf { it.ayahCount } }
    val totalNarrations = remember(surahs) { surahs.sumOf { it.narrationCount } }
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val threshold = with(LocalDensity.current) { 240.dp.roundToPx() }
    val showBar by remember(threshold) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > threshold }
    }
    val resume = lastRead?.let { lr -> surahs.firstOrNull { it.id == lr.surahId }?.let { it to lr.ayahNumber } }
        ?: surahs.firstOrNull()?.let { it to 0 }

    Box(Modifier.fillMaxSize().flatBackground()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
        ) {
            item(key = "hero") {
                Hero(surahs.size, totalAyahs, totalNarrations, insets.calculateTopPadding(), listState)
            }
            if (resume != null) {
                item(key = "continue") {
                    ContinueCard(
                        surah = resume.first,
                        ayah = resume.second,
                        onClick = { onOpen(resume.first, resume.second.coerceAtLeast(1)) },
                    )
                }
            }
            item(key = "search") {
                SurahSearchField(query, onQuery, Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp))
            }
            item(key = "section") {
                Row(
                    Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("فهرست سوره‌ها", style = TafsirTheme.type.sectionLabel.copy(fontSize = 13.sp), color = c.vermilion)
                    Box(Modifier.weight(1f))
                    Text(
                        if (filtering) "${shown.size.toFaDigits()} سوره" else "نگه دارید: فضیلت سوره",
                        style = TafsirTheme.type.sectionLabel.copy(fontSize = 11.sp),
                        color = c.inkFaint,
                    )
                }
            }
            if (filtering && shown.isEmpty()) {
                item(key = "no-result") {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "سوره‌ای با «${query.trim()}» پیدا نشد.",
                            style = TafsirTheme.type.surahMeta,
                            color = c.ink,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "نام فارسی (مثل بقره)، نام عربی (مثل البقرة) یا شماره‌ی سوره (۱ تا ۱۱۴) را بنویسید.",
                            style = TafsirTheme.type.sectionLabel,
                            color = c.inkSoft,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            items(shown, key = { it.id }) { s ->
                SurahCard(
                    s,
                    first = s.id == shown.firstOrNull()?.id,
                    barFraction = sqrt(s.narrationCount.toFloat()) / maxRoot,
                    onClick = { onOpen(s, 1) },
                    onLongClick = { onVirtues(s) },
                )
            }
            item(key = "colophon") { FlatRule(Modifier.padding(top = 20.dp, start = 40.dp, end = 40.dp)) }
        }
        // محافظ نوار وضعیت: پس از اسکرول محتوا زیر ساعت نرود.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(insets.calculateTopPadding())
                .background(c.paper),
        )
        AnimatedVisibility(
            visible = showBar,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Column(Modifier.fillMaxWidth().background(c.paper)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = insets.calculateTopPadding())
                        .height(52.dp)
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("تفسیر روایی", style = TafsirTheme.type.barTitle, color = c.ink)
                    Box(Modifier.weight(1f))
                    Text("فهرست سوره‌ها", style = TafsirTheme.type.sectionLabel, color = c.inkFaint)
                }
                Box(Modifier.fillMaxWidth().height(Hairline).background(c.rule))
            }
        }
    }
}

/**
 * سرآغاز صفحه‌ی اول، مثل صفحه‌ی عنوان کتاب چاپی: ستاره‌ی خطی کوچک، نام اپ با قلم نسخ، یک سطر توضیح،
 * آمار در یک سطر آرام و جداکننده‌ی مویی. بدون رنگ پر، بدون انیمیشن.
 */
@Composable
private fun Hero(surahCount: Int, ayahCount: Int, narrationCount: Int, topInset: Dp, listState: LazyListState) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    Column(
        Modifier.fillMaxWidth().padding(top = topInset + 26.dp, start = 24.dp, end = 24.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(18.dp)) {
            drawPath(octagramPath(size.width / 2, size.height / 2, size.minDimension / 2, 0.72f), c.gold, style = Stroke(1.dp.toPx()))
            drawCircle(c.vermilion, radius = size.minDimension * 0.08f)
        }
        Text(
            "تفسیر روایی",
            style = t.display.copy(fontSize = 34.sp, lineHeight = 52.sp),
            color = if (c.isDark) c.ink else c.lapis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            "قرآن کریم با روایات اهل‌بیت علیهم‌السلام از البرهان و تفسیر قمی",
            style = t.surahMeta,
            color = c.inkSoft,
            textAlign = TextAlign.Center,
        )
        Text(
            "${surahCount.toFaGrouped()} سوره · ${ayahCount.toFaGrouped()} آیه · ${narrationCount.toFaGrouped()} روایت",
            style = t.sectionLabel,
            color = c.inkFaint,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        FlatRule(Modifier.padding(top = 14.dp))
    }
}

/** «ادامهٔ خواندن»: یک سطر کاغذی با خط مویی؛ برچسب شنگرفی کوچک، جای خواندن و نام عربی سوره. [ayah]=۰ یعنی هنوز چیزی خوانده نشده. */
@Composable
private fun ContinueCard(surah: QuranDb.SurahInfo, ayah: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(c.paperRaised)
            .border(Hairline, c.rule, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.inkFaint),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (ayah > 0) "ادامهٔ خواندن" else "آغاز خواندن",
                style = TafsirTheme.type.sectionLabel,
                color = c.vermilion,
            )
            Text(
                if (ayah > 0) "سوره‌ی ${surah.nameFa} · آیه‌ی ${ayah.toFaDigits()}" else "سوره‌ی ${surah.nameFa}",
                style = TafsirTheme.type.surahMeta.copy(fontWeight = FontWeight.Medium),
                color = c.ink,
                maxLines = 1,
            )
        }
        Text(surah.nameAr, style = TafsirTheme.type.barTitle.copy(fontSize = 21.sp), color = if (c.isDark) c.ink else c.lapis, maxLines = 1)
        Canvas(Modifier.size(14.dp)) {
            // پیکان کوچک رو به چپ (جلو در RTL)
            val s = 1.5.dp.toPx()
            val y = size.height / 2
            drawLine(c.inkSoft, Offset(size.width * 0.7f, size.height * 0.15f), Offset(size.width * 0.3f, y), s, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(c.inkSoft, Offset(size.width * 0.3f, y), Offset(size.width * 0.7f, size.height * 0.85f), s, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SurahCard(s: QuranDb.SurahInfo, barFraction: Float, onClick: () -> Unit, onLongClick: () -> Unit, first: Boolean = false) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val juz = remember(s.id) { QuranMeta.juzOf(s.id) }
    // سطر فهرست کتاب: بدون کارت و سایه؛ فقط خط مویی میان سطرها.
    if (!first) Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(Hairline).background(c.rule))
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.vermilion),
                onClickLabel = "خواندن سوره",
                onLongClickLabel = "فضیلت سوره",
                onLongClick = onLongClick, // combinedClickable خودش لرزش نگه داشتن را دارد
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SurahNumberBadge(s.id)
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.nameAr, style = t.barTitle.copy(fontSize = 20.sp), color = c.ink, maxLines = 1)
                if (s.virtueCount > 0) VirtueBadge()
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(s.nameFa, style = t.sectionLabel, color = c.inkSoft, maxLines = 1)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                RevelationGlyph(s.meccan, color = c.gold)
                Text(if (s.meccan) "مکی" else "مدنی", style = t.sectionLabel, color = c.inkSoft)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                Text("${s.ayahCount.toFaDigits()} آیه", style = t.sectionLabel, color = c.inkSoft, maxLines = 1)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                Text("جزء ${juz.toFaDigits()}", style = t.sectionLabel, color = c.inkFaint, maxLines = 1)
            }
        }
        NarrationBar(s.narrationCount, barFraction)
    }
}

/** عدد روایات + نوار گرد گرادیانی شنگرفی→طلایی روی خط پایه‌ی مویی. */
@Composable
private fun NarrationBar(count: Int, fraction: Float) {
    val c = TafsirTheme.colors
    Column(
        Modifier
            .width(60.dp)
            .semantics { contentDescription = "${count.toFaDigits()} روایت" },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(count.toFaDigits(), style = TafsirTheme.type.narrationMarker, color = if (count > 0) c.ink else c.inkFaint)
            Text("روایت", style = TafsirTheme.type.sectionLabel.copy(fontSize = 10.sp), color = c.inkFaint)
        }
        Canvas(Modifier.fillMaxWidth().height(3.dp)) {
            val y = size.height / 2
            val rtl = layoutDirection == LayoutDirection.Rtl
            drawLine(c.rule, Offset(0f, y), Offset(size.width, y), strokeWidth = size.height, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            val w = size.width * fraction.coerceIn(0f, 1f)
            if (w > 0f) {
                val (x0, x1) = if (rtl) size.width - w to size.width else 0f to w
                drawLine(
                    c.gold,
                    Offset(x0, y), Offset(x1, y), strokeWidth = size.height, cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * جستجوی سوره (همزمان با تایپ): کادر تخت با خط مویی و گوشه‌ی کم، مثل یک سطر فهرست کتاب.
 * دکمه‌ی «پاک کردن» فقط وقتی متنی هست دیده می‌شود.
 */
@Composable
private fun SurahSearchField(query: String, onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val focus = LocalFocusManager.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(c.paperRaised)
            .border(Hairline, if (query.isNotEmpty()) c.inkFaint else c.rule, shape)
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(16.dp)) {
            // ذره‌بین خطی ساده
            val s = 1.5.dp.toPx()
            val r = size.minDimension * 0.32f
            val cx = size.width * 0.58f
            val cy = size.height * 0.42f
            drawCircle(c.inkFaint, radius = r, center = Offset(cx, cy), style = Stroke(s))
            drawLine(c.inkFaint, Offset(cx - r * 0.72f, cy + r * 0.72f), Offset(size.width * 0.1f, size.height * 0.9f), s)
        }
        Box(Modifier.weight(1f).padding(start = 10.dp), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text("جستجوی سوره: نام یا شماره", style = t.surahMeta, color = c.inkFaint, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = { onQuery(it.take(40)) },
                singleLine = true,
                textStyle = t.surahMeta.copy(color = c.ink),
                cursorBrush = SolidColor(c.tileLapis),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "جستجوی سوره" },
            )
        }
        if (query.isNotEmpty()) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClickLabel = "پاک کردن جستجو") { onQuery(""); focus.clearFocus() }
                    .semantics { contentDescription = "پاک کردن جستجو" },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(12.dp)) {
                    val s = 1.5.dp.toPx()
                    drawLine(c.inkSoft, Offset(0f, 0f), Offset(size.width, size.height), s)
                    drawLine(c.inkSoft, Offset(size.width, 0f), Offset(0f, size.height), s)
                }
            }
        }
    }
}
