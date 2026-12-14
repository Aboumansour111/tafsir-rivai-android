package ir.tafsirrivai.app.ui.screens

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
) {
    val c = TafsirTheme.colors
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

    Box(Modifier.fillMaxSize().paperBackground()) {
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
                        // روی لبه‌ی پایین سرلوح می‌نشیند
                        modifier = Modifier.layout { m, cons ->
                            val p = m.measure(cons)
                            val up = 34.dp.roundToPx()
                            layout(p.width, p.height - up) { p.place(0, -up) }
                        },
                    )
                }
            }
            item(key = "section") {
                Row(
                    Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Canvas(Modifier.size(16.dp)) {
                        drawShamseh(Offset(size.width / 2, size.height / 2), size.minDimension / 2, c, c.vermilion, petals = 8)
                    }
                    Text("فهرست سوره‌ها", style = TafsirTheme.type.barTitle.copy(fontSize = 18.sp), color = c.ink)
                    Box(Modifier.weight(1f))
                    Text("نگه دارید: فضیلت سوره", style = TafsirTheme.type.sectionLabel.copy(fontSize = 11.sp), color = c.inkFaint)
                }
            }
            items(surahs, key = { it.id }) { s ->
                SurahCard(
                    s,
                    barFraction = sqrt(s.narrationCount.toFloat()) / maxRoot,
                    onClick = { onOpen(s, 1) },
                    onLongClick = { onVirtues(s) },
                )
            }
            item(key = "colophon") { GoldRule(Modifier.padding(top = 20.dp, start = 40.dp, end = 40.dp)) }
        }
        // محافظ نوار وضعیت (روی سرلوح لاجوردی دیده نمی‌شود؛ پس از اسکرول محتوا زیر ساعت نرود).
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(insets.calculateTopPadding())
                .background(c.lapisDeep),
        )
        AnimatedVisibility(
            visible = showBar,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(c.lapisDeep, c.lapis, c.lapisDeep)))
                    .padding(top = insets.calculateTopPadding())
                    .height(52.dp)
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Canvas(Modifier.size(16.dp)) {
                    drawShamseh(Offset(size.width / 2, size.height / 2), size.minDimension / 2, c, null, petals = 8)
                }
                Text("تفسیر روایی", style = TafsirTheme.type.barTitle, color = c.goldBright)
                Box(Modifier.weight(1f))
                Text("فهرست سوره‌ها", style = TafsirTheme.type.sectionLabel, color = c.onLapis.copy(alpha = 0.85f))
            }
        }
    }
}

/**
 * سرلوح بزرگ صفحه‌ی اول: گرادیان عمیق لاجوردی→فیروزه‌ای، شبکه‌ی گره طلایی که آرام حرکت می‌کند و
 * با اسکرول کندتر جابه‌جا می‌شود (پارالاکس)، کتیبه‌ی عنوان با دو شمسه و دو اسلیمی، و آمار.
 * حالت‌های انیمیشن فقط در مرحله‌ی رسم خوانده می‌شوند (بدون recomposition هر فریم).
 */
@Composable
private fun Hero(surahCount: Int, ayahCount: Int, narrationCount: Int, topInset: Dp, listState: LazyListState) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val inf = rememberInfiniteTransition(label = "gereh")
    val phase by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(26_000, easing = LinearEasing)), label = "phase")
    val shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(topInset + 330.dp)
            .clip(shape)
            .drawWithCache {
                val cell = 34.dp.toPx()
                val lattice = gerehLatticePath(size, cell)
                val bg = Brush.linearGradient(
                    listOf(c.lapisDeep, c.lapis, c.turquoise),
                    start = Offset(size.width, 0f),
                    end = Offset(0f, size.height),
                )
                val glowC = Offset(size.width / 2, size.height * 0.48f)
                val glow = Brush.radialGradient(listOf(c.goldBright.copy(alpha = 0.16f), Color.Transparent), center = glowC, radius = size.width * 0.62f)
                val hair = 1.dp.toPx()
                onDrawBehind {
                    drawRect(bg)
                    val parallax = if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset * 0.45f else 0f
                    translate(0f, parallax) {
                        drawGerehLattice(lattice, cell, phase, c.goldBright.copy(alpha = 0.15f), hair)
                    }
                    drawRect(glow)
                    // نوار طلایی مویی بالای لبه‌ی گرد پایین
                    drawLine(
                        Brush.horizontalGradient(listOf(Color.Transparent, c.goldBright.copy(alpha = 0.7f), Color.Transparent)),
                        Offset(0f, size.height - 18.dp.toPx()), Offset(size.width, size.height - 18.dp.toPx()), hair,
                    )
                }
            },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(top = topInset + 22.dp, start = 18.dp, end = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "قرآن کریم با روایات اهل‌بیت علیهم‌السلام",
                style = t.surahMeta,
                color = c.onLapis,
                textAlign = TextAlign.Center,
            )
            Box(
                Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(118.dp)
                    .drawWithCache {
                        val hair = 1.dp.toPx()
                        val cw = size.width * 0.74f
                        val ch = size.height * 0.86f
                        val r = Rect(size.width / 2 - cw / 2, size.height / 2 - ch / 2, size.width / 2 + cw / 2, size.height / 2 + ch / 2)
                        val outer = cartouchePath(r)
                        val inner = cartouchePath(Rect(r.left + hair * 7, r.top + hair * 5, r.right - hair * 7, r.bottom - hair * 5))
                        val sr = ch * 0.2f
                        val ew = r.left - sr * 1.2f
                        onDrawBehind {
                            drawPath(outer, c.lapisDeep.copy(alpha = 0.55f))
                            drawPath(outer, c.goldBright, style = Stroke(hair * 2.2f))
                            drawPath(inner, c.vermilion.copy(alpha = 0.85f), style = Stroke(hair))
                            drawShamseh(Offset(r.left, r.center.y), sr, c, null, petals = 12)
                            drawShamseh(Offset(r.right, r.center.y), sr, c, null, petals = 12)
                            if (ew > hair * 18) {
                                val box = Rect(0f, size.height * 0.12f, ew, size.height * 0.88f)
                                drawEslimi(box, mirror = false, c = c, onDark = true)
                                drawEslimi(Rect(size.width - ew, box.top, size.width, box.bottom), mirror = true, c = c, onDark = true)
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("تفسیر روایی", style = t.display.copy(fontSize = 44.sp, lineHeight = 66.sp), color = c.goldBright, textAlign = TextAlign.Center)
            }
            Text(
                "از تفسیر البرهان و تفسیر قمی",
                style = t.sectionLabel,
                color = c.onLapis.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                StatChip(surahCount.toFaGrouped(), "سوره")
                StatChip(ayahCount.toFaGrouped(), "آیه")
                StatChip(narrationCount.toFaGrouped(), "روایت")
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .width(92.dp)
            .clip(shape)
            .background(c.lapisDeep.copy(alpha = 0.42f))
            .border(Hairline, c.goldBright.copy(alpha = 0.55f), shape)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = TafsirTheme.type.statNumber, color = c.goldBright, maxLines = 1)
        Text(label, style = TafsirTheme.type.sectionLabel, color = c.onLapis, maxLines = 1)
    }
}

/** کارت «ادامهٔ خواندن» با گرادیان شنگرفی→مفرغی، شبکه‌ی گره کم‌رنگ و سایه‌ی نرم. [ayah]=۰ یعنی هنوز چیزی خوانده نشده. */
@Composable
private fun ContinueCard(surah: QuranDb.SurahInfo, ayah: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(24.dp)
    val start = if (c.isDark) Color(0xFF8E2A19) else Color(0xFFA8321E)
    val cream = Color(0xFFFFF6E4)
    Row(
        modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .shadow(12.dp, shape, ambientColor = c.shadow, spotColor = c.shadow)
            .clip(shape)
            .drawWithCache {
                val cell = 26.dp.toPx()
                val lattice = gerehLatticePath(size, cell)
                val bg = Brush.linearGradient(listOf(start, c.bronze), start = Offset(size.width, 0f), end = Offset(0f, size.height))
                onDrawBehind {
                    drawRect(bg)
                    drawGerehLattice(lattice, cell, 0f, c.goldBright.copy(alpha = 0.12f), 1.dp.toPx())
                }
            }
            .border(Hairline, c.goldBright.copy(alpha = 0.6f), shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.goldBright),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (ayah > 0) "ادامهٔ خواندن" else "آغاز خواندن",
                style = TafsirTheme.type.sectionLabel,
                color = cream.copy(alpha = 0.9f),
            )
            Text(
                if (ayah > 0) "سوره‌ی ${surah.nameFa} · آیه‌ی ${ayah.toFaDigits()}" else "سوره‌ی ${surah.nameFa}",
                style = TafsirTheme.type.statNumber.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = cream,
                maxLines = 1,
            )
        }
        Text(surah.nameAr, style = TafsirTheme.type.barTitle.copy(fontSize = 22.sp), color = c.goldBright, maxLines = 1)
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(50)).background(cream.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(18.dp)) {
                // پیکان رو به چپ (جلو در RTL)
                val s = 2.dp.toPx()
                val y = size.height / 2
                val tip = size.width * 0.14f
                drawLine(cream, Offset(size.width * 0.88f, y), Offset(tip, y), s)
                drawLine(cream, Offset(tip, y), Offset(tip + size.width * 0.32f, y - size.height * 0.3f), s)
                drawLine(cream, Offset(tip, y), Offset(tip + size.width * 0.32f, y + size.height * 0.3f), s)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SurahCard(s: QuranDb.SurahInfo, barFraction: Float, onClick: () -> Unit, onLongClick: () -> Unit) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val shape = RoundedCornerShape(18.dp)
    val juz = remember(s.id) { QuranMeta.juzOf(s.id) }
    Row(
        Modifier
            .padding(horizontal = 14.dp, vertical = 5.dp)
            .fillMaxWidth()
            .shadow(if (c.isDark) 0.dp else 1.5.dp, shape, ambientColor = c.shadow.copy(alpha = 0.3f), spotColor = c.shadow.copy(alpha = 0.3f))
            .clip(shape)
            .background(c.paperRaised)
            .border(Hairline, c.gold.copy(alpha = if (c.isDark) 0.22f else 0.26f), shape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.vermilion),
                onClickLabel = "خواندن سوره",
                onLongClickLabel = "فضیلت سوره",
                onLongClick = onLongClick, // combinedClickable خودش لرزش نگه داشتن را دارد
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SurahNumberBadge(s.id)
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.nameAr, style = t.barTitle.copy(fontSize = 21.sp), color = c.ink, maxLines = 1)
                if (s.virtueCount > 0) VirtueBadge()
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(s.nameFa, style = t.sectionLabel, color = c.inkSoft, maxLines = 1)
                Text("·", style = t.sectionLabel, color = c.inkFaint)
                RevelationGlyph(s.meccan, color = c.goldText)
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
        Canvas(Modifier.fillMaxWidth().height(4.dp)) {
            val y = size.height / 2
            val rtl = layoutDirection == LayoutDirection.Rtl
            drawLine(c.rule, Offset(0f, y), Offset(size.width, y), strokeWidth = size.height, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            val w = size.width * fraction.coerceIn(0f, 1f)
            if (w > 0f) {
                val (x0, x1) = if (rtl) size.width - w to size.width else 0f to w
                drawLine(
                    Brush.horizontalGradient(listOf(c.gold, c.vermilion), startX = x0, endX = x1),
                    Offset(x0, y), Offset(x1, y), strokeWidth = size.height, cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}
