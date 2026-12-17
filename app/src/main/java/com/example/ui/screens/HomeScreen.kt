package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.i18n.biLang
import com.example.model.CurriculumSection
import com.example.model.LessonProgress
import com.example.model.UserProfile
import com.example.ui.theme.CodeFontFamily

@Composable
fun HomeScreen(
    sections: List<CurriculumSection>,
    profile: UserProfile?,
    progressMap: Map<String, LessonProgress>,
    language: AppLanguage,
    darkTheme: Boolean,
    todayDate: String,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectSection: (String) -> Unit
) {
    val totalLessons = sections.sumOf { it.lessons.size }
    val completedCount = sections.sumOf { sec -> sec.lessons.count { progressMap[it.id]?.completed == true } }
    val aiUsedToday = if (profile?.aiUsageDate == todayDate) profile.aiUsageCount else 0L
    val aiLimit = profile?.dailyAiLimit ?: 25L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = biLang(
                            language,
                            "أهلاً، ${profile?.displayName ?: "متعلّم"}",
                            "Welcome, ${profile?.displayName ?: "Learner"}"
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = L10n.freeBadge(language) + " • " + biLang(language, "7 مسارات تعليمية", "7 Interactive Tracks"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = biLang(language, "بحث", "Search"))
                    }
                    FilledTonalIconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("home_theme_toggle")
                    ) {
                        Icon(
                            if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = biLang(language, "الوضع الداكن/الفاتح", "Toggle dark/light mode")
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("home_language_toggle")
                    ) {
                        Icon(Icons.Default.Language, contentDescription = biLang(language, "تبديل اللغة", "Switch language"))
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Learning Progress Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(Color(0xDD0A101D), Color(0x660A101D))))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = biLang(language, "تقدمك الإجمالي في الأكاديمية", "Overall Academy Mastery"),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatChip(
                                icon = Icons.Default.Bolt,
                                label = "${profile?.xp ?: 0} XP",
                                tint = Color(0xFFF59E0B)
                            )
                            StatChip(
                                icon = Icons.Default.LocalFireDepartment,
                                label = biLang(language, "${profile?.streakDays ?: 1} يوم", "${profile?.streakDays ?: 1}d streak"),
                                tint = Color(0xFFFB7185)
                            )
                            StatChip(
                                icon = Icons.Default.SmartToy,
                                label = "AI $aiUsedToday/$aiLimit",
                                tint = Color(0xFF00E5FF)
                            )
                        }
                        Column {
                            LinearProgressIndicator(
                                progress = { if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                                color = Color(0xFF10B981),
                                trackColor = Color(0x44FFFFFF)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = biLang(
                                    language,
                                    "$completedCount من $totalLessons درس مكتمل",
                                    "$completedCount of $totalLessons lessons completed"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = biLang(language, "المسارات التعليمية (7 مسارات)", "Learning Tracks (7 Tracks)"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(sections, key = { it.id.id }) { section ->
            val done = section.lessons.count { progressMap[it.id]?.completed == true }
            val total = section.lessons.size
            val ratio = if (total == 0) 0f else done.toFloat() / total

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectSection(section.id.id) }
                    .testTag("section_card_${section.id.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(section.accentColor.copy(alpha = 0.16f))
                            .border(1.dp, section.accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = section.iconTag,
                            fontFamily = CodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = section.accentColor
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.AR) section.titleAr else section.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == AppLanguage.AR) section.subtitleAr else section.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = section.accentColor,
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "$done/$total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = biLang(language, "فتح المسار", "Open track"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        color = Color(0x66000000),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}
