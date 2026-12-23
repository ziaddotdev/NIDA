# NOTICE: المصادر والتراخيص

كل اللي تحت جاي من الريبو نفسه. لو حاجة اتغيرت في الكود، السطر بتاعها هنا لازم يتغير معاها.

## الخطوط

### Cairo، مدمج في التطبيق

- الملفات: `app/src/main/res/font/cairo_extralight.ttf` … `cairo_black.ttf` (٨ أوزان).
- الحقوق: © 2009 The Cairo Project Authors، <https://github.com/Gue3bara/Cairo>
- الترخيص: SIL Open Font License 1.1. النص الكامل في `Cairo/OFL.txt`.
- المصدر: Google Fonts (<https://fonts.google.com/specimen/Cairo>). المجلد `Cairo/` في الريبو فيه نفس الحزمة زي ما نزلت: الخط المتغير، والأوزان الثابتة، و`OFL.txt`، و`README.txt`.
- الـOFL بيسمح بالتضمين وإعادة التوزيع جوه تطبيق بشرط إن نص الرخصة يمشي مع الخط. `Cairo/OFL.txt` لازم يفضل في الريبو.
- التطبيق بيستخدمه في `app/src/main/java/com/ziadev/nida/ui/theme/Type.kt`.

### خط ثمانية (Thmanyah): مش جزء من التطبيق، ولازم يتشال من الريبو

- الملفات: مجلد `thmanyah typeface/` (Thmanyah Sans، Thmanyah Serif Display، Thmanyah Serif Text، OTF و WOFF2).
- الكود مش بيستخدمها: `Type.kt` بيبني كل الـtypography على Cairo، ومفيش أي إشارة لملفات ثمانية في الكود ولا في الموارد.
- ترخيص ثمانية (`font.thmanyah.com/licenses-en`) بيمنع إعادة التوزيع والرفع والاستضافة على أي سيرفر أو منصة، وبيقول إن الخط بيتحمّل من موقعه الرسمي بس. وجوده في ريبو عام مخالفة للترخيص، حتى لو التطبيق مش بيستخدمه.
- الإجراء: المجلد يتشال من الريبو قبل أي نشر. سطر الرخصة في شاشة الرخص جوه التطبيق (`settings_licences_body` في `strings.xml`) مبيذكرش ثمانية، فهو متوافق مع الوضع بعد الحذف.

## المكتبات

| المكتبة | الاستخدام | الترخيص |
| --- | --- | --- |
| `com.batoulapps.adhan:adhan2` 0.0.7 | حساب المواقيت (معادلات Jean Meeus) | MIT |
| AndroidX: core-ktx، core-splashscreen، activity-compose، lifecycle، compose (UI + Material 3 + graphics-shapes)، room، datastore-preferences، work-runtime-ktx | واجهة، تخزين، مهام خلفية | Apache 2.0 |
| Kotlin standard library و kotlinx.coroutines | اللغة والتزامن | Apache 2.0 |
| OkHttp 4.10.0 | تنزيل صوت الأذان | Apache 2.0 |
| Kotlin Symbol Processing (KSP) | معالجة Room | Apache 2.0 |
| Secrets Gradle Plugin 2.0.1 | قراءة `.env` | Apache 2.0 |
| Google Services Gradle Plugin 4.5.0 | مش مستخدم فعليًا (الـ`google-services.json` مش موجود) | Apache 2.0 |
| Robolectric 4.16.1 | اختبارات الوحدة | MIT |
| JUnit 4.13.2 | اختبارات | Eclipse Public License 1.0 |
| AndroidX Test (junit، runner، espresso، core) | اختبارات | Apache 2.0 |

## الصوت

صوت الأذان مش مدمج في التطبيق. بيتحمّل على جهاز المستخدم من المصدر اللي يختاره (`app/src/main/java/com/ziadev/nida/download/AdhanSource.kt`):

- **archive.org**: `https://archive.org/download/adhan_four_prayers/` (٥٣ ملف: أذان مصر، الحرم المكي، المسجد النبوي، وقرّاء). عناصر الأرشيف دي مفيهاش ترخيص معلن (`licenseurl` و`rights` فاضيين)، فهي مصدر للاستخدام الشخصي، مش مصدر مت cleared لإعادة التوزيع. التطبيق بينزّلها على جهاز المستخدم، ومبيعيدش توزيعها.
- **AlAdhan CDN**: `https://cdn.aladhan.com/audio/adhans/`. مفيش ترخيص معلن على الملفات.
- **IslamCan**: `https://www.islamcan.com/audio/adhan/`. مفيش ترخيص معلن.
- **لينك مخصص** أو **ملف من جهاز المستخدم**: المستخدم اللي بيختاره، ومسؤوليته.

### `app/src/main/res/raw/takbir_fallback.wav`

ملف تكبير ٤ ثواني، بيشتغل بدل الأذان لو مفيش صوت محمّل (`adhan_fallback_note` في `strings.xml`). **مصدره مش موثّق في الريبو**، مفيش في الملفات ولا في التعليقات أي إشارة لمين سجّله أو من فين جاي. لازم يتسجل مصدره هنا، أو يتستبدل بتسجيل أصلي، قبل النشر.

## بيانات المواقيت والمدن

- معادلات الحساب من `adhan2`، والزوايا وطرق الحساب معرّفة في `app/src/main/java/com/ziadev/nida/prayer/Methods.kt` (١٢ طريقة + زوايا مخصصة).
- قائمة المدن المدمجة في `app/src/main/java/com/ziadev/nida/data/CityTable.kt`. **مصدر إحداثيات المدن مش موثّق في الريبو**، يستاهل يتسجل هنا كمان.

## شاشة الرخص داخل التطبيق

`settings_licences_body` في `app/src/main/res/values/strings.xml` بتعرض: adhan2 (MIT)، Cairo (OFL 1.1)، ومصادر صوت الأذان. أي تغيير في الملف ده لازم يتطابق مع اللي فوق.
