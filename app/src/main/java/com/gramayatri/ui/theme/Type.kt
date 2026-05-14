package com.gramayatri.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.gramayatri.R
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage    = "com.google.android.gms",
    certificates       = R.array.com_google_android_gms_fonts_certs
)

val OutfitFont = GoogleFont("Outfit")

val OutfitFamily = FontFamily(
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.ExtraBold),
    Font(googleFont = OutfitFont, fontProvider = provider, weight = FontWeight.Black),
)

val GramaYatriTypography = Typography(
    displayLarge  = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Black,    fontSize = 52.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Black,    fontSize = 36.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Black,    fontSize = 26.sp, letterSpacing = (-0.5).sp),
    headlineMedium= TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 22.sp),
    headlineSmall = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 18.sp),
    titleLarge    = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 14.sp),
    titleMedium   = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 13.sp, letterSpacing = 0.2.sp),
    titleSmall    = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 12.sp),
    bodyLarge     = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Medium,   fontSize = 14.sp),
    bodyMedium    = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Medium,   fontSize = 12.sp),
    bodySmall     = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Medium,   fontSize = 11.sp),
    labelLarge    = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.ExtraBold,fontSize = 10.sp, letterSpacing = 0.5.sp),
    labelMedium   = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Bold,     fontSize = 9.sp,  letterSpacing = 0.3.sp),
    labelSmall    = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 9.sp,  letterSpacing = 2.sp),
)
