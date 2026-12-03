package com.example

import com.example.data.ParsiBanRepository
import com.example.model.BudgetCategory
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.GrammarCategory
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import com.example.util.PersianTextNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsiBanLogicTest {

    @Test
    fun allLessonsHaveAtLeast50UniqueValidQuestions() {
        val repo = ParsiBanRepository()
        assertTrue("Expected 17 units (ستایش + 16 lessons)", repo.lessons.size >= 17)
        for (lesson in repo.lessons) {
            val questions = repo.getQuestionsForLesson(lesson.id)
            assertTrue(
                "Expected >= 50 questions for ${lesson.numberLabel}, got ${questions.size}",
                questions.size >= 50
            )
            assertTrue(
                "Questions should be distinct in ${lesson.numberLabel}",
                questions.map { it.stem + "|" + (it.givenHemistich ?: "") }.distinct().size == questions.size
            )
            for (q in questions) {
                if (q.isDescriptive || q.budgetCategory == BudgetCategory.DESCRIPTIVE) {
                    assertTrue("Descriptive question ${q.id} must flag isDescriptive", q.isDescriptive)
                    assertTrue("Descriptive question ${q.id} options should be empty", q.options.isEmpty())
                    assertTrue("Descriptive question ${q.id} needs non-blank modelAnswer", q.modelAnswer.isNotBlank())
                    assertTrue("Descriptive question ${q.id} needs gradingKeywords", q.gradingKeywords.isNotEmpty())
                } else {
                    val validOptionSize = if (q.budgetCategory == BudgetCategory.TRUE_FALSE) {
                        q.options.size == 2
                    } else {
                        q.options.size == 4
                    }
                    assertTrue("Invalid option count for question ${q.id} (${q.budgetCategory})", validOptionSize)
                    assertTrue("Invalid correctIndex for question ${q.id}", q.correctIndex in q.options.indices)
                }
            }
        }
    }

    @Test
    fun questionBankMeetsMinimumCountsAcrossCoreCategories() {
        val repo = ParsiBanRepository()
        val counts = repo.getQuestionCountsByCategory()
        val requiredAtLeast30 = listOf(
            BudgetCategory.TRUE_FALSE,
            BudgetCategory.WORD_MEANING,
            BudgetCategory.VERSE_MEANING,
            BudgetCategory.RHETORIC_FINDER,
            BudgetCategory.GRAMMAR_SYNTAX,
            BudgetCategory.DESCRIPTIVE
        )
        for (cat in requiredAtLeast30) {
            val count = counts[cat] ?: 0
            assertTrue("Expected >= 30 questions for $cat, got $count", count >= 30)
        }
        assertTrue("Total bank should exceed 850 questions", repo.getTotalQuestionCount() >= 850)
    }

    @Test
    fun examGeneratorRespectsBudgetCategoriesAndDescriptiveQuestions() {
        val repo = ParsiBanRepository()
        val config = ExamConfig(
            mode = ExamMode.CUSTOM,
            selectedLessonIds = setOf(2, 10, 17),
            questionCount = 24,
            enabledCategories = setOf(
                BudgetCategory.TRUE_FALSE,
                BudgetCategory.GRAMMAR_SYNTAX,
                BudgetCategory.DESCRIPTIVE
            )
        )
        val generated = repo.generateExamQuestions(config)
        assertEquals(24, generated.size)
        assertTrue(generated.all { it.lessonId in setOf(2, 10, 17) })
        assertTrue(
            generated.all {
                it.budgetCategory in setOf(
                    BudgetCategory.TRUE_FALSE,
                    BudgetCategory.GRAMMAR_SYNTAX,
                    BudgetCategory.DESCRIPTIVE
                )
            }
        )
        assertTrue(
            "Expected at least one descriptive question in generated exam",
            generated.any { it.isDescriptive && it.budgetCategory == BudgetCategory.DESCRIPTIVE }
        )
    }

    @Test
    fun glossaryHistoryGrammarAndVerseSyntaxSearchWork() {
        val repo = ParsiBanRepository()
        assertTrue("Expected >= 40 glossary entries, got ${repo.glossary.size}", repo.glossary.size >= 40)
        assertTrue("Expected >= 16 literary figures, got ${repo.literaryFigures.size}", repo.literaryFigures.size >= 16)
        for (fig in repo.literaryFigures) {
            assertTrue("Expected >= 3 works for ${fig.name}", fig.notableWorks.size >= 3)
        }
        assertTrue("Expected >= 15 verse syntax analyses, got ${repo.verseSyntaxList.size}", repo.verseSyntaxList.size >= 15)
        for (vs in repo.verseSyntaxList) {
            assertTrue(vs.sourceLocation.isNotBlank())
            assertTrue(vs.couplet.isNotBlank())
            assertTrue(vs.clauses.isNotEmpty())
        }

        assertTrue(repo.searchGlossary("تیمار", lessonFilterId = 2).isNotEmpty())
        assertTrue(repo.searchLiteraryFigures("فردوسی").isNotEmpty())
        assertTrue(repo.searchGrammarTopics("نهاد", GrammarCategory.ZABANI).isNotEmpty())
        assertTrue(repo.searchVerseSyntax("توانی", lessonFilterId = 2).isNotEmpty())
    }

    @Test
    fun themesAndFontsAreCompletelyConfigured() {
        assertEquals(14, AppThemeOption.entries.size)
        assertEquals(AppThemeOption.DARK_BROWN, AppThemeOption.fromId(null))
        assertEquals(7, AppFontOption.entries.size)
        assertTrue(AppFontOption.NASTALIQ in AppFontOption.entries)
    }

    @Test
    fun zwnjAndDiacriticNormalizationMatchesReliably() {
        assertTrue(PersianTextNormalizer.matches("می‌شود", "میشود"))
        assertTrue(PersianTextNormalizer.matches("می شود", "می‌شود"))
        assertTrue(PersianTextNormalizer.matches("كِتابِ حُقّه", "کتاب حقه"))
        assertTrue(PersianTextNormalizer.matches("آفتاب", "افت"))
    }
}
