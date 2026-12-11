# شظايا (Shazaya)

<div dir="rtl">

**شظايا** هو مدير وسائط مفتوح المصدر لأندرويد: ينزّل الفيديو والصوت والتدفقات المباشرة والصور والمستندات وملفات التورنت، يحفظ السجل محلياً، ويوفر خزنة مشفرة بالبصمة، ومتصفحاً خاصاً يكشف روابط التدفقات الخفية.

- صفر إعلانات · صفر تتبع · صفر تحليلات
- كل المعالجة تتم على الجهاز (On-device)
- لا يتصل إلا بمواقع المصدر مباشرة

## المزايا

- تحليل الروابط عبر محرك yt-dlp المدمج ودعم آلاف المواقع
- كشف تدفقات HLS/DASH/MP4/WebM عبر المتصفح الخاص
- تنزيل بجودات متعددة (4K/1080p/720p...) أو صوت فقط
- دعم التورنت والمغناطيس عبر libtorrent4j
- خزنة مشفرة AES-GCM بفتح بالبصمة/PIN وإخفاء الملفات من المعرض
- مشغل Media3 مع ترجمات وسرعات تشغيل وتشغيل خلفي
- استيراد cookies.txt لدعم المواقع المحمية
- واجهة عربية RTL كاملة + إنجليزية + فرنسية + تركية
- وضع داكن AMOLED + ألوان ديناميكية Material 3

## البناء

المتطلبات: Android Studio Koala أو أحدث، JDK 17، Android SDK 34.

```bash
git clone https://github.com/shazaya/shazaya.git
cd shazaya
gradle wrapper --gradle-version 8.7
./gradlew :app:assembleDebug
```

ملف APK الناتج في `app/build/outputs/apk/debug/`.

لإنشاء نسخة موقّعة للإصدار:

```bash
./gradlew :app:assembleRelease
```

## البنية التقنية

- Kotlin 1.9.24 + Jetpack Compose (BOM 2024.06.00)
- AGP 8.5.0 / Gradle 8.7
- Room 2.6.1 (KSP) · DataStore 1.1.1 · WorkManager 2.9.0
- Media3 1.3.1 · Hilt 2.51 · Coil 2.6.0
- yt-dlp-android (io.github.junkfood02.youtubedl-android) 0.18.1
- ffmpeg-kit-maintained (dev.ffmpegkit-maintained) 8.1.7
- libtorrent4j (org.libtorrent4j) 2.1.0-39
- Security-Crypto 1.1.0-alpha06 · Biometric 1.2.0-alpha05
- Jsoup 1.17.2 · OkHttp 4.12.0 · Accompanist Permissions 0.34.0

## الترخيص

مفتوح المصدر تحت رخصة **GPL-3.0** — انظر ملف [LICENSE](LICENSE).

</div>
