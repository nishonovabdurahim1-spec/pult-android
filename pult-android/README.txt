PULT - Android ilova (gorizontal, to'liq ekran, kamera bilan QR skaner, o'z-o'zini yangilash)

Repoda tuzilma:
  .github/workflows/build-apk.yml      (workflow, alohida beriladi)
  pult-android/...                     (shu papkadagi hamma fayllar)

1. Shu papkani repoga yuklang (android-patch papkasi bilan, ichidagi debug.keystore va patch_manifest.py ham).
2. Actions -> "Build APK" -> "Run workflow".
3. Tugagach "Pult-APK" ni yuklab oling (zip ichida Pult-YYMMDDHHMM.apk), telefonga o'rnating.
4. Birinchi QR skanerlashda kameraga ruxsat bering.

Yangilash (kabelsiz): yangi Pult-XXXXXXXXXX.apk ni kompyuterda "Yangilanish papkasi" (tray belgisi menyusi)ga tashlang,
telefonda Pult -> yuqoridagi ulanish belgisi -> ILOVA YANGILANISHI -> YANGILASH.

Eslatma: debug.keystore umumiy sinov kaliti. Do'konga chiqarishdan oldin alohida, maxfiy imzo kaliti yasaladi.
