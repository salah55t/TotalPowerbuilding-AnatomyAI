# القوة والتشريح AI — Total Powerbuilding & Anatomy AI

تطبيق أندرويد أصلي (Kotlin + Jetpack Compose) يعمل كمدرب شخصي عربي ذكي:
يعرض برنامج **Powerbuilding هجين من 8 أسابيع (PHAT/Powerbuilding — 4 أيام أسبوعياً)**
مبني بالكامل على ملف البيانات `assets/program.json`، مع مشغّل فيديو مدمج
(Media3 ExoPlayer) لشروح التشريح بأنيمي.

- **اللغة الأساسية**: العربية مع دعم RTL كامل (`supportsRtl="true"`، والنصوص كلها من string resources).
- **الثيم**: داكن افتراضياً بأسلوب الاستوديو (خلفية `#010106`، أزرق `#66B3FF`، ذهبي `#FFCF55`).
- **الحد الأدنى**: minSdk 26 / targetSdk 35 / compileSdk 35.

---

## المتطلبات

- Android Studio Ladybug (2024.2.1) أو أحدث.
- JDK 17 (مضمّن في Android Studio).
- اتصال بالإنترنت عند أول مزامنة لتنزيل الاعتماديات.

## فتح المشروع خطوة بخطوة

1. افتح Android Studio ثم `File > Open` واختر مجلد المشروع `android-app/`.
2. انتظر مزامنة Gradle — الـ wrapper مضمّن بالكامل (`gradlew` +
   `gradle/wrapper/gradle-wrapper.jar`) ويستخدم Gradle 8.9 تلقائياً.
3. بعد نجاح المزامنة: `Run ▶` لتشغيل التطبيق على جهاز/محاكي API 26+.

### أوامر البناء من الطرفية

```bash
# نسخة Debug
./gradlew assembleDebug

# نسخة Release (مضغوطة بـ R8 مع قواعد kotlinx.serialization)
./gradlew assembleRelease

# تنظيف
./gradlew clean
```

> أول تشغيل يحتاج اتصالاً بالإنترنت لتنزيل اعتماديات Gradle من Google/Maven.

---

## البناء المستمر (GitHub Actions)

المستودع يتضمن workflow جاهز في `.github/workflows/build-apk.yml`: عند كل Push
على `main` (أو يدوياً من تبويب Actions عبر `workflow_dispatch`) يُبنى APK تلقائياً
ويُرفع كـ Artifact باسم `TotalPowerbuilding-debug-apk` — يمكنك تنزيله من صفحة
الـ Action دون أي إعداد محلي.

---

## مكان الفيديوهات والبيانات

| العنصر | المسار |
|---|---|
| بيانات البرنامج (8 أسابيع، كتلتان، 4 أيام، تمارين مع `rx` لكل كتلة، قواعد التدرج، الإرشادات، خريطة عضلة→فيديو) | `app/src/main/assets/program.json` |
| فيديو شرح الظهر (عربي) | `app/src/main/assets/videos/ar-back.mp4` |
| فيديو شرح الأكتاف | `app/src/main/assets/videos/en-shoulders.mp4` |

الفيديوهات مضمّنة بالفعل في `app/src/main/assets/videos/` بنفس الأسماء الموجودة في
`muscle_video_map` داخل `program.json`. لإضافة عضلة جديدة: ضع ملف الفيديو في
المجلد نفسه وأضف سطراً في الخريطة.

### التوسعة المستقبلية: البث عبر الإنترنت

`PlayerScreen` يتعرف تلقائياً على القيم التي تبدأ بـ `http://` أو `https://` في
`muscle_video_map` ويشغّلها كبث مباشر بدلاً من ملف مدمج — أي أن استبدال
`"ar-back.mp4"` برابط مثل `"https://cdn.example.com/ar-back.mp4"` يعمل بدون أي
تغيير في الكود (صلاحية `INTERNET` مضافة في الـ Manifest بالفعل).
قوائم الشاشة تعرض حالة كل فيديو: «مدمج ومتوفر» أو «غير مدمج»، والمشغّل يعرض
رسالة خطأ مع زر «إعادة المحاولة» عند فشل التشغيل.

---

## الشاشات (Navigation Compose — 5 وجهات)

1. **الرئيسية (`home`)**: عنوان التطبيق، بطاقة ملخص البرنامج (الاسم، 8 أسابيع، 4 أيام/أسبوع، الكتلتان بأهدافهما، التوزيع الأسبوعي المقترح)، منتقي الأسبوع 1–8 مع مؤشر الكتلة الحالية وهدفها وملاحظة الأسبوع، صف «ابدأ اليوم» للأيام الأربعة، بطاقة تنقل لفيديوهات التشريح، ركائز المنهجية الثلاث (قوة/تضخيم/تحمل بالتكرارات والحِمل والراحة و RPE)، قاعدة التدرج المزدوج، وإرشادات البرنامج.
2. **البرنامج (`program`)**: خط زمني للأسابيع 1–8 مرمّز بألوان الكتل مع مفتاح ألوان، وقائمة الأيام الأربعة (الاسم عربي + إنجليزي + العضلات المستهدفة) — الضغط يفتح تفاصيل اليوم في الأسبوع المختار.
3. **تفاصيل اليوم (`day/{dayId}?week={week}`)**: أقسام اليوم برؤوس ملوّنة (القوة = أحمر مائل للتزر، التضخيم = ذهبي، التحمل = أخضر نعناعي)، كل تمرين بطاقة تعرض الاسم العربي والإنجليزي التشريحي، والمجموعات×التكرارات والحِمل والراحة وفق `rx` الخاصة بكتلة الأسبوع المختار، وتلميح الأداء، وخانة «تم» محفوظة في SharedPreferences (المفتاح `done_{week}_{dayId}_{exerciseIndex}`) مع ملخص تقدم «3/12 تم» وشريط تقدم، وزر شاهد فيديو التشريح إن وُجد حقل `video` لليوم.
4. **فيديوهات التشريح (`videos`)**: قائمة مبنية من `muscle_video_map` مع اسم العضلة عربي/إنجليزي وحالة التوفر، وملاحظة البث من JSON.
5. **المشغّل (`video/{assetName}?muscle={muscle}`)**: Media3 ExoPlayer يشغّل `asset:///videos/<assetName>` داخل `PlayerView` (AndroidView)، مع إبقاء الشاشة مضاءة (`FLAG_KEEP_SCREEN_ON`)، إيقاف/استئناف مع دورة حياة النشاط، شريط عنوان، وإفلات المشغّل في `onDispose` من `DisposableEffect`، وشاشة خطأ عند غياب الملف.

---

## البنية المعمارية (MVVM-lite بدون Hilt)

```
app/src/main/java/com/totalpower/anatomy/
├── MainActivity.kt          # نشاط واحد + enableEdgeToEdge + Compose
├── TotalPowerApp.kt         # Application + AppContainer (حقن يدوي)
├── Theme.kt                 # ثيم داكن دائم + ألوان الاستوديو + Typography
├── Navigation.kt            # Routes + AppRoot (Scaffold + NavigationBar) + NavHost
├── model/
│   └── ProgramModels.kt     # @Serializable data classes مطابقة لـ program.json + دوال مساعدة
├── data/
│   ├── ProgramRepository.kt # قراءة assets/program.json مرة واحدة (kotlinx.serialization، Json{ignoreUnknownKeys=true}) + StateFlow
│   └── CompletionStore.kt   # علامات «تم» في SharedPreferences
└── ui/
    ├── HomeViewModel.kt / ProgramViewModel.kt / DayDetailViewModel.kt / VideosViewModel.kt
    ├── HomeScreen.kt / ProgramScreen.kt / DayDetailScreen.kt / VideosScreen.kt / PlayerScreen.kt
    └── components/CommonComponents.kt  # رؤوس، حالات تحميل/خطأ، شرائح، شرائح أسابيع، ألوان الأقسام وأسماء العضلات
```

- **الحالة**: كل ViewModel يعرض `StateFlow` لحالة UI مغلّفة بـ `sealed interface`
  (Loading / Content / Error)، وتجمع الشاشات عبر `collectAsStateWithLifecycle()`.
- **الحقن اليدوي**: `TotalPowerApp` ينشئ `AppContainer`، وكل ViewModel لديه
  `Factory` (بـ `viewModelFactory/initializer`) يقرأ الحاوية من `APPLICATION_KEY`.
- **الملاحظة**: اختير `SharedPreferences` للعلامات عمداً كمتطلب MVP؛ عند التوسّع
  يُنصح بالانتقال إلى DataStore.

## كيفية التوسعة

- **تمارين/أسابيع/كتل جديدة**: عدّل `app/src/main/assets/program.json` فقط —
  لا توجد تمارين مكتوبة داخل كود Kotlin؛ كل شيء يُعرض ديناميكياً من JSON.
- **فيديوهات جديدة**: أضف سطراً في `muscle_video_map` (العضلة → اسم ملف أو رابط)
  وضع الملف في `assets/videos/`، وأضف مفتاح العضلة إلى `MuscleLabelRes` في
  `CommonComponents.kt` لعرض اسمها بالعربية.
- **لغات إضافية**: أضف مجلد `values-xx/strings.xml`؛ الأسماء العربية للتمارين
  تأتي من JSON نفسه.
