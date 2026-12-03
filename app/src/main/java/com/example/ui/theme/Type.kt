package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val LalezarDisplayFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Bold)
)

val ClassicalPoetryFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

val AmiriFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

val MarkaziFamily = FontFamily(
    Font(R.font.markazi_text, FontWeight.Normal),
    Font(R.font.markazi_text, FontWeight.Medium),
    Font(R.font.markazi_text, FontWeight.Bold)
)

val ReadexProFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Medium),
    Font(R.font.readex_pro, FontWeight.Bold)
)

val NotoNastaliqFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

enum class AppFontOption(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val family: FontFamily
) {
    VAZIRMATN("vazirmatn", "وزیرمتن (پیش‌فرض)", "مدرن، خوانا و استاندارد", VazirmatnFamily),
    NASTALIQ("nastaliq", "نستعلیق تحریری", "خط اصیل ایرانی و کشیدگی سنتی", NotoNastaliqFamily),
    NOTO_NASKH("noto_naskh", "نسخ دیوانی", "سنتی، کتابی و متعادل", ClassicalPoetryFamily),
    AMIRI("amiri", "امیری کلاسیک", "حروف‌چینی اصیل شعر و نثر", AmiriFamily),
    MARKAZI("markazi", "مرکزی ادبی", "شکیل و مناسب متون طولانی", MarkaziFamily),
    READEX_PRO("readex_pro", "ریدکس هندسی", "منظم، تمیز و مدرن", ReadexProFamily),
    LALEZAR("lalezar", "لاله‌زار نمایشی", "برجسته و پرانرژی", LalezarDisplayFamily);

    companion object {
        fun fromId(id: String?): AppFontOption =
            entries.firstOrNull { it.id == id } ?: VAZIRMATN
    }
}

private fun TextUnit.scaled(scale: Float): TextUnit = (this.value * scale).sp

fun buildParsiBanTypography(
    fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    fontScale: Float = 1.0f
): Typography {
    val safeScale = fontScale.coerceIn(0.85f, 1.45f)
    val lineMult = if (fontOption == AppFontOption.NASTALIQ) 1.45f else 1.0f
    val bodyFamily = fontOption.family
    val headingFamily = if (fontOption == AppFontOption.VAZIRMATN) LalezarDisplayFamily else fontOption.family

    return Typography(
        displaySmall = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 30.sp.scaled(safeScale),
            lineHeight = 40.sp.scaled(safeScale * lineMult)
        ),
        headlineMedium = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp.scaled(safeScale),
            lineHeight = 34.sp.scaled(safeScale * lineMult)
        ),
        headlineSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp.scaled(safeScale),
            lineHeight = 30.sp.scaled(safeScale * lineMult)
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp.scaled(safeScale),
            lineHeight = 27.sp.scaled(safeScale * lineMult)
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp.scaled(safeScale),
            lineHeight = 24.sp.scaled(safeScale * lineMult)
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp.scaled(safeScale),
            lineHeight = 21.sp.scaled(safeScale * lineMult)
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp.scaled(safeScale),
            lineHeight = 25.sp.scaled(safeScale * lineMult)
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp.scaled(safeScale),
            lineHeight = 22.sp.scaled(safeScale * lineMult)
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp.scaled(safeScale),
            lineHeight = 19.sp.scaled(safeScale * lineMult)
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp.scaled(safeScale),
            lineHeight = 19.sp.scaled(safeScale * lineMult)
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp.scaled(safeScale),
            lineHeight = 17.sp.scaled(safeScale * lineMult)
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp.scaled(safeScale),
            lineHeight = 15.sp.scaled(safeScale * lineMult)
        )
    )
}
