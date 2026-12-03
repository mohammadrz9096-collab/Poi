package com.example.model

enum class LessonMotif {
    PRAISE_COSMOS,        // ستایش
    SPRING_AND_STONE,     // درس ۱: چشمه و سنگ
    SCHOLAR_LAMP,         // درس ۲: از آموختن ننگ مدار
    JUSTICE_WALL,         // درس ۳: پاسداری از حقیقت / دیوار عدل
    BROKEN_CHAINS,        // درس ۵: بیداد ظالمان
    DOVE_AND_SECRET,      // درس ۶: مهر و وفا / حقه راز
    ROSE_AND_NIGHTINGALE, // درس ۷: جمال و کمال / بوی گل و ریحان‌ها
    DESERT_CARAVAN,       // درس ۸: سفر به بصره / شبی در کاروان
    ARTIST_EASEL,         // درس ۹: کلاس نقاشی / پیرمرد چشم ما بود
    NAVAL_WAVES,          // درس ۱۰: دریادلان صف‌شکن
    CYPRESS_HOMELAND,     // درس ۱۱: خاک آزادگان
    ARCHER_BOW,           // درس ۱۲: رستم و اشکبوس
    FORTRESS_HORSEMAN,    // درس ۱۳: گردآفرید
    PARROT_APOTHECARY,    // درس ۱۴: طوطی و بقال
    WINTER_STARLIGHT,     // درس ۱۶: خسرو / طراران
    GOLDEN_DAWN,          // درس ۱۷: سپیده‌دم / مزار شاعر
    STARRY_PRAYER         // درس ۱۸ و نیایش: عظمت نگاه / نیایش الهی
}

data class LessonWordItem(
    val word: String,
    val meaning: String,
    val category: String,
    val isImportantForExam: Boolean = true
)

data class LessonSegment(
    val heading: String,
    val content: String,
    val isPoetry: Boolean = false,
    val qalamroZabani: String,
    val qalamroAdabi: String,
    val qalamroFekri: String
)

data class NightExamSheet(
    val conceptualSummary: String,
    val keyZabaniPoints: List<String>,
    val keyAdabiPoints: List<String>,
    val keyFekriPoints: List<String>,
    val highFrequencyWords: List<String>,
    val examTraps: List<String>
)

data class Lesson(
    val id: Int,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val motif: LessonMotif,
    val sourceBook: String,
    val authorName: String,
    val bookPages: String,
    val literaryEra: String,
    val baseExamWeightPercent: Int,
    val vocabularyStart: List<LessonWordItem>,
    val segments: List<LessonSegment>,
    val grammarTopicIds: List<String>,
    val nightExamSheet: NightExamSheet
)

data class ClauseSyntaxBreakdown(
    val clauseText: String,
    val nahad: String,       // نهاد و نوع آن
    val mafool: String,      // مفعول یا «ندارد»
    val mosnad: String,      // مسند یا «ندارد»
    val motammam: String,    // متمم و حرف اضافه
    val feal: String,        // فعل، زمان، شخص و گذرا/ناگذر
    val otherRoles: String   // قید، منادا، مضاف‌الیه، صفت، حذف یا «را»
)

data class VerseSyntaxAnalysis(
    val id: String,
    val lessonId: Int,
    val lessonTitle: String,
    val sourceLocation: String, // مثال: «ستایش کتاب • صفحه ۲ • شاعر: حکیم ابوالقاسم فردوسی»
    val couplet: String,
    val fluentMeaning: String,
    val rhetoricDevices: List<String>,
    val clauses: List<ClauseSyntaxBreakdown>
)

data class WordMeaning(
    val label: String,
    val definition: String,
    val example: String,
    val isBookContext: Boolean = false
)

data class SearchableWord(
    val id: String,
    val word: String,
    val lessonId: Int,
    val lessonTitle: String,
    val sectionAndPage: String,
    val meanings: List<WordMeaning>,
    val cognateRoot: String,
    val cognates: List<String>,
    val isHighFrequency: Boolean = false,
    val isEndOfBook: Boolean = true
)

data class LiteraryWork(
    val title: String,
    val description: String
)

data class LiteraryFigure(
    val id: String,
    val name: String,
    val epithetInParens: String,
    val eraAndDates: String,
    val summary: String,
    val notableWorks: List<LiteraryWork>,
    val lessonConnections: List<String>,
    val relatedLessonIds: List<Int>
)

enum class GrammarCategory(val titleFa: String) {
    ZABANI("دستور زبان فارسی"),
    ADABI("آرایه‌های ادبی"),
    EMLA("املا و نکته‌های زبانی")
}

data class GrammarTopic(
    val id: String,
    val title: String,
    val category: GrammarCategory,
    val relatedLessons: String,
    val explanation: String,
    val keyRules: List<String>,
    val examplesFromBook: List<String>,
    val examTrap: String
)

enum class BudgetCategory(val titleFa: String, val defaultSharePercent: Int) {
    TRUE_FALSE("سوالات صحیح و غلط", 10),
    WORD_MEANING("معنی واژگان و لغات", 15),
    VERSE_MEANING("معنی کردن بیت و عبارت", 15),
    RHETORIC_FINDER("پیدا کردن آرایه ادبی", 15),
    GRAMMAR_SYNTAX("دستور، نهاد، مفعول و «را»", 10),
    VERSE_COMPLETION("تکمیل مصرع و شعر", 10),
    HISTORY_VOCAB("تاریخ ادبیات و آثار", 10),
    DESCRIPTIVE("سوالات تشریحی (معنی، قلمرو و دستور)", 15)
}

enum class QuestionDifficulty(val titleFa: String) {
    ADVANCED("پیشرفته و مفهومی"),
    OLYMPIAD("فوق‌پیشرفته و ترکیبی")
}

data class ExamQuestion(
    val id: String,
    val lessonId: Int,
    val lessonTitle: String,
    val budgetCategory: BudgetCategory,
    val difficulty: QuestionDifficulty,
    val stem: String,
    val givenHemistich: String? = null,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String,
    val isAiGenerated: Boolean = false,
    val isDescriptive: Boolean = false,
    val modelAnswer: String = "",
    val gradingKeywords: List<String> = emptyList()
)

enum class ExamMode(
    val titleFa: String,
    val subtitleFa: String,
    val defaultLessonIds: List<Int>
) {
    MOSTAMAR_1(
        titleFa = "آزمون مستمر اول",
        subtitleFa = "دروس آغازین کتاب (ستایش تا درس ۳)",
        defaultLessonIds = listOf(0, 1, 2, 3)
    ),
    NOBAT_1(
        titleFa = "آزمون نوبت اول",
        subtitleFa = "نیم‌سال اول با بودجه‌بندی استاندارد (ستایش تا درس ۹)",
        defaultLessonIds = listOf(0, 1, 2, 3, 5, 6, 7, 8, 9)
    ),
    NOBAT_2(
        titleFa = "آزمون نوبت دوم",
        subtitleFa = "کل کتاب با تمرکز بر نیم‌سال دوم (دروس ۱۰ تا ۱۸ و نیایش)",
        defaultLessonIds = listOf(10, 11, 12, 13, 14, 16, 17, 18)
    ),
    CUSTOM(
        titleFa = "انتخاب آزاد و ترکیبی",
        subtitleFa = "انتخاب دلخواه درس‌ها، تعداد سوال، نوع تست و بارم‌بندی سفارشی",
        defaultLessonIds = listOf(1, 7, 12, 14)
    )
}

data class ExamConfig(
    val mode: ExamMode = ExamMode.CUSTOM,
    val selectedLessonIds: Set<Int> = setOf(1, 7, 12),
    val questionCount: Int = 20,
    val pointPerQuestion: Double = 1.0,
    val enabledCategories: Set<BudgetCategory> = BudgetCategory.entries.toSet(),
    val includeAiQuestions: Boolean = false
) {
    val totalScore: Double get() = questionCount * pointPerQuestion
}

data class ExamAttemptRecord(
    val id: String,
    val timestampMillis: Long,
    val modeTitle: String,
    val lessonTitlesSummary: String,
    val correctCount: Int,
    val totalCount: Int,
    val earnedScore: Double,
    val maxScore: Double,
    val perLessonBreakdown: Map<String, Pair<Int, Int>>,
    val perCategoryBreakdown: Map<String, Pair<Int, Int>>,
    val isTampered: Boolean = false
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)
