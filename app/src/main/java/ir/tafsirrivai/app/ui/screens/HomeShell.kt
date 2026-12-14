package ir.tafsirrivai.app.ui.screens

import androidx.compose.ui.draw.drawBehind
import ir.tafsirrivai.app.ui.components.FlatRule
import ir.tafsirrivai.app.ui.components.drawGirihTiles
import ir.tafsirrivai.app.ui.components.flatBackground
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tafsirrivai.app.ui.components.BarIcon
import ir.tafsirrivai.app.ui.components.GoldRule
import ir.tafsirrivai.app.ui.components.Hairline
import ir.tafsirrivai.app.ui.components.drawBarIcon
import ir.tafsirrivai.app.ui.components.drawSarlowh
import ir.tafsirrivai.app.ui.components.gerehLatticePath
import ir.tafsirrivai.app.ui.components.paperBackground
import ir.tafsirrivai.app.ui.theme.TafsirTheme

/** زبانه‌های نوار پایین. */
val HomeTabs = listOf(
    "فهرست" to BarIcon.Index,
    "نشانک" to BarIcon.Bookmark,
    "تنظیمات" to BarIcon.Settings,
    "منابع" to BarIcon.Sources,
    "جستجو" to BarIcon.Search,
)

/** فاصله‌ای که محتوای زیر نوار پایین شناور باید خالی بگذارد. */
@Composable
fun bottomBarSpace(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 66.dp + 14.dp

/**
 * نوار پایین شناور: قرص لاجوردی با گرادیان، قاب طلایی مویی و سایه‌ی نرم؛ زبانه‌ی فعال طلایی
 * با زمینه‌ی کم‌رنگ طلایی. آیکون‌ها برداری (Canvas).
 */
@Composable
fun HomeBottomBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val shape = RoundedCornerShape(26.dp)
    val nav = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Row(
        modifier
            .padding(start = 16.dp, end = 16.dp, bottom = nav + 12.dp)
            .fillMaxWidth()
            .height(66.dp)
            .shadow(if (c.isDark) 0.dp else 10.dp, shape, ambientColor = c.shadow.copy(alpha = 0.4f), spotColor = c.shadow.copy(alpha = 0.4f))
            .clip(shape)
            .background(c.paperRaised)
            .border(Hairline, c.rule, shape)
            .selectableGroup()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeTabs.forEachIndexed { i, (label, icon) ->
            val sel = i == selected
            val tint by animateColorAsState(if (sel) (if (c.isDark) c.goldText else c.tileLapis) else c.inkSoft, tween(220), label = "tab")
            val pill by animateColorAsState(if (sel) (if (c.isDark) c.goldText else c.tileLapis).copy(alpha = 0.16f) else Color.Transparent, tween(220), label = "pill")
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .selectable(
                        selected = sel,
                        role = Role.Tab,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = c.tileLapis),
                        onClick = { onSelect(i) },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.size(width = 48.dp, height = 28.dp).clip(RoundedCornerShape(50)).background(pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(20.dp)) { drawBarIcon(icon, tint) }
                }
                Text(label, style = TafsirTheme.type.sectionLabel.copy(fontSize = 11.sp, lineHeight = 16.sp), color = tint, maxLines = 1)
            }
        }
    }
}

/**
 * صفحه‌ی موقت زبانه‌های نشانک، تنظیمات و منابع (پیاده‌سازی کامل در مرحله ۵).
 * سرلوح کوچک با نام زبانه و یک توضیح کوتاه و صادقانه.
 */
@Composable
fun PlaceholderTab(tab: Int, bottomPadding: Dp) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val title = HomeTabs.getOrNull(tab)?.first ?: ""
    val note = when (tab) {
        1 -> "نشانه‌گذاری آیه‌ها در مرحله‌ی بعد افزوده می‌شود."
        2 -> "تنظیمات (حالت شب، اندازه‌ی قلم) در مرحله‌ی بعد افزوده می‌شود. فعلاً حالت شب از تنظیم گوشی پیروی می‌کند."
        else -> "صفحه‌ی کامل منابع و مجوزها در مرحله‌ی بعد افزوده می‌شود: متن قرآن از Tanzil.net، تفاسیر از altafsir.com (مؤسسه آل‌البیت) و ThaqalaynTafsirData، فضایل سوره از چاپ مؤسسة البعثة البرهان، و فونت‌ها با مجوز SIL OFL."
    }
    Column(
        Modifier
            .fillMaxSize()
            .flatBackground()
            .padding(top = insets.calculateTopPadding() + 24.dp, start = 20.dp, end = 20.dp, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TabHeader(title)
        Text(
            note,
            style = MaterialTheme.typography.bodyMedium,
            color = c.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 22.dp, start = 8.dp, end = 8.dp),
        )
        FlatRule(Modifier.padding(top = 20.dp, start = 40.dp, end = 40.dp))
    }
}

/** سرصفحه‌ی زبانه‌ها: بلوک لاجوردی تخت با نوار کاشی گره و عنوان. */
@Composable
fun TabHeader(title: String, modifier: Modifier = Modifier) {
    val c = TafsirTheme.colors
    val t = TafsirTheme.type
    Box(
        modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(24.dp))
            .drawBehind {
                val b = 44.dp.toPx()
                drawRect(c.tileLapis)
                drawGirihTiles(c, cell = b, area = androidx.compose.ui.geometry.Rect(0f, 0f, size.width, b))
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(title, style = t.barTitle.copy(fontSize = 24.sp, lineHeight = 36.sp), color = c.onLapis, modifier = Modifier.padding(top = 44.dp))
    }
}
