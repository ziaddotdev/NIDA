package com.ziadev.nida.prayer

import com.batoulapps.adhan2.CalculationMethod

/**
 * Full calculation method picker table matching spec §4.2.
 * Pure Kotlin/JVM. Zero android.* imports.
 */
enum class NidaMethod(
    val adhanMethod: CalculationMethod,
    val arabicName: String,
    val anglesLabel: String,
    val regionNote: String,
    val hasCautionNote: Boolean = false
) {
    EGYPTIAN(
        adhanMethod = CalculationMethod.EGYPTIAN,
        arabicName = "الهيئة المصرية العامة للمساحة",
        anglesLabel = "19.5° / 17.5°",
        regionNote = "الافتراضي. مصر، سوريا، العراق، لبنان، ماليزيا."
    ),
    UMM_AL_QURA(
        adhanMethod = CalculationMethod.UMM_AL_QURA,
        arabicName = "أم القرى، مكة المكرمة",
        anglesLabel = "18.5° / 90 د بعد المغرب",
        regionNote = "شبه الجزيرة العربية. +30 دقيقة للعشاء في رمضان تلقائياً."
    ),
    MUSLIM_WORLD_LEAGUE(
        adhanMethod = CalculationMethod.MUSLIM_WORLD_LEAGUE,
        arabicName = "رابطة العالم الإسلامي",
        anglesLabel = "18° / 17°",
        regionNote = "أوروبا، شرق آسيا، أجزاء من الأمريكتين."
    ),
    KARACHI(
        adhanMethod = CalculationMethod.KARACHI,
        arabicName = "جامعة العلوم الإسلامية، كراتشي",
        anglesLabel = "18° / 18°",
        regionNote = "باكستان، الهند، بنجلاديش، أفغانستان."
    ),
    DUBAI(
        adhanMethod = CalculationMethod.DUBAI,
        arabicName = "دبي",
        anglesLabel = "18.2° / 18.2°",
        regionNote = "الخليج."
    ),
    KUWAIT(
        adhanMethod = CalculationMethod.KUWAIT,
        arabicName = "الكويت",
        anglesLabel = "18° / 17.5°",
        regionNote = "الكويت."
    ),
    QATAR(
        adhanMethod = CalculationMethod.QATAR,
        arabicName = "قطر",
        anglesLabel = "18° / 90 د",
        regionNote = "قطر."
    ),
    SINGAPORE(
        adhanMethod = CalculationMethod.SINGAPORE,
        arabicName = "سنغافورة",
        anglesLabel = "20° / 18°",
        regionNote = "جنوب شرق آسيا."
    ),
    TURKEY(
        adhanMethod = CalculationMethod.TURKEY,
        arabicName = "ديانت، تركيا",
        anglesLabel = "18° / 17°",
        regionNote = "تركيا."
    ),
    MOON_SIGHTING_COMMITTEE(
        adhanMethod = CalculationMethod.MOON_SIGHTING_COMMITTEE,
        arabicName = "لجنة رؤية الهلال",
        anglesLabel = "18° / 18°",
        regionNote = "تعديلات موسمية مدمجة."
    ),
    NORTH_AMERICA(
        adhanMethod = CalculationMethod.NORTH_AMERICA,
        arabicName = "ISNA، أمريكا الشمالية",
        anglesLabel = "15° / 15°",
        regionNote = "موجودة للشمول؛ مصدر المكتبة نفسه بيقول إن الزوايا دي غير مُوصى بها.",
        hasCautionNote = true
    ),
    OTHER(
        adhanMethod = CalculationMethod.OTHER,
        arabicName = "مخصص",
        anglesLabel = "زوايا يدوية",
        regionNote = "للمتقدمين: أدخل زوايا الفجر والعشاء بنفسك."
    );

    companion object {
        fun fromNameOrDefault(name: String?): NidaMethod =
            entries.firstOrNull { it.name == name } ?: EGYPTIAN
    }
}
