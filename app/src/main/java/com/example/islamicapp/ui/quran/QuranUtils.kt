package com.example.islamicapp.ui.quran

import android.content.Context
import android.content.Intent

fun shareAyah(
    context: Context, 
    surahName: String, 
    ayahNumber: Int, 
    arabicText: String, 
    turkishText: String
) {
    val shareText = """
        $surahName Sûresi, $ayahNumber. Ayet:
        "$arabicText"
        Meal: "$turkishText"
        - IslamicApp ile paylaşıldı
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }
    
    val shareIntent = Intent.createChooser(sendIntent, "Ayeti Paylaş")
    context.startActivity(shareIntent)
}
