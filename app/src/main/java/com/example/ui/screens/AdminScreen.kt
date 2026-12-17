package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.i18n.biLang
import com.example.model.CustomLesson
import com.example.model.LevelId
import com.example.model.SectionId
import com.example.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    users: List<UserProfile>,
    customLessons: List<CustomLesson>,
    language: AppLanguage,
    onBack: () -> Unit,
    onCreateLesson: (SectionId, LevelId, String, String, String, String, String, String, String, String, String) -> Unit,
    onTogglePublished: (String, Boolean) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onUpdateUserQuota: (String, Long, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(biLang(language, "لوحة تحكم الأدمن", "Admin Dashboard")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = biLang(language, "رجوع", "Back"))
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(biLang(language, "إدارة المحتوى", "Content")) },
                    modifier = Modifier.testTag("admin_tab_content")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(biLang(language, "المستخدمون (${users.size})", "Users (${users.size})")) },
                    modifier = Modifier.testTag("admin_tab_users")
                )
            }

            if (selectedTab == 0) {
                var secId by remember { mutableStateOf(SectionId.HTML) }
                var lvlId by remember { mutableStateOf(LevelId.BEGINNER) }
                var titleAr by remember { mutableStateOf("") }
                var titleEn by remember { mutableStateOf("") }
                var summaryAr by remember { mutableStateOf("") }
                var summaryEn by remember { mutableStateOf("") }
                var contentAr by remember { mutableStateOf("") }
                var contentEn by remember { mutableStateOf("") }
                var starterCode by remember { mutableStateOf("<p>CodeForge</p>") }
                var termCmd by remember { mutableStateOf("ls -la") }
                var termOut by remember { mutableStateOf("index.html") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = biLang(language, "إضافة درس جديد للمنصة", "Publish New Custom Lesson"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SectionId.entries.take(4).forEach { s ->
                                        FilterChip(
                                            selected = secId == s,
                                            onClick = { secId = s },
                                            label = { Text(s.id.uppercase()) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SectionId.entries.drop(4).forEach { s ->
                                        FilterChip(
                                            selected = secId == s,
                                            onClick = { secId = s },
                                            label = { Text(s.id.uppercase()) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LevelId.entries.forEach { l ->
                                        FilterChip(
                                            selected = lvlId == l,
                                            onClick = { lvlId = l },
                                            label = { Text(L10n.levelName(l, language)) }
                                        )
                                    }
                                }
                                OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text("العنوان بالعربية") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("English Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = summaryAr, onValueChange = { summaryAr = it }, label = { Text("ملخص قصير") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = summaryEn, onValueChange = { summaryEn = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = contentAr, onValueChange = { contentAr = it }, label = { Text("الشرح بالعربية") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = contentEn, onValueChange = { contentEn = it }, label = { Text("English Explanation") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = starterCode, onValueChange = { starterCode = it }, label = { Text("Starter Code") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = termCmd, onValueChange = { termCmd = it }, label = { Text("Terminal Command") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = termOut, onValueChange = { termOut = it }, label = { Text("Expected Terminal Output") }, modifier = Modifier.fillMaxWidth())

                                Button(
                                    onClick = {
                                        onCreateLesson(
                                            secId, lvlId, titleAr, titleEn, summaryAr, summaryEn,
                                            contentAr, contentEn, starterCode, termCmd, termOut
                                        )
                                        titleAr = ""; titleEn = ""; summaryAr = ""; summaryEn = ""
                                        contentAr = ""; contentEn = ""
                                    },
                                    enabled = titleAr.isNotBlank() && titleEn.isNotBlank() && summaryAr.isNotBlank() && summaryEn.isNotBlank() && contentAr.isNotBlank() && contentEn.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_publish_lesson_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(biLang(language, "نشر الدرس", "Publish Lesson"))
                                }
                            }
                        }
                    }

                    items(customLessons, key = { it.lessonId }) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (language == AppLanguage.AR) item.titleAr else item.titleEn, fontWeight = FontWeight.Bold)
                                    Text("${item.sectionId.uppercase()} • ${item.levelId}", style = MaterialTheme.typography.labelSmall)
                                }
                                Switch(
                                    checked = item.published,
                                    onCheckedChange = { onTogglePublished(item.lessonId, it) }
                                )
                                IconButton(onClick = { onDeleteLesson(item.lessonId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = biLang(language, "حذف", "Delete"), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(users, key = { it.userId }) { u ->
                        var limitStr by remember(u.userId, u.dailyAiLimit) { mutableStateOf(u.dailyAiLimit.toString()) }
                        var roleStr by remember(u.userId, u.role) { mutableStateOf(u.role) }

                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${u.displayName} (${u.role})", fontWeight = FontWeight.Bold)
                                Text("${u.email} • ${u.xp} XP", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = limitStr,
                                        onValueChange = { limitStr = it.filter { ch -> ch.isDigit() } },
                                        label = { Text(biLang(language, "حد AI اليومي", "Daily AI Limit")) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = roleStr == "admin",
                                        onClick = { roleStr = if (roleStr == "admin") "student" else "admin" },
                                        label = { Text(if (roleStr == "admin") "Admin" else "Student") }
                                    )
                                    Button(onClick = {
                                        val parsed = limitStr.toLongOrNull() ?: 25L
                                        onUpdateUserQuota(u.userId, parsed, roleStr)
                                    }) {
                                        Text(biLang(language, "حفظ", "Save"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
