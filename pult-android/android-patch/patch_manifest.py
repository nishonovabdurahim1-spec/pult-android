# Capacitor yaratgan AndroidManifest.xml ni Pult uchun moslaydi (GitHub Actions ichida ishlaydi)
import os, sys

P = "android/app/src/main/AndroidManifest.xml"
s = open(P, encoding="utf-8").read()

def put_before_application(tag):
    global s
    s = s.replace("<application", tag + "\n    <application", 1)

for perm in ("android.permission.CAMERA", "android.permission.REQUEST_INSTALL_PACKAGES"):
    if perm not in s:
        put_before_application(f'<uses-permission android:name="{perm}" />')
if "android.hardware.camera" not in s:
    put_before_application('<uses-feature android:name="android.hardware.camera" android:required="false" />')
if "usesCleartextTraffic" not in s:
    s = s.replace("<application", '<application android:usesCleartextTraffic="true"', 1)
if "screenOrientation" not in s:
    s = s.replace("<activity", '<activity android:screenOrientation="sensorLandscape"', 1)
open(P, "w", encoding="utf-8").write(s)

assert "fileprovider" in s, "FileProvider manifestda topilmadi"
FP = "android/app/src/main/res/xml/file_paths.xml"
fp = open(FP, encoding="utf-8").read() if os.path.exists(FP) else ""
if "cache-path" not in fp:
    os.makedirs(os.path.dirname(FP), exist_ok=True)
    open(FP, "w", encoding="utf-8").write('<?xml version="1.0" encoding="utf-8"?>\n<paths>\n    <cache-path name="updates" path="." />\n    <external-path name="ext" path="." />\n</paths>\n')
print("manifest OK")
