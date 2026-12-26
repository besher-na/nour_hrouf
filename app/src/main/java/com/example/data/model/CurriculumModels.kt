package com.example.data.model

enum class LearningCategory {
    LETTER,
    NUMBER,
    WORD
}

enum class ArticulationType {
    THROAT,      // حروف الحلق مثل أ، هـ، ع، ح، غ، خ
    LIPS,        // حروف الشفتين مثل ب، م، و، ف
    TONGUE_TIP,  // طرف اللسان مثل ت، د، ط، ن، ر، ل، س، ص، ز، ث، ذ، ظ
    TONGUE_BACK, // أقصى/وسط اللسان مثل ج، ش، ي، ك، ق، ض
}

data class LetterForms(
    val isolated: String,
    val initial: String,
    val medial: String,
    val finalForm: String
)

data class ArabicLetter(
    val id: String,
    val glyph: String,
    val name: String,
    val phoneticCue: String,
    val mouthShapeHint: String,
    val signHint: String,
    val articulationType: ArticulationType,
    val vibrationPattern: List<Long>,
    val exampleWord: String,
    val exampleEmoji: String,
    val forms: LetterForms,
    val accentHex: Long
)

data class ArabicNumber(
    val id: String,
    val value: Int,
    val easternGlyph: String,
    val westernGlyph: String,
    val wordName: String,
    val signHint: String,
    val objectEmoji: String,
    val accentHex: Long
)

enum class WordCategory(val titleAr: String, val emoji: String) {
    ANIMALS("الحيوانات", "🦁"),
    FRUITS("الفواكه", "🍓"),
    FAMILY("العائلة", "🏡"),
    NATURE("الطبيعة", "🌈"),
    SCHOOL("المدرسة", "🎒")
}

data class ArabicWord(
    val id: String,
    val word: String,
    val category: WordCategory,
    val emoji: String,
    val letters: List<String>,
    val signHint: String,
    val visualCue: String,
    val accentHex: Long
)
