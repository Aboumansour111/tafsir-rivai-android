package ir.tafsirrivai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // کل اپ راست‌به‌چپ، مستقل از زبان دستگاه.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PlaceholderScreen()
            }
        }
    }
}

private val Paper = Color(0xFFF3ECDD)
private val Ink = Color(0xFF1C2433)
private val Vermilion = Color(0xFFB4331F)

private sealed interface LoadState {
    data object Loading : LoadState
    data class Ready(val stats: QuranDb.Stats) : LoadState
    data class Failed(val message: String) : LoadState
}

@Composable
private fun PlaceholderScreen() {
    val context = LocalContext.current
    var state by remember { mutableStateOf<LoadState>(LoadState.Loading) }
    LaunchedEffect(Unit) {
        state = withContext(Dispatchers.IO) {
            try {
                LoadState.Ready(QuranDb.stats(context))
            } catch (e: Exception) {
                LoadState.Failed(e.toString())
            }
        }
    }
    val nf = remember { NumberFormat.getIntegerInstance(Locale("fa")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .safeDrawingPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("تفسیر روایی", color = Vermilion, fontSize = 40.sp)
        when (val s = state) {
            LoadState.Loading -> Text("در حال آماده‌سازی دیتابیس…", color = Ink, fontSize = 18.sp)
            is LoadState.Ready -> {
                Text("سوره‌ها: ${nf.format(s.stats.surahs)}", color = Ink, fontSize = 22.sp)
                Text("آیه‌ها: ${nf.format(s.stats.ayahs)}", color = Ink, fontSize = 22.sp)
                Text("روایت‌ها: ${nf.format(s.stats.narrations)}", color = Ink, fontSize = 22.sp)
                Text(
                    if (s.stats.ftsOk) "جستجو (FTS): در دسترس" else "جستجو (FTS): در دسترس نیست",
                    color = Ink.copy(alpha = 0.6f), fontSize = 14.sp,
                )
            }
            is LoadState.Failed -> Text("خطا در باز کردن دیتابیس:\n${s.message}", color = Vermilion, fontSize = 16.sp)
        }
    }
}
