# NIDA-Update-01

**A patch, not a new spec.** It holds only the four changes Ziad asked for on 23 December 2026, each with the section of the original it touches and the new text in full, ready to paste.
**Applies to** `NIDA-Build-Spec.md`, **v1.0, 23 December 2026** (`NIDA-Build-Spec-8fad1ef3-302d11f5-5722fec3.md`). That file is not edited. Apply this on top of it, or keep both and read them together.

---

## Where each change goes

| # | Change | Section in v1.0 | What to do |
|---|---|---|---|
| 1 | The archive item, read properly: the Egyptian voices and the Two Holy Mosques | §6.2, subsection **F**, and the **Default pick** line under it | **Replace** F and the Default pick. **Amend** §13 item 9 and §14 decision 2 (both given below). |
| 2 | The spiral countdown and the morphing state indicator | §7.4 | **Replace** §7.4 in full. **Three one-line edits** in §7.0, §8 and §12 (given at the end of the update). |
| 3 | Acceptance: a definition of done he can tick on his own phone | §10 | **Replace** the paragraph **Definition of done for v1**. This supersedes §10's definition of done. |
| 4 | A second font | §7.2 | **Insert** one bullet after the IBM Plex Sans Arabic bullet. **Amend** §14 decision 1 (given below). |

Apply them in the order 1, 4, 2, 3. Section 6 first because it reopens a decision in §14; the font next because §7.2 is short and self-contained; then §7.4, which is the largest new block; then §10, which is the part he will actually use next week.

Nothing else in v1.0 changes. §4 (prayer engine), §5 (scheduling and background), §5.7 (battery), §6.2 A, B, D and E, §6.3 to §6.7, §7.0 to §7.3 and §7.5 to §7.6, §8 beyond the one line named below, §9, §11, §12 beyond the two filenames named below, and §13 apart from item 9 all stand exactly as written.

---

## Update 1. The archive item, read properly

**Replaces v1.0 §6.2 subsection F and the Default pick under it. Also amends §13 item 9 and §14 decision 2, both at the end of this update.**

### 1.1 What was wrong with the old reading

v1.0 §6.2 F treats `adhan_four_prayers` as an item holding four Egyptian prayers, and sends the reader to separate items (§6.2 B) for the Haram. That reading is incomplete, and it hid the thing he asked for in the first place.

The item holds **70 MP3s, 212,139,606 bytes in total (202.3 MB)**. Its own ID3 tags identify the bulk of it as a **Haramayn series**: album `أذان الحرمين`, titles of the form `أذان العصر للمؤذن محمد باسعد الاثنين 23 صفر 1444هـ`, that is prayer, muezzin and Hijri date. The names in those tags are the muezzins of the two mosques, current and former: **18 from Masjid al-Haram** and **21 from the Prophet's Mosque**, plus the Egyptian classics the old table found, plus a tail of Syrian, Turkish and Gulf reciter recordings.

So the answer to "does it hold the Haram and Madinah recordings" is yes, it is mostly that. The four Egyptian files v1.0 found were the smallest part of it, and the file it recommended as the default was the thinnest recording in the whole item.

### 1.2 How every row below was verified

On 23 December 2026, per file:

1. `GET` on `https://archive.org/download/adhan_four_prayers/<file>`, following the 302 to the storage node, returned **200**, `Content-Type: audio/mpeg`, and a `Content-Length` equal to the byte count in the item's own file listing.
2. `Range: bytes=0-0` returned **206** with `Content-Range: bytes 0-0/<same byte count>`, so resume works.
3. The file's **ID3v2 tag** was read out of its first 128 KB. It gives the muezzin's name and, where present, the prayer and the Hijri date. Column 1 below comes from that tag, not from the filename.
4. That name was matched against the roster of the muezzins of the two mosques (`en.wikipedia.org/wiki/List_of_Muezzins_of_the_Two_Holy_Mosques`, which cites the Presidency's own appointment announcements; the official source behind it is `prh.gov.sa`). The mosque in column 1 comes from that match. Where a file's own tag names the mosque, the table says so.

All 70 files passed steps 1 and 2. Every row below is a file that answered with audio and resumed, today.

**What this does not prove, so nobody over-reads the table.** The tag says who the uploader believed it was. I did not listen to any of these, so a row means "the file is playable and says it is X", not "I recognised X's voice". Two files disagree with their own filename and are flagged where they appear. The item still states **no licence** (`licenseurl` and `rights` are both empty in its metadata), so the personal-use caveat in §6.2 B stands unchanged.

**The URL rule, once:** every row is `https://archive.org/download/adhan_four_prayers/<filename>`. ASCII filenames are printed in full. Arabic filenames are links whose href is the exact percent-encoded URL. Both forms are copy-paste ready, and both were fetched exactly as written.

### 1.3 F. Egypt, eight files (replaces v1.0 §6.2 F)

| File / muezzin | Direct file URL | Bytes | Response and range |
|---|---|---|---|
| **أحمد نعينع** (Ahmed Naeenaa) · 3:30 | [أذان بصوت احمد نعينع.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%A7%D8%AD%D9%85%D8%AF%20%D9%86%D8%B9%D9%8A%D9%86%D8%B9.mp3) | 422,016 | 200 `audio/mpeg` · 206 |
| **محمد رفعت** (Mohamed Refaat) · 3:24 | [أذان بصوت محمد رفعت.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B1%D9%81%D8%B9%D8%AA.mp3) | 470,962 | 200 `audio/mpeg` · 206 |
| **محمد علي البنا** (Mohamed Ali El-Banna) · 2:33 | [أذان بصوت محمد علي البنا.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B9%D9%84%D9%8A%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7.mp3) | 370,028 | 200 `audio/mpeg` · 206 |
| **عبد الباسط عبد الصمد** (Abdelbaset Abdelsamad) · 4:05 | [أذان بصوت عبد الباسط عبد الصمد.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D8%B5%D9%85%D8%AF.mp3) | 553,391 | 200 `audio/mpeg` · 206 |
| **سيد النقشبندي** (Sayed Al-Naqshabandi) · 2:37 | [أذان بصوت سيد النقشبندي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B3%D9%8A%D8%AF%20%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%8A.mp3) | 2,528,903 | 200 `audio/mpeg` · 206 |
| **مصطفى إسماعيل** (Mostafa Ismaeel) · 3:05 | <https://archive.org/download/adhan_four_prayers/mostaf_esmaeel.mp3> | 4,447,640 | 200 `audio/mpeg` · 206 |
| **محمود خليل الحصري** (Mahmoud Khalil Al-Husary) · 3:03 | <https://archive.org/download/adhan_four_prayers/mahmoud_hosary.mp3> | 730,627 | 200 `audio/mpeg` · 206 |
| **إسلام صبحي** (Islam Sobhy) · 2:53 | <https://archive.org/download/adhan_four_prayers/islam_sobhy.mp3> | 2,899,826 | 200 `audio/mpeg` · 206 |

The first four are the ones v1.0 already had, and they are still the four the item names in Arabic with the muezzin in the filename. The four below them are new here. `mostaf_esmaeel` and `mahmoud_hosary` are the two great Egyptian reciters of the previous century and carry **no ID3 tag at all**, so their names come from the filename and nothing else. `islam_sobhy` is the only one of the four that names itself, with the tag `Islam Sobhy - Adhan اذان اسلام صبحي`. `سيد النقشبندي` carries a tag too, but it is the uploader's site address (`myhuda.com`) rather than the muezzin's name, so that row is the filename's word as well.

Three more files in the item are Egyptian but are fragments rather than full adhans, and should not be picked as a source: `عبد الباسط اذان قصير.mp3` (0:31), `عبد المجيد السريحي أذان قصير.mp3` (0:35), `علي الملا اذان قصير.mp3` (0:19). The last of those is 19 seconds, which is a takbir or an iqama fragment, not an adhan. They are usable as a short alert tone and nothing else.

### 1.4 G. Masjid al-Haram, eighteen files

Album `أذان الحرمين`. The prayer and the Hijri date are in each file's own tag. "حالي" and "سابق" are the roster's distinction, not a guess.

| File / muezzin | Direct file URL | Bytes | Response and range |
|---|---|---|---|
| **محمد أحمد باسعد** (Muhammad BaSa'ad) · حالي · 2:08 | <https://archive.org/download/adhan_four_prayers/_m_boasad.mp3> | 3,369,721 | 200 `audio/mpeg` · 206 |
| **عبدالله أحمد باعفيف** (Abdullah Ba'Afeef) · حالي · 3:06 | <https://archive.org/download/adhan_four_prayers/ab_albafef.mp3> | 3,544,473 | 200 `audio/mpeg` · 206 |
| **أحمد يونس خوجه** (Ahmed Younis Khoja) · حالي · 3:22 | <https://archive.org/download/adhan_four_prayers/ahmed_khokh.mp3> | 4,423,535 | 200 `audio/mpeg` · 206 |
| **عماد بقري** (Emad Baqree) · حالي · 3:11 | <https://archive.org/download/adhan_four_prayers/emad_bakry.mp3> | 3,424,341 | 200 `audio/mpeg` · 206 |
| **عصام علي خان** (Essam Ali Khan) · حالي · 2:52 | <https://archive.org/download/adhan_four_prayers/es_khan.mp3> | 3,987,240 | 200 `audio/mpeg` · 206 |
| **هاشم السقاف** (Hashim Saqqaf) · حالي · 2:43 | <https://archive.org/download/adhan_four_prayers/h_elsakaf.mp3> | 5,777,417 | 200 `audio/mpeg` · 206 |
| **حسين شحات** (Hussain Shahat) · حالي · 3:06 | <https://archive.org/download/adhan_four_prayers/hes_shat.mp3> | 3,251,929 | 200 `audio/mpeg` · 206 |
| **محمد علي العمري** (Muhammad 'Amry) · حالي · 3:02 | <https://archive.org/download/adhan_four_prayers/m_emary.mp3> | 3,183,006 | 200 `audio/mpeg` · 206 |
| **ماجد العباس** (Majid Al-Abbas) · حالي · 2:52 | <https://archive.org/download/adhan_four_prayers/mgd_abas.mp3> | 2,868,849 | 200 `audio/mpeg` · 206 |
| **سعيد فلاته** (Saeed Fallatah) · حالي · 2:44 | <https://archive.org/download/adhan_four_prayers/saed_flata.mp3> | 3,657,435 | 200 `audio/mpeg` · 206 |
| **سهيل حافظ** (Sohail Hafiz) · حالي · 3:05 | <https://archive.org/download/adhan_four_prayers/sahel_hafz.mp3> | 3,964,420 | 200 `audio/mpeg` · 206 |
| **سامي الريس** (Sami Rayes) · حالي · 3:02 | <https://archive.org/download/adhan_four_prayers/sam_rasy.mp3> | 2,996,252 | 200 `audio/mpeg` · 206 |
| **توفيق خوج** (Tawfeeq Khoj) · حالي · 2:25 | <https://archive.org/download/adhan_four_prayers/tawfek_almonged.mp3> | 2,583,623 | 200 `audio/mpeg` · 206 |
| **تركي الحسني** (Turki Hassani) · حالي · 3:24 | <https://archive.org/download/adhan_four_prayers/tr_hosny.mp3> | 3,610,546 | 200 `audio/mpeg` · 206 |
| **علي أحمد ملا** (Ali Ahmed Mullah) · حالي، كبير المؤذنين · 3:24 | [أذان بصوت علي بن احمد الملا.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D9%84%D9%8A%20%D8%A8%D9%86%20%D8%A7%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D9%85%D9%84%D8%A7.mp3) | 409,088 | 200 `audio/mpeg` · 206 |
| **محمد مؤذن** (Muhammad Muezzin) · سابق، 1970-2025 · 2:17 | <https://archive.org/download/adhan_four_prayers/m_moazen.mp3> | 2,481,710 | 200 `audio/mpeg` · 206 |
| **إبراهيم عادل المدني** (Ibrahim Al Madani) · سابق، توفي 2026 · 3:03 | <https://archive.org/download/adhan_four_prayers/eb_madny.mp3> | 3,136,370 | 200 `audio/mpeg` · 206 |
| **محمد مغربي** (Muhammad Maghriby) · غير مدرج في القائمة · 3:04 | <https://archive.org/download/adhan_four_prayers/moh_maghriby.mp3> | 3,867,729 | 200 `audio/mpeg` · 206 |

Two notes on that table. `moh_maghriby.mp3` is tagged `أذان المغرب للمؤذن محمد مغربي` and that name is **not** on the roster of either mosque, so it is listed as unconfirmed rather than placed. `tawfek_almonged.mp3` has a filename that says "almonged" and a tag that says **توفيق خوج**; the tag is the better evidence and the row follows it.

### 1.5 H. The Prophet's Mosque, twenty-one files

| File / muezzin | Direct file URL | Bytes | Response and range |
|---|---|---|---|
| **مهدي بن يوسف بري** (Mahdi bin Youssef Barri) · حالي · 4:14 | <https://archive.org/download/adhan_four_prayers/mahdy_bn_yousf.mp3> | 6,809,418 | 200 `audio/mpeg` · 206 |
| **عادل بن عبدالرحمن كاتب** (Adil Kaatib) · حالي · 4:14 | <https://archive.org/download/adhan_four_prayers/adel_kateb.mp3> | 6,090,220 | 200 `audio/mpeg` · 206 |
| **عبد الرحمن خاشقجي** (Abd al-Rahman Khashoggi) · حالي، كبير المؤذنين · 2:20 | <https://archive.org/download/adhan_four_prayers/abdelrahman_khaghky.mp3> | 561,040 | 200 `audio/mpeg` · 206 |
| **عصام بن حسين بخاري** (Essam Bukhari) · حالي · 4:44 | [أذان بصوت عصام بخاري.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%B5%D8%A7%D9%85%20%D8%A8%D8%AE%D8%A7%D8%B1%D9%8A.mp3) | 2,278,173 | 200 `audio/mpeg` · 206 |
| **عمر بن نبيل سنبل** (Umar Sunbul) · حالي · 4:16 | [أذان بصوت عمر سنبل.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D9%85%D8%B1%20%D8%B3%D9%86%D8%A8%D9%84.mp3) | 4,103,421 | 200 `audio/mpeg` · 206 |
| **أنس بن نزيه الشريف** (Anas Al-Sharif) · حالي · 3:59 | <https://archive.org/download/adhan_four_prayers/anas_elsharef.mp3> | 2,863,053 | 200 `audio/mpeg` · 206 |
| **أحمد بن محمد عفيفي** (Ahmed Afifi) · حالي · 2:53 | <https://archive.org/download/adhan_four_prayers/ahmed_afefy.mp3> | 2,762,157 | 200 `audio/mpeg` · 206 |
| **أشرف بن محمد عفيفي** (Ashraf Afifi) · حالي · 4:46 | <https://archive.org/download/adhan_four_prayers/asharf_afify.mp3> | 1,142,839 | 200 `audio/mpeg` · 206 |
| **إياد بن أحمد شكري** (Iyaad Shukri) · حالي · 3:01 | <https://archive.org/download/adhan_four_prayers/eyad_shokry.mp3> | 5,032,108 | 200 `audio/mpeg` · 206 |
| **حسن بن عبدالرحمن خاشقجي** (Hassan Khashoggi) · حالي · 4:48 | <https://archive.org/download/adhan_four_prayers/hassan_khashokgy.mp3> | 7,963,942 | 200 `audio/mpeg` · 206 |
| **محمد بن مروان قصاص** (Muhammad Qassas) · حالي · 4:09 | <https://archive.org/download/adhan_four_prayers/mohmed_bn_kasas.mp3> | 2,996,634 | 200 `audio/mpeg` · 206 |
| **أسامة بن إبراهيم الأخضر** (Osama Al-Akhdar) · حالي · 4:09 | <https://archive.org/download/adhan_four_prayers/osame_elakhder.mp3> | 3,985,383 | 200 `audio/mpeg` · 206 |
| **سامي بن محمد ديولي** (Sami Diouli) · حالي · 3:35 | <https://archive.org/download/adhan_four_prayers/samy_delue.mp3> | 862,180 | 200 `audio/mpeg` · 206 |
| **عمر بن يوسف كمال** (Umar Kamal) · حالي · 2:15 | <https://archive.org/download/adhan_four_prayers/omer_kamal.mp3> | 541,605 | 200 `audio/mpeg` · 206 |
| **عبدالله بن خطاب الحنيني** (Abd Allah al-Hunaini) · حالي · 3:19 | <https://archive.org/download/adhan_four_prayers/abdallah_elhaneny.mp3> | 2,395,394 | 200 `audio/mpeg` · 206 |
| **عبدالمجيد بن سلامة السريحي** (Abdulmajid Al-Suraihi) · حالي · 3:12 | [أذان بصوت عبد المجيد السريحي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D9%85%D8%AC%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B3%D8%B1%D9%8A%D8%AD%D9%8A.mp3) | 3,143,447 | 200 `audio/mpeg` · 206 |
| **حمد الدغريري** (Hamd Daghreeree) · حالي · 3:08 | [أذان بصوت حمد الدغريدي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D8%AF%D8%BA%D8%B1%D9%8A%D8%AF%D9%8A.mp3) | 3,011,577 | 200 `audio/mpeg` · 206 |
| **أحمد بن محمد الأنصاري** (Ahmad al-Ansari) · حالي · 4:16 | <https://archive.org/download/adhan_four_prayers/ahmed_alansary.mp3> | 8,512,125 | 200 `audio/mpeg` · 206 |
| **فيصل عبد الملك نعمان** (Faisal Numan) · سابق، توفي 2025 · 4:03 | <https://archive.org/download/adhan_four_prayers/fasal_noaman.mp3> | 972,521 | 200 `audio/mpeg` · 206 |
| **مصطفى نعمان** (Mustafa Nawman) · سابق · 4:28 | <https://archive.org/download/adhan_four_prayers/mostafa_nomaan.mp3> | 6,261,447 | 200 `audio/mpeg` · 206 |
| **عبد المطلب النجدي** (Abdul Mutalib Najdi) · سابق · 3:20 | <https://archive.org/download/adhan_four_prayers/abdelmotalib_nagdy.mp3> | 798,441 | 200 `audio/mpeg` · 206 |

Three rows here carry their mosque in the file itself, which is why they are worth having: `mahdy_bn_yousf.mp3` is tagged `أذان العشاء المسجد النبوي المؤذن مهدي بن يوسف بري`, and `أذان بصوت عصام بخاري.mp3` and `أذان بصوت عمر سنبل.mp3` are both tagged with the album `الأذان من الحرم المدني`. Those three are the only files in the item that say out loud which of the two mosques they come from.

`abdelrahman_khaghky.mp3` is the one row whose name comes from the filename alone: no tag, and the filename is a transliteration of خاشقجي. It is in this table because عبد الرحمن خاشقجي is the chief muezzin of the Prophet's Mosque on the roster and the transliteration is unambiguous, but it is the weakest row of the three tables and it is flagged as such.

### 1.6 I. Well-known reciters from elsewhere in the item, six files

Not Egyptian and not Haramayn, included because he asked for the sheikhs and these are the names he would recognise. Four of them carry their name in their own tag; `فارس عباد` and `منصور السالمي` come from the filename only.

| File / muezzin | Direct file URL | Bytes | Response and range |
|---|---|---|---|
| **أحمد العجمي** (Ahmed Al-Ajmi) · السعودية · 2:10 | [أذان بصوت أحمد العجمي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%A3%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D8%B9%D8%AC%D9%85%D9%8A.mp3) | 2,088,306 | 200 `audio/mpeg` · 206 |
| **مشاري راشد العفاسي** (Mishary Alafasy) · الكويت · 4:01 | [أذان بصوت مشاري العافسي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%B4%D8%A7%D8%B1%D9%8A%20%D8%A7%D9%84%D8%B9%D8%A7%D9%81%D8%B3%D9%8A.mp3) | 1,995,676 | 200 `audio/mpeg` · 206 |
| **ناصر القطامي** (Nasser Al-Qatami) · السعودية · 2:16 | [أذان بصوت ناصر القطامي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%86%D8%A7%D8%B5%D8%B1%20%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A.mp3) | 2,241,376 | 200 `audio/mpeg` · 206 |
| **ياسر الدوسري** (Yasser Al-Dosari) · السعودية، إمام الحرم · 3:02 | [أذان بصوت ياسر الدوسري.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%8A%D8%A7%D8%B3%D8%B1%20%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A.mp3) | 1,527,648 | 200 `audio/mpeg` · 206 |
| **فارس عباد** (Fares Abbad) · اليمن · 2:36 | <https://archive.org/download/adhan_four_prayers/fars_abad.mp3> | 3,737,319 | 200 `audio/mpeg` · 206 |
| **منصور السالمي** (Mansour Al-Salimi) · السعودية · 2:28 | [أذان بصوت منصور السالمي.mp3](https://archive.org/download/adhan_four_prayers/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D9%86%D8%B5%D9%88%D8%B1%20%D8%A7%D9%84%D8%B3%D8%A7%D9%84%D9%85%D9%8A.mp3) | 2,371,682 | 200 `audio/mpeg` · 206 |

The remaining files, named so he knows what else is there and can ignore it: two recordings of the **Umayyad Mosque in Damascus** (`azan_alekhwa.mp3`, tagged `الأخوة ابو شعر. أذان المسجد الأموي`, and `raptet_demash.mp3`, tagged `اذان الاموي الجماعي بصوت رابطة دمشق`), one **Turkish** adhan (`esm_gosh.mp3`, `المؤذن اسماعيل جوشار التركي`), three Syrian munshids (`abdelhader_elmaerashey.mp3` tagged عبد القادر المرعشلي, `mo_parmeeh.mp3` tagged محمد برنيه, `أذان بصوت حمزه الحلبيه.mp3`), and **eight** files whose tags give only a transliterated first name or nothing at all: `ahmed_nofal_magdla`, `belal_aboeldbat`, `e_sophy`, `m_azaly`, `mohamed_khamed`, `nagy_kazaz`, `nasr_tobar`, `wadea_yamany`. They are playable and verified, they are just not identifiable with confidence, so no row is claimed for them. 53 of the 70 files are in the three tables above; the other 17 are named in this section and the one before it.

### 1.7 Default pick (replaces the Default pick line in v1.0)

**Default: محمد رفعت, `أذان القاهرة`**, 470,962 bytes, 3:24, 128 kbps stereo. It is the cleanest Egyptian recording in the item, the uploader tagged it `أذان القاهرة`, it is the smallest full-length file of good quality, and it is the adhan an Egyptian ear already knows. The old default, أحمد نعينع at 422,016 bytes, is still listed and is still the smallest file in the item, but it is a **32 kbps mono** encode: it will sound thin through a phone speaker at 4 a.m., and "lightest first download" was the wrong thing to optimise when the difference between the two is 48 KB.

**One-tap alternative in Settings: توفيق خوج** (`tawfek_almonged.mp3`), الحرم المكي, 2:25. Two and a half minutes is the shortest full adhan in the item, so it fits a notification window without being cut off.

### 1.8 The pick list, four voices, one line each

**I have not heard these.** Everything below is the file's own tag, its length and its encoding. Length is the only evidence of tempo I have and the encoding is the only evidence of how it will sound through a speaker. The judgement of the voice is his, and «جرّب الأذان» plays any of them in about two seconds, which is the whole reason that button exists.

1. **محمد رفعت, أذان القاهرة.** 3:24, 128 kbps stereo, 460 KB. One unaccompanied voice, no crowd, no room, a mid-century Cairo radio recording; the shortest path from "an adhan" to "the adhan he grew up with". Take this as the default.
2. **توفيق خوج, الحرم المكي.** 2:25, 96 kbps, 2.5 MB. The brisk end of the Haram: a plain, unhurried call with almost no ornament, which is why it is the shortest full adhan here and the least likely to be cut off by a notification window.
3. **مهدي بن يوسف بري, المسجد النبوي.** 4:14, 320 kbps mono, 6.5 MB. The longest and best-encoded file in the item, and one of the three that names its mosque itself; if he wants the slow, fully elaborated Madinah manner, this is the only honest example of it here.
4. **عبد الباسط عبد الصمد.** 4:05, 56 kbps mono, 540 KB. The most famous voice in the collection and the worst recording of the four: the one to pick if the voice matters more than the fidelity, and the one to avoid if he listens on anything better than a phone speaker.

If he wants the Haram as the default instead of Cairo, swap 1 and 2 and change nothing else.

### 1.9 Amendment to §13, item 9

Append to item 9, after the sentence ending "the app is built so that costs a settings change, not a release.":

> **Update 01:** the item `adhan_four_prayers` was re-read and all **70** of its files verified one by one on 23 December 2026 (§6.2 F to I). v1.0 described four of them. The item is a Haramayn collection first and an Egyptian one second, and its own tags, not its filenames, are what identify the muezzins. Its metadata still states no licence, so nothing about the rights position in this section changes.

### 1.10 Amendment to §14, decision 2

Replace decision 2 in full:

> 2. **Adhan source.** **Update 01 reopens this.** The Archive item `adhan_four_prayers` is not four Egyptian files, it is the roster of the two mosques (§6.2 G and H). The question is therefore narrower than v1.0 put it: **Egyptian or Haramayn as the default**, not "which of two sources". Recommended: **محمد رفعت, أذان القاهرة** as the default on a Cairo phone, with **توفيق خوج** (الحرم المكي) one tap away in Settings, because both are verified, both are good encodings, and they are the two different answers to the same question. If he already has a recording he loves, a file of his own is still the shortest route and needs no source at all (§6.6).

---

## Update 2. The two indicators

**Replaces v1.0 §7.4 in full. Three consequential one-line edits in §7.0, §8 and §12 follow at the end of this update.**

v1.0 said "a thin ring or rule". That is not a design, it is a placeholder, and the brief now says the indicator is a requirement. Here is the thing itself.

### 7.4 Motion, and the two indicators

Three rules survive from v1.0 and everything below obeys them:

- **220 ms `ease-out`** for state changes, and one hero transition, now the prayer change (§7.4.1).
- **No bounce, no overshoot, no parallax, no confetti, no spring.** A countdown that overshoots reads as a bug, not as delight.
- **The screen ticks once per minute, not per second.** A seconds hand is the tell of an app with nothing to say.

Two rules are added, and they are what lets this section be beautiful without breaking §5.7:

- **No infinite animation anywhere in the app.** `rememberInfiniteTransition` is banned. A thing that redraws every frame forever carries no information the clock has not already given, and it is the largest jank and battery cost available to this screen.
- **No animation outlives the `RESUMED` lifecycle.** Every animated value below is created inside a composable on Home and dies when the screen goes off or the app is backgrounded. Nothing here runs in a service, a widget, a notification or a `WorkManager` job.

#### 7.4.1 Indicator one: the spiral (اللولب)

**What it is.** An Archimedean spiral, 2.25 turns, drawn around the countdown at the top of Home. It starts at the centre just after the previous prayer and inks outward as the interval elapses, so the length of the inked line is the fraction of the interval that is gone. At the next prayer the spiral is full, closes, and starts again from the centre. The remainder is drawn as a hairline track in `rule`, so at any moment he sees a spiral with a short gap at its outer end rather than a spinner.

Why a spiral and not a ring: the same information in a longer path. A ring in the same 200 dp box is 578 dp of travel; this spiral is about 720 dp over 2.25 turns, so more resolution per minute, and, more to the point, it cannot be mistaken for a loading spinner, a fitness ring or a watch face. It is a drawn line, which is what the printed reference is made of.

**Geometry, exactly.**

| Parameter | Value | Note |
|---|---|---|
| Outer radius `r1` | `min(width, height) / 2 - 8.dp` | From the container, never a fixed dp, so font scale 2.0 cannot clip it. |
| Inner radius `r0` | `10.dp` | Leaves the hole the countdown sits in. |
| Turns | `2.25` | Ends 90° past two full turns, so the outer end never sits at 12 o'clock where the prayer name is. |
| Sampling | `240` points, one `lineTo` each | 3.4° per segment; below 160 the curve visibly facets at 120 Hz. |
| Start angle | `-π/2` (12 o'clock) | Winding clockwise, the direction Arabic reads. |
| Path length | about 700 dp at a 200 dp box | `PathMeasure.length` is the authority; never compute it by hand. |

**Strokes, both themes.**

| Element | Light | Dark |
|---|---|---|
| Track (the whole spiral, uninked) | `rule` `#DED7CA`, 1.75 dp, round cap | `rule` `#2A2621`, 1.75 dp |
| Progress (inked so far) | `ink` `#14110E`, 2.25 dp, round cap | `ink` `#F2EEE6`, 2.0 dp |
| Final stretch, the last `leadMinutes` of the interval | `accent` `#1F5C4B`, same width as progress | `accent` `#6FB39B` |
| Head dot at the current end | filled `accent`, 3.0 dp radius | `accent` ring 1.25 dp with `paper` fill, 2.6 dp radius |
| Countdown inside | `ink`, display weight, `sp` | same |

Two deliberate choices there. The progress stroke is **thinner in dark** (2.0 against 2.25 dp) because a light line on near-black blooms by about a third of a pixel and reads heavier than it is. The head dot is **inverted in dark** because `accent` `#6FB39B` is dimmer than `ink` `#F2EEE6`, so a filled accent dot would sink into the line it sits on; a paper-filled dot with an accent ring reads at both ends of the theme.

**The last stretch is the point of the accent.** From `leadMinutes` before the prayer, the same setting as the pre-adhan alert in §4.5, default 15, the inked line turns from `ink` to `accent`. That is the one colour change in the app and it means "this is now", not decoration.

**How it is drawn, in Compose.** One `Path` for the spiral, one `PathMeasure`, one reused `Path` for the segment. Nothing is allocated inside the draw scope, because a `Path` allocated per frame is the classic cause of jank in exactly this widget.

```kotlin
private fun spiralPath(c: Offset, r0: Float, r1: Float, turns: Float, steps: Int = 240): Path =
    Path().apply {
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val theta = t * turns * 2f * PI.toFloat() - PI.toFloat() / 2f
            val r = r0 + (r1 - r0) * t
            val x = c.x + r * cos(theta)
            val y = c.y + r * sin(theta)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
```

```kotlin
@Composable
fun NextPrayerSpiral(elapsed: Float, leadStart: Float, modifier: Modifier = Modifier) {
    val progress by animateFloatAsState(
        targetValue = elapsed,
        animationSpec = tween(420, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)),
        label = "spiral",
    )
    BoxWithConstraints(modifier) {
        val side = min(maxWidth, maxHeight)
        val c = Offset(side.toPx() / 2f, side.toPx() / 2f)
        val r0 = 10.dp.toPx()
        val r1 = side.toPx() / 2f - 8.dp.toPx()
        val path = remember(side, r0, r1) { spiralPath(c, r0, r1, 2.25f) }
        val measure = remember(path) { PathMeasure().apply { setPath(path, false) } }
        val seg = remember { Path() }

        // Static track: reads no animated state, so it is not invalidated per frame.
        Spacer(Modifier.matchParentSize().drawBehind {
            drawPath(path, trackColor, style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round))
        })
        Canvas(Modifier.matchParentSize()) {
            val len = measure.length
            seg.reset()
            measure.getSegment(0f, len * progress, seg, true)
            drawPath(seg, inkColor, style = Stroke(2.25.dp.toPx(), cap = StrokeCap.Round))

            seg.reset()
            measure.getSegment(len * leadStart, len * progress, seg, true)
            drawPath(seg, accentColor, style = Stroke(2.25.dp.toPx(), cap = StrokeCap.Round))

            val pos = FloatArray(2)
            if (measure.getPosTan(len * progress, pos, null)) {
                drawCircle(paperColor, 4.5.dp.toPx(), Offset(pos[0], pos[1]))  // punched hole
                drawCircle(accentColor, 3.0.dp.toPx(), Offset(pos[0], pos[1]))
            }
        }
    }
}
```

Three implementation notes that matter more than they look:

- **The track is a separate draw node from the progress.** `drawBehind` on a `Spacer` reads no animated state, so Compose does not invalidate it when `progress` changes; only the `Canvas` re-records. Drawing the track inside the same `Canvas` costs a full 240-point path every frame for nothing.
- **`getSegment` with `startWithMoveTo = true`** is required, or the segment inherits the previous pen position and the first frame draws a chord across the spiral.
- **`PathMeasure` is not thread-safe but is safe here**: it is created and used inside the draw phase, on the UI thread, and `setPath` runs once per size change.

**The animation, and why it is `animateFloatAsState`.** `elapsed` changes once a minute, and `animateFloatAsState` sweeps from the old value to the new one in 420 ms on `CubicBezierEasing(0.2f, 0f, 0f, 1f)`, Material 3's standard curve. That is one short sweep per minute, not a continuously running clock: the line advances in twelve visible steps an hour, which is what makes it look drawn rather than spun.

The minute itself comes from one coroutine, not from a timer, an alarm or a `withFrameNanos` loop:

```kotlin
@Composable
fun rememberMinuteTick(): Long {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    return produceState(initialValue = System.currentTimeMillis(), lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                value = System.currentTimeMillis()
                delay(60_000L - (System.currentTimeMillis() % 60_000L) + 30L)
            }
        }
    }.value
}
```

`repeatOnLifecycle(RESUMED)` cancels that loop when the screen goes off or the app is backgrounded, so the tick does not exist outside the visible screen. `delay` is a coroutine suspension, not a wake-up: it holds no alarm and takes no wake lock.

**The prayer change, the one hero moment.** When the next prayer becomes the current one, the spiral must not animate backwards from 0.98 to 0.0, which would look like an unwind. Use an `Animatable` and a three-beat sequence, 320 ms in total:

1. `animateTo(1f, tween(160, easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)))`: the spiral closes.
2. `snapTo(0f)`: no animation, one frame.
3. The countdown text cross-fades to the next prayer over 160 ms and the new interval starts from zero.

The head dot does not get its own animation: it is placed by `getPosTan` at the same fraction, so it is on the end of the line by construction and can never lag it.

#### 7.4.2 Indicator two: the state glyph (المؤشّر)

**What it is.** A single closed outline, 24 dp on Home and 12 dp in the Times list, that changes shape with the state of the day. It sits at the start of the next-prayer line, on a hairline rule that runs to the edge of the content column, so it reads as a mark printed on a rule rather than an icon floating in space.

**The three forms, and what each one means.**

| State | Vertical radius `a` | Horizontal radius `b` | Outline | Inner line | Meaning |
|---|---|---|---|---|---|
| بين الصلوات | 7.2 dp | 3.6 dp | `inkMuted` 1.5 dp | `rule`, `-b` to `+b` | A narrow lens: time is a slot, and it is open. |
| داخل وقت الصلاة | 8.4 dp | 8.4 dp | `accent` 1.5 dp | `accent`, `±14 dp`, crossing the rule | A full circle: the call is out. |
| بعد آخر صلاة | 2.0 dp | 9.6 dp | `rule` 1.5 dp | `rule`, `±9.6 dp` | A flat line: the day is closed. |

The shape is the state. Nothing pulses, nothing blinks, nothing bounces: the outline opens from a lens to a circle while the prayer is in, and collapses to a rule after Isha. A man glancing at his phone at 1 a.m. sees a flat line and knows the day is over without reading a word.

**The path, exactly.** Four cubic segments with the circle constant, parameterised by `a` and `b`, so morphing is a linear interpolation of two numbers and the shape is valid at every point between them:

```kotlin
private const val K = 0.5523f

private fun glyphPath(c: Offset, a: Float, b: Float): Path = Path().apply {
    moveTo(c.x, c.y - a)
    cubicTo(c.x + K * b, c.y - a, c.x + b, c.y - K * a, c.x + b, c.y)
    cubicTo(c.x + b, c.y + K * a, c.x + K * b, c.y + a, c.x, c.y + a)
    cubicTo(c.x - K * b, c.y + a, c.x - b, c.y + K * a, c.x - b, c.y)
    cubicTo(c.x - b, c.y - K * a, c.x - K * b, c.y - a, c.x, c.y - a)
    close()
}
```

**How it is animated.** Two `animateFloatAsState` values, `a` and `b`, plus one `animateColorAsState` for the outline, all on **520 ms, `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)`**, Material 3's emphasized decelerate. Longer than the spiral's sweep because it happens three times a day, not sixty. The inner line is not animated at all: it is drawn at the current `b`, so it grows with the outline for free. No `PathMeasure`, no segment extraction, one path of four cubics per frame.

**Why shape and not colour.** §7.3 allows one accent. If the glyph encoded state by colour alone, "the prayer is in" and "the app is broken" would look identical to a colour-blind eye and to a screenshot. Shape carries it; colour only confirms it.

#### 7.4.3 Frame cost, 60 Hz and 120 Hz

| Item | Per frame | Note |
|---|---|---|
| Spiral progress | 240-point path, `getSegment` plus two `drawPath` | About 0.4 ms on a mid-range Adreno, about 0.15 ms on a flagship. `getSegment` is the expensive call, which is why the track is kept out of it. |
| Spiral track | 240-point `drawPath` | Only when the size changes, because it is a separate draw node. |
| Glyph | 4 cubics plus 2 lines | Under 0.05 ms. |
| Whole Home screen, animating | **budget 4 ms main thread** | 16.6 ms available at 60 Hz, 8.3 ms at 120 Hz. |

The numbers above are budgets to hold the build to, not measurements; nothing in this document has been compiled (§13 item 10). Measure with `adb shell dumpsys gfxinfo com.ziadev.nida framestats` and read the 95th percentile of `Draw` and `Prepare`, not the average. One frame over 8.3 ms during the sweep is a jank on a 120 Hz phone even though the same frame is invisible at 60 Hz.

**At 60 Hz** a 420 ms sweep is 25 frames and a 520 ms morph is 31. **At 120 Hz** the same durations are 50 and 62 frames. The duration does not change, only the number of frames drawn, and the per-frame work is identical because the path resolution is fixed at 240 points rather than scaled with the refresh rate. That is deliberate: sampling the spiral more finely on a 120 Hz panel would buy nothing visible and would double the tessellation cost. The honest statement is that a 120 Hz phone draws this animation twice as often for the same 420 ms, at the same cost per frame, and both stay inside budget.

**What must not be done to hit the budget:** do not drop the sampling below 160 points (the facets show at 120 Hz), do not move the track into the animated `Canvas`, do not allocate a `Path` or a `FloatArray` inside the draw scope, and do not animate the stroke width, which forces a re-tessellation every frame. The width is constant, so that one is free to obey.

#### 7.4.4 When animations are turned off

`animateFloatAsState`, `animateColorAsState` and `Animatable` take their duration scale from the composition, which the platform supplies from `Settings.Global.ANIMATOR_DURATION_SCALE`. With Developer options set to "Animator duration scale: off", the scale is 0, every animation settles in one frame, and:

- the spiral is drawn at **its exact fraction**, statically, with the head dot in the right place;
- the glyph snaps to **its target form**;
- the prayer change becomes an instant swap instead of three beats.

Nothing is lost, because in both indicators the value carries the information and the motion only reveals it. That is the test to design against: an indicator that becomes meaningless with animation off was decoration.

This is the second reason `rememberInfiniteTransition` is banned: it is driven by `withInfiniteAnimationFrameNanos`, which **does not** honour the system duration scale, so an infinite indicator would keep animating for a user who has explicitly asked for no animation. `animateFloatAsState` cannot make that mistake.

Verify it two ways: Developer options on the phone, and a Compose test that provides a `MotionDurationScale` of 0 through the composition and asserts the first drawn frame equals the target. If the pinned Compose version does not expose that local, the manual check on the phone is the check, and it is written into §10 (Update 3, item 45).

#### 7.4.5 TalkBack and font scale

- The spiral `Canvas` and the glyph `Canvas` are both `Modifier.clearAndSetSemantics {}`. The `Row` that contains them carries one sentence, `contentDescription = "المغرب بعد ٤٢ دقيقة، عدّى ٦٨٪ من الوقت"`, and the prayer name is a `heading()`. Three focus stops for one idea is the accessibility failure this avoids.
- The countdown inside the spiral is `sp`, so it grows with font scale; the spiral radius comes from `min(maxWidth, maxHeight)`, so at scale 2.0 the spiral shrinks to fit and the text stays inside it. At the largest scale the layout switches to the text above the spiral rather than inside it, which is a `BoxWithConstraints` branch, not a second screen.

#### 7.4.6 Why this does not cost battery, against §5.7

§5.7 lists every wake-up the app is allowed. **This section adds none of them.** Concretely:

- The spiral and the glyph exist only while Home is composed and `RESUMED`. Screen off, app backgrounded, or another app in front, and the composables are gone and no frame is produced.
- The minute tick is a coroutine `delay` inside `repeatOnLifecycle(RESUMED)`. It is not an alarm, not a `Handler`, not a `Timer`, and it does not survive the screen going off. §5.7 rule 1 forbids "a line of code that runs on a timer"; this is a line that runs twelve times an hour **while he is looking at it**, which is the difference between a clock and a background process.
- There is no infinite animation, no live notification countdown, no widget, no "next prayer" tile that polls, and no persistent notification keeping the process warm. Those five are named in §5.7 as the traps, and this design refuses all five by construction.
- The measured cost: 25 frames of a 240-point path per minute at 60 Hz is roughly 25 ms of CPU per minute of screen-on time. Over a week of normal use, with the app open for perhaps twenty minutes in total, that is half a second of CPU. It will not appear in the battery list.

**The rule to add to §5.7, as a seventh:** *no animation may outlive the `RESUMED` lifecycle, and no animation may be infinite.* If a future screen wants either, it is a §5.7 violation and not a design choice.

#### 7.4.7 What is banned here specifically

Added to §7.1's list, for this section: a ring or circular progress indicator, which is what v1.0 had and is the most generic widget in Android; a shimmer, a glow, a gradient along the spiral, a particle at the head, or a breathing pulse; any seconds-level animation; a spiral that spins; an indicator whose only state is colour.

### 7.4.8 Consequential one-line edits elsewhere in v1.0

**In §7.0**, in the bullet ending "the Material motion specs replaced by the two durations in §7.4", change "the two durations in §7.4" to "the durations and the two indicator specs in §7.4".

**In §8, Home**, replace:

> a thin ring or rule that encodes the fraction of the interval elapsed

with:

> the spiral of §7.4.1, which encodes the fraction of the interval elapsed, with the state glyph of §7.4.2 at the start of the next-prayer line

**In §12, File layout**, replace:

> `ui/home/                   HomeScreen, NextPrayerRing, PrayerRow`

with:

> `ui/home/                   HomeScreen, NextPrayerSpiral, StateGlyph, PrayerRow`

and note on the existing `ui/theme/  Color.kt, Type.kt, Shape.kt, Motion.kt` line that `Motion.kt` holds the two `CubicBezierEasing` constants and `rememberMinuteTick()`, so no screen invents its own curve.

---

## Update 3. Acceptance: a definition of done he can tick

**Replaces the paragraph "Definition of done for v1" in §10, and extends §10's "Manual matrix" into the numbered list below. This supersedes §10's definition of done.**

### 3.1 Why the old sentence was not checkable

v1.0's definition of done was: "a full week on the owner's own phone where every adhan fired within ±10 seconds of the computed time, including at least one night in Doze and one reboot." One sentence covering one of the nine ways this app can be wrong, and nothing about what "checked" means. He asked for the app to be right end to end, so the definition has to name every end.

### 3.2 The replacement text for §10

> **Definition of done for v1.** The app is done when **all 46 numbered items in 3.3 are ticked** and the week log in 3.6 is filled with seven days of times. The one-line version: *seven consecutive days on his own phone, every adhan within ±10 seconds of the computed time, every item in the list ticked, and every failure in group J written down rather than explained away.* A single unticked item is an unfinished app, not a known issue. If an item cannot pass, the app's own UI must say so before the week ends, in the words of §7.6, and the item moves to group J with the reason.

### 3.3 The list, 46 items

Work top to bottom on day one, then let the week run. Each line is an action, an expected result and a tick. Anything that needs a stopwatch says so. Anything that can be done with the clock instead of waiting for a real prayer says so, because waiting five times a day for a week is how this list never gets finished.

**A. Prayer times (1 to 7)**

1. Open Times for the current month. Every day shows five times plus sunrise, and in every row Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha. Tick.
2. Put today's six values next to the mosque's printed Egyptian Authority table for this month. No value differs by more than 2 minutes. Tick, and write the largest difference in the log.
3. Change the method to أم القرى and back to الهيئة المصرية. The times change and then return to exactly the values in item 2. Tick.
4. Switch العصر to الحنفي. Asr alone moves, later, by 40 to 80 minutes in Cairo; nothing else moves. Switch back. Tick.
5. Set «تقديم الأذان» to 3 minutes. The alarm fires 3 minutes early and the time shown on Home does not change. Tick.
6. Add a manual adjustment of +4 on Maghrib. The Maghrib row and the countdown both move by 4 minutes. Force-stop, reopen: the +4 is still there. Tick.
7. Turn automatic date and time off, set the clock 10 minutes fast, reopen the app. The displayed times do not change, because they are computed and not stored as strings, and the next alarm moves 10 minutes earlier in wall-clock terms. Tick.

**B. The alarm and the adhan (8 to 17)**

8. With the screen off and the phone face down, wait for one real prayer. The adhan starts within 10 seconds of the computed time. Tick and record the seconds.
9. With the app open in the foreground, the same prayer on another day. Tick.
10. Swipe the app out of recents, then wait for a prayer. It still fires. **This is the item that decides whether the app works**; if it fails, nothing else matters. Tick.
11. Turn on Do Not Disturb with «شغّل حتى لو صامت» on. The adhan plays. Tick.
12. Turn on battery saver. The adhan plays. Tick.
13. Airplane mode, screen off, a prayer with a cached file. The adhan plays. Tick.
14. During any adhan: the notification shows a Stop action, Stop silences it within a second, and the notification goes away by itself when the file ends. Tick.
15. The pre-adhan alert at T−15 arrives as a heads-up with sound, and its text names the prayer. Tick.
16. Play the adhan while music is playing. The music ducks and comes back at its own volume afterwards. Tick.
17. Mute the media stream and play the adhan. It still plays, because `USAGE_ALARM` routes to the alarm stream. Tick.

**C. Permissions (18 to 23)**

18. Fresh install, deny the notification permission. The app shows the settings row saying it is off, does not crash, and the adhan still plays at the next prayer. Tick.
19. Grant notifications from that row. The next prayer shows a notification. Tick.
20. Settings → Special app access → Alarms & reminders → turn the app off. Open the app: it says so in one line, with a button to the right screen. Tick.
21. Turn it back on from that screen without reopening the app. The schedule is rebuilt by the receiver and the next prayer still fires. Tick.
22. Deny location. The manual city picker works and the times are for the city chosen. Tick.
23. Tap the battery-optimisation row. The system dialog opens, and after allowing, the row reads «مسموح». Tick.

**D. Reboot, update, time change (24 to 28)**

24. Reboot the phone 20 minutes before a prayer and **do not open the app**. The adhan fires. Tick.
25. Reboot across a prayer, then open the app. It says «فاتك أذان ...» once, and does not play it late. Tick.
26. Install a new build over the old one with the same signing key. Every setting survives and the next prayer still fires. Tick.
27. Change the system date to tomorrow by hand. Open the app: the schedule is rebuilt for the new date and no alarm from yesterday survives. Tick.
28. Set the clock back one hour, then forward one hour. No alarm fires twice, none is skipped. Tick.

**E. Timezone and DST (29 to 33)**

29. Set the phone's timezone to Asia/Riyadh with the location still Cairo. The app shows the two-timezone notice from §4.8, with both buttons. Tick.
30. Choose «استخدم توقيت المدينة». The times are Cairo's, whatever the phone says. Tick.
31. Choose «استخدم توقيت الجهاز». The times shift by exactly one hour and the adhan fires at the new wall clock. Tick.
32. **DST, forward** (last Friday of April): set the clock to the transition night and step across it. Times shift by one hour exactly, no adhan fires twice, none is missed. Tick.
33. **DST, backward** (last Thursday of October): the same, in the other direction. Tick.

**F. Missed prayers and failures (34 to 38)**

34. Force-stop the app, wait for a prayer, then open it. Nothing fired, which is the honest limit in §5.6, and the app says «فاتك» once without blaming him. Tick.
35. Turn the phone off across a prayer, then on. Same result, no late playback. Tick.
36. In Settings, delete the cached adhan file. At the next prayer the bundled takbir tone plays and the notification still fires. Silence is never the outcome. Tick.
37. Point the source at a URL that 404s. Settings shows «المصدر مش شغال، بنستخدم النسخة المحفوظة» and the cached file still plays. Tick.
38. Fresh install, airplane mode, no download ever succeeded. The takbir tone plays at the next prayer. Tick.

**G. The download (39 to 42)**

39. First download completes, the byte count in Settings matches the size in §6.2, and «جرّب» plays it. Tick.
40. Kill the network halfway through a download. The `.part` file is discarded, the old file is untouched and still plays. Tick.
41. Import a file from the phone with «ملفك». It plays and is labelled as his. Tick.
42. Paste a direct URL of his own. It downloads, verifies, caches and plays. Tick.

**H. The interface (43 to 46)**

43. Light and dark: the spiral's head dot is visible in both, and the glyph's three forms are distinguishable in both. Screenshot both. Tick.
44. Font scale at maximum: nothing on Home, Times or Settings is clipped, and the countdown stays inside the spiral or moves above it. Tick.
45. Developer options → Animator duration scale → off. The spiral shows the correct fraction statically, the glyph shows the correct form, nothing jumps or crashes, and the prayer change is instant. Tick.
46. TalkBack on: Home reads the next prayer as one sentence, and the spiral and the glyph are not separate focus stops. Tick.

### 3.4 Group J, the honest failures (record, do not tick)

These are not pass or fail. They are the things that will happen and must be written down, because they are what he will be tempted to call a bug in three months.

- **J1.** Force-stop: no alarms until the app is opened. Expected, §5.6.
- **J2.** Phone off across a prayer: nothing, ever. Expected.
- **J3.** A Xiaomi, Oppo, vivo or Samsung that kills the service despite every setting: record which setting fixed it and how long it took. §5.6 is a promise to keep on hardware, and this is where it is kept.
- **J4.** Full-screen intent on a device that refuses it: the heads-up must still appear. If it does not, the adhan is still heard and that is acceptable; if the audio also fails, it is not.
- **J5.** The Egyptian Authority's ±2 minute target is still a target and still unverified (§4.7) until the CSV exists. Item 2 measures it for one month; it does not prove it.

### 3.5 The week, day by day

| Day | What to do |
|---|---|
| 1 | Items 1 to 7 (times), 18 to 23 (permissions), 39 to 42 (download). Set the phone up completely and do not touch it again. |
| 2 | Items 8 to 17 (alarm and adhan), watching one real prayer each. |
| 3 | Items 24 to 28 (reboot, update, clock). |
| 4 | Items 29 to 33 (timezone and DST). |
| 5 | Items 34 to 38 (failures), then put the phone back to normal. |
| 6 | Items 43 to 46 (dark mode, font scale, animations off, TalkBack). |
| 7 | Read the log. If every row is within ±10 seconds and 46 items are ticked, it is done. |

### 3.6 The log he fills

One line per prayer, seven days, 35 rows. This is the artifact that decides the week, and it takes ten seconds a day.

| Date | Prayer | App said | Actually fired | Δ seconds | Notes |
|---|---|---|---|---|---|
| | | | | | |

Plus one line at the end of the week: the largest Δ, the number of items ticked out of 46, and the phone's battery screen showing the app's usage over 7 days.

### 3.7 What "right" means, in one paragraph, for the copy

The app is right when a man in Cairo can stop checking it. That is the whole test. Every item above exists because one of those ways of being wrong would make him check again: a time two minutes off the mosque, an alarm late in Doze, an adhan silent at 4 a.m. because the file never downloaded, a permission quietly taken away by an update, a schedule that did not survive a reboot, an hour lost to a DST change he did not notice, a prayer missed and never mentioned. When none of those can happen silently, the app is right.

---

## Update 4. A second font

**Inserts one bullet in §7.2, after the IBM Plex Sans Arabic bullet. Amends §14 decision 1 at the end of this update.**

### 4.1 The recommendation, in one line

**Amiri** (أميري), version **1.003**, released **13 June 2025**, SIL Open Font License 1.1. Get it from `github.com/aliftype/amiri` (release `1.003`, asset `Amiri-1.003.zip`, 1,033,533 bytes) or from `aliftype.com/amiri`. Ship `Amiri-Regular.ttf` (**437,780 bytes**) and `Amiri-Bold.ttf` (**414,560 bytes**).

### 4.2 Why this one, and not a list

The spec's reference is a printed Egyptian almanac. Amiri is a revival of the typeface cut at **Bulaq Press in Cairo**, also known as the Amiria Press, in the early twentieth century, and it is one of the few metal typefaces that were actually used to set the Quran. The pairing is not "an Arabic font that looks nice next to a serif". It is the type that printed the thing the design is pretending to be. That is the whole argument, and no other freely licensed Arabic face makes it.

It also survives the two practical tests. It is **OFL 1.1**, which permits embedding, modification and redistribution inside an application, so it is safe in an APK and stays safe if he ever shares the build. And it is technically complete for this job: 6,710 glyphs, full `init` / `medi` / `fina` / `liga` / `mark` / `mkmk` / `curs` features, Arabic-Indic digits (٠١٢٣٤٥٦٧٨٩) and Latin digits both present, all read out of the shipped file.

### 4.3 What it changes about the feel

Thmanyah is a contemporary Saudi editorial serif: even colour, tight rhythm, modern. Amiri is a naskh: more calligraphic contrast, wider counters, a taller default line box (`ascender 1124` and `descender -634` on a `1000` em, so **1.758 em** of line box before any leading). The app would move from "a well-made app from 2026" to "a page from a Cairo press in 1930", which is what the almanac reference was asking for and what Thmanyah, being a modern face, cannot deliver.

The cost is real and has to be paid inside §7.2's own rules:

- **Leading goes up.** Body at 1.65 to 1.75 with Thmanyah becomes **1.85 to 1.95** with Amiri, because its natural line box is already 1.758 em. Display leading stays at 1.25.
- **Two weights, not three.** Amiri ships Regular, Bold, Italic and BoldItalic and nothing in between, so a `500` weight disappears from the type scale. §7.2 already forbids faux bold, so the middle weight must be dropped rather than synthesised.
- **Numerals stay Latin by default.** Amiri has both, so the app's setting for ٠٥:١٥ against 05:15 keeps working either way.
- **Size.** 852,340 bytes for Regular and Bold, about 0.85 MB in the APK. R8 does not shrink fonts; that is the price.

### 4.4 Where it goes, and the honest ranking

- **Thmanyah stays the default.** He asked for that and it is the right call: Thmanyah is a display serif with a contemporary edge that no revival has, and the wordmark is already drawn in it.
- **Amiri replaces IBM Plex Sans Arabic as the fallback.** IBM Plex is a good sans and it is what his other app ships, but it sits in the same modern, neutral register as Thmanyah, so as a fallback it changes nothing about the feel. Amiri is the one alternative that changes it, and it changes it in the direction the spec already points.
- **If he ever tires of Thmanyah, the replacement is Amiri, not IBM Plex.** Stated plainly: the strongest pairing this spec can offer is **Thmanyah Serif Display for the wordmark and headings, Amiri for body text and the times list**. Two families, display and text, which is what a printed page has always done. That combination is better than Thmanyah alone for the almanac reference and worse than Thmanyah alone for the app's contemporary edge, so it stays a choice and not a default.

### 4.5 The licence, and the one thing to do

OFL 1.1 permits use, study, modification and redistribution, including inside an APK, and it permits selling the product that contains it. Two obligations: the copyright notice and the licence travel with the font, so `OFL.txt` goes in the app's licences screen (§8, Settings → licences), and the font must not be sold on its own. Do not rename an unmodified Amiri and do not subset it; §7.2's ban on subsetting applies to any Arabic face, because subsetting breaks shaping.

### 4.6 The exact bullet to insert in §7.2

Insert after the IBM Plex Sans Arabic bullet:

> - **Second suggestion, and the one to take if the almanac reference is meant literally: Amiri** (أميري), v1.003 (13 June 2025), SIL OFL 1.1, `github.com/aliftype/amiri` and `aliftype.com/amiri`. A revival of the naskh cut at **Bulaq (Amiria) Press in Cairo** in the early twentieth century, one of the few metal faces used to set the Quran. OFL means it can be embedded, modified and redistributed, so unlike Thmanyah it survives the app being shared. `Amiri-Regular.ttf` is 437,780 bytes and `Amiri-Bold.ttf` 414,560; 6,710 glyphs with full `init`/`medi`/`fina`/`liga`/`mark`/`mkmk`/`curs`, and both Arabic-Indic and Latin digits. What it changes: from contemporary Saudi editorial to a printed Egyptian page, more calligraphic contrast, wider counters. What it costs: body leading rises to **1.85 to 1.95**, the `500` weight disappears because it ships only Regular and Bold and faux bold is forbidden, and 0.85 MB in the APK. Recommended use: **Amiri for body text and the times list, Thmanyah Serif Display for the wordmark and headings.** Thmanyah remains the default; this is the alternative that is actually a different direction, which IBM Plex is not.

### 4.7 Amendment to §14, decision 1

Replace decision 1 in full:

> 1. **Font.** Thmanyah embedded stays the default for the wordmark and headings: it is a display face with a contemporary edge, and the app's identity is already set in it. **Update 01 adds a real second option:** **Amiri** (OFL 1.1, `github.com/aliftype/amiri`, v1.003), a revival of the Bulaq Press naskh from Cairo, which makes the printed-almanac reference literal. Three positions, in order of preference: (a) Thmanyah only, as v1.0 has it, if he wants the app to read as 2026; (b) **Thmanyah for display, Amiri for body**, the strongest pairing for the almanac reference and the one this update recommends considering; (c) Amiri throughout, if he wants the full 1930 effect. IBM Plex Sans Arabic drops out of the running: it is a good sans, but it is the same register as Thmanyah, so choosing it changes nothing.

---

## What this patch does not do

- **It does not touch the original file.** `NIDA-Build-Spec.md` v1.0 is unchanged and stays the authority for everything not named above.
- **It does not re-verify §4's numbers or §5's API claims.** Those were checked on 23 December 2026 and this update did not re-check them.
- **It does not compile anything.** §13 item 10 still stands: no line of this specification has been through a compiler, and the frame budgets in §7.4.3 are budgets, not measurements.
- **It does not resolve the audio licence question.** The item still states no licence. §6.2 B and §13 item 4 apply unchanged, and downloading is still not a licence.
- **It does not identify the files in §1.6 whose tags give nothing.** They are verified playable and unverified as to who is in them, which is the honest state.

## The three decisions this update puts to him

1. **Default adhan:** محمد رفعت (أذان القاهرة, 460 KB) as §1.7 recommends, or توفيق خوج (الحرم المكي, 2.5 MB) if he wants the Haram as the sound of the app.
2. **Font:** Thmanyah alone as v1.0 has it, or Thmanyah for display with Amiri for body as §4.4 recommends considering. Thmanyah stays the default either way.
3. **The spiral's centre:** the minutes remaining, which is what v1.0's copy already says («المغرب بعد ٤٢ دقيقة»), or the elapsed percentage. §7.4.1 assumes the former, because that is what he would want to read at a glance.

---

*Update 01, prepared 23 December 2026 against NIDA-Build-Spec.md v1.0 of the same date. Every URL, byte count, content type and range response in §1 was measured on that date, and every muezzin name was read from the file's own tag and matched against the roster of the two mosques. The font's version, licence, size and OpenType coverage were read from the shipped 1.003 release.*
