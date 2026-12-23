# نداء: التايبوغرافي

**قرار واحد، والباقي تفاصيله.** الخط هو **خط ثمانية**: `Thmanyah Serif Display` للعناوين، `Thmanyah Serif Text` للنصوص والمواقيت، خمسة أوزان لكل عائلة، ملفات **OTF** زي ما هي. مفيش تحويل، مفيش TTF، مفيش `woff2`.

الملف ده بيحلّ محل بوليتات الخط في §7.2 من السبيك، وبيسيب قواعد العربي في §7.2 زي ما هي (ماعدا الأرقام، تحت).

---

## 0. ينفع في تطبيق أندرويد ولا لأ؟ ينفع.

خط ثمانية بيتنزّل **OTF بس** (سؤالهم الرسمي: "available only in OpenType (OTF) format. A TTF version is not currently available")، وأندرويد بيقرا `.otf` من `res/font` زي `.ttf` بالظبط، فمفيش أي تحويل مطلوب، وده مهم، لأن الترخيص بيمنع التحويل أصلاً.

الجملة اللي في الـFAQ بتاعتهم ("does not support installation on iOS or Android") عن **تثبيت** الخط كنظام على الموبايل، مش عن تضمينه جوه تطبيق. والترخيص نفسه بيسمح صريح بـ`Embed the Font Software in ... mobile applications ... as part of a compiled, packaged, or obfuscated product`.

الحاجة الوحيدة اللي لازم تاخد بالك منها: الـAPK بيتفكّ، فأي حد معاه الملف يقدر يستخرج الـOTF منه. تطبيق شخصي على موبايلك = مفيش مشكلة. لو هتنشره أو تبعته لحد، اقرأ آخر قسم قبل ما تعمل كده.

---

## 1. اللي بيتنزّل بالظبط

**منين:** `font.thmanyah.com` → زر «تحميل الخط» → تحط إيميلك → يوصلك زيب فيه الملفات. مفيش مكان تاني. النسخ اللي على GitHub وCDN وجرائد الخطوط كلها إعادة توزيع (ممنوعة في الترخيص)، وأغلبها `woff2` اللي أندرويد مش بيقراه أصلاً.

**العائلات، خمسة أوزان لكل واحدة (15 ملف):**

| العائلة | الاسم في الكود | الاستخدام |
|---|---|---|
| خط ثمانية للعناوين | `Thmanyah Serif Display` | العناوين، اسم الصلاة الجاية، العدّاد، الوردمارك |
| خط ثمانية للنصوص | `Thmanyah Serif Text` | النصوص، صفوف المواقيت، الكابشن، الأزرار |
| خط ثمانية الرقمي | `Thmanyah Sans` | مش مستخدم في نداء |

**الأوزان:** `300 Light` (رفيع) · `400 Regular` (عادي) · `500 Medium` (متوسط) · `700 Bold` (سميك) · `900 Black` (ثقيل).

**الصيغة:** OTF فقط. تاخد الـOTF زي ما هو، وتسمّيه باسم يرضي أندرويد وقت ما تحطه في `res/font` (حروف صغيرة وأندر سكور). ده تغيير في اسم الملف على القرص، مش في الخط نفسه: جداول الأسماء جوه الملف متتلمسش، والاسم الأصلي بيفضل زي ما هو في شاشة الرخص.

**الملفات اللي هتشحنها: خمسة بس:**

| الملف في `res/font` | من الزيب |
|---|---|
| `thmanyah_serif_display_regular.otf` | Serif Display / Regular 400 |
| `thmanyah_serif_display_medium.otf` | Serif Display / Medium 500 |
| `thmanyah_serif_display_bold.otf` | Serif Display / Bold 700 |
| `thmanyah_serif_text_regular.otf` | Serif Text / Regular 400 |
| `thmanyah_serif_text_medium.otf` | Serif Text / Medium 500 |

خمسة ملفات، حوالي 1.2 ميجا في الـAPK. متشحنش الـLight والـBlack والـSans طول ما الجدول تحت مش بيستخدمهم، ومتسيبهاش معلّقة في المشروع من غير ما تتستخدم.

---

## 2. الخمسة أوزان، والتلاتة اللي هتستخدمهم فعلاً

الأوزان الخمسة حقيقية، يعني مفيش حاجة هتتعمل بالـfake bold. بس نظام تايبوغرافي محترم بيلعب في حدود تلات أوزان، وده اللي بيحصل هنا:

- **400**: النص، صفوف المواقيت، العدّاد. وزن الكتاب.
- **500**: التمييز الوحيد المسموح: الوقت في صف الميقات، الأزرار، عناوين الأقسام.
- **700**: العناوين واسم الصلاة الجاية والوردمارك.
- **300**: رفيع أوي على خلفية ورقية عند 13sp، الأسطر بتبقى باهتة. متستخدمهوش.
- **900**: تقيل أوي في العربي على أحجام الواجهة، الفراغات الداخلية للحروف بتقفل. متستخدمهوش.

القاعدة اللي بتحمي كل ده: **أي وزن تطلبه لازم يكون ملفه موجود.** `FontWeight(600)` مش موجود في العائلة، وCompose لما يلاقي وزن ناقص بيصنّعه (fake bold)، والصناعة دي في العربي بتسدّ الفراغات الداخلية وتكسر الوصل. عشان كده: 400 و500 و700 وبس.

---

## 3. جدول الأدوار

| الدور | العائلة | الوزن | الحجم | ارتفاع السطر | tracking |
|---|---|---|---|---|---|
| اسم الصلاة الجاية (المغرب) | Display | 700 | 34sp | 42sp | 0 |
| أرقام العدّاد (42) | Display | 400 | 56sp | 60sp | 0 |
| وحدة العدّاد (دقيقة) | Text | 400 | 15sp | 20sp | 0 |
| صف الميقات: الاسم (المغرب) | Text | 400 | 17sp | 26sp | 0 |
| صف الميقات: الوقت (5:12) | Text | 500 | 17sp | 26sp | 0 |
| عنوان شاشة (المواقيت، الإعدادات) | Display | 700 | 24sp | 30sp | 0 |
| عنوان قسم (النهاردة، بكرة) | Display | 500 | 13sp | 18sp | 0 |
| نص عادي | Text | 400 | 15sp | 26sp | 0 |
| كابشن ورسالة حالة (مفيش تنبيهات شغالة دلوقتي) | Text | 400 | 13sp | 20sp | 0 |
| أزرار | Text | 500 | 15sp | 20sp | 0 |
| الوردمارك (سبلاش وأيقونة) | Display | 700 | vector / 96dp | - | 0 |

النسب: النص 15/26 = **1.73**، العناوين 34/42 = **1.24**، العدّاد 56/60 = **1.07** (استثناء، سطر واحد أرقام من غير حروف نازلة، فمش محتاج ارتفاع).

العدّاد هو الحاجة الوحيدة اللي بتخرج عن سلم §7.2، وده مقصود: رقم واحد كبير بيتقري في لمحة، وارتفاع سطر 1.25 كان هيخلي الـring حواليه فاضي من فوق ومن تحت.

---

## 4. العربي، بالتحديد

**ارتفاع السطر.** 1.65–1.75 للنص، 1.25 للعناوين، زي §7.2. اكتب الارتفاع بـ`sp` مش بـ`dp`، لأن الـ`dp` مش بيتحرك مع font scale والنص بيتزنق.

**مفيش letter spacing. خالص.** `letterSpacing = 0.sp` في كل `TextStyle`، من غير استثناء. أي tracking بيفكّ الوصل بين الحروف ويخلي الكلمة شكلها مقطّعة، والكشيدة بتاعت ثمانية (اللي بتتفتح بالـliga) ملهاش لازمة في واجهة. وعشان العربي ملهوش capital letters، الفصل بين الأقسام بيتعمل بخط رفيع 1px ولون `inkMuted`، مش بمسافات بين الحروف.

**مفيش bold مصطنع.** كل وزن في الجدول ملفه موجود، وده اللي بيمنع الـsynthesis. لو ضفت نص محتاج تمييز، استخدم 500 أو اللون، مش `FontWeight.Bold` على عائلة مش شايلة 700. ومفيش italic: العائلة مفيهاش ملفات italic، والخط المائل في العربي غلط أصلاً.

**الأرقام: لاتينية (05:15).** قرار واحد في كل الشاشات. الأسباب: عمود المواقيت بيتقارن بجدول الجامع المطبوع، والأرقام اللاتينية عرضها ثابت فبتصطف في عمود من غير حيلة؛ وده كمان اللي §7.2 بيقوله ("numerals in Latin form by default").

فيه تعارض صغير لازم يتصلّح في السبيك نفسه: مثال النص في §7.6 مكتوب «المغرب بعد ٤٢ دقيقة» بأرقام هندية. يا يتغيّر لـ«42»، يا القاعدة تتغيّر، بس متخلطش الاتنين في نفس الشاشة. الحاجة الوحيدة اللي تتغيّر لو قررت تعكس القرار هي دالة فورمات واحدة بتلف كل الأرقام، عشان تفضل نقطة واحدة.

**عند font scale 2.0.** النص والكابشن والأزرار لازم يكبروا عادي: مفيش ارتفاع ثابت على أي `Text`، ومفيش `maxLines` على النص العادي، والشاشة بتعمل scroll. الاستثناء الوحيد العدّاد: 56sp × 2 = 112sp، وده ياكل الشاشة كلها. عشان كده سقف عند 1.3×:

```kotlin
val d = LocalDensity.current
val countdownSize = with(d) { (56f * d.fontScale.coerceAtMost(1.3f)).dp.toSp() }
```

`toSp()` بيقسم على الـfontScale، فالنتيجة إن الرقم بيكبر مع الإعداد لحد 1.3× وبعدها بيقف. باقي الشاشة تكبر لـ2× عادي، وصفوف المواقيت تفضل 48dp على الأقل للمس.

---

## 5. التركيب في Compose

### 5.1 الملفات

الخمسة ملفات في `app/src/main/res/font/`، بالأسماء اللي في الجدول فوق. أندرويد بيقرا `.ttf` و`.ttc` و`.otf`، ومش بيقرا `woff2`، فلو لقيت `woff2` في أي حزمة، دي حزمة ويب ومش هتشتغل هنا.

### 5.2 العائلات

```kotlin
// ui/theme/Type.kt
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

val ThmanyahDisplay = FontFamily(
    Font(R.font.thmanyah_serif_display_regular, FontWeight.Normal),
    Font(R.font.thmanyah_serif_display_medium,  FontWeight.Medium),
    Font(R.font.thmanyah_serif_display_bold,    FontWeight.Bold),
)

val ThmanyahText = FontFamily(
    Font(R.font.thmanyah_serif_text_regular, FontWeight.Normal),
    Font(R.font.thmanyah_serif_text_medium,  FontWeight.Medium),
)
```

اللي بتعلنه هو اللي انت شاحنه بس. مفيش `Light`، مفيش `Black`، مفيش `FontStyle.Italic`.

### 5.3 الـTypography

```kotlin
private val NoPad  = PlatformTextStyle(includeFontPadding = false)
private val Trim   = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
private val TrimBoth = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)

val NidaTypography = Typography(
    // العدّاد
    displayLarge = TextStyle(
        fontFamily = ThmanyahDisplay, fontWeight = FontWeight.Normal,
        fontSize = 56.sp, lineHeight = 60.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = TrimBoth,
    ),
    // اسم الصلاة الجاية
    headlineLarge = TextStyle(
        fontFamily = ThmanyahDisplay, fontWeight = FontWeight.Bold,
        fontSize = 34.sp, lineHeight = 42.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // عنوان الشاشة
    titleLarge = TextStyle(
        fontFamily = ThmanyahDisplay, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // عنوان قسم
    titleSmall = TextStyle(
        fontFamily = ThmanyahDisplay, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // صفوف المواقيت والنص
    bodyLarge = TextStyle(
        fontFamily = ThmanyahText, fontWeight = FontWeight.Normal,
        fontSize = 17.sp, lineHeight = 26.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // نص ثانوي
    bodyMedium = TextStyle(
        fontFamily = ThmanyahText, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 26.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // أزرار
    labelLarge = TextStyle(
        fontFamily = ThmanyahText, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
    // كابشن ورسائل حالة
    labelMedium = TextStyle(
        fontFamily = ThmanyahText, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp,
        platformStyle = NoPad, lineHeightStyle = Trim,
    ),
)
```

بعد كده `MaterialTheme(typography = NidaTypography, ...)`، وكل `Text` من غير `style` بياخد `LocalTextStyle` من الثيم، وكل كومبوننت من Material 3 (Button, TextField, TopAppBar) بياخد من الـslots دي. الوقت في صف الميقات: `style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)`.

### 5.4 غلطة الـfont padding

أشهر غلطة، واللي بتخلي كل حاجة "مش مظبوطة" من غير ما تعرف ليه: تسيب `includeFontPadding` على حاله وتظبط `lineHeight` بالأرقام. الحشو ده بيتحسب من **مقاييس الخط نفسه** (ascent و descent اللي جوه الملف)، مش من الـ`lineHeight` اللي انت كاتبه، فالنتيجة إن كل `Text` بيطلع أطول من اللازم، والـhairlines والـring وكل محاذاة بصرية بتتزح 4–8dp في اتجاه واحد.

الحل، وهو اللي في الكود فوق: `platformStyle = PlatformTextStyle(includeFontPadding = false)` في كل `TextStyle`، ومعاها `lineHeightStyle`. للنص اللي سطر واحد زي العدّاد، `Trim.Both` بيقص الزيادة من فوق ومن تحت فالرقم بيتوسّط في الـring بصريًا. للنص المتعدد، `Trim.None` مع `Alignment.Center` بيوزّع المسافة بالتساوي.

وغلطة تانية صغيرة: تحط `Modifier.height()` على صف فيه نص. ارتفاع الصف من الحشو والـ`minHeight`، والنص ياخد اللي هو محتاجه.

**حاجتين مش متأكد منهم من غير ملفات الخط** (الترخيص بيمنعني أنزّلها، فمش شفت الملف): هل فيه أرقام لاتينية وهندية الاتنين، وهل فيه `tnum`. جرّبهم في دقيقة بعد ما تنزّل الزيب:

```bash
python3 -c "from fontTools.ttLib import TTFont as T; f=T('thmanyah-serif-display-Regular.otf'); print(f['maxp'].numGlyphs, f['hhea'].ascender, f['hhea'].descender, f['head'].unitsPerEm, sorted({r.FeatureTag for r in f['GSUB'].table.FeatureList.FeatureRecord}))"
```

لو مفيش `tnum`، متحاولش تصلّح العمود بـ`letterSpacing`: ادي الوقت عمود بعرض ثابت و`TextAlign.End` وخلاص.

---

## 6. الترخيص

ده نص ترخيصهم بالحرف، من `font.thmanyah.com/licenses-en`:

> Copyright © 2016, Thmanyah Publishing and Distribution (https://thmanyah.com/, ask@thmanyah.com), with Reserved Font Name "thmanyah".

**المسموح:**

> - Use the Font Software for personal projects.
> - Use the Font Software commercially in logos, branding, websites, applications, printed materials, and any other design work.
> - Embed the Font Software in documents, applications, or products you create.
> - Embed the Font Software in websites, web applications, mobile applications, or software products only as part of a compiled, packaged, or obfuscated product.

**الممنوع:**

> - Redistribute, share, upload, host, or make the Font Software available for download on any website, server, digital platform, or file-sharing service. The Font Software may only be downloaded from the official thmanyah website (font.thmanyah.com) and used on your own devices and projects.
> - Make the Font Software available in any manner that allows end users or third parties to extract, download, access, reuse, or redistribute the Font Software independently as font files, including through web embedding, applications, or software products.
> - Modify, edit, adapt, translate, or reverse-engineer the Font Software in any way.
> - Create Derivative Works or republish the Font Software as a new or different font.
> - Remove, alter, or obscure any copyright notices, trademarks, or identifying marks in the Font Software.
> - Claim authorship, design credit, or ownership for the Font Software or represent it as your own work.

وكمان: ممنوع تستخدم اسم ثمانية أو هويتها بشكل يوحي بالتأييد أو الشراكة، إلا في حدود التعريف بالخط نفسه.

**اللي ده معناه للتطبيق، تلات حاجات:**

1. **التضمين جوه الـAPK مسموح صريح**: "as part of a compiled, packaged, or obfuscated product". تطبيقك شخصي، وده بالظبط اللي الترخيص بيغطيه.
2. **التحويل والتعديل والـsubsetting ممنوعين.** عشان كده الـOTF بيتحط زي ما هو: مفيش TTF، مفيش `woff2`، مفيش قص للحروف اللي مش مستخدمة، مفيش إعادة تسمية للخط جوه الملف. وده كمان سبب تقني: أي subsetting لخط عربي بيكسر الـshaping.
3. **لو الـAPK خرج من موبايلك، الحد ده بيتكسر.** أي حد معاه الـAPK يقدر يفكّه وياخد الـOTF، والبند التاني فوق بيمنع صريح إن الملفات تبقى متاحة للاستخراج "including through ... applications". طول ما هو على موبايلك: مفيش مشكلة. لو نويت تنشره أو تبعته لحد، ابعت لـ`Ask@thmanyah.com` وخذ موافقة مكتوبة الأول، وإلا الشكل الآمن إنك تنشر بـAmiri.

**سطر شاشة الرخص، بالحرف:**

```
خط ثمانية: Thmanyah Serif Display, Thmanyah Serif Text
© 2016 Thmanyah Publishing and Distribution. Reserved Font Name "thmanyah".
الخط مستخدم كما هو، بموجب ترخيص خط ثمانية: font.thmanyah.com/licenses
لا يُعاد توزيعه ولا يُعدَّل.
```

الترخيص مش بيطلب منك تحط نصه في التطبيق؛ اللي بيطلبه إن إشعارات الحقوق تفضل جوه الملفات ومتدّعيش الملكية. السطر ده كفاية وزيادة. ومتحطش ملفات الخط في ريبو (حتى خاص، أحسن)، ولا ترفعها على Drive أو CDN، ولا تبعت الزيب لحد.

---

## 7. لو رجع لأميري في يوم

لو حسّ إنه عايز متن مختلف، البديل الوحيد اللي بيغيّر الإحساس فعلاً هو **Amiri** v1.003 (13 يونيو 2025)، `github.com/aliftype/amiri` → `Amiri-1.003.zip` (1,033,533 بايت)، وجواه `Amiri-Regular.ttf` (437,780) و`Amiri-Bold.ttf` (414,560) ومعاهم Italic وBoldItalic وAmiriQuran. **TTF** فبيتشحن زي ما هو، ورخصته **SIL OFL 1.1**: تسمح بالتضمين والتعديل وإعادة التوزيع جوه تطبيق، بشرط إن الإشعار والرخصة يمشوا مع الخط (`OFL.txt` في شاشة الرخص) ومتبيعهوش لوحده. الثمن: وزنين بس (400 و700)، فالـ500 بيختفي من الجدول، وارتفاع السطر يطلع لـ1.85–1.95 لأن صندوقه الطبيعي 1.758em. سطر الرخصة بتاعه: `Copyright 2010-2022 The Amiri Project Authors (https://github.com/aliftype/amiri).`، ولو استخدمته، سيب اسمه زي ما هو ومتعملوش subset.

---

## 8. خصائص الخط الأصلية (من دليل جماليات ثمانية)

دليلهم الرسمي بيشرح خاصيتين مدفونين جوه الخط نفسه، مش في التصميم بس. الاتنين بيتفعّلوا من جداول الـOpenType، يعني من الكود عادي من غير أي ملف زيادة.

**أ. الأحرف المرسلة.** بتتفعّل من `Stylistic Alternates` في أدوبي، ومن `Stylistic alternates` في فيكما. في أندرويد دي خاصية `salt`:

```kotlin
TextStyle(fontFeatureSettings = "salt")
```

قواعدهم: متنستخدمهاش كتير في الجملة الواحدة، ومتستخدمش في كلمتين متجاورتين. في نداء دي حاجة سبلاش ووردمارك بس. متقربش منها في العدّاد ولا صفوف المواقيت ولا الأزرار، لأن الحرف بيتفتح على مساحة مش محسوبة وساعتها الأرقام والعربي بيتلخبطوا في نفس السطر.

**ب. الفتحة الممتدة.** بتتفعّل من `Stylistic Sets`، والرقم بيتحدد على حسب عدد الكشيدة المائلة في الكلمة. في فيكما بتظهر بأسماء `fatha-ar-01` لحد `fatha-ar-05` ومعاها `Stylistic set 8`.

```kotlin
TextStyle(fontFeatureSettings = "ss01")
```

مهم: متفترضش إن `ss01` هو أول واحد في اللستة. اقرأ أسماء الـsets من الملف نفسه قبل ما تعتمد على رقم:

```bash
python3 -c "from fontTools.ttLib import TTFont; f=TTFont('thmanyah_serif_text_regular.otf'); [print(n.nameID, n.toUnicode()) for n in f['name'].names if 256 <= n.nameID <= 269]"
```

اللي هيطلعلك بالاسم هو اللي بتشوفه في فيكما. اللي مالوش اسم يبقى set فاضي، متستدعيهوش.

وفي نداء مش محتاجها أصلاً: نصوصك مش مشكّلة، فالفتحة مش موجودة عشان تتمدد. سيبها موثّقة هنا وخلاص.

**ج. الكشيدة المائلة.** قواعدهم حرفياً: تُستخدم فقط بين الحرف الأخير واللي قبله، ومتتكررش في الكلمة الواحدة، ومتستخدمش لأقصى حد ليها، ومتتكررش كتير في الجملة.

الحكم في نداء: صفر كشيدة في الواجهة. الكشيدة زخرفة تحرير بيديرها مصمم، وكل نص في نداء جاي من داتا مش من تحرير. أي سطر فيه كشيدة هتبان غلط أول ما الداتا تتغيّر.

**د. رمز الريال السعودي.** الخط فيه ليجامنت لـ«ر.س» بيطلع الرمز الجديد بتاعهم. مش محتاجه في نداء، ومتعملوش تريجر بالغلط في أي نص.

كل اللي فوق بيشتغل على نفس الـOTF اللي هتشحنه. مفيش نسخة تانية من الخط بتدعمه.

---

## 9. متعملش

- متحوّلش الـOTF لـTTF ولا لـ`woff2`، ومتعملش subsetting. ممنوع في الترخيص، وبيكسر الوصل في العربي.
- متجيبش الخط من أي مكان غير `font.thmanyah.com`.
- متبعتش ملفات الخط لحد، ولا ترفعها على ريبو أو Drive أو CDN.
- متحطش `letterSpacing` على عربي، ولا `justify`، ولا كشيدة في واجهة.
- متطلبش `FontWeight(600)`، ولا `Bold` على عائلة مش شايلة 700.
- متستخدمش italic على عربي.
- متحطش ارتفاع ثابت أو `maxLines` على نص عادي.
- متستخدمش `FontFamily.Serif` وتفتكر إنه fallback مقبول للتصميم ده.
- متخلطش أرقام لاتينية وهندية في نفس الشاشة.
- متستخدمش اسم ثمانية أو شعارها كهوية للتطبيق.
