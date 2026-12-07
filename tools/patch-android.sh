#!/usr/bin/env bash
# Auto Clicker: layanan aksesibilitas + panel melayang + tampilan elegan.
set -e
DIR=android/app/src/main/java/com/demo/panelpengembang
RES=android/app/src/main/res
mkdir -p "$DIR" "$RES/drawable" "$RES/mipmap-anydpi-v26" "$RES/xml"

cp tools/java/*.java "$DIR/"

cat > "$RES/xml/accessibility_config.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagDefault"
    android:canPerformGestures="true"
    android:description="@string/ac_desc"
    android:notificationTimeout="100" />
XML

cat > "$RES/drawable/ic_logo_bg.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="54"
                android:startY="0"
                android:endX="54"
                android:endY="108"
                android:startColor="#1F2536"
                android:endColor="#090B10"
                android:type="linear" />
        </aapt:attr>
    </path>
</vector>
XML

cat > "$RES/drawable/ic_logo_fg.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#00000000"
        android:pathData="M54,54m-25,0a25,25 0 1,0 50,0a25,25 0 1,0 -50,0"
        android:strokeAlpha="0.45"
        android:strokeWidth="3">
        <aapt:attr name="android:strokeColor">
            <gradient
                android:startX="29"
                android:startY="29"
                android:endX="79"
                android:endY="79"
                android:startColor="#5EEAD4"
                android:endColor="#6366F1"
                android:type="linear" />
        </aapt:attr>
    </path>
    <path android:pathData="M44,38L44,70L51.5,62.5L56.5,73L61.5,70.8L56.6,60.5L67,60.5Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="44"
                android:startY="38"
                android:endX="67"
                android:endY="73"
                android:startColor="#5EEAD4"
                android:endColor="#6366F1"
                android:type="linear" />
        </aapt:attr>
    </path>
</vector>
XML

for n in ic_launcher ic_launcher_round; do
cat > "$RES/mipmap-anydpi-v26/$n.xml" <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_logo_bg" />
    <foreground android:drawable="@drawable/ic_logo_fg" />
</adaptive-icon>
XML
done

python3 - <<'PY'
import re
p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf-8').read()
if 'ClickService' not in s:
    svc = ('    <service android:name=".ClickService" android:exported="true" '
           'android:label="Auto Clicker" '
           'android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">\n'
           '            <intent-filter>\n'
           '                <action android:name="android.accessibilityservice.AccessibilityService" />\n'
           '            </intent-filter>\n'
           '            <meta-data android:name="android.accessibilityservice" '
           'android:resource="@xml/accessibility_config" />\n'
           '        </service>\n'
           '    </application>')
    s = s.replace('</application>', svc, 1)
s = s.replace('@style/AppTheme.NoActionBarLaunch', '@android:style/Theme.DeviceDefault.NoActionBar')
open(p, 'w', encoding='utf-8').write(s)

q = 'android/app/src/main/res/values/strings.xml'
t = open(q, encoding='utf-8').read()
t = re.sub(r'(<string name="app_name">).*?(</string>)', r'\1Auto Clicker\2', t)
t = re.sub(r'(<string name="title_activity_main">).*?(</string>)', r'\1Auto Clicker\2', t)
if 'ac_desc' not in t:
    t = t.replace('</resources>',
                  '    <string name="ac_desc">Mengirim ketukan otomatis sesuai pengaturan di aplikasi.</string>\n</resources>')
open(q, 'w', encoding='utf-8').write(t)
print('Auto Clicker dipatch')
PY
