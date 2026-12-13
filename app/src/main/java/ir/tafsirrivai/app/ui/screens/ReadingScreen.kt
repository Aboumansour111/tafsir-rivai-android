package ir.tafsirrivai.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.tafsirrivai.app.QuranDb
import ir.tafsirrivai.app.ui.components.AyahLine
import ir.tafsirrivai.app.ui.components.SurahHeader
import ir.tafsirrivai.app.ui.components.ayahParagraph
import ir.tafsirrivai.app.ui.components.toFaDigits
import ir.tafsirrivai.app.ui.theme.TafsirTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * صفحه خواندن یک سوره. هر آیه یک آیتم LazyColumn است تا نگه داشتن انگشت دقیقاً روی همان آیه
 * تشخیص داده شود. نگه داشتن ← لرزش ملایم ← برگه‌ی روایات ([NarrationSheet]).
 */
@Composable
fun ReadingScreen(surah: QuranDb.SurahInfo, onBack: () -> Unit) {
    val context = LocalContext.current
    val c = TafsirTheme.colors
    val ayahs by produceState<List<QuranDb.AyahItem>?>(null, surah.id) {
        value = withContext(Dispatchers.IO) {
            runCatching { QuranDb.ayahs(context, surah.id) }.getOrDefault(emptyList())
        }
    }
    // شناسه‌ی سراسری آیه‌ای که برگه‌اش باز است (۰ = بسته). با چرخش صفحه حفظ می‌شود.
    var sheetAyahId by rememberSaveable(surah.id) { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val ld = LocalLayoutDirection.current

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().background(c.paper),
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(ld) + 20.dp,
            end = insets.calculateEndPadding(ld) + 20.dp,
            top = insets.calculateTopPadding() + 8.dp,
            bottom = insets.calculateBottomPadding() + 48.dp,
        ),
    ) {
        item(key = "back") {
            // بازگشت به فهرست؛ پیکان به سمت راست چون در RTL «عقب» سمت راست است.
            Text(
                "→ فهرست",
                style = MaterialTheme.typography.labelLarge,
                color = c.inkSoft,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
            )
        }
        item(key = "header") {
            val rev = if (surah.meccan) "مکی" else "مدنی"
            SurahHeader(
                name = surah.nameAr,
                meta = "سوره‌ی ${surah.id.toFaDigits()} · ${surah.nameFa} · $rev · ${surah.ayahCount.toFaDigits()} آیه",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            )
        }
        val list = ayahs
        if (list != null) {
            if (surah.bismillahPrefixed && list.isNotEmpty()) {
                item(key = "basmala") {
                    Text(
                        splitBasmala(list.first().text).first,
                        style = TafsirTheme.type.ayah,
                        color = c.ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    )
                }
            }
            items(list, key = { it.id }) { a ->
                val shown = if (surah.bismillahPrefixed && a.number == 1) splitBasmala(a.text).second else a.text
                AyahItemRow(
                    ayah = a,
                    text = shown,
                    selected = a.id == sheetAyahId,
                    onLongPress = { sheetAyahId = a.id },
                )
            }
        }
    }

    if (sheetAyahId != 0) {
        val a = ayahs?.firstOrNull { it.id == sheetAyahId }
        if (a != null) {
            NarrationSheet(
                surah = surah,
                ayah = a,
                onDismiss = { sheetAyahId = 0 },
            )
        }
    }
}

/**
 * متن Tanzil آیه‌ی ۱ (به‌جز فاتحه و توبه) با بسمله شروع می‌شود. متن تغییر نمی‌کند؛ فقط برای نمایش،
 * چهار کلمه‌ی اول (بسمله) جدا و بالای سوره نشان داده می‌شود.
 */
private fun splitBasmala(text: String): Pair<String, String> {
    var idx = -1
    var spaces = 0
    for (i in text.indices) {
        if (text[i] == ' ') {
            spaces++
            if (spaces == 4) { idx = i; break }
        }
    }
    return if (idx <= 0) "" to text else text.substring(0, idx) to text.substring(idx + 1)
}

@Composable
private fun AyahItemRow(
    ayah: QuranDb.AyahItem,
    text: String,
    selected: Boolean,
    onLongPress: () -> Unit,
) {
    val c = TafsirTheme.colors
    val haptic = LocalHapticFeedback.current
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val (annotated, inline) = remember(ayah.id, text) {
        ayahParagraph(listOf(AyahLine(ayah.number, text, ayah.narrationCount > 0)))
    }
    val bg by animateColorAsState(
        if (selected) c.vermilionWash else Color.Transparent,
        animationSpec = tween(220),
        label = "ayahSelection",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(6.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnLongPress()
                    },
                )
            }
            .semantics {
                onLongClick(label = "روایات این آیه") {
                    currentOnLongPress()
                    true
                }
            }
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        Column {
            Text(annotated, inlineContent = inline, style = TafsirTheme.type.ayah, color = c.ink, modifier = Modifier.fillMaxWidth())
        }
    }
}
