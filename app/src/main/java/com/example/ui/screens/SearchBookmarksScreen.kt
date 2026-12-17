package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.i18n.biLang
import com.example.model.CurriculumSection
import com.example.model.LessonProgress
import com.example.sandbox.XssSanitizer

@Composable
fun SearchBookmarksScreen(
    sections: List<CurriculumSection>,
    progressMap: Map<String, LessonProgress>,
    language: AppLanguage,
    onOpenLesson: (String, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var tabIndex by remember { mutableIntStateOf(0) }

    val cleanQuery = remember(query) { XssSanitizer.sanitizePlainText(query, 100) }
    val searchResults = remember(sections, cleanQuery) {
        if (cleanQuery.isBlank()) {
            sections.flatMap { sec -> sec.lessons.map { sec to it } }
        } else {
            CurriculumCatalog.searchLessons(sections, cleanQuery)
        }
    }

    val bookmarkedLessons = remember(sections, progressMap) {
        sections.flatMap { sec ->
            sec.lessons.filter { progressMap[it.id]?.bookmarked == true }.map { sec to it }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text(biLang(language, "البحث في الدروس", "Search Lessons")) },
                modifier = Modifier.testTag("search_tab")
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text(biLang(language, "المحفوظات (${bookmarkedLessons.size})", "Saved (${bookmarkedLessons.size})")) },
                modifier = Modifier.testTag("bookmarks_tab")
            )
        }

        if (tabIndex == 0) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = biLang(language, "مسح", "Clear"))
                        }
                    }
                },
                placeholder = {
                    Text(biLang(language, "ابحث عن درس، وسم HTML، أو أمر مثل grep / git...", "Search lessons, HTML tags, or CLI commands like grep / git..."))
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("search_input")
            )

            if (searchResults.isEmpty()) {
                EmptyPlaceholder(
                    icon = Icons.Default.Search,
                    message = L10n.emptySearch(language)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(searchResults, key = { it.second.id }) { (sec, lesson) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenLesson(sec.id.id, lesson.id) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${sec.id.id.uppercase()} • ${L10n.levelName(lesson.levelId, language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sec.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.AR) lesson.summaryAr else lesson.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (bookmarkedLessons.isEmpty()) {
                EmptyPlaceholder(
                    icon = Icons.Default.Bookmark,
                    message = L10n.emptyBookmarks(language)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarkedLessons, key = { it.second.id }) { (sec, lesson) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenLesson(sec.id.id, lesson.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.AR) lesson.titleAr else lesson.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${sec.id.id.uppercase()} • ${L10n.levelName(lesson.levelId, language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPlaceholder(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(52.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
