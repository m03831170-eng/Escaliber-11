package com.example.data.curriculum

import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LevelId
import com.example.model.LevelProject
import com.example.model.QuizQuestion
import com.example.model.SandboxMode
import com.example.model.SectionId
import com.example.model.TerminalLessonExample
import com.example.ui.theme.TrackTerminalColor
import com.example.ui.theme.TrackTermuxColor

object TerminalTermuxCurriculum {
    val terminalSection = CurriculumSection(
        id = SectionId.TERMINAL,
        titleAr = "Terminal — سطر الأوامر من الصفر للاحتراف",
        titleEn = "Terminal — Zero to Pro CLI",
        subtitleAr = "التنقل، الملفات، الصلاحيات، grep/find، pipes، bash، ssh، git، cron والشبكة",
        subtitleEn = "Navigation, files, permissions, grep/find, pipes, bash scripting, ssh, git, cron & network",
        accentColor = TrackTerminalColor,
        iconTag = ">_",
        lessons = listOf(
            LessonItem(
                id = "term_beg_1",
                sectionId = SectionId.TERMINAL,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "التنقل وإدارة الملفات (pwd, ls, cd, mkdir, touch, cp, mv, rm)",
                titleEn = "Navigation & File Management (pwd, ls, cd, mkdir, touch, cp, mv, rm)",
                summaryAr = "التحرك بين المجلدات وإنشاء الملفات ونسخها ونقلها وحذفها بأمان.",
                summaryEn = "Navigate directories and create, copy, move, and safely remove files.",
                explanationAr = "الأمر pwd يعرض المسار الحالي، وls يعرض الملفات، وcd ينقلك بين المجلدات. لإنشاء مجلد نستخدم mkdir، ولإنشاء ملف فارغ touch، وللنسخ cp، وللنقل أو إعادة التسمية mv، وللحذف rm.",
                explanationEn = "Use pwd to print your working directory, ls to list files, and cd to change folders. Create directories with mkdir, empty files with touch, copy with cp, move/rename with mv, and delete with rm.",
                practicalExampleTitleAr = "تجهيز مساحة عمل جديدة",
                practicalExampleTitleEn = "Setting Up a Workspace",
                practicalCode = "mkdir projects\ncd projects\ntouch readme.txt\nls -la",
                exercisePromptAr = "جرّب في المحاكي إنشاء مجلد test ثم إنشاء ملف app.txt داخله.",
                exercisePromptEn = "Try creating a 'test' directory and 'app.txt' inside it using the simulator.",
                exerciseSolutionHintAr = "اكتب: mkdir test ثم cd test ثم touch app.txt ثم ls",
                exerciseSolutionHintEn = "Run: mkdir test, then cd test, then touch app.txt, then ls",
                starterCode = "pwd\nls -la\nmkdir demo\ntouch demo/hello.txt\nls demo",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("pwd", "mkdir -p app/src", "touch app/src/main.sh", "ls app/src"),
                    explanationAr = "يعرض المسار الحالي، ينشئ مجلدات متداخلة (-p)، يضيف ملفاً ثم يعرضه.",
                    explanationEn = "Prints current path, creates nested directories, creates a file, and lists it.",
                    expectedOutput = "/home/learner\nmain.sh"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "term_b1_q1",
                        questionAr = "أي أمر يعرض مسار المجلد الحالي الذي تقف فيه؟",
                        questionEn = "Which command prints your current working directory?",
                        optionsAr = listOf("ls", "pwd", "mv", "cat"),
                        optionsEn = listOf("ls", "pwd", "mv", "cat"),
                        correctIndex = 1,
                        explanationAr = "pwd هي اختصار Print Working Directory.",
                        explanationEn = "pwd stands for Print Working Directory."
                    )
                )
            ),
            LessonItem(
                id = "term_beg_2",
                sectionId = SectionId.TERMINAL,
                levelId = LevelId.BEGINNER,
                order = 2,
                titleAr = "الصلاحيات (chmod / chown) وقراءة الملفات",
                titleEn = "Permissions (chmod/chown) & Reading Files",
                summaryAr = "فهم صلاحيات القراءة والكتابة والتنفيذ (rwx) وحماية السكربتات.",
                summaryEn = "Understand rwx permissions, chmod +x / 755, chown, and viewing files.",
                explanationAr = "كل ملف له صلاحيات للمالك والمجموعة والبقية: r (قراءة=4)، w (كتابة=2)، x (تنفيذ=1). الأمر chmod +x script.sh يجعل السكربت قابلاً للتنفيذ، وchmod 755 يعطي المالك كل الصلاحيات.",
                explanationEn = "Files have Read (4), Write (2), and Execute (1) permissions for Owner, Group, and Others. Use chmod +x or chmod 755 to make scripts executable, and chown to change ownership.",
                practicalExampleTitleAr = "جعل سكربت قابل للتنفيذ",
                practicalExampleTitleEn = "Making a Script Executable",
                practicalCode = "touch deploy.sh\nchmod +x deploy.sh\nls -l deploy.sh",
                exercisePromptAr = "أنشئ ملفاً باسم run.sh وامنحه الصلاحية 755 في المحاكي.",
                exercisePromptEn = "Create run.sh and apply chmod 755 in the simulator.",
                exerciseSolutionHintAr = "touch run.sh ثم chmod 755 run.sh ثم ls -l",
                exerciseSolutionHintEn = "Run touch run.sh, then chmod 755 run.sh, then ls -l",
                starterCode = "touch run.sh\nchmod 755 run.sh\nls -l run.sh",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("chmod 755 deploy.sh", "ls -l deploy.sh"),
                    explanationAr = "يمنح صلاحيات rwxr-xr-x للملف ثم يتحقق منها بـ ls -l.",
                    explanationEn = "Sets rwxr-xr-x permissions and verifies with long listing.",
                    expectedOutput = "-rwxr-xr-x 1 learner learner 0 deploy.sh"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "term_b2_q1",
                        questionAr = "ماذا يعني الرقم 7 في صلاحية chmod 755؟",
                        questionEn = "What does 7 mean in chmod 755?",
                        optionsAr = listOf("قراءة فقط", "قراءة + كتابة + تنفيذ (4+2+1)", "تنفيذ فقط", "بدون صلاحيات"),
                        optionsEn = listOf("Read only", "Read + Write + Execute (4+2+1)", "Execute only", "No permissions"),
                        correctIndex = 1,
                        explanationAr = "4 (قراءة) + 2 (كتابة) + 1 (تنفيذ) = 7.",
                        explanationEn = "4 (read) + 2 (write) + 1 (execute) = 7."
                    )
                )
            ),
            LessonItem(
                id = "term_int_1",
                sectionId = SectionId.TERMINAL,
                levelId = LevelId.INTERMEDIATE,
                order = 3,
                titleAr = "البحث والأنابيب (grep, find, pipes |, > , >>)",
                titleEn = "Search & Pipelines (grep, find, |, >, >>)",
                summaryAr = "البحث عن الملفات والنصوص وربط الأوامر معاً لتشكيل تدفقات قوية.",
                summaryEn = "Search files and text, chain commands with pipes |, and redirect output with > / >>.",
                explanationAr = "الأمر grep يبحث عن نص داخل الملفات، وfind يبحث عن الملفات حسب الاسم أو النوع. الأنابيب (|) تمرر مخرجات أمر كمدخل لأمر تالٍ، و(>) يكتب في ملف بينما (>>) يضيف لنهاية الملف.",
                explanationEn = "grep searches text inside files while find locates files by name/type. Pipes (|) stream stdout of one command into stdin of the next; > overwrites a file and >> appends.",
                practicalExampleTitleAr = "تصفية السجلات عبر الأنابيب",
                practicalExampleTitleEn = "Filtering Logs with Pipes",
                practicalCode = "echo 'INFO start' > app.log\necho 'ERROR timeout' >> app.log\ncat app.log | grep ERROR",
                exercisePromptAr = "ابحث عن كلمة 'ERROR' داخل app.log واحسب عدد الأسطر بـ | wc -l.",
                exercisePromptEn = "Search 'ERROR' in app.log and pipe into wc -l to count matches.",
                exerciseSolutionHintAr = "اكتب: grep ERROR app.log | wc -l",
                exerciseSolutionHintEn = "Run: grep ERROR app.log | wc -l",
                starterCode = "echo 'OK 200' > server.log\necho 'ERROR 500' >> server.log\ngrep ERROR server.log",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("find . -name '*.log'", "grep -i 'error' server.log | wc -l"),
                    explanationAr = "يجد ملفات .log ثم يعد سطور الأخطاء دون حساسية لحالة الأحرف.",
                    explanationEn = "Locates .log files and counts case-insensitive error lines.",
                    expectedOutput = "./server.log\n1"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "term_i1_q1",
                        questionAr = "ما الفرق بين > و >> في الطرفية؟",
                        questionEn = "What is the difference between > and >>?",
                        optionsAr = listOf("> يستبدل محتوى الملف و >> يضيف لنهايته", "لا فرق", ">> يحذف الملف", "> للبحث فقط"),
                        optionsEn = listOf("> overwrites the file while >> appends to it", "No difference", ">> deletes the file", "> is for searching"),
                        correctIndex = 0,
                        explanationAr = "> يعيد كتابة الملف من جديد، أما >> فيضيف في نهايته.",
                        explanationEn = "> truncates and overwrites; >> preserves content and appends."
                    )
                )
            ),
            LessonItem(
                id = "term_int_2",
                sectionId = SectionId.TERMINAL,
                levelId = LevelId.INTERMEDIATE,
                order = 4,
                titleAr = "برمجة Bash و Git من سطر الأوامر",
                titleEn = "Bash Scripting & Git Workflow",
                summaryAr = "كتابة سكربتات Bash (.sh) وإدارة المستودعات بأوامر Git الأساسية.",
                summaryEn = "Write automated Bash scripts and manage versions with git init, add, commit & log.",
                explanationAr = "يبدأ سكربت Bash بـ #!/bin/bash ويمكنه استخدام المتغيرات والحلقات. وبنفس الطرفية ندير Git عبر git init وgit status وgit add . وgit commit -m 'msg'.",
                explanationEn = "Bash scripts begin with #!/bin/bash and automate repetitive tasks. Pair that with Git CLI (git init, status, add, commit, log) for complete version control.",
                practicalExampleTitleAr = "تهيئة مستودع Git وأول Commit",
                practicalExampleTitleEn = "Init Git Repo & First Commit",
                practicalCode = "git init\ntouch index.html\ngit status\ngit add .\ngit commit -m 'Initial commit'\ngit log",
                exercisePromptAr = "نفّذ أوامر git init ثم git add . ثم git commit -m 'First' داخل المحاكي.",
                exercisePromptEn = "Run git init, git add ., and git commit -m 'First' inside the simulator.",
                exerciseSolutionHintAr = "تأكد من إنشاء ملف بـ touch قبل git add .",
                exerciseSolutionHintEn = "Create a file with touch before running git add .",
                starterCode = "git init\ntouch app.js\ngit add .\ngit commit -m 'Add app.js'\ngit log",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("git status", "git commit -m 'feat: init'"),
                    explanationAr = "يفحص حالة الملفات المعدلة ثم يثبت التغييرات برسالة وصفية.",
                    explanationEn = "Checks working tree status and commits staged changes.",
                    expectedOutput = "[main 1a2b3c4] feat: init"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "term_i2_q1",
                        questionAr = "ما الأمر الذي يضيف جميع الملفات المعدلة لمنطقة التجهيز (Staging) في Git؟",
                        questionEn = "Which command stages all modified files in Git?",
                        optionsAr = listOf("git commit", "git add .", "git push", "git init"),
                        optionsEn = listOf("git commit", "git add .", "git push", "git init"),
                        correctIndex = 1,
                        explanationAr = "git add . يجهز كل التعديلات تمهيداً لـ git commit.",
                        explanationEn = "git add . stages changes in the current directory for the next commit."
                    )
                )
            ),
            LessonItem(
                id = "term_adv_1",
                sectionId = SectionId.TERMINAL,
                levelId = LevelId.ADVANCED,
                order = 5,
                titleAr = "الاتصال SSH والمهام المجدولة Cron وأدوات الشبكة",
                titleEn = "SSH Remote Access, Cron Jobs & Networking",
                summaryAr = "الاتصال بالخوادم عبر SSH وجدولة المهام بـ crontab وفحص الشبكة بـ curl/ping.",
                summaryEn = "Connect securely via SSH, schedule jobs with cron, and inspect networks with curl & ping.",
                explanationAr = "الأمر ssh user@host يفتح جلسة مشفرة مع الخادم البعيد. وجدول Cron (crontab -e) ينفذ المهام دورياً بصيغة (دقيقة ساعة يوم شهر أسبوع). وأدوات ping وcurl وss تفحص الاتصال والمنافذ.",
                explanationEn = "ssh connects securely to remote servers. Cron schedules recurring tasks using 5-field expressions (min hour dom mon dow), while ping, curl, and ss diagnose network connectivity.",
                practicalExampleTitleAr = "فحص الشبكة وجدولة نسخة احتياطية",
                practicalExampleTitleEn = "Network Check & Cron Backup",
                practicalCode = "ping -c 2 example.com\ncurl -I https://example.com\ncrontab -l",
                exercisePromptAr = "جرّب في المحاكي أمر ping و curl و ssh user@server.",
                exercisePromptEn = "Test ping, curl, and ssh user@server in the simulator.",
                exerciseSolutionHintAr = "اكتب: curl -I https://codeforge.dev ثم crontab -l",
                exerciseSolutionHintEn = "Try running: curl -I https://codeforge.dev and crontab -l",
                starterCode = "ping -c 2 codeforge.dev\ncurl -I https://codeforge.dev\ncrontab -l",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("ssh -i ~/.ssh/id_ed25519 dev@192.168.1.10", "curl -I https://api.example.com"),
                    explanationAr = "يتصل بالخادم باستخدام مفتاح SSH الآمن ثم يفحص ترويسات استجابة HTTP.",
                    explanationEn = "Connects using an Ed25519 SSH key and inspects HTTP response headers.",
                    expectedOutput = "HTTP/2 200 OK"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "term_a1_q1",
                        questionAr = "ماذا يعني تعبير Cron التالي: `0 2 * * *`؟",
                        questionEn = "When does the cron schedule `0 2 * * *` execute?",
                        optionsAr = listOf("كل دقيقتين", "الساعة 2:00 صباحاً كل يوم", "كل يوم اثنين فقط", "مرة في السنة"),
                        optionsEn = listOf("Every 2 minutes", "Daily at 2:00 AM", "Mondays only", "Once a year"),
                        correctIndex = 1,
                        explanationAr = "الدقيقة 0، الساعة 2، وكل يوم/شهر/أسبوع (*) تعني 2:00 صباحاً يومياً.",
                        explanationEn = "Minute 0, Hour 2, wildcard day/month/weekday runs daily at 2:00 AM."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("term_proj_beg", SectionId.TERMINAL, LevelId.BEGINNER, "مشروع المبتدئ: بناء شجرة مشروع محمية", "Beginner Capstone: Structured Project Tree", "أنشئ مجلدات src وbin وأعطِ السكربت صلاحية تنفيذ.", "Create src and bin folders and make a script executable.", listOf("mkdir", "chmod +x"), listOf("mkdir", "chmod +x"), "mkdir -p app/bin\ntouch app/bin/start.sh\nchmod +x app/bin/start.sh\nls -l app/bin", SandboxMode.TERMINAL_SANDBOX),
            LevelProject("term_proj_int", SectionId.TERMINAL, LevelId.INTERMEDIATE, "مشروع المتوسط: أتمتة Git وتصفية السجلات", "Intermediate Capstone: Git & Log Pipeline", "أنشئ سجل أحداث وصفّ الأخطاء ثم وثق التعديلات بـ Git.", "Generate logs, filter errors with grep, and commit with Git.", listOf("grep مع >", "git init + commit"), listOf("grep + redirection", "git init + commit"), "echo 'ERROR db failed' > app.log\ngrep ERROR app.log > errors.txt\ngit init\ngit add .\ngit commit -m 'logs'", SandboxMode.TERMINAL_SANDBOX),
            LevelProject("term_proj_adv", SectionId.TERMINAL, LevelId.ADVANCED, "مشروع المتقدم: فحص خادم وجدولة Cron", "Advanced Capstone: Server Health & Cron", "افحص الاتصال بالشبكة واستعرض مهام Cron المجدولة.", "Verify server health with ping/curl and inspect crontab.", listOf("ping & curl", "crontab -l"), listOf("ping & curl", "crontab -l"), "ping -c 1 1.1.1.1\ncurl -I https://codeforge.dev\ncrontab -l", SandboxMode.TERMINAL_SANDBOX)
        )
    )

    val termuxSection = CurriculumSection(
        id = SectionId.TERMUX,
        titleAr = "Termux — لينكس على أندرويد",
        titleEn = "Termux — Linux on Android",
        subtitleAr = "إدارة الحزم pkg، الوصول للتخزين، تشغيل Python/PHP/Node وSSH على هاتفك",
        subtitleEn = "Package management with pkg, storage setup, Python/PHP/Node & SSH on Android",
        accentColor = TrackTermuxColor,
        iconTag = "\$_",
        lessons = listOf(
            LessonItem(
                id = "tmx_beg_1",
                sectionId = SectionId.TERMUX,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "تهيئة Termux وتحديث الحزم (pkg update / install)",
                titleEn = "Termux Setup, Storage & Package Manager (pkg)",
                summaryAr = "أول خطوات إعداد Termux بعد التثبيت وتوصيله بمساحة تخزين الهاتف.",
                summaryEn = "Essential post-install Termux setup, pkg updates, and storage linking.",
                explanationAr = "نستخدم أداة pkg لتحديث الحزم وتثبيت الأدوات مثل git وpython وnodejs وphp. كما يربط الأمر termux-setup-storage مجلد ~/storage بذاكرة الهاتف بأمان.",
                explanationEn = "Termux uses pkg (a friendly wrapper around apt) to install git, python, nodejs, and php. Run termux-setup-storage to access shared Android storage safely.",
                practicalExampleTitleAr = "تجهيز بيئة التطوير على الهاتف",
                practicalExampleTitleEn = "Mobile Dev Environment Setup",
                practicalCode = "pkg update\npkg install git python\ntermux-setup-storage\nls",
                exercisePromptAr = "ثبّت حزمة nodejs وتحقق من المساحة عبر محاكي Termux.",
                exercisePromptEn = "Simulate installing nodejs via pkg and inspect your home directory.",
                exerciseSolutionHintAr = "اكتب: pkg install nodejs ثم ls",
                exerciseSolutionHintEn = "Run: pkg install nodejs then ls",
                starterCode = "pkg update\npkg install git\npwd\nls",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("pkg update", "pkg install -y git python"),
                    explanationAr = "يحدّث فهرس الحزم ثم يثبت Git وPython تلقائياً.",
                    explanationEn = "Refreshes package lists and installs Git and Python.",
                    expectedOutput = "Setting up git ...\nSetting up python ..."
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "tmx_b1_q1",
                        questionAr = "ما الأمر المخصص لربط Termux بمجلدات الهاتف المشتركة؟",
                        questionEn = "Which command links Termux to shared Android storage?",
                        optionsAr = listOf("pkg storage", "termux-setup-storage", "cd /root", "chmod 777"),
                        optionsEn = listOf("pkg storage", "termux-setup-storage", "cd /root", "chmod 777"),
                        correctIndex = 1,
                        explanationAr = "الأمر termux-setup-storage يطلب إذن التخزين وينشئ مجلد ~/storage.",
                        explanationEn = "termux-setup-storage requests permission and creates ~/storage symlinks."
                    )
                )
            ),
            LessonItem(
                id = "tmx_int_1",
                sectionId = SectionId.TERMUX,
                levelId = LevelId.INTERMEDIATE,
                order = 2,
                titleAr = "تشغيل خوادم محلية (PHP / Node / Python) على أندرويد",
                titleEn = "Running Local Dev Servers (PHP/Node/Python)",
                summaryAr = "تحويل هاتفك إلى محطة تطوير محمولة لاختبار المواقع وواجهات API.",
                summaryEn = "Turn your Android phone into a portable dev server for web & API prototyping.",
                explanationAr = "بعد تثبيت php أو python أو nodejs عبر pkg يمكنك تشغيل خادم ويب محلي على المنفذ 8080 ومعاينته من متصفح الهاتف مباشرة عبر localhost:8080.",
                explanationEn = "Once php, python, or nodejs is installed via pkg, launch local servers on port 8080 and preview them directly in your mobile browser at localhost:8080.",
                practicalExampleTitleAr = "تشغيل خادم ويب سريع",
                practicalExampleTitleEn = "Quick Mobile Web Server",
                practicalCode = "pkg install php\nmkdir site\necho '<h1>Mobile Server</h1>' > site/index.html\nls site",
                exercisePromptAr = "أنشئ مجلد api وأنشئ بداخله ملف server.js.",
                exercisePromptEn = "Create an 'api' folder with server.js inside.",
                exerciseSolutionHintAr = "mkdir api && touch api/server.js",
                exerciseSolutionHintEn = "Run mkdir api then touch api/server.js",
                starterCode = "pkg install nodejs\nmkdir api\ntouch api/server.js\nls api",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("php -S localhost:8080 -t site"),
                    explanationAr = "يشغّل خادم PHP محلياً ويعرض محتوى مجلد site.",
                    explanationEn = "Starts a local PHP server serving the site directory.",
                    expectedOutput = "PHP Development Server (http://localhost:8080) started"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "tmx_i1_q1",
                        questionAr = "على أي عنوان نفتح الخادم المحلي في متصفح الهاتف؟",
                        questionEn = "Which address accesses a local Termux server in the phone browser?",
                        optionsAr = listOf("localhost:8080", "ftp://google.com", "192.0.0.0", "file://root"),
                        optionsEn = listOf("localhost:8080", "ftp://google.com", "192.0.0.0", "file://root"),
                        correctIndex = 0,
                        explanationAr = "localhost (أو 127.0.0.1) يشير إلى جهازك نفسه.",
                        explanationEn = "localhost (127.0.0.1) loops back to the local Android device."
                    )
                )
            ),
            LessonItem(
                id = "tmx_adv_1",
                sectionId = SectionId.TERMUX,
                levelId = LevelId.ADVANCED,
                order = 3,
                titleAr = "أتمتة Termux وتشغيل OpenSSH عن بُعد",
                titleEn = "Termux Automation & OpenSSH Server",
                summaryAr = "الاتصال بالهاتف من الحاسوب عبر SSH وكتابة سكربتات نسخ احتياطي آلية.",
                summaryEn = "Access Termux from your desktop via OpenSSH (port 8022) and automate backups.",
                explanationAr = "يستخدم Termux المنفذ 8022 لخادم OpenSSH (sshd) لأن المنافذ تحت 1024 محجوزة في أندرويد. ثبّت openssh وأنشئ كلمة مرور بـ passwd وشغّل sshd لتكتب الكود من لوحة مفاتيح حاسوبك.",
                explanationEn = "Termux runs OpenSSH (sshd) on port 8022 because ports below 1024 require root on Android. Install openssh, set a password or SSH key, and start sshd.",
                practicalExampleTitleAr = "إعداد خادم SSH في Termux",
                practicalExampleTitleEn = "Termux SSH Server Setup",
                practicalCode = "pkg install openssh\nsshd\nwhoami\nuname -a",
                exercisePromptAr = "تحقق من اسم المستخدم والنظام في المحاكي ثم شغّل sshd.",
                exercisePromptEn = "Check your username, system kernel, and launch sshd in the simulator.",
                exerciseSolutionHintAr = "نفّذ whoami ثم uname -a ثم sshd",
                exerciseSolutionHintEn = "Run whoami, uname -a, and sshd",
                starterCode = "pkg install openssh\nsshd\nwhoami",
                sandboxMode = SandboxMode.TERMINAL_SANDBOX,
                terminalExample = TerminalLessonExample(
                    commands = listOf("sshd", "ssh -p 8022 u0_a123@192.168.1.25"),
                    explanationAr = "يشغّل خدمة SSH على الهاتف ثم يتصل بها من الحاسوب عبر المنفذ 8022.",
                    explanationEn = "Starts sshd on Android and connects from desktop on port 8022.",
                    expectedOutput = "Welcome to Termux!"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "tmx_a1_q1",
                        questionAr = "ما المنفذ الافتراضي لخدمة SSH في Termux؟",
                        questionEn = "What is the default SSH port in Termux?",
                        optionsAr = listOf("22", "80", "8022", "443"),
                        optionsEn = listOf("22", "80", "8022", "443"),
                        correctIndex = 2,
                        explanationAr = "أندرويد يمنع المنافذ تحت 1024 بدون روت، لذلك يستخدم Termux المنفذ 8022.",
                        explanationEn = "Android blocks non-root apps from binding ports <1024, so Termux uses 8022."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("tmx_proj_beg", SectionId.TERMUX, LevelId.BEGINNER, "مشروع المبتدئ: تهيئة بيئة Termux", "Beginner Capstone: Termux Starter Kit", "حدث الحزم وثبت git وpython واربط التخزين.", "Update packages, install git & python, and link storage.", listOf("pkg update", "termux-setup-storage"), listOf("pkg update", "termux-setup-storage"), "pkg update\npkg install git python\ntermux-setup-storage", SandboxMode.TERMINAL_SANDBOX),
            LevelProject("tmx_proj_int", SectionId.TERMUX, LevelId.INTERMEDIATE, "مشروع المتوسط: تحضير مجلد استضافة محلي", "Intermediate Capstone: Mobile Web Host", "ثبت php وأنشئ صفحة ترحيب في مجلد www.", "Install php and create an index page in www.", listOf("pkg install php", "إنشاء www/index.html"), listOf("pkg install php", "Create www/index.html"), "pkg install php\nmkdir www\necho '<h1>Termux Live</h1>' > www/index.html\ncat www/index.html", SandboxMode.TERMINAL_SANDBOX),
            LevelProject("tmx_proj_adv", SectionId.TERMUX, LevelId.ADVANCED, "مشروع المتقدم: محطة SSH محمولة", "Advanced Capstone: Portable SSH Workstation", "ثبت openssh وشغّل الخادم وافحص معلومات النظام.", "Install openssh, launch sshd, and inspect environment.", listOf("pkg install openssh", "sshd & uname -a"), listOf("pkg install openssh", "sshd & uname -a"), "pkg install openssh\nsshd\nuname -a\nwhoami", SandboxMode.TERMINAL_SANDBOX)
        )
    )
}
