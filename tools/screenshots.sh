#!/usr/bin/env bash
# اسکرین‌شات واقعی از اپ روی شبیه‌ساز (فقط برای workflow «screenshots»). نیاز: adb، APK نصب‌شده.
# خروجی: shots/01-surah-list.png، 02-reading.png، 03-narrations-sheet.png، 04-reading-night.png،
#        05-narrations-sheet-night.png، 06-reading-scrolled-night.png، 07-surah-list-night.png
set -euo pipefail
PKG=ir.tafsirrivai.app
OUT=${1:-shots}
mkdir -p "$OUT"
shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "saved $OUT/$1.png"; }
# مرکز اولین گره‌ی uiautomator که متنش شامل الگو است (اعراب و کشیده نادیده گرفته می‌شوند).
center_of() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null
  python3 - "$1" <<'PY'
import re, sys, unicodedata, xml.etree.ElementTree as ET
def norm(s): return "".join(ch for ch in s if not unicodedata.combining(ch) and ch not in "\u0640\u06df\u06e5\u06e6")
pat = norm(sys.argv[1])
for n in ET.parse("/tmp/ui.xml").iter("node"):
    t = norm(n.get("text", "") + " " + n.get("content-desc", ""))
    if pat in t:
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2); break
else:
    sys.exit("not found: " + sys.argv[1])
PY
}
adb shell settings put system screen_off_timeout 600000 || true
adb shell cmd uimode night no
adb shell am start -W -n $PKG/.MainActivity
sleep 12                       # کپی اولیه‌ی دیتابیس
shot 01-surah-list
read X Y < <(center_of "البقرة")
adb shell input tap $X $Y
sleep 4
shot 02-reading
# آیه‌ی ۲ بقره: «ذلك الكتاب لا ريب فيه…»
read X Y < <(center_of "ذَٰلِكَ ٱلْكِتَٰبُ")
adb shell input swipe $X $Y $X $Y 1200   # نگه داشتن انگشت
sleep 4
shot 03-narrations-sheet
adb shell input keyevent KEYCODE_BACK    # بستن برگه
sleep 3
adb shell cmd uimode night yes
sleep 6
shot 04-reading-night
read X Y < <(center_of "ذَٰلِكَ ٱلْكِتَٰبُ")
adb shell input swipe $X $Y $X $Y 1200
sleep 4
shot 05-narrations-sheet-night
adb shell input keyevent KEYCODE_BACK
sleep 2
adb shell input swipe 540 1800 540 700 700  # اسکرول تا نوار بالا و پیشرفت دیده شود
sleep 3
shot 06-reading-scrolled-night
adb shell input keyevent KEYCODE_BACK    # بازگشت به فهرست
sleep 3
adb shell input swipe 540 1800 540 900 700
sleep 3
shot 07-surah-list-night
