package ir.tafsirrivai.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import java.io.File

/**
 * دیتابیس فقط‌خواندنی قرآن و روایات.
 *
 * فایل `assets/quran.db` در زمان بیلد با tools/build_db.py ساخته می‌شود (با `--fts 4`
 * تا SQLite داخلی اندروید بتواند جدول‌های جستجو را هم باز کند). در اولین اجرا، یا بعد از
 * هر نصب/به‌روزرسانی APK (lastUpdateTime تغییر کند)، به پوشه databases کپی می‌شود.
 */
object QuranDb {
    private const val ASSET_NAME = "quran.db"
    private const val PREFS = "quran_db"
    private const val KEY_STAMP = "copied_stamp"

    @Volatile
    private var db: SQLiteDatabase? = null

    fun get(context: Context): SQLiteDatabase {
        db?.let { return it }
        return synchronized(this) {
            db ?: open(context.applicationContext).also { db = it }
        }
    }

    private fun open(context: Context): SQLiteDatabase {
        val file = context.getDatabasePath(ASSET_NAME)
        val stamp = installStamp(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!file.exists() || prefs.getLong(KEY_STAMP, -1L) != stamp) {
            copyFromAssets(context, file)
            prefs.edit().putLong(KEY_STAMP, stamp).apply()
        }
        return SQLiteDatabase.openDatabase(
            file.path, null,
            SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS,
        )
    }

    private fun installStamp(context: Context): Long {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= 33) {
            pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        return info.lastUpdateTime
    }

    private fun copyFromAssets(context: Context, target: File) {
        target.parentFile?.mkdirs()
        val tmp = File(target.path + ".tmp")
        context.assets.open(ASSET_NAME).use { input ->
            tmp.outputStream().use { output -> input.copyTo(output, 64 * 1024) }
        }
        File(target.path + "-journal").delete()
        File(target.path + "-wal").delete()
        File(target.path + "-shm").delete()
        if (!tmp.renameTo(target)) {
            target.delete()
            check(tmp.renameTo(target)) { "rename failed" }
        }
    }

    data class Stats(val surahs: Int, val ayahs: Int, val narrations: Int, val ftsOk: Boolean)

    fun stats(context: Context): Stats {
        val d = get(context)
        fun count(sql: String): Int = d.rawQuery(sql, null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        val fts = try {
            count("SELECT count(*) FROM ayah_fts WHERE ayah_fts MATCH 'الله'") > 0
        } catch (e: Exception) {
            false
        }
        return Stats(
            surahs = count("SELECT count(*) FROM surah"),
            ayahs = count("SELECT count(*) FROM ayah"),
            narrations = count("SELECT count(*) FROM narration WHERE kind = 'narration'"),
            ftsOk = fts,
        )
    }

    /** داده‌ی نمونه برای صفحه‌ی پیش‌نمایش سبک‌ها (مرحله ۳). */
    data class SampleAyah(val number: Int, val text: String, val narrationCount: Int)
    data class SampleNarration(
        val sourceFa: String, val sourceName: String?, val marker: String?, val isnad: String, val matn: String,
    )
    data class Sample(
        val surahName: String, val surahNameFa: String, val revelation: String, val ayahCount: Int,
        val ayahs: List<SampleAyah>, val narration: SampleNarration?,
    )

    fun sample(context: Context, surahId: Int = 1, narrationAyahId: Int = 2): Sample {
        val d = get(context)
        val (name, nameFa, rev, count) = d.rawQuery(
            "SELECT name_ar, name_fa, revelation, ayah_count FROM surah WHERE id = ?", arrayOf(surahId.toString()),
        ).use { c ->
            c.moveToFirst()
            listOf(c.getString(0), c.getString(1), c.getString(2), c.getInt(3).toString())
        }
        val ayahs = d.rawQuery(
            "SELECT number, text, narration_count FROM ayah WHERE surah_id = ? ORDER BY number LIMIT 7",
            arrayOf(surahId.toString()),
        ).use { c ->
            buildList { while (c.moveToNext()) add(SampleAyah(c.getInt(0), c.getString(1), c.getInt(2))) }
        }
        val narration = d.rawQuery(
            """SELECT s.name_fa, n.source_name, n.marker, n.text, n.isnad_len
               FROM narration n
               JOIN tafsir_block b ON b.id = n.block_id
               JOIN ayah_block ab ON ab.block_id = b.id
               JOIN tafsir_source s ON s.id = b.source_id
               WHERE ab.ayah_id = ? AND n.kind = 'narration' AND n.isnad_len > 0
               ORDER BY b.source_id, n.seq LIMIT 1""",
            arrayOf(narrationAyahId.toString()),
        ).use { c ->
            if (!c.moveToFirst()) null else {
                val text = c.getString(3)
                // isnad_len در پایتون بر حسب code point است؛ متن عربی در BMP است پس با UTF-16 برابر است.
                val cut = c.getInt(4).coerceIn(0, text.length)
                SampleNarration(
                    sourceFa = c.getString(0),
                    sourceName = c.getString(1),
                    marker = c.getString(2),
                    isnad = text.substring(0, cut).trim(),
                    matn = text.substring(cut).trim(),
                )
            }
        }
        return Sample(name, nameFa, rev, count.toInt(), ayahs, narration)
    }
}
