package ir.tafsirrivai.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.QuranDb
import ir.tafsirrivai.app.ui.components.NarrationCard
import ir.tafsirrivai.app.ui.components.SectionLabel
import ir.tafsirrivai.app.ui.components.ThinRule
import ir.tafsirrivai.app.ui.components.toFaDigits
import ir.tafsirrivai.app.ui.theme.TafsirTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** حداکثر کلمه‌های آیه در بالای برگه (بقیه «…»). */
private const val SHORT_AYAH_WORDS = 14

/**
 * برگه‌ی روایات: مثل یک برگ کاغذ از پایین روی کتاب می‌آید. بالا آیه‌ی کوتاه‌شده، بعد چیپ منابع
 * با تعداد روایت، و کارت هر روایت. بدون سایه‌ی سنگین؛ فقط خط و فاصله.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NarrationSheet(
    surah: QuranDb.SurahInfo,
    ayah: QuranDb.AyahItem,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val c = TafsirTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val data by produceState<List<QuranDb.SourceNarrations>?>(null, ayah.id) {
        value = withContext(Dispatchers.IO) {
            runCatching { QuranDb.narrations(context, ayah.id) }.getOrDefault(emptyList())
        }
    }
    // منبع انتخاب‌شده (۰ = هنوز انتخاب نشده ← اولین منبعی که روایت دارد).
    var picked by rememberSaveable(ayah.id) { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
        containerColor = c.paperRaised,
        contentColor = c.ink,
        tonalElevation = 0.dp,
        scrimColor = c.ink.copy(alpha = 0.18f),
        dragHandle = { SheetHandle() },
    ) {
        val sources = data
        val current = sources?.let { list ->
            list.firstOrNull { it.sourceId == picked && it.blocks.isNotEmpty() }
                ?: list.firstOrNull { it.count > 0 }
                ?: list.firstOrNull { it.blocks.isNotEmpty() }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item(key = "head") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionLabel("${surah.nameFa} · آیه‌ی ${ayah.number.toFaDigits()}")
                    Text(
                        shorten(ayah.text),
                        style = TafsirTheme.type.ayah.copy(fontSize = 20.sp, lineHeight = 40.sp),
                        color = c.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (sources == null) {
                item(key = "loading") {
                    Text(
                        "…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = c.inkFaint,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
                return@LazyColumn
            }
            item(key = "chips") {
                Row(
                    Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sources.forEach { s ->
                        SourceChip(
                            label = s.nameFa,
                            count = s.count,
                            selected = current?.sourceId == s.sourceId,
                            enabled = s.blocks.isNotEmpty(),
                            onClick = { picked = s.sourceId },
                        )
                    }
                }
                ThinRule()
            }
            if (current == null) {
                item(key = "empty") {
                    Text(
                        "برای این آیه در البرهان و تفسیر قمی روایتی ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.inkSoft,
                        modifier = Modifier.padding(vertical = 28.dp),
                    )
                }
                return@LazyColumn
            }
            current.blocks.forEach { block ->
                if (block.ayahFrom != block.ayahTo) {
                    item(key = "range-${block.blockId}") {
                        Text(
                            "این روایات درباره آیات ${block.ayahFrom.toFaDigits()} تا ${block.ayahTo.toFaDigits()} است",
                            style = TafsirTheme.type.sectionLabel,
                            color = c.vermilion,
                            modifier = Modifier.padding(top = 18.dp),
                        )
                    }
                }
                items(block.items, key = { "n-${it.id}" }) { n ->
                    if (n.isHeading) {
                        Text(
                            (n.isnad + " " + n.matn).trim(),
                            style = TafsirTheme.type.narrationSource,
                            color = c.inkSoft,
                            modifier = Modifier.padding(top = 20.dp),
                        )
                    } else {
                        NarrationCard(
                            source = n.sourceName,
                            marker = n.marker,
                            isnad = n.isnad,
                            matn = n.matn,
                            modifier = Modifier.padding(top = 20.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun shorten(text: String): String {
    val words = text.split(' ')
    return if (words.size <= SHORT_AYAH_WORDS) text else words.take(SHORT_AYAH_WORDS).joinToString(" ") + " …"
}

/** دستگیره‌ی برگه: یک خط کوتاه نازک، نه دکمه. */
@Composable
private fun SheetHandle() {
    val color = TafsirTheme.colors.rule
    Box(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.width(36.dp).height(3.dp)) {
            drawLine(color, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = size.height)
        }
    }
}

/** چیپ منبع: قاب نازک؛ انتخاب‌شده با شنگرفی و زمینه‌ی بسیار کم‌رنگ. */
@Composable
private fun SourceChip(label: String, count: Int, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(50)
    val fg = when {
        selected -> c.vermilion
        enabled -> c.ink
        else -> c.inkFaint
    }
    Row(
        Modifier
            .border(1.dp, if (selected) c.vermilion else c.rule, shape)
            .background(if (selected) c.vermilionWash else c.paperRaised, shape)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
        Text(count.toFaDigits(), style = TafsirTheme.type.narrationMarker, color = if (selected) c.vermilion else c.inkFaint)
    }
}
