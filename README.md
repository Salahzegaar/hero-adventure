# مغامرة البطل - Hero Adventure

لعبة أندرويد ثنائية الأبعاد (2D) خفيفة وممتعة، مكتوبة بـ **LibGDX** بلغة Java.

## المميزات

- ✅ **رسومات جميلة وبسيطة** - رسومات إجرائية ملونة وخفيفة
- ✅ **تحكم سهل باللمس** - أزرار يسار/يمين/قفز كبيرة وواضحة
- ✅ **10 مراحل تزداد صعوبتها** - منصات أكثر، أعداء أكثر، مسافات أبعد
- ✅ **نظام العملات والنقاط** - اجمع العملات، اقفز على الأعداء، احصل على أعلى النقاط
- ✅ **أعداء وعقبات متنوعة** - أعداء يتحركون أفقياً، حفر، منصات متغيرة
- ✅ **مؤثرات صوتية** - قفز، عملات، ضرر، تعزيز، موسيقى خلفية
- ✅ **قائمة رئيسية وإيقاف مؤقت** - ابدأ، مراحل، إعدادات، خروج
- ✅ **حفظ تلقائي للتقدم** - أعلى نتيجة، عملات إجمالية، مراحل مفتوحة، إعدادات صوت
- ✅ **دعم العربية الكامل** - RTL، خطوط عربية، نصوص مترجمة
- ✅ **بدون إنترنت، بدون إعلانات** - تعمل بالكامل أوفلاين
- ✅ **APK صغير (< 15 MB)** - محسن بـ ProGuard/R8

## المتطلبات

- Android 8.0 (API 26) أو أحدث
- مساحة تخزين ~15 MB

## بناء المشروع

### باستخدام Android Studio (الأسهل)
1. افتح Android Studio
2. اختر "Open" ووجه إلى مجلد المشروع `/tmp/hero-adventure`
3. انتظر مزامنة Gradle
4. اضغط **Build → Build Bundle(s) / APK(s) → Build APK(s)**

### باستخدام سطر الأوامر
```bash
cd /tmp/hero-adventure
./build_apk.sh
```

أو مباشرة مع Gradle:
```bash
cd /tmp/hero-adventure
gradle :android:assembleDebug
gradle :android:assembleRelease
```

### APK الجاهز
بعد البناء، ستجد الملفات في:
- `build_output/hero-adventure-debug.apk` (للاختبار)
- `build_output/hero-adventure-release.apk` (للنشر)

## التثبيت على الجهاز

```bash
adb install build_output/hero-adventure-debug.apk
```

أو انقل ملف APK إلى الهاتف وثبته يدوياً.

## هيكل المشروع

```
hero-adventure/
├── android/                 # مشروع Android
│   ├── src/main/
│   │   ├── java/com/hero/adventure/AndroidLauncher.java
│   │   ├── AndroidManifest.xml
│   │   ├── res/values/strings.xml        # English
│   │   ├── res/values-ar/strings.xml     # Arabic (RTL)
│   │   └── res/values/themes.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── core/                    # كود اللعبة المشترك
│   ├── src/main/java/com/hero/adventure/
│   │   ├── HeroAdventure.java           # الفئة الرئيسية
│   │   ├── GameProgress.java            # حفظ التقدم
│   │   └── screens/
│   │       ├── BaseScreen.java
│   │       ├── MainMenuScreen.java
│   │       ├── LevelSelectScreen.java
│   │       ├── SettingsScreen.java
│   │       └── GameScreen.java          # منطق اللعب
│   ├── src/main/assets/
│   │   ├── images/       # صور أزرار، عملات، أعداء، بطل
│   │   ├── sounds/       # تأثيرات صوتية (Ogg)
│   │   ├── music/        # موسيقى خلفية
│   │   └── fonts/        # خط عربي
│   └── build.gradle
├── build.gradle             # إعدادات المشروع الجذرية
├── settings.gradle
├── generate_assets.py       # مولد الأصول (صور، أصوات)
├── build_apk.sh            # سكريپت البناء
└── README.md
```

## طريقة اللعب

1. **الحركة**: اضغط زر السهم الأيسر/الأيمن للتنقل
2. **القفز**: اضغط زر القفز (السهم لأعلى) - يعمل فقط على الأرض
3. **اجمع العملات** (🪙) لزيادة النقاط
4. **اقفز على الأعداء** (🟣) لهزيمتهم وكسب نقاط إضافية
5. **تجنب السقوط** في الحفر - تفقد قلباً عند السقوط
6. **الوصول للعلم** في نهاية المرحلة للفوز وفتح المرحلة التالية

## الإعدادات

- **الموسيقى**: التحكم في مستوى موسيقى الخلفية
- **المؤثرات**: التحكم في مستوى الأصوات (قفز، عملات، ضرر)
- **إعادة تعيين**: مسح كل التقدم والبدء من الصفر

## التقنيات المستخدمة

- **LibGDX 1.12.1** - إطار عمل ألعاب خفيف ومتعدد المنصات
- **Box2D** - فيزيائيات (مضمن في LibGDX)
- **Gradle 8.5** - نظام البناء
- **ProGuard/R8** - تصغير وتحسين الكود
- **Android SDK 34** - هدف التجميع

## الترخيص

هذا المشروع مفتوح المصدر ومتاح للاستخدام الحر والتعديل.

---

**استمتع باللعب! 🎮**