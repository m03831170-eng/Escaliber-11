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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.biLang
import com.example.sandbox.TerminalEngine
import com.example.ui.components.TerminalBoxView

@Composable
fun TerminalSimulatorScreen(language: AppLanguage) {
    val engine = remember { TerminalEngine() }
    val quickCmds = listOf(
        "help",
        "pwd",
        "ls -la",
        "mkdir dev && cd dev",
        "touch script.sh",
        "chmod +x script.sh",
        "grep ERROR app.log",
        "find . -name '*.txt'",
        "cat app.log | grep ERROR | wc -l",
        "git init",
        "git status",
        "pkg update",
        "termux-setup-storage",
        "curl -I https://codeforge.dev",
        "crontab -l"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = biLang(language, "محاكي Terminal & Termux الآمن", "Safe Terminal & Termux Simulator"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = biLang(
                            language,
                            "تدرّب على الأوامر والأنابيب والصلاحيات وGit وTermux داخل بيئة معزولة 100%.",
                            "Practice Linux CLI, pipes, chmod, grep/find, Git, SSH, Cron & Termux safely in-memory."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            TerminalBoxView(
                engine = engine,
                quickCommands = quickCmds,
                language = language
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = biLang(language, "تحدي سريع للتدريب:", "Quick Practice Challenge:"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = biLang(
                                language,
                                "1) أنشئ مجلداً باسم app ثم ملف index.html\n2) اعرض السجلات التي تحتوي ERROR من app.log عبر grep\n3) هيّئ مستودع Git بـ git init ثم git add . ثم git commit -m 'init'",
                                "1) Create folder 'app' and file 'index.html'\n2) Filter ERROR lines from app.log with grep\n3) Run git init, git add ., and git commit -m 'init'"
                            ),
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
