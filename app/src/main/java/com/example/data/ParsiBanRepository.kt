package com.example.data

import com.example.model.BudgetCategory
import com.example.model.ExamConfig
import com.example.model.ExamQuestion
import com.example.model.GrammarCategory
import com.example.model.GrammarTopic
import com.example.model.Lesson
import com.example.model.LiteraryFigure
import com.example.model.QuestionDifficulty
import com.example.model.SearchableWord
import com.example.model.VerseSyntaxAnalysis
import com.example.util.PersianTextNormalizer
import kotlin.math.abs

class ParsiBanRepository {

    val lessons: List<Lesson> = (lessonsPart1 + lessonsPart2 + lessonsPart3).sortedBy { it.id }

    val glossary: List<SearchableWord> = searchableGlossaryBank + searchableGlossaryExtraBank

    val literaryFigures: List<LiteraryFigure> = literaryHistoryBank

    val grammarTopics: List<GrammarTopic> = grammarAndRhetoricTopics

    val verseSyntaxList: List<VerseSyntaxAnalysis> = verseSyntaxAnalyses

    private val perLessonQuestionsCache: Map<Int, List<ExamQuestion>> by lazy {
        lessons.associate { lesson ->
            lesson.id to buildComprehensiveQuestionsForLesson(lesson)
        }
    }

    fun getLessonById(id: Int): Lesson? = lessons.firstOrNull { it.id == id }

    fun getVerseSyntaxForLesson(lessonId: Int): List<VerseSyntaxAnalysis> =
        verseSyntaxList.filter { it.lessonId == lessonId }

    fun searchVerseSyntax(query: String, lessonFilterId: Int? = null): List<VerseSyntaxAnalysis> {
        return verseSyntaxList.filter { vs ->
            val matchLesson = lessonFilterId == null || vs.lessonId == lessonFilterId
            val matchQuery = query.isBlank() ||
                PersianTextNormalizer.matches(vs.couplet, query) ||
                PersianTextNormalizer.matches(vs.sourceLocation, query) ||
                PersianTextNormalizer.matches(vs.fluentMeaning, query) ||
                vs.rhetoricDevices.any { PersianTextNormalizer.matches(it, query) } ||
                vs.clauses.any {
                    PersianTextNormalizer.matches(it.nahad, query) ||
                        PersianTextNormalizer.matches(it.mafool, query) ||
                        PersianTextNormalizer.matches(it.mosnad, query) ||
                        PersianTextNormalizer.matches(it.motammam, query) ||
                        PersianTextNormalizer.matches(it.feal, query)
                }
            matchLesson && matchQuery
        }
    }

    fun searchGlossary(
        query: String,
        lessonFilterId: Int? = null,
        highFrequencyOnly: Boolean = false
    ): List<SearchableWord> {
        return glossary.filter { item ->
            val matchLesson = lessonFilterId == null || item.lessonId == lessonFilterId
            val matchFreq = !highFrequencyOnly || item.isHighFrequency
            val matchQuery = query.isBlank() ||
                PersianTextNormalizer.matches(item.word, query) ||
                PersianTextNormalizer.matches(item.lessonTitle, query) ||
                item.meanings.any { PersianTextNormalizer.matches(it.definition, query) } ||
                item.cognates.any { PersianTextNormalizer.matches(it, query) }
            matchLesson && matchFreq && matchQuery
        }
    }

    fun searchLiteraryFigures(query: String, lessonFilterId: Int? = null): List<LiteraryFigure> {
        return literaryFigures.filter { fig ->
            val matchLesson = lessonFilterId == null || lessonFilterId in fig.relatedLessonIds
            val matchQuery = query.isBlank() ||
                PersianTextNormalizer.matches(fig.name, query) ||
                PersianTextNormalizer.matches(fig.epithetInParens, query) ||
                fig.notableWorks.any { PersianTextNormalizer.matches(it.title, query) } ||
                fig.lessonConnections.any { PersianTextNormalizer.matches(it, query) }
            matchLesson && matchQuery
        }
    }

    fun searchGrammarTopics(query: String, categoryFilter: GrammarCategory? = null): List<GrammarTopic> {
        return grammarTopics.filter { topic ->
            val matchCat = categoryFilter == null || topic.category == categoryFilter
            val matchQuery = query.isBlank() ||
                PersianTextNormalizer.matches(topic.title, query) ||
                PersianTextNormalizer.matches(topic.explanation, query) ||
                PersianTextNormalizer.matches(topic.relatedLessons, query) ||
                topic.keyRules.any { PersianTextNormalizer.matches(it, query) } ||
                topic.examplesFromBook.any { PersianTextNormalizer.matches(it, query) }
            matchCat && matchQuery
        }
    }

    fun getQuestionsForLesson(lessonId: Int): List<ExamQuestion> =
        perLessonQuestionsCache[lessonId].orEmpty()

    fun getAllQuestions(): List<ExamQuestion> =
        lessons.flatMap { getQuestionsForLesson(it.id) }

    fun getTotalQuestionCount(): Int = perLessonQuestionsCache.values.sumOf { it.size }

    fun getQuestionCountsByCategory(): Map<BudgetCategory, Int> {
        val all = getAllQuestions()
        return BudgetCategory.entries.associateWith { cat -> all.count { it.budgetCategory == cat } }
    }

    fun generateExamQuestions(
        config: ExamConfig,
        extraAiQuestions: List<ExamQuestion> = emptyList()
    ): List<ExamQuestion> {
        val targetLessonIds = config.selectedLessonIds.ifEmpty { setOf(1, 7, 12) }
        val allowedCategories = config.enabledCategories.ifEmpty { BudgetCategory.entries.toSet() }

        val poolByCategoryAndLesson = targetLessonIds.flatMap { lessonId ->
            getQuestionsForLesson(lessonId).filter { it.budgetCategory in allowedCategories }
        } + extraAiQuestions.filter {
            it.lessonId in targetLessonIds && it.budgetCategory in allowedCategories
        }

        if (poolByCategoryAndLesson.isEmpty()) return emptyList()

        val targetCount = config.questionCount.coerceAtLeast(1)
        val totalShare = allowedCategories.sumOf { it.defaultSharePercent }.coerceAtLeast(1)
        val selected = mutableListOf<ExamQuestion>()
        val usedIds = HashSet<String>()

        val prioritizedCategories = allowedCategories.sortedWith(
            compareByDescending<BudgetCategory> { it == BudgetCategory.DESCRIPTIVE }
                .thenByDescending { it.defaultSharePercent }
        )

        for (category in prioritizedCategories) {
            val quota = ((targetCount * category.defaultSharePercent.toDouble()) / totalShare)
                .toInt()
                .coerceAtLeast(1)
            val catCandidates = poolByCategoryAndLesson
                .filter { it.budgetCategory == category }
                .shuffled()
            for (q in catCandidates) {
                if (selected.size >= targetCount) break
                if (selected.count { it.budgetCategory == category } >= quota) break
                if (usedIds.add(q.id)) selected.add(q)
            }
        }

        val remaining = poolByCategoryAndLesson.filter { it.id !in usedIds }.shuffled()
        for (q in remaining) {
            if (selected.size >= targetCount) break
            if (usedIds.add(q.id)) selected.add(q)
        }

        return selected.take(targetCount)
    }

    /**
     * Synthesizes >= 55 unique, curriculum-grounded questions per lesson across all 7 categories,
     * guaranteeing across the 16 lessons:
     * >= 30 TRUE_FALSE, >= 30 WORD_MEANING, >= 30 VERSE_MEANING,
     * >= 30 RHETORIC_FINDER, >= 30 GRAMMAR_SYNTAX, plus VERSE_COMPLETION & HISTORY_VOCAB.
     */
    private fun buildComprehensiveQuestionsForLesson(lesson: Lesson): List<ExamQuestion> {
        val result = mutableListOf<ExamQuestion>()
        result += curatedHardQuestions.filter { it.lessonId == lesson.id }

        val otherLessons = lessons.filter { it.id != lesson.id }
        val otherWords = lessons.flatMap { it.vocabularyStart }.filter { w ->
            lesson.vocabularyStart.none { it.word == w.word }
        }.distinctBy { it.word }
        val lessonVerses = getVerseSyntaxForLesson(lesson.id)
        val otherVerses = verseSyntaxList.filter { it.lessonId != lesson.id }

        // 1. WORD_MEANING from lesson vocabularyStart + glossary
        lesson.vocabularyStart.forEachIndexed { idx, wordItem ->
            val distractors = otherWords.shuffled(java.util.Random((lesson.id * 31 + idx).toLong()))
                .take(3)
                .map { it.meaning }
            if (distractors.size == 3) {
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_wm_$idx",
                    lesson = lesson,
                    category = BudgetCategory.WORD_MEANING,
                    difficulty = QuestionDifficulty.ADVANCED,
                    stem = "در ${lesson.numberLabel} (${lesson.title})، دقیق‌ترین معنای کاربردی واژه یا ترکیب «${wordItem.word}» کدام است؟",
                    correct = wordItem.meaning,
                    distractors = distractors,
                    explanation = "واژه/ترکیب «${wordItem.word}» (${wordItem.category}) در ${lesson.numberLabel} به معنای «${wordItem.meaning}» است.",
                    seed = lesson.id * 100 + idx
                )
            }
        }

        val lessonGlossary = glossary.filter { it.lessonId == lesson.id }
        val allCognateSamples = glossary.filter { it.lessonId != lesson.id }
        lessonGlossary.forEachIndexed { idx, gw ->
            val bookMeaning = gw.meanings.firstOrNull { it.isBookContext } ?: gw.meanings.first()
            val otherMeaningChoices = glossary.filter { it.id != gw.id }
                .shuffled(java.util.Random((lesson.id * 73 + idx).toLong()))
                .take(3)
                .map { it.meanings.first().definition }
            if (otherMeaningChoices.size == 3) {
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_gwm_$idx",
                    lesson = lesson,
                    category = BudgetCategory.WORD_MEANING,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "بر اساس واژه‌نامه تحلیلی، معنای متنیِ واژه «${gw.word}» در ${gw.sectionAndPage} کدام است؟",
                    correct = bookMeaning.definition,
                    distractors = otherMeaningChoices,
                    explanation = "«${gw.word}» در ${gw.sectionAndPage} به معنی «${bookMeaning.definition}» است (ریشه: ${gw.cognateRoot}).",
                    seed = lesson.id * 111 + idx
                )
            }

            if (gw.cognates.size >= 2 && allCognateSamples.size >= 3) {
                val cognatePair = gw.cognates.take(2).joinToString("، ")
                val wrongPairs = allCognateSamples
                    .shuffled(java.util.Random((lesson.id * 97 + idx).toLong()))
                    .take(3)
                    .map { it.cognates.take(2).joinToString("، ") }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_cog_$idx",
                    lesson = lesson,
                    category = BudgetCategory.WORD_MEANING,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "کدام گروه واژگان از نظر ریشه عربی یا بن فارسی با کلمه «${gw.word}» هم‌خانواده هستند؟",
                    correct = cognatePair,
                    distractors = wrongPairs,
                    explanation = "واژه «${gw.word}» بر پایه «${gw.cognateRoot}» با «${gw.cognates.joinToString("، ")}» هم‌خانواده است.",
                    seed = lesson.id * 131 + idx
                )
            }
        }

        // 2. VERSE_MEANING, RHETORIC_FINDER & GRAMMAR_SYNTAX from VerseSyntaxAnalysis
        lessonVerses.forEachIndexed { vIdx, vs ->
            if (otherVerses.size >= 3) {
                val r = java.util.Random((lesson.id * 43 + vIdx).toLong())
                val wrongMeanings = otherVerses.shuffled(r).take(3).map { it.fluentMeaning }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_vm_$vIdx",
                    lesson = lesson,
                    category = BudgetCategory.VERSE_MEANING,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "مفهوم و معنای روان و دقیق بیت زیر (${vs.sourceLocation}) کدام گزینه است؟\n«${vs.couplet}»",
                    correct = vs.fluentMeaning,
                    distractors = wrongMeanings,
                    explanation = "معنی کامل بیت: ${vs.fluentMeaning}",
                    seed = lesson.id * 149 + vIdx
                )

                val rhetoricText = vs.rhetoricDevices.joinToString("، ")
                val wrongRhetorics = otherVerses.shuffled(java.util.Random((lesson.id * 57 + vIdx).toLong()))
                    .take(3)
                    .map { it.rhetoricDevices.joinToString("، ") }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_vr_$vIdx",
                    lesson = lesson,
                    category = BudgetCategory.RHETORIC_FINDER,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "آرایه‌های ادبی شاخص موجود در بیت زیر از ${lesson.numberLabel} کدام است؟\n«${vs.couplet}»",
                    correct = rhetoricText,
                    distractors = wrongRhetorics,
                    explanation = "در بیت «${vs.couplet}» آرایه‌های «$rhetoricText» به کار رفته است.",
                    seed = lesson.id * 157 + vIdx
                )

                vs.clauses.forEachIndexed { cIdx, clause ->
                    val otherClauses = otherVerses.flatMap { it.clauses }
                    if (otherClauses.size >= 3) {
                        val wrongNahads = otherClauses
                            .filter { it.nahad != clause.nahad }
                            .shuffled(java.util.Random((lesson.id * 67 + vIdx * 5 + cIdx).toLong()))
                            .take(3)
                            .map { "نهاد: ${it.nahad} | فعل: ${it.feal}" }
                        if (wrongNahads.size == 3) {
                            result += makeRotatedQuestion(
                                id = "gen_${lesson.id}_syn_${vIdx}_$cIdx",
                                lesson = lesson,
                                category = BudgetCategory.GRAMMAR_SYNTAX,
                                difficulty = QuestionDifficulty.OLYMPIAD,
                                stem = "در جمله/عبارت «${clause.clauseText}» از ${lesson.numberLabel}، نهاد و فعل دقیقاً کدام‌اند؟",
                                correct = "نهاد: ${clause.nahad} | فعل: ${clause.feal}",
                                distractors = wrongNahads,
                                explanation = "تحلیل کامل عبارت «${clause.clauseText}»: نهاد = ${clause.nahad} | مفعول = ${clause.mafool} | مسند = ${clause.mosnad} | متمم = ${clause.motammam} | فعل = ${clause.feal}.",
                                seed = lesson.id * 179 + vIdx * 10 + cIdx
                            )
                        }
                    }
                }
            }
        }

        // 3. Segment-based VERSE_MEANING, RHETORIC_FINDER, GRAMMAR_SYNTAX & VERSE_COMPLETION
        lesson.segments.forEachIndexed { sIdx, seg ->
            val otherSegs = otherLessons.flatMap { it.segments }
            if (otherSegs.size >= 3) {
                val wrongZabani = otherSegs.shuffled(java.util.Random((lesson.id * 53 + sIdx).toLong())).take(3).map { it.qalamroZabani }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_sz_$sIdx",
                    lesson = lesson,
                    category = BudgetCategory.GRAMMAR_SYNTAX,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "دربارهٔ متن «${seg.heading}» در ${lesson.numberLabel}، کدام تحلیل دستوری و قلمرو زبانی کاملاً درست است؟",
                    correct = seg.qalamroZabani,
                    distractors = wrongZabani,
                    explanation = "تحلیل قلمرو زبانی بخش «${seg.heading}»: ${seg.qalamroZabani}",
                    seed = lesson.id * 151 + sIdx
                )

                val wrongAdabi = otherSegs.shuffled(java.util.Random((lesson.id * 61 + sIdx).toLong())).take(3).map { it.qalamroAdabi }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_sa_$sIdx",
                    lesson = lesson,
                    category = BudgetCategory.RHETORIC_FINDER,
                    difficulty = QuestionDifficulty.OLYMPIAD,
                    stem = "پیدا کردن آرایه ادبی: کدام گزینه تصویرسازی و آرایه‌های «${seg.heading}» (${lesson.title}) را دقیق بیان می‌کند؟",
                    correct = seg.qalamroAdabi,
                    distractors = wrongAdabi,
                    explanation = "تحلیل قلمرو ادبی: ${seg.qalamroAdabi}",
                    seed = lesson.id * 163 + sIdx
                )

                val wrongFekri = otherSegs.shuffled(java.util.Random((lesson.id * 67 + sIdx).toLong())).take(3).map { it.qalamroFekri }
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_sf_$sIdx",
                    lesson = lesson,
                    category = BudgetCategory.VERSE_MEANING,
                    difficulty = QuestionDifficulty.ADVANCED,
                    stem = "معنای کلّی و دریافت مفهومی از بخش «${seg.heading}» در ${lesson.numberLabel} چیست؟",
                    correct = seg.qalamroFekri,
                    distractors = wrongFekri,
                    explanation = "معنا و پیام فکری: ${seg.qalamroFekri}",
                    seed = lesson.id * 173 + sIdx
                )
            }

            if (seg.isPoetry) {
                val lines = seg.content.lines().filter { "/" in it }
                lines.forEachIndexed { lIdx, line ->
                    val parts = line.split("/")
                    if (parts.size >= 2) {
                        val firstHalf = parts[0].trim()
                        val secondHalf = parts[1].trim()
                        val otherSecondHalves = lessons.flatMap { it.segments }
                            .filter { it.isPoetry }
                            .flatMap { it.content.lines() }
                            .mapNotNull { it.split("/").getOrNull(1)?.trim() }
                            .filter { it.isNotBlank() && it != secondHalf }
                            .distinct()
                            .shuffled(java.util.Random((lesson.id * 89 + lIdx).toLong()))
                            .take(3)
                        if (otherSecondHalves.size == 3 && result.none { it.givenHemistich == firstHalf }) {
                            result += makeRotatedQuestion(
                                id = "gen_${lesson.id}_vh_${sIdx}_$lIdx",
                                lesson = lesson,
                                category = BudgetCategory.VERSE_COMPLETION,
                                difficulty = QuestionDifficulty.ADVANCED,
                                stem = "مصرع دومِ بیت زیر از ${lesson.numberLabel} (${lesson.title}) را به درستی تکمیل کنید:",
                                givenHemistich = firstHalf,
                                correct = secondHalf,
                                distractors = otherSecondHalves,
                                explanation = "بیت کامل از ${lesson.numberLabel}: «$firstHalf / $secondHalf».",
                                seed = lesson.id * 191 + sIdx * 10 + lIdx
                            )
                        }
                    }
                }
            }
        }

        // 4. TRUE_FALSE questions (minimum 4 distinct True/False per lesson => 64+ total across bank!)
        val tfTrueStatement1 = lesson.nightExamSheet.keyFekriPoints.firstOrNull() ?: lesson.nightExamSheet.conceptualSummary
        result += ExamQuestion(
            id = "gen_${lesson.id}_tf_0",
            lessonId = lesson.id,
            lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
            budgetCategory = BudgetCategory.TRUE_FALSE,
            difficulty = QuestionDifficulty.ADVANCED,
            stem = "درست یا نادرست (${lesson.numberLabel}): «$tfTrueStatement1»",
            options = listOf("صحیح", "غلط"),
            correctIndex = 0,
            explanation = "این گزاره کاملاً صحیح و منطبق با درون‌مایهٔ ${lesson.numberLabel} (${lesson.title}) است."
        )

        val wrongWordSample = otherWords.firstOrNull()
        val ownWordSample = lesson.vocabularyStart.firstOrNull()
        if (wrongWordSample != null && ownWordSample != null) {
            result += ExamQuestion(
                id = "gen_${lesson.id}_tf_1",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.TRUE_FALSE,
                difficulty = QuestionDifficulty.OLYMPIAD,
                stem = "درست یا نادرست: در واژگان ${lesson.numberLabel}، کلمه «${ownWordSample.word}» به معنای «${wrongWordSample.meaning}» است.",
                options = listOf("صحیح", "غلط"),
                correctIndex = 1,
                explanation = "غلط است! در ${lesson.numberLabel}، «${ownWordSample.word}» به معنای «${ownWordSample.meaning}» است."
            )
        }

        val wrongAuthorLesson = otherLessons.firstOrNull { it.authorName != lesson.authorName }
        if (wrongAuthorLesson != null) {
            result += ExamQuestion(
                id = "gen_${lesson.id}_tf_2",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.TRUE_FALSE,
                difficulty = QuestionDifficulty.ADVANCED,
                stem = "درست یا نادرست: منبع ${lesson.numberLabel} (${lesson.title})، اثر «${wrongAuthorLesson.sourceBook}» نوشتهٔ ${wrongAuthorLesson.authorName} است.",
                options = listOf("صحیح", "غلط"),
                correctIndex = 1,
                explanation = "غلط است! منبع اصلی ${lesson.numberLabel} «${lesson.sourceBook}» (${lesson.authorName}) است."
            )
        }

        lesson.nightExamSheet.keyAdabiPoints.firstOrNull()?.let { adabiPt ->
            result += ExamQuestion(
                id = "gen_${lesson.id}_tf_3",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.TRUE_FALSE,
                difficulty = QuestionDifficulty.OLYMPIAD,
                stem = "درست یا نادرست (آرایه و قلمرو ادبی ${lesson.numberLabel}): «$adabiPt»",
                options = listOf("صحیح", "غلط"),
                correctIndex = 0,
                explanation = "صحیح؛ این نکتهٔ ادبی دقیقاً از تحلیل ${lesson.numberLabel} استخراج شده است."
            )
        }

        lesson.vocabularyStart.getOrNull(1)?.let { w2 ->
            result += ExamQuestion(
                id = "gen_${lesson.id}_tf_4",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.TRUE_FALSE,
                difficulty = QuestionDifficulty.ADVANCED,
                stem = "درست یا نادرست (لغت‌شناسی ${lesson.numberLabel}): واژه «${w2.word}» در این درس به معنای «${w2.meaning}» به کار رفته است.",
                options = listOf("صحیح", "غلط"),
                correctIndex = 0,
                explanation = "صحیح؛ معنای دقیق «${w2.word}» در ${lesson.numberLabel} برابر با «${w2.meaning}» است."
            )
        }

        // 5. Literary History linked to lesson (HISTORY_VOCAB)
        val relatedFigures = literaryFigures.filter { lesson.id in it.relatedLessonIds }
        relatedFigures.forEachIndexed { fIdx, fig ->
            val otherFigs = literaryFigures.filter { it.id != fig.id }
            if (otherFigs.size >= 3) {
                result += makeRotatedQuestion(
                    id = "gen_${lesson.id}_fig_$fIdx",
                    lesson = lesson,
                    category = BudgetCategory.HISTORY_VOCAB,
                    difficulty = QuestionDifficulty.ADVANCED,
                    stem = "درباره «${fig.name}» در ارتباط با ${lesson.numberLabel}، لقب معتبر، دوره تاریخی و اثر شاخص مرتبط کدام است؟",
                    correct = "${fig.epithetInParens} • ${fig.eraAndDates.substringBefore("•").trim()} • ${fig.notableWorks.first().title}",
                    distractors = otherFigs.shuffled(java.util.Random((lesson.id * 37 + fIdx).toLong()))
                        .take(3)
                        .map { "${it.epithetInParens} • ${it.eraAndDates.substringBefore("•").trim()} • ${it.notableWorks.first().title}" },
                    explanation = "${fig.epithetInParens}: ${fig.lessonConnections.joinToString(" ")}",
                    seed = lesson.id * 223 + fIdx
                )
            }
        }

        // 6. Grammar & Rhetoric questions tied to lesson's grammarTopicIds
        val lessonTopics = grammarTopics.filter { it.id in lesson.grammarTopicIds }
        val otherTopics = grammarTopics.filter { it.id !in lesson.grammarTopicIds }
        lessonTopics.forEachIndexed { gIdx, topic ->
            topic.keyRules.forEachIndexed { rIdx, rule ->
                val wrongRules = otherTopics.flatMap { it.keyRules }
                    .shuffled(java.util.Random((lesson.id * 29 + gIdx * 7 + rIdx).toLong()))
                    .take(3)
                if (wrongRules.size == 3) {
                    result += makeRotatedQuestion(
                        id = "gen_${lesson.id}_gr_${gIdx}_$rIdx",
                        lesson = lesson,
                        category = if (topic.category == GrammarCategory.ADABI) {
                            BudgetCategory.RHETORIC_FINDER
                        } else {
                            BudgetCategory.GRAMMAR_SYNTAX
                        },
                        difficulty = QuestionDifficulty.OLYMPIAD,
                        stem = "در مبحث «${topic.title}» (قاعده ${PersianTextNormalizer.toPersianDigits((rIdx + 1).toString())} — مرتبط با ${lesson.numberLabel})، کدام تحلیل دقیقاً درست است؟",
                        correct = rule,
                        distractors = wrongRules,
                        explanation = "${topic.title}: $rule (نکته آزمونی: ${topic.examTrap})",
                        seed = lesson.id * 241 + gIdx * 13 + rIdx
                    )
                }
            }
        }

        // 6b. DESCRIPTIVE questions derived from verses, segments, and glossary
        lessonVerses.forEachIndexed { vIdx, vs ->
            val keywords = (vs.rhetoricDevices.map { it.substringBefore("(").trim() } +
                vs.fluentMeaning.split(" ", "،", "؛").filter { it.length >= 4 }.take(4))
                .filter { it.length >= 2 }
                .distinct()
                .take(6)
                .ifEmpty { listOf("نهاد", "فعل", "معنی") }
            val firstClause = vs.clauses.firstOrNull()
            result += ExamQuestion(
                id = "gen_${lesson.id}_desc_v_$vIdx",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.DESCRIPTIVE,
                difficulty = QuestionDifficulty.ADVANCED,
                stem = "سوال تشریحی (${lesson.numberLabel} — تجزیه و معنی): متن یا بیت زیر را به فارسی روان معنی کنید و آرایه‌ها و نهاد و فعل آن را بنویسید:\n«${vs.couplet}»",
                options = emptyList(),
                correctIndex = 0,
                explanation = "معنی روان: ${vs.fluentMeaning} | آرایه‌ها: ${vs.rhetoricDevices.joinToString("، ")}",
                isDescriptive = true,
                modelAnswer = "معنی: ${vs.fluentMeaning} | آرایه‌ها: ${vs.rhetoricDevices.joinToString("، ")} | " +
                    (firstClause?.let { "نهاد: ${it.nahad}، فعل: ${it.feal}" } ?: ""),
                gradingKeywords = keywords
            )
        }

        lesson.segments.take(2).forEachIndexed { sIdx, seg ->
            val keywords = (seg.qalamroFekri.split(" ", "،", ".", "؛") +
                seg.qalamroAdabi.split(" ", "،", ".", "؛"))
                .map { it.trim('«', '»', ':', '(', ')') }
                .filter { it.length >= 4 }
                .distinct()
                .take(6)
                .ifEmpty { listOf("قلمرو", "مفهوم", lesson.title) }
            result += ExamQuestion(
                id = "gen_${lesson.id}_desc_s_$sIdx",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.DESCRIPTIVE,
                difficulty = QuestionDifficulty.OLYMPIAD,
                stem = "سوال تشریحی (قلمروهای سه‌گانهٔ «${seg.heading}» در ${lesson.numberLabel}): پیام فکری و دو نکتهٔ ادبی یا زبانی مهم این بخش را توضیح دهید.",
                options = emptyList(),
                correctIndex = 0,
                explanation = "قلمرو فکری: ${seg.qalamroFekri}",
                isDescriptive = true,
                modelAnswer = "پیام فکری: ${seg.qalamroFekri}\nنکته ادبی: ${seg.qalamroAdabi}\nنکته زبانی: ${seg.qalamroZabani}",
                gradingKeywords = keywords
            )
        }

        lessonGlossary.take(2).forEachIndexed { gIdx, gw ->
            val meaningsJoined = gw.meanings.joinToString("؛ ") { "${it.label}: ${it.definition}" }
            val kw = (gw.meanings.flatMap { it.definition.split(" ", "،") } + gw.cognates.take(2))
                .map { it.trim() }
                .filter { it.length >= 3 }
                .distinct()
                .take(6)
                .ifEmpty { listOf(gw.word) }
            result += ExamQuestion(
                id = "gen_${lesson.id}_desc_w_$gIdx",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = BudgetCategory.DESCRIPTIVE,
                difficulty = QuestionDifficulty.ADVANCED,
                stem = "سوال تشریحی (واژه‌شناسی ${lesson.numberLabel}): معانی دقیق واژهٔ «${gw.word}» در متن درس و دو کلمهٔ هم‌خانواده با آن را بنویسید.",
                options = emptyList(),
                correctIndex = 0,
                explanation = "$meaningsJoined • هم‌خانواده‌ها: ${gw.cognates.joinToString("، ")}",
                isDescriptive = true,
                modelAnswer = "معنی: ${gw.meanings.first().definition} ($meaningsJoined) | ریشه: ${gw.cognateRoot} | هم‌خانواده‌ها: ${gw.cognates.joinToString("، ")}",
                gradingKeywords = kw
            )
        }

        val unique = result.distinctBy { it.stem + (it.givenHemistich ?: "") }.toMutableList()

        // 7. Guarantee >= 55 unique questions per lesson with rich rotation across all categories
        var fillerCounter = 0
        val zabaniPoints = lesson.nightExamSheet.keyZabaniPoints
        val adabiPoints = lesson.nightExamSheet.keyAdabiPoints
        val fekriPoints = lesson.nightExamSheet.keyFekriPoints
        val allOtherZabani = otherLessons.flatMap { it.nightExamSheet.keyZabaniPoints }
        val allOtherAdabi = otherLessons.flatMap { it.nightExamSheet.keyAdabiPoints }
        val allOtherFekri = otherLessons.flatMap { it.nightExamSheet.keyFekriPoints }
        val allOtherSources = otherLessons.map { "${it.sourceBook} — ${it.authorName}" }.distinct()

        while (unique.size < 55 && fillerCounter < 140) {
            val seed = lesson.id * 500 + fillerCounter
            val rnd = java.util.Random(seed.toLong())
            val qNumFa = PersianTextNormalizer.toPersianDigits((unique.size + 1).toString())
            when (fillerCounter % 7) {
                0 -> {
                    val correct = zabaniPoints.getOrElse(fillerCounter % zabaniPoints.size.coerceAtLeast(1)) {
                        "در ${lesson.numberLabel} (${lesson.title}) نقش‌های دستوری و واژگان کلیدی مطابق ${lesson.literaryEra} تحلیل می‌شوند."
                    }
                    val distractors = allOtherZabani.shuffled(rnd).take(3)
                    if (distractors.size == 3) {
                        unique += makeRotatedQuestion(
                            id = "gen_${lesson.id}_x_$fillerCounter",
                            lesson = lesson,
                            category = BudgetCategory.GRAMMAR_SYNTAX,
                            difficulty = QuestionDifficulty.OLYMPIAD,
                            stem = "دستور و نحو پیشرفته (#$qNumFa): کدام نکتهٔ زبانی منحصراً مربوط به ${lesson.numberLabel} است؟",
                            correct = correct,
                            distractors = distractors,
                            explanation = "در جزوه شب آزمون ${lesson.numberLabel}: $correct",
                            seed = seed
                        )
                    }
                }
                1 -> {
                    val correct = adabiPoints.getOrElse(fillerCounter % adabiPoints.size.coerceAtLeast(1)) {
                        lesson.segments.firstOrNull()?.qalamroAdabi ?: "کاربرد آرایه‌های تناسب و تصویرسازی"
                    }
                    val distractors = allOtherAdabi.shuffled(rnd).take(3)
                    if (distractors.size == 3) {
                        unique += makeRotatedQuestion(
                            id = "gen_${lesson.id}_x_$fillerCounter",
                            lesson = lesson,
                            category = BudgetCategory.RHETORIC_FINDER,
                            difficulty = QuestionDifficulty.OLYMPIAD,
                            stem = "شناخت آرایه ادبی (#$qNumFa): کدام ویژگی هنری و آرایه شاخص در ${lesson.numberLabel} دیده می‌شود؟",
                            correct = correct,
                            distractors = distractors,
                            explanation = "در تحلیل ادبی ${lesson.title}: $correct",
                            seed = seed
                        )
                    }
                }
                2 -> {
                    val correct = fekriPoints.getOrElse(fillerCounter % fekriPoints.size.coerceAtLeast(1)) {
                        lesson.nightExamSheet.conceptualSummary
                    }
                    val distractors = allOtherFekri.shuffled(rnd).take(3)
                    if (distractors.size == 3) {
                        unique += makeRotatedQuestion(
                            id = "gen_${lesson.id}_x_$fillerCounter",
                            lesson = lesson,
                            category = BudgetCategory.VERSE_MEANING,
                            difficulty = QuestionDifficulty.ADVANCED,
                            stem = "درک مفهوم و معنی متن (#$qNumFa): کدام پیام محوری با درون‌مایهٔ ${lesson.numberLabel} (${lesson.title}) هم‌سو است؟",
                            correct = correct,
                            distractors = distractors,
                            explanation = "پیام فکری ${lesson.title}: $correct",
                            seed = seed
                        )
                    }
                }
                3 -> {
                    val correct = "${lesson.sourceBook} — ${lesson.authorName}"
                    val distractors = allOtherSources.filter { it != correct }.shuffled(rnd).take(3)
                    if (distractors.size == 3) {
                        unique += makeRotatedQuestion(
                            id = "gen_${lesson.id}_x_$fillerCounter",
                            lesson = lesson,
                            category = BudgetCategory.HISTORY_VOCAB,
                            difficulty = QuestionDifficulty.ADVANCED,
                            stem = "منبع‌شناسی و تاریخ ادبیات (#$qNumFa): متن ${lesson.numberLabel} (${lesson.title}) برگرفته از کدام منبع و اثر است؟",
                            correct = correct,
                            distractors = distractors,
                            explanation = "${lesson.numberLabel} (${lesson.bookPages}) برگرفته از «${lesson.sourceBook}» اثر ${lesson.authorName} است.",
                            seed = seed
                        )
                    }
                }
                4 -> {
                    val hfWord = lesson.nightExamSheet.highFrequencyWords.getOrNull(
                        fillerCounter % lesson.nightExamSheet.highFrequencyWords.size.coerceAtLeast(1)
                    )
                    if (hfWord != null) {
                        val otherWordsSample = otherLessons.flatMap { it.nightExamSheet.highFrequencyWords }
                            .filter { it !in lesson.nightExamSheet.highFrequencyWords }
                            .distinct()
                            .shuffled(rnd)
                            .take(3)
                        if (otherWordsSample.size == 3) {
                            unique += makeRotatedQuestion(
                                id = "gen_${lesson.id}_x_$fillerCounter",
                                lesson = lesson,
                                category = BudgetCategory.WORD_MEANING,
                                difficulty = QuestionDifficulty.OLYMPIAD,
                                stem = "واژه‌شناسی تطبیقی (#$qNumFa): کدام واژه جزو واژگان کلیدی و پرتکرار امتحانیِ ${lesson.numberLabel} محسوب می‌شود؟",
                                correct = hfWord,
                                distractors = otherWordsSample,
                                explanation = "واژه «$hfWord» از کلمات امتحانی پرکاربرد ${lesson.numberLabel} (${lesson.title}) است.",
                                seed = seed
                            )
                        }
                    }
                }
                5 -> {
                    val trap = lesson.nightExamSheet.examTraps.firstOrNull()
                    if (trap != null) {
                        val otherTraps = otherLessons.flatMap { it.nightExamSheet.examTraps }.shuffled(rnd).take(3)
                        if (otherTraps.size == 3) {
                            unique += makeRotatedQuestion(
                                id = "gen_${lesson.id}_x_$fillerCounter",
                                lesson = lesson,
                                category = BudgetCategory.GRAMMAR_SYNTAX,
                                difficulty = QuestionDifficulty.OLYMPIAD,
                                stem = "هشدار و دام تستی (#$qNumFa): کدام نکته مهم آزمونی ویژهٔ ${lesson.numberLabel} (${lesson.title}) است؟",
                                correct = trap,
                                distractors = otherTraps,
                                explanation = trap,
                                seed = seed
                            )
                        }
                    }
                }
                else -> {
                    val isTrueStatement = fillerCounter % 2 == 0
                    val sampleWord = lesson.vocabularyStart.getOrNull(fillerCounter % lesson.vocabularyStart.size.coerceAtLeast(1))
                    if (sampleWord != null) {
                        if (isTrueStatement) {
                            unique += ExamQuestion(
                                id = "gen_${lesson.id}_xtf_$fillerCounter",
                                lessonId = lesson.id,
                                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                                budgetCategory = BudgetCategory.TRUE_FALSE,
                                difficulty = QuestionDifficulty.ADVANCED,
                                stem = "درست یا نادرست (#$qNumFa): در ${lesson.numberLabel}، دوره/سبک ادبی اثر «${lesson.literaryEra}» است و واژه «${sampleWord.word}» در این درس آمده است.",
                                options = listOf("صحیح", "غلط"),
                                correctIndex = 0,
                                explanation = "صحیح؛ ${lesson.numberLabel} متعلق به «${lesson.literaryEra}» است و واژه «${sampleWord.word}» جزو لغات آن است."
                            )
                        } else {
                            val fakeLesson = otherLessons.first()
                            unique += ExamQuestion(
                                id = "gen_${lesson.id}_xtf_$fillerCounter",
                                lessonId = lesson.id,
                                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                                budgetCategory = BudgetCategory.TRUE_FALSE,
                                difficulty = QuestionDifficulty.ADVANCED,
                                stem = "درست یا نادرست (#$qNumFa): نویسنده/شاعر اصلی ${lesson.numberLabel} (${lesson.title})، «${fakeLesson.authorName}» در صفحات «${fakeLesson.bookPages}» است.",
                                options = listOf("صحیح", "غلط"),
                                correctIndex = 1,
                                explanation = "غلط! ${lesson.numberLabel} (${lesson.bookPages}) مربوط به «${lesson.authorName}» است."
                            )
                        }
                    }
                }
            }
            fillerCounter++
        }

        return unique
    }

    private fun makeRotatedQuestion(
        id: String,
        lesson: Lesson,
        category: BudgetCategory,
        difficulty: QuestionDifficulty,
        stem: String,
        givenHemistich: String? = null,
        correct: String,
        distractors: List<String>,
        explanation: String,
        seed: Int
    ): ExamQuestion {
        val correctSlot = abs(seed) % 4
        val options = MutableList(4) { "" }
        options[correctSlot] = correct
        var dIdx = 0
        for (i in 0 until 4) {
            if (i != correctSlot) {
                options[i] = distractors[dIdx++]
            }
        }
        return ExamQuestion(
            id = id,
            lessonId = lesson.id,
            lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
            budgetCategory = category,
            difficulty = difficulty,
            stem = stem,
            givenHemistich = givenHemistich,
            options = options,
            correctIndex = correctSlot,
            explanation = explanation
        )
    }
}
