package com.ziadev.nida.download

/**
 * Verified adhan audio catalog per NIDA-Build-Spec v1.0 §6.2 + Update 01 §1.3–§1.8.
 * All 53 tracks from archive.org/download/adhan_four_prayers verified HTTP 200 audio/mpeg
 * with HTTP 206 Range support on 23 December 2026.
 * Nothing is bundled in the APK except the 4-second fallback tone in res/raw.
 */
enum class AdhanSourceGroup(val labelAr: String) {
    ARCHIVE_EGYPT("مصر — أذان القاهرة والكبار (archive.org)"),
    ARCHIVE_HARAM("المسجد الحرام — مكة المكرمة (archive.org)"),
    ARCHIVE_NABAWI("المسجد النبوي — المدينة المنورة (archive.org)"),
    ARCHIVE_RECITERS("قرّاء معروفون (archive.org)"),
    ALADHAN_CDN("AlAdhan CDN"),
    ISLAMCAN("IslamCan"),
    CUSTOM("مخصص")
}

data class AdhanSource(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val url: String,
    val approxSizeBytes: Long,
    val group: AdhanSourceGroup,
    val durationLabel: String = "",
    val extension: String = "mp3",
    val isCaution: Boolean = false
)

object AdhanSources {
    const val CUSTOM_URL_ID = "custom_url"
    const val LOCAL_FILE_ID = "local_file"
    const val DEFAULT_ID = "archive_refaat_cairo"
    const val HARAM_QUICK_ID = "haram_tawfek_khoj"

    private const val ARCHIVE_BASE = "https://archive.org/download/adhan_four_prayers/"

    val BUILT_IN: List<AdhanSource> = listOf(
        // F. Egypt (8 files) — default pick: محمد رفعت (أذان القاهرة)
        AdhanSource(
            id = DEFAULT_ID,
            titleAr = "محمد رفعت — أذان القاهرة",
            subtitleAr = "الافتراضي · 128 kbps ستيريو · 3:24",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B1%D9%81%D8%B9%D8%AA.mp3",
            approxSizeBytes = 470_962L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "3:24"
        ),
        AdhanSource(
            id = "egypt_naeenaa",
            titleAr = "أحمد نعينع",
            subtitleAr = "32 kbps مونو · أخف حجم · 3:30",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%A7%D8%AD%D9%85%D8%AF%20%D9%86%D8%B9%D9%8A%D9%86%D8%B9.mp3",
            approxSizeBytes = 422_016L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "3:30"
        ),
        AdhanSource(
            id = "egypt_elbanna",
            titleAr = "محمد علي البنا",
            subtitleAr = "كلاسيك مصري · 2:33",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B9%D9%84%D9%8A%20%D8%A7%D9%84%D8%A8%D9%86%D8%A7.mp3",
            approxSizeBytes = 370_028L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "2:33"
        ),
        AdhanSource(
            id = "egypt_abdelbaset",
            titleAr = "عبد الباسط عبد الصمد",
            subtitleAr = "56 kbps مونو · 4:05",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D8%B5%D9%85%D8%AF.mp3",
            approxSizeBytes = 553_391L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "4:05"
        ),
        AdhanSource(
            id = "egypt_naqshabandi",
            titleAr = "سيد النقشبندي",
            subtitleAr = "من اسم الملف (بدون وسم مؤذن) · 2:37",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B3%D9%8A%D8%AF%20%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%8A.mp3",
            approxSizeBytes = 2_528_903L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "2:37"
        ),
        AdhanSource(
            id = "egypt_mostafa_esmaeel",
            titleAr = "مصطفى إسماعيل",
            subtitleAr = "من اسم الملف (بدون وسم ID3) · 3:05",
            url = "${ARCHIVE_BASE}mostaf_esmaeel.mp3",
            approxSizeBytes = 4_447_640L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "3:05"
        ),
        AdhanSource(
            id = "egypt_hosary",
            titleAr = "محمود خليل الحصري",
            subtitleAr = "من اسم الملف (بدون وسم ID3) · 3:03",
            url = "${ARCHIVE_BASE}mahmoud_hosary.mp3",
            approxSizeBytes = 730_627L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "3:03"
        ),
        AdhanSource(
            id = "egypt_islam_sobhy",
            titleAr = "إسلام صبحي",
            subtitleAr = "2:53",
            url = "${ARCHIVE_BASE}islam_sobhy.mp3",
            approxSizeBytes = 2_899_826L,
            group = AdhanSourceGroup.ARCHIVE_EGYPT,
            durationLabel = "2:53"
        ),

        // G. Masjid al-Haram (18 files)
        AdhanSource(
            id = HARAM_QUICK_ID,
            titleAr = "توفيق خوج — الحرم المكي",
            subtitleAr = "حالي · الأقصر والأسرع · 96 kbps · 2:25",
            url = "${ARCHIVE_BASE}tawfek_almonged.mp3",
            approxSizeBytes = 2_583_623L,
            group = AdhanSourceGroup.ARCHIVE_HARAM,
            durationLabel = "2:25"
        ),
        AdhanSource("haram_basaad", "محمد أحمد باسعد", "حالي · 2:08", "${ARCHIVE_BASE}_m_boasad.mp3", 3_369_721L, AdhanSourceGroup.ARCHIVE_HARAM, "2:08"),
        AdhanSource("haram_baafeef", "عبدالله أحمد باعفيف", "حالي · 3:06", "${ARCHIVE_BASE}ab_albafef.mp3", 3_544_473L, AdhanSourceGroup.ARCHIVE_HARAM, "3:06"),
        AdhanSource("haram_khoja", "أحمد يونس خوجه", "حالي · 3:22", "${ARCHIVE_BASE}ahmed_khokh.mp3", 4_423_535L, AdhanSourceGroup.ARCHIVE_HARAM, "3:22"),
        AdhanSource("haram_baqree", "عماد بقري", "حالي · 3:11", "${ARCHIVE_BASE}emad_bakry.mp3", 3_424_341L, AdhanSourceGroup.ARCHIVE_HARAM, "3:11"),
        AdhanSource("haram_essam_khan", "عصام علي خان", "حالي · 2:52", "${ARCHIVE_BASE}es_khan.mp3", 3_987_240L, AdhanSourceGroup.ARCHIVE_HARAM, "2:52"),
        AdhanSource("haram_saqqaf", "هاشم السقاف", "حالي · 2:43", "${ARCHIVE_BASE}h_elsakaf.mp3", 5_777_417L, AdhanSourceGroup.ARCHIVE_HARAM, "2:43"),
        AdhanSource("haram_shahat", "حسين شحات", "حالي · 3:06", "${ARCHIVE_BASE}hes_shat.mp3", 3_251_929L, AdhanSourceGroup.ARCHIVE_HARAM, "3:06"),
        AdhanSource("haram_amry", "محمد علي العمري", "حالي · 3:02", "${ARCHIVE_BASE}m_emary.mp3", 3_183_006L, AdhanSourceGroup.ARCHIVE_HARAM, "3:02"),
        AdhanSource("haram_abbas", "ماجد العباس", "حالي · 2:52", "${ARCHIVE_BASE}mgd_abas.mp3", 2_868_849L, AdhanSourceGroup.ARCHIVE_HARAM, "2:52"),
        AdhanSource("haram_fallatah", "سعيد فلاته", "حالي · 2:44", "${ARCHIVE_BASE}saed_flata.mp3", 3_657_435L, AdhanSourceGroup.ARCHIVE_HARAM, "2:44"),
        AdhanSource("haram_hafiz", "سهيل حافظ", "حالي · 3:05", "${ARCHIVE_BASE}sahel_hafz.mp3", 3_964_420L, AdhanSourceGroup.ARCHIVE_HARAM, "3:05"),
        AdhanSource("haram_rayes", "سامي الريس", "حالي · 3:02", "${ARCHIVE_BASE}sam_rasy.mp3", 2_996_252L, AdhanSourceGroup.ARCHIVE_HARAM, "3:02"),
        AdhanSource("haram_hassani", "تركي الحسني", "حالي · 3:24", "${ARCHIVE_BASE}tr_hosny.mp3", 3_610_546L, AdhanSourceGroup.ARCHIVE_HARAM, "3:24"),
        AdhanSource(
            id = "haram_ali_mullah",
            titleAr = "علي أحمد ملا",
            subtitleAr = "حالي، كبير المؤذنين · 3:24",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D9%84%D9%8A%20%D8%A8%D9%86%20%D8%A7%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D9%85%D9%84%D8%A7.mp3",
            approxSizeBytes = 409_088L,
            group = AdhanSourceGroup.ARCHIVE_HARAM,
            durationLabel = "3:24"
        ),
        AdhanSource("haram_m_moazen", "محمد مؤذن", "سابق (1970-2025) · 2:17", "${ARCHIVE_BASE}m_moazen.mp3", 2_481_710L, AdhanSourceGroup.ARCHIVE_HARAM, "2:17"),
        AdhanSource("haram_eb_madny", "إبراهيم عادل المدني", "سابق (توفي 2026) · 3:03", "${ARCHIVE_BASE}eb_madny.mp3", 3_136_370L, AdhanSourceGroup.ARCHIVE_HARAM, "3:03"),
        AdhanSource("haram_maghriby", "محمد مغربي", "غير مدرج في قائمة المؤذنين · 3:04", "${ARCHIVE_BASE}moh_maghriby.mp3", 3_867_729L, AdhanSourceGroup.ARCHIVE_HARAM, "3:04", isCaution = true),

        // H. The Prophet's Mosque (21 files)
        AdhanSource("nabawi_mahdy_barri", "مهدي بن يوسف بري", "حالي · 320 kbps مونو · المسجد النبوي · 4:14", "${ARCHIVE_BASE}mahdy_bn_yousf.mp3", 6_809_418L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:14"),
        AdhanSource("nabawi_adel_kateb", "عادل بن عبدالرحمن كاتب", "حالي · 4:14", "${ARCHIVE_BASE}adel_kateb.mp3", 6_090_220L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:14"),
        AdhanSource("nabawi_khashoggi_sr", "عبد الرحمن خاشقجي", "حالي، كبير المؤذنين (من اسم الملف) · 2:20", "${ARCHIVE_BASE}abdelrahman_khaghky.mp3", 561_040L, AdhanSourceGroup.ARCHIVE_NABAWI, "2:20"),
        AdhanSource(
            id = "nabawi_essam_bukhari",
            titleAr = "عصام بن حسين بخاري",
            subtitleAr = "حالي · الحرم المدني · 4:44",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%B5%D8%A7%D9%85%20%D8%A8%D8%AE%D8%A7%D8%B1%D9%8A.mp3",
            approxSizeBytes = 2_278_173L,
            group = AdhanSourceGroup.ARCHIVE_NABAWI,
            durationLabel = "4:44"
        ),
        AdhanSource(
            id = "nabawi_omar_sunbul",
            titleAr = "عمر بن نبيل سنبل",
            subtitleAr = "حالي · الحرم المدني · 4:16",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D9%85%D8%B1%20%D8%B3%D9%86%D8%A8%D9%84.mp3",
            approxSizeBytes = 4_103_421L,
            group = AdhanSourceGroup.ARCHIVE_NABAWI,
            durationLabel = "4:16"
        ),
        AdhanSource("nabawi_anas_sharif", "أنس بن نزيه الشريف", "حالي · 3:59", "${ARCHIVE_BASE}anas_elsharef.mp3", 2_863_053L, AdhanSourceGroup.ARCHIVE_NABAWI, "3:59"),
        AdhanSource("nabawi_ahmed_afifi", "أحمد بن محمد عفيفي", "حالي · 2:53", "${ARCHIVE_BASE}ahmed_afefy.mp3", 2_762_157L, AdhanSourceGroup.ARCHIVE_NABAWI, "2:53"),
        AdhanSource("nabawi_ashraf_afifi", "أشرف بن محمد عفيفي", "حالي · 4:46", "${ARCHIVE_BASE}asharf_afify.mp3", 1_142_839L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:46"),
        AdhanSource("nabawi_iyad_shukri", "إياد بن أحمد شكري", "حالي · 3:01", "${ARCHIVE_BASE}eyad_shokry.mp3", 5_032_108L, AdhanSourceGroup.ARCHIVE_NABAWI, "3:01"),
        AdhanSource("nabawi_hassan_khashoggi", "حسن بن عبدالرحمن خاشقجي", "حالي · 4:48", "${ARCHIVE_BASE}hassan_khashokgy.mp3", 7_963_942L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:48"),
        AdhanSource("nabawi_qassas", "محمد بن مروان قصاص", "حالي · 4:09", "${ARCHIVE_BASE}mohmed_bn_kasas.mp3", 2_996_634L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:09"),
        AdhanSource("nabawi_osama_akhdar", "أسامة بن إبراهيم الأخضر", "حالي · 4:09", "${ARCHIVE_BASE}osame_elakhder.mp3", 3_985_383L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:09"),
        AdhanSource("nabawi_sami_diouli", "سامي بن محمد ديولي", "حالي · 3:35", "${ARCHIVE_BASE}samy_delue.mp3", 862_180L, AdhanSourceGroup.ARCHIVE_NABAWI, "3:35"),
        AdhanSource("nabawi_omar_kamal", "عمر بن يوسف كمال", "حالي · 2:15", "${ARCHIVE_BASE}omer_kamal.mp3", 541_605L, AdhanSourceGroup.ARCHIVE_NABAWI, "2:15"),
        AdhanSource("nabawi_hunaini", "عبدالله بن خطاب الحنيني", "حالي · 3:19", "${ARCHIVE_BASE}abdallah_elhaneny.mp3", 2_395_394L, AdhanSourceGroup.ARCHIVE_NABAWI, "3:19"),
        AdhanSource(
            id = "nabawi_suraihi",
            titleAr = "عبدالمجيد بن سلامة السريحي",
            subtitleAr = "حالي · 3:12",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%B9%D8%A8%D8%AF%20%D8%A7%D9%84%D9%85%D8%AC%D9%8A%D8%AF%20%D8%A7%D9%84%D8%B3%D8%B1%D9%8A%D8%AD%D9%8A.mp3",
            approxSizeBytes = 3_143_447L,
            group = AdhanSourceGroup.ARCHIVE_NABAWI,
            durationLabel = "3:12"
        ),
        AdhanSource(
            id = "nabawi_daghreeree",
            titleAr = "حمد الدغريري",
            subtitleAr = "حالي · 3:08",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D8%AF%D8%BA%D8%B1%D9%8A%D8%AF%D9%8A.mp3",
            approxSizeBytes = 3_011_577L,
            group = AdhanSourceGroup.ARCHIVE_NABAWI,
            durationLabel = "3:08"
        ),
        AdhanSource("nabawi_alansari", "أحمد بن محمد الأنصاري", "حالي · 4:16", "${ARCHIVE_BASE}ahmed_alansary.mp3", 8_512_125L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:16"),
        AdhanSource("nabawi_faisal_numan", "فيصل عبد الملك نعمان", "سابق (توفي 2025) · 4:03", "${ARCHIVE_BASE}fasal_noaman.mp3", 972_521L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:03"),
        AdhanSource("nabawi_mostafa_numan", "مصطفى نعمان", "سابق · 4:28", "${ARCHIVE_BASE}mostafa_nomaan.mp3", 6_261_447L, AdhanSourceGroup.ARCHIVE_NABAWI, "4:28"),
        AdhanSource("nabawi_najdi", "عبد المطلب النجدي", "سابق · 3:20", "${ARCHIVE_BASE}abdelmotalib_nagdy.mp3", 798_441L, AdhanSourceGroup.ARCHIVE_NABAWI, "3:20"),

        // I. Well-known reciters (6 files)
        AdhanSource(
            id = "reciter_ajmi",
            titleAr = "أحمد العجمي",
            subtitleAr = "السعودية · 2:10",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D8%A3%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D8%B9%D8%AC%D9%85%D9%8A.mp3",
            approxSizeBytes = 2_088_306L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "2:10"
        ),
        AdhanSource(
            id = "reciter_alafasy_archive",
            titleAr = "مشاري راشد العفاسي",
            subtitleAr = "الكويت · 4:01",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D8%B4%D8%A7%D8%B1%D9%8A%20%D8%A7%D9%84%D8%B9%D8%A7%D9%81%D8%B3%D9%8A.mp3",
            approxSizeBytes = 1_995_676L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "4:01"
        ),
        AdhanSource(
            id = "reciter_qatami",
            titleAr = "ناصر القطامي",
            subtitleAr = "السعودية · 2:16",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%86%D8%A7%D8%B5%D8%B1%20%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A.mp3",
            approxSizeBytes = 2_241_376L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "2:16"
        ),
        AdhanSource(
            id = "reciter_dosari",
            titleAr = "ياسر الدوسري",
            subtitleAr = "السعودية، إمام الحرم · 3:02",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%8A%D8%A7%D8%B3%D8%B1%20%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A.mp3",
            approxSizeBytes = 1_527_648L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "3:02"
        ),
        AdhanSource(
            id = "reciter_fares_abbad",
            titleAr = "فارس عباد",
            subtitleAr = "اليمن (من اسم الملف) · 2:36",
            url = "${ARCHIVE_BASE}fars_abad.mp3",
            approxSizeBytes = 3_737_319L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "2:36"
        ),
        AdhanSource(
            id = "reciter_mansour_salimi",
            titleAr = "منصور السالمي",
            subtitleAr = "السعودية (من اسم الملف) · 2:28",
            url = "${ARCHIVE_BASE}%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A8%D8%B5%D9%88%D8%AA%20%D9%85%D9%86%D8%B5%D9%88%D8%B1%20%D8%A7%D9%84%D8%B3%D8%A7%D9%84%D9%85%D9%8A.mp3",
            approxSizeBytes = 2_371_682L,
            group = AdhanSourceGroup.ARCHIVE_RECITERS,
            durationLabel = "2:28"
        ),

        // A. AlAdhan CDN (from v1.0 §6.2 A)
        AdhanSource("aladhan_a4_alafasy", "مشاري راشد العفاسي (دبي)", "AlAdhan CDN · جودة عالية", "https://cdn.aladhan.com/audio/adhans/a4.mp3", 5_375_044L, AdhanSourceGroup.ALADHAN_CDN),
        AdhanSource("aladhan_a7_alafasy", "مشاري راشد العفاسي", "AlAdhan CDN", "https://cdn.aladhan.com/audio/adhans/a7.mp3", 3_881_483L, AdhanSourceGroup.ALADHAN_CDN),
        AdhanSource("aladhan_a1_nafees", "أحمد النفيس", "AlAdhan CDN", "https://cdn.aladhan.com/audio/adhans/a1.mp3", 3_418_938L, AdhanSourceGroup.ALADHAN_CDN),
        AdhanSource("aladhan_a11_zahrani", "منصور الزهراني", "AlAdhan CDN", "https://cdn.aladhan.com/audio/adhans/a11-mansour-al-zahrani.mp3", 3_358_625L, AdhanSourceGroup.ALADHAN_CDN),
        AdhanSource("aladhan_a2_ozcan", "حافظ مصطفى أوزجان (تركيا)", "AlAdhan CDN", "https://cdn.aladhan.com/audio/adhans/a2.mp3", 3_805_132L, AdhanSourceGroup.ALADHAN_CDN),

        // C. IslamCan lightweight files
        AdhanSource("islamcan_azan1", "أذان خفيف (1)", "IslamCan · حجم صغير", "https://www.islamcan.com/audio/adhan/azan1.mp3", 670_770L, AdhanSourceGroup.ISLAMCAN),
        AdhanSource("islamcan_azan5", "أذان خفيف (5)", "IslamCan · حجم صغير", "https://www.islamcan.com/audio/adhan/azan5.mp3", 644_473L, AdhanSourceGroup.ISLAMCAN),
        AdhanSource("islamcan_azan21", "أذان خفيف (21)", "IslamCan · حجم صغير", "https://www.islamcan.com/audio/adhan/azan21.mp3", 489_989L, AdhanSourceGroup.ISLAMCAN)
    )

    fun findById(id: String): AdhanSource? = BUILT_IN.firstOrNull { it.id == id }
}
