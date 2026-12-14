package ir.tafsirrivai.app.ui.screens

import ir.tafsirrivai.app.ui.components.StatusBarIconsForPaperBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.tafsirrivai.app.AppSettings
import ir.tafsirrivai.app.ui.components.FlatRule
import ir.tafsirrivai.app.ui.components.Hairline
import ir.tafsirrivai.app.ui.components.flatBackground
import ir.tafsirrivai.app.ui.theme.TafsirTheme

/** زبانه‌ی «تنظیمات»: حالت نمایش (سیستم/روز/شب) و اندازه‌ی قلم، با پیش‌نمایش زنده. */
@Composable
fun SettingsScreen(
    themeMode: Int,
    fontScale: Float,
    onThemeMode: (Int) -> Unit,
    onFontScale: (Float) -> Unit,
    bottomPadding: Dp,
) {
    StatusBarIconsForPaperBackground()
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        Modifier.fillMaxSize().flatBackground(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding() + 24.dp, start = 20.dp, end = 20.dp, bottom = bottomPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "head") { TabHeader("تنظیمات") }
        item(key = "theme") {
            SettingCard("حالت نمایش") {
                Segments(
                    labels = listOf("مثل گوشی", "روز", "شب"),
                    selected = themeMode,
                    onSelect = onThemeMode,
                )
            }
        }
        item(key = "scale") {
            val idx = AppSettings.FontScales.indexOfFirst { it == fontScale }.coerceAtLeast(1)
            SettingCard("اندازه‌ی قلم") {
                Segments(
                    labels = listOf("کوچک", "معمولی", "بزرگ", "خیلی بزرگ"),
                    selected = idx,
                    onSelect = { onFontScale(AppSettings.FontScales[it]) },
                )
                Text("پیش‌نمایش", style = t.sectionLabel, color = c.inkFaint, modifier = Modifier.padding(top = 10.dp))
                Text("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", style = t.ayah, color = c.ink, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                // نمونه‌ی خنثی (نه متن حدیث ساختگی): فقط اندازه‌ی قلم روایات را نشان می‌دهد
                Text("نمونه‌ی اندازه‌ی متن روایت", style = t.matn, color = c.ink)
            }
        }
        item(key = "note") {
            Text(
                "اندازه‌ی قلم روی متن آیات، روایات و ترجمه اثر می‌گذارد. تنظیمات فقط روی همین گوشی ذخیره می‌شود.",
                style = MaterialTheme.typography.bodySmall, color = c.inkSoft,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        item(key = "end") { FlatRule(Modifier.padding(top = 8.dp, start = 40.dp, end = 40.dp)) }
    }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(c.paperRaised).border(Hairline, c.rule, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = TafsirTheme.type.sectionLabel, color = c.vermilion)
        content()
    }
}

/** گزینه‌های تخت کنار هم؛ گزینه‌ی فعال لاجوردی. */
@Composable
private fun Segments(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(c.paper).border(Hairline, c.rule, shape).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        labels.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (on) c.tileLapis else androidx.compose.ui.graphics.Color.Transparent)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (on) c.onLapis else c.inkSoft, maxLines = 1)
            }
        }
    }
}
