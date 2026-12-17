package com.example.data.curriculum

import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LevelId
import com.example.model.LevelProject
import com.example.model.QuizQuestion
import com.example.model.SandboxMode
import com.example.model.SectionId
import com.example.model.TerminalLessonExample
import com.example.ui.theme.TrackFigmaColor
import com.example.ui.theme.TrackPhpColor

object PhpFigmaCurriculum {
    val phpSection = CurriculumSection(
        id = SectionId.PHP,
        titleAr = "PHP — برمجة الخوادم",
        titleEn = "PHP — Server Scripting",
        subtitleAr = "المتغيرات والمصفوفات والدوال ومعالجة البيانات (مع محاكي PHP مدمج)",
        subtitleEn = "Variables, arrays, functions, and backend logic with simulated PHP execution",
        accentColor = TrackPhpColor,
        iconTag = "<?>",
        lessons = listOf(
            LessonItem(
                id = "php_beg_1",
                sectionId = SectionId.PHP,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "أساسيات PHP والمتغيرات و echo",
                titleEn = "PHP Syntax, Variables & Output",
                summaryAr = "كتابة أول سكربت PHP واستخدام المتغيرات ودمج النصوص.",
                summaryEn = "Write your first PHP script with $ variables, echo, and concatenation.",
                explanationAr = "تبدأ شيفرة PHP بوسم <?php وتنتهي كل تعليمة بفاصلة منقوطة (;). المتغيرات تبدأ دائماً بعلامة الدولار ($)، ونطبع المخرجات باستخدام echo.",
                explanationEn = "PHP code blocks open with <?php and terminate statements with semicolons (;). Variables always begin with $, and echo prints output.",
                practicalExampleTitleAr = "ترحيب ديناميكي بالسيرفر",
                practicalExampleTitleEn = "Dynamic Server Greeting",
                practicalCode = """
<?php
${'$'}name = "سارة";
${'$'}track = "PHP 8";
echo "مرحباً " . ${'$'}name . " في مسار " . ${'$'}track . "\n";
echo "طول الاسم: " . strlen(${'$'}name);
?>
                """.trimIndent(),
                exercisePromptAr = "أضف متغيراً ${'$'}level = 'مبتدئ' واطبعه في سطر جديد.",
                exercisePromptEn = "Add a variable ${'$'}level = 'Beginner' and echo it on a new line.",
                exerciseSolutionHintAr = "اكتب ${'$'}level = \"مبتدئ\"; ثم echo \"المستوى: \" . ${'$'}level;",
                exerciseSolutionHintEn = "Define ${'$'}level = \"Beginner\"; and echo \"Level: \" . ${'$'}level;",
                starterCode = "<?php\n${'$'}user = \"Ahmed\";\necho \"Hello \" . ${'$'}user . \"!\";\n?>",
                sandboxMode = SandboxMode.PHP_SIMULATION,
                terminalExample = TerminalLessonExample(
                    commands = listOf("php -v", "php -r \"echo 'PHP CLI Ready';\""),
                    explanationAr = "يتحقق من إصدار PHP المثبت ثم ينفذ سطراً برمجياً مباشرة من الطرفية.",
                    explanationEn = "Checks the installed PHP version and runs an inline snippet via CLI.",
                    expectedOutput = "PHP 8.3.1 (cli)\nPHP CLI Ready"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "php_b1_q1",
                        questionAr = "بماذا تبدأ جميع أسماء المتغيرات في PHP؟",
                        questionEn = "What symbol prefixes every PHP variable?",
                        optionsAr = listOf("@", "#", "$", "&"),
                        optionsEn = listOf("@", "#", "$", "&"),
                        correctIndex = 2,
                        explanationAr = "تبدأ جميع متغيرات PHP بعلامة $ مثل ${'$'}name.",
                        explanationEn = "Every PHP variable starts with the $ sigil."
                    )
                )
            ),
            LessonItem(
                id = "php_int_1",
                sectionId = SectionId.PHP,
                levelId = LevelId.INTERMEDIATE,
                order = 2,
                titleAr = "المصفوفات وحلقات foreach والدوال",
                titleEn = "Arrays, Foreach Loops & Functions",
                summaryAr = "معالجة القوائم في PHP وبناء دوال قابلة لإعادة الاستخدام.",
                summaryEn = "Process lists with foreach loops and organize reusable PHP functions.",
                explanationAr = "تساعد المصفوفات في تخزين قوائم البيانات، وتمر حلقة foreach على كل عنصر بسهولة. كما تتيح function تقسيم المنطق البرمجي.",
                explanationEn = "Arrays hold ordered or associative collections, foreach iterates seamlessly, and functions encapsulate reusable logic.",
                practicalExampleTitleAr = "حساب مجموع الدرجات",
                practicalExampleTitleEn = "Score Sum Calculator",
                practicalCode = """
<?php
${'$'}scores = [80, 95, 90];
${'$'}sum = 0;
foreach (${'$'}scores as ${'$'}s) {
    ${'$'}sum = ${'$'}sum + ${'$'}s;
}
echo "عدد الاختبارات: " . count(${'$'}scores) . "\n";
echo "المجموع: " . ${'$'}sum;
?>
                """.trimIndent(),
                exercisePromptAr = "أضف الدرجة 100 للمصفوفة ${'$'}scores وشغّل المحاكاة.",
                exercisePromptEn = "Add 100 to ${'$'}scores and run the simulation.",
                exerciseSolutionHintAr = "عدّل المصفوفة إلى [80, 95, 90, 100].",
                exerciseSolutionHintEn = "Update array to [80, 95, 90, 100].",
                starterCode = "<?php\n${'$'}items = [\"HTML\", \"CSS\", \"PHP\"];\nforeach (${'$'}items as ${'$'}item) {\n  echo \"- \" . ${'$'}item . \"\\n\";\n}\n?>",
                sandboxMode = SandboxMode.PHP_SIMULATION,
                terminalExample = TerminalLessonExample(
                    commands = listOf("php -l app.php"),
                    explanationAr = "يفحص صحة بناء الجملة (Syntax Check) لملف PHP قبل تشغيله.",
                    explanationEn = "Runs PHP syntax lint check without executing the file.",
                    expectedOutput = "No syntax errors detected in app.php"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "php_i1_q1",
                        questionAr = "أي دالة تعيد عدد عناصر المصفوفة في PHP؟",
                        questionEn = "Which function returns the number of items in a PHP array?",
                        optionsAr = listOf("length()", "size()", "count()", "total()"),
                        optionsEn = listOf("length()", "size()", "count()", "total()"),
                        correctIndex = 2,
                        explanationAr = "نستخدم count(${'$'}array) لمعرفة عدد العناصر.",
                        explanationEn = "count(${'$'}array) returns the element count in PHP."
                    )
                )
            ),
            LessonItem(
                id = "php_adv_1",
                sectionId = SectionId.PHP,
                levelId = LevelId.ADVANCED,
                order = 3,
                titleAr = "أمان PHP ومنع حقن SQL و XSS",
                titleEn = "PHP Security: Sanitization & Prepared Logic",
                summaryAr = "تنظيف مدخلات المستخدم وحماية الاستجابات في تطبيقات PHP.",
                summaryEn = "Sanitize user inputs with htmlspecialchars and prevent injection vulnerabilities.",
                explanationAr = "لا تثق أبداً بمدخلات المستخدم. استخدم htmlspecialchars() عند طباعة النصوص في HTML لمنع ثغرات XSS، واستخدم الاستعلامات المحضرة PDO Prepared Statements لقاعدة البيانات.",
                explanationEn = "Never trust raw user input. Escape output with htmlspecialchars() to block XSS and always bind parameters via PDO prepared statements.",
                practicalExampleTitleAr = "تنظيف اسم المستخدم",
                practicalExampleTitleEn = "Safe Input Escaping",
                practicalCode = """
<?php
${'$'}raw = "<script>alert(1)</script>Omar";
${'$'}safe = htmlspecialchars(${'$'}raw);
echo "النص الآمن: " . ${'$'}safe . "\n";
echo "الحالة: محمي ضد XSS";
?>
                """.trimIndent(),
                exercisePromptAr = "جرب تغيير النص إلى <b>Ali</b> ولاحظ كيف يحول المحاكي الوسوم بأمان.",
                exercisePromptEn = "Change ${'$'}raw to <b>Ali</b> and observe safe entity escaping.",
                exerciseSolutionHintAr = "ضع <b>Ali</b> مكان النص الحالي داخل ${'$'}raw.",
                exerciseSolutionHintEn = "Replace ${'$'}raw value with \"<b>Ali</b>\".",
                starterCode = "<?php\n${'$'}input = \"<img src=x onerror=alert(1)>\";\necho htmlspecialchars(${'$'}input);\n?>",
                sandboxMode = SandboxMode.PHP_SIMULATION,
                terminalExample = TerminalLessonExample(
                    commands = listOf("php -S 127.0.0.1:8000"),
                    explanationAr = "يشغّل خادم تطوير PHP المدمج محلياً لاختبار المشروع.",
                    explanationEn = "Starts PHP's built-in local development web server.",
                    expectedOutput = "[Mon Dec 14] PHP 8.3 Development Server (http://127.0.0.1:8000) started"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "php_a1_q1",
                        questionAr = "ما الدالة المناسبة لمنع XSS عند طباعة نص في HTML؟",
                        questionEn = "Which PHP function escapes HTML entities to prevent XSS?",
                        optionsAr = listOf("md5()", "htmlspecialchars()", "str_repeat()", "explode()"),
                        optionsEn = listOf("md5()", "htmlspecialchars()", "str_repeat()", "explode()"),
                        correctIndex = 1,
                        explanationAr = "htmlspecialchars تحول < و > إلى رموز آمنة غير قابلة للتنفيذ.",
                        explanationEn = "htmlspecialchars encodes special characters like < and > into safe HTML entities."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("php_proj_beg", SectionId.PHP, LevelId.BEGINNER, "مشروع المبتدئ: مولّد فواتير نصية", "Beginner Capstone: Text Invoice Generator", "احسب المجموع والضريبة واطبع الفاتورة بـ PHP.", "Compute subtotal + tax and print a formatted invoice in PHP.", listOf("تعريف متغيرات السعر والكمية", "طباعة الإجمالي بـ echo"), listOf("Price/qty variables", "Echo total"), "<?php\n${'$'}price = 50;\n${'$'}qty = 3;\n${'$'}total = ${'$'}price * ${'$'}qty;\necho \"Total: \" . ${'$'}total;\n?>", SandboxMode.PHP_SIMULATION),
            LevelProject("php_proj_int", SectionId.PHP, LevelId.INTERMEDIATE, "مشروع المتوسط: مصنف درجات الطلاب", "Intermediate Capstone: Student Grade Classifier", "مرّ على مصفوفة درجات وحدد الناجح والمتميز.", "Iterate over grades and classify pass/distinction.", listOf("مصفوفة درجات", "حلقة foreach وشرط if"), listOf("Grades array", "foreach + if"), "<?php\n${'$'}grades = [92, 65, 88];\nforeach(${'$'}grades as ${'$'}g){ if(${'$'}g>=85){ echo ${'$'}g . \" ممتاز\\n\"; } else { echo ${'$'}g . \" ناجح\\n\"; } }\n?>", SandboxMode.PHP_SIMULATION),
            LevelProject("php_proj_adv", SectionId.PHP, LevelId.ADVANCED, "مشروع المتقدم: فلتر مدخلات آمن", "Advanced Capstone: Safe Input Sanitizer", "نظف بيانات النماذج قبل عرضها.", "Sanitize untrusted input strings safely before output.", listOf("استخدام htmlspecialchars", "تنظيم بدالة"), listOf("Use htmlspecialchars", "Clean output"), "<?php\n${'$'}comment = \"<script>hack</script>مرحباً\";\necho htmlspecialchars(${'$'}comment);\n?>", SandboxMode.PHP_SIMULATION)
        )
    )

    val figmaSection = CurriculumSection(
        id = SectionId.FIGMA,
        titleAr = "Figma — تصميم الواجهات",
        titleEn = "Figma — UI/UX Design",
        subtitleAr = "الإطارات، Auto Layout، المكونات، وأنظمة التصميم Design Tokens",
        subtitleEn = "Frames, Auto Layout, Components, Variants, and Design Token Systems",
        accentColor = TrackFigmaColor,
        iconTag = "◈",
        lessons = listOf(
            LessonItem(
                id = "figma_beg_1",
                sectionId = SectionId.FIGMA,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "الإطارات (Frames) والشبكات و Auto Layout",
                titleEn = "Frames, Grids & Auto Layout",
                summaryAr = "الفرق بين Group و Frame وكيفية بناء أزرار وبطاقات مرنة بـ Auto Layout.",
                summaryEn = "Understand Frames vs Groups and build responsive cards with Auto Layout.",
                explanationAr = "الإطار Frame في Figma يشبه الحاوية المرنة في البرمجة؛ يمكنك تفعيل Auto Layout عليه (Shift+A) لتحديد الاتجاه (أفقي/عمودي) والمسافة Gap والحشوة Padding تلقائياً.",
                explanationEn = "Frames act like responsive containers. Enabling Auto Layout (Shift+A) automatically manages direction, gap, and padding as content grows.",
                practicalExampleTitleAr = "معمل Auto Layout التفاعلي",
                practicalExampleTitleEn = "Interactive Auto Layout Spec",
                practicalCode = """
direction: row
gap: 12
padding: 16
radius: 16
bg: #1E293B
accent: #A259FF
title: زر تفاعلي في Figma
subtitle: Auto Layout: Hug × Hug
                """.trimIndent(),
                exercisePromptAr = "غيّر direction إلى column وزد gap إلى 20 لمعاينة تغيّر التخطيط.",
                exercisePromptEn = "Change direction to column and increase gap to 20 to preview the layout.",
                exerciseSolutionHintAr = "عدّل السطر الأول إلى direction: column والسطر الثاني إلى gap: 20.",
                exerciseSolutionHintEn = "Set direction: column and gap: 20.",
                starterCode = "direction: row\ngap: 12\npadding: 16\nradius: 14\nbg: #1E293B\naccent: #A259FF\ntitle: بطاقة Figma\nsubtitle: عدّل القيم وشاهد المعاينة",
                sandboxMode = SandboxMode.FIGMA_LAB,
                terminalExample = TerminalLessonExample(
                    commands = listOf("mkdir design-tokens", "echo '{\"gap\":12,\"radius\":16}' > design-tokens/card.json", "cat design-tokens/card.json"),
                    explanationAr = "يصدّر قيم التخطيط من Figma إلى ملف JSON جاهز للمطورين.",
                    explanationEn = "Exports Figma layout tokens into a developer-ready JSON file.",
                    expectedOutput = "{\"gap\":12,\"radius\":16}"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "figma_b1_q1",
                        questionAr = "ما الاختصار السريع لتفعيل Auto Layout في Figma؟",
                        questionEn = "What is the keyboard shortcut for Auto Layout in Figma?",
                        optionsAr = listOf("Ctrl+Z", "Shift+A", "Alt+F4", "Ctrl+G"),
                        optionsEn = listOf("Ctrl+Z", "Shift+A", "Alt+F4", "Ctrl+G"),
                        correctIndex = 1,
                        explanationAr = "الاختصار Shift+A يحوّل الإطار المحدد إلى Auto Layout فوراً.",
                        explanationEn = "Shift+A wraps or converts the selection into an Auto Layout frame."
                    )
                )
            ),
            LessonItem(
                id = "figma_int_1",
                sectionId = SectionId.FIGMA,
                levelId = LevelId.INTERMEDIATE,
                order = 2,
                titleAr = "المكونات (Components) والمتغيرات (Variants)",
                titleEn = "Components, Props & Variants",
                summaryAr = "بناء مكتبة أزرار وحالات (Default, Hover, Disabled) قابلة لإعادة الاستخدام.",
                summaryEn = "Create reusable component libraries with Variants for Primary, Secondary & Disabled states.",
                explanationAr = "المكون الرئيسي Main Component يسمح بتعديل جميع النسخ Instances دفعة واحدة. ومع Variants نجمع كل حالات الزر (أساسي، ثانوي، معطل) في مكون واحد منظم.",
                explanationEn = "Main Components propagate design edits across every Instance. Variants group states like Primary, Outline, and Disabled cleanly.",
                practicalExampleTitleAr = "معاينة مكون الزر",
                practicalExampleTitleEn = "Button Variant Token Preview",
                practicalCode = """
direction: column
gap: 10
padding: 18
radius: 12
bg: #312E81
accent: #38BDF8
title: Primary Button Component
subtitle: Variant=Filled | Size=Large
                """.trimIndent(),
                exercisePromptAr = "غيّر radius إلى 28 ليصبح الزر دائري الحواف (Pill Shape).",
                exercisePromptEn = "Change radius to 28 to turn the component into a Pill button.",
                exerciseSolutionHintAr = "اكتب radius: 28 في المحرر.",
                exerciseSolutionHintEn = "Update radius: 28 in the token editor.",
                starterCode = "direction: column\ngap: 10\npadding: 16\nradius: 12\nbg: #312E81\naccent: #38BDF8\ntitle: Button Variant\nsubtitle: State=Active",
                sandboxMode = SandboxMode.FIGMA_LAB,
                terminalExample = TerminalLessonExample(
                    commands = listOf("ls design-tokens/"),
                    explanationAr = "يعرض ملفات رموز التصميم المحفوظة في المشروع.",
                    explanationEn = "Lists saved design token files in the project.",
                    expectedOutput = "card.json"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "figma_i1_q1",
                        questionAr = "ما ميزة استخدام Components في Figma؟",
                        questionEn = "What is the key benefit of Figma Components?",
                        optionsAr = listOf("تعديل النسخ تلقائياً عند تحديث الأصل", "تحويل الصور إلى فيديو", "ضغط ملفات PDF", "تشغيل PHP"),
                        optionsEn = listOf("Centralized updates across all instances", "Video rendering", "PDF compression", "Running PHP"),
                        correctIndex = 0,
                        explanationAr = "أي تعديل على المكون الرئيسي ينعكس فوراً على جميع النسخ.",
                        explanationEn = "Updating the Main Component propagates changes to all linked Instances."
                    )
                )
            ),
            LessonItem(
                id = "figma_adv_1",
                sectionId = SectionId.FIGMA,
                levelId = LevelId.ADVANCED,
                order = 3,
                titleAr = "أنظمة التصميم (Design Systems) والنماذج الأولية",
                titleEn = "Design Tokens, Variables & Interactive Prototyping",
                summaryAr = "ربط الألوان بـ Figma Variables لدعم الوضع الداكن/الفاتح وتسليم الكود.",
                summaryEn = "Bind semantic color variables for Light/Dark modes and Dev Mode handoff.",
                explanationAr = "في المشاريع الكبيرة نستخدم Variables لربط الرموز الدلالية (مثل surface/primary) بقيم الوضع الفاتح والداكن معاً، ثم نختبر التدفق عبر Prototyping (Smart Animate).",
                explanationEn = "Production Design Systems map semantic Variables (surface/primary) to Light and Dark modes and validate user journeys with Smart Animate prototypes.",
                practicalExampleTitleAr = "بطاقة نظام تصميم داكن",
                practicalExampleTitleEn = "Dark Token System Card",
                practicalCode = """
direction: row
gap: 16
padding: 20
radius: 20
bg: #0F172A
accent: #10B981
title: Design System v2
subtitle: Mode=Dark | Contrast=AAA
                """.trimIndent(),
                exercisePromptAr = "اختبر وضع التصميم الفاتح بتغيير bg إلى #FFFFFF و accent إلى #0284C7.",
                exercisePromptEn = "Preview Light mode tokens by setting bg to #FFFFFF and accent to #0284C7.",
                exerciseSolutionHintAr = "عدّل bg: #FFFFFF و accent: #0284C7.",
                exerciseSolutionHintEn = "Set bg: #FFFFFF and accent: #0284C7.",
                starterCode = "direction: row\ngap: 14\npadding: 18\nradius: 18\nbg: #0F172A\naccent: #10B981\ntitle: Token Studio\nsubtitle: Light & Dark Modes",
                sandboxMode = SandboxMode.FIGMA_LAB,
                terminalExample = TerminalLessonExample(
                    commands = listOf("grep 'accent' design-tokens/theme.tokens"),
                    explanationAr = "يستخرج رمز اللون الأساسي من ملف Design Tokens.",
                    explanationEn = "Extracts the primary accent token from the theme file.",
                    expectedOutput = "accent: #10B981"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "figma_a1_q1",
                        questionAr = "لماذا نستخدم Variables في أنظمة التصميم؟",
                        questionEn = "Why use Figma Variables in a Design System?",
                        optionsAr = listOf("لدعم الوضع الداكن والفاتح واللغات بسهولة", "لتصغير حجم المتصفح", "لحذف الطبقات", "لتعطيل الشبكة"),
                        optionsEn = listOf("To switch modes like Light/Dark & spacing cleanly", "To shrink browser RAM", "To delete layers", "To disable grids"),
                        correctIndex = 0,
                        explanationAr = "Variables تتيح تبديل الثيمات والقياسات تلقائياً عبر الشاشات.",
                        explanationEn = "Variables enable instant mode switching across frames and prototypes."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("figma_proj_beg", SectionId.FIGMA, LevelId.BEGINNER, "مشروع المبتدئ: بطاقة إشعار Auto Layout", "Beginner Capstone: Auto Layout Notification", "صمم بطاقة إشعار متوازنة الحشوة والتباعد.", "Design a balanced Auto Layout notification card.", listOf("gap >= 12", "padding >= 16"), listOf("gap >= 12", "padding >= 16"), "direction: row\ngap: 14\npadding: 18\nradius: 16\nbg: #1E293B\naccent: #A259FF\ntitle: إشعار جديد\nsubtitle: تم حفظ التصميم", SandboxMode.FIGMA_LAB),
            LevelProject("figma_proj_int", SectionId.FIGMA, LevelId.INTERMEDIATE, "مشروع المتوسط: مكون شريط أزرار", "Intermediate Capstone: Action Bar Component", "حدد خصائص مكون شريط إجراءات.", "Specify an action bar component with rounded radius.", listOf("direction: row", "radius >= 16"), listOf("direction: row", "radius >= 16"), "direction: row\ngap: 12\npadding: 16\nradius: 20\nbg: #1E1B4B\naccent: #38BDF8\ntitle: شريط الإجراءات\nsubtitle: Component Instance", SandboxMode.FIGMA_LAB),
            LevelProject("figma_proj_adv", SectionId.FIGMA, LevelId.ADVANCED, "مشروع المتقدم: بطاقة Design Tokens متكاملة", "Advanced Capstone: Design Token Card", "أنشئ مواصفات نظام ألوان متباينة الجاهزية.", "Create high-contrast design token specifications.", listOf("تباين واضح", "تناسق المسافات"), listOf("High contrast", "Consistent spacing"), "direction: column\ngap: 16\npadding: 22\nradius: 22\nbg: #0F172A\naccent: #10B981\ntitle: CodeForge Design System\nsubtitle: Tokens Ready for Dev Mode", SandboxMode.FIGMA_LAB)
        )
    )
}
