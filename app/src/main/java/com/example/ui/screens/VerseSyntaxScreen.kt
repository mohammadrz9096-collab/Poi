package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ClauseSyntaxBreakdown
import com.example.model.Lesson
import com.example.model.VerseSyntaxAnalysis
import com.example.ui.theme.ClassicalPoetryFamily
import com.example.util.PersianTextNormalizer.fa

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerseSyntaxScreen(
    query: String,
    lessonFilterId: Int?,
    verses: List<VerseSyntaxAnalysis>,
    lessons: List<Lesson>,
    onQueryChange: (String) -> Unit,
    onLessonFilterChange: (Int?) -> Unit,
    onOpenLesson: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("verse_syntax_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تجزیه نحوی ابیات (نهاد، مفعول، مسند، متمم)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "تحلیل جمله‌به‌جملهٔ ابیات کتاب با منبع دقیق و آرایه‌های ادبی",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { if (it.length <= 80) onQueryChange(it) },
                    placeholder = { Text("جستجو در مصراع، شاعر، نهاد، مفعول یا آرایه...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("clear_verse_syntax_search")
                            ) {
                                Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verse_syntax_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = lessonFilterId == null,
                            onClick = { onLessonFilterChange(null) },
                            label = { Text("همه ابیات (${verses.size.fa()})") },
                            modifier = Modifier.testTag("verse_syntax_filter_all")
                        )
                    }
                    items(lessons, key = { it.id }) { lesson ->
                        FilterChip(
                            selected = lessonFilterId == lesson.id,
                            onClick = { onLessonFilterChange(if (lessonFilterId == lesson.id) null else lesson.id) },
                            label = { Text(lesson.numberLabel) },
                            modifier = Modifier.testTag("verse_syntax_filter_${lesson.id}")
                        )
                    }
                }
            }

            if (verses.isEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "بیتی با این عبارت یافت نشد.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            items(verses, key = { it.id }) { item ->
                VerseSyntaxCard(
                    analysis = item,
                    onOpenLesson = { onOpenLesson(item.lessonId) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerseSyntaxCard(
    analysis: VerseSyntaxAnalysis,
    onOpenLesson: (() -> Unit)? = null
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verse_syntax_card_${analysis.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = analysis.sourceLocation,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = analysis.couplet,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = ClassicalPoetryFamily),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "معنی روان: ${analysis.fluentMeaning}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                analysis.rhetoricDevices.forEach { dev ->
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = dev,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            analysis.clauses.forEachIndexed { idx, clause ->
                ClauseSyntaxBox(index = idx + 1, clause = clause)
                if (idx != analysis.clauses.lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (onOpenLesson != null) {
                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = onOpenLesson,
                    label = { Text("مشاهده در ${analysis.lessonTitle}") }
                )
            }
        }
    }
}

@Composable
private fun ClauseSyntaxBox(index: Int, clause: ClauseSyntaxBreakdown) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "جمله ${index.fa()}: «${clause.clauseText}»",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            SyntaxRoleRow("نهاد:", clause.nahad)
            SyntaxRoleRow("مفعول:", clause.mafool)
            SyntaxRoleRow("مسند:", clause.mosnad)
            SyntaxRoleRow("متمم:", clause.motammam)
            SyntaxRoleRow("فعل:", clause.feal)
            SyntaxRoleRow("سایر نقش‌ها:", clause.otherRoles)
        }
    }
}

@Composable
private fun SyntaxRoleRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(end = 6.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
