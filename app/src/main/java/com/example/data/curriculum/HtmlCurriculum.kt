package com.example.data.curriculum

import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LevelId
import com.example.model.LevelProject
import com.example.model.QuizQuestion
import com.example.model.SandboxMode
import com.example.model.SectionId
import com.example.model.TerminalLessonExample
import com.example.ui.theme.TrackHtmlColor

object HtmlCurriculum {
    val section = CurriculumSection(
        id = SectionId.HTML,
        titleAr = "HTML — هيكلة الويب",
        titleEn = "HTML — Web Structure",
        subtitleAr = "تعلم بناء صفحات الويب الدلالية من الصفر حتى نماذج الوصول الاحترافية",
        subtitleEn = "Master semantic web pages, forms, media, and accessibility from scratch",
        accentColor = TrackHtmlColor,
        iconTag = "</>",
        lessons = listOf(
            LessonItem(
                id = "html_beg_1",
                sectionId = SectionId.HTML,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "أساسيات مستند HTML والعناوين والفقرات",
                titleEn = "HTML Document Anatomy, Headings & Paragraphs",
                summaryAr = "تعرّف على هيكل صفحة HTML الأساسي ووسوم العناوين والفقرات والروابط.",
                summaryEn = "Learn the core HTML5 skeleton, heading hierarchy, paragraphs, and links.",
                explanationAr = "كل صفحة ويب تبدأ بإعلان <!DOCTYPE html> يليه الوسم الجذري <html> الذي يحتوي على <head> للمعلومات التعريفية و<body> للمحتوى المرئي. نستخدم <h1> إلى <h6> للعناوين المتدرجة و<p> للفقرات و<a> للروابط.",
                explanationEn = "Every webpage starts with <!DOCTYPE html>, followed by the root <html> element containing <head> for metadata and <body> for visible content. Use <h1>–<h6> for semantic headings, <p> for paragraphs, and <a> for hyperlinks.",
                practicalExampleTitleAr = "بطاقة تعريف شخصية",
                practicalExampleTitleEn = "Personal Profile Card",
                practicalCode = """
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <title>ملفي الشخصي</title>
</head>
<body style="font-family:sans-serif;padding:16px;background:#0f172a;color:#f8fafc;">
  <h1>مرحباً، أنا مطور ويب</h1>
  <p>أبني صفحات ويب سريعة ومتوافقة مع جميع الأجهزة.</p>
  <a href="#projects" style="color:#38bdf8;">تصفح أعمالي</a>
</body>
</html>
                """.trimIndent(),
                exercisePromptAr = "أضف عنواناً فرعياً <h2> باسم 'مهاراتي' وفقرة تشرح ما تتعلمه اليوم.",
                exercisePromptEn = "Add an <h2> subheading named 'My Skills' and a <p> describing what you are learning today.",
                exerciseSolutionHintAr = "اكتب <h2>مهاراتي</h2> ثم <p>أتقن أساسيات HTML5.</p> قبل وسم </a>.",
                exerciseSolutionHintEn = "Insert <h2>My Skills</h2> followed by <p>Mastering HTML5 fundamentals.</p> inside <body>.",
                starterCode = """
<div style="font-family:sans-serif;padding:16px;">
  <h1>مرحباً بكم في CodeForge</h1>
  <p>عدّل هذا النص وأضف عنواناً فرعياً h2 هنا.</p>
</div>
                """.trimIndent(),
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("mkdir -p web-intro", "echo '<h1>Hello HTML</h1>' > web-intro/index.html", "cat web-intro/index.html"),
                    explanationAr = "ينشئ مجلداً جديداً للمشروع، ثم يكتب وسم عنوان داخل index.html ويعرض محتوى الملف.",
                    explanationEn = "Creates a project folder, writes an HTML heading into index.html, and prints the file contents.",
                    expectedOutput = "<h1>Hello HTML</h1>"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "html_b1_q1",
                        questionAr = "ما الوسم المسؤول عن أكبر عنوان رئيسي في الصفحة؟",
                        questionEn = "Which tag represents the highest-level main heading?",
                        optionsAr = listOf("<head>", "<h1>", "<title>", "<p>"),
                        optionsEn = listOf("<head>", "<h1>", "<title>", "<p>"),
                        correctIndex = 1,
                        explanationAr = "الوسم <h1> يمثل العنوان الرئيسي الأعلى أهمية في الصفحة.",
                        explanationEn = "<h1> defines the primary top-level heading inside the document body."
                    ),
                    QuizQuestion(
                        id = "html_b1_q2",
                        questionAr = "أين يوضع المحتوى المرئي للمستخدم في صفحة HTML؟",
                        questionEn = "Where should visible page content be placed?",
                        optionsAr = listOf("داخل <head>", "داخل <meta>", "داخل <body>", "قبل <!DOCTYPE>"),
                        optionsEn = listOf("Inside <head>", "Inside <meta>", "Inside <body>", "Before <!DOCTYPE>"),
                        correctIndex = 2,
                        explanationAr = "كل العناصر المرئية توضع داخل وسم <body>.",
                        explanationEn = "All rendered elements belong inside the <body> tag."
                    )
                )
            ),
            LessonItem(
                id = "html_beg_2",
                sectionId = SectionId.HTML,
                levelId = LevelId.BEGINNER,
                order = 2,
                titleAr = "القوائم والصور والجداول المنظمة",
                titleEn = "Lists, Images & Structured Tables",
                summaryAr = "تنظيم البيانات في قوائم مرتبة وغير مرتبة وعرض الصور والجداول.",
                summaryEn = "Organize content using ordered/unordered lists, accessible images, and tables.",
                explanationAr = "نستخدم <ul> للقوائم النقطية و<ol> للقوائم المرقمة، وكل عنصر بداخلها يوضع داخل <li>. وللصور نستخدم <img alt='...'> مع نص بديل إلزامي للوصول، وللجداول <table> مع <thead> و<tbody> و<tr> و<th> و<td>.",
                explanationEn = "Use <ul> for bulleted lists and <ol> for numbered lists with <li> items. Always provide descriptive alt attributes on <img> for accessibility, and structure tabular data with <table>, <thead>, <tbody>, <tr>, <th>, and <td>.",
                practicalExampleTitleAr = "جدول خطة التعلم",
                practicalExampleTitleEn = "Learning Roadmap Table",
                practicalCode = """
<div style="font-family:sans-serif;padding:12px;">
  <h3>مسار التعلم</h3>
  <ul>
    <li>الوسوم الدلالية</li>
    <li>القوائم والجداول</li>
  </ul>
  <table border="1" cellpadding="6" style="border-collapse:collapse;width:100%;">
    <tr><th>الأسبوع</th><th>الموضوع</th></tr>
    <tr><td>1</td><td>أساسيات HTML</td></tr>
  </table>
</div>
                """.trimIndent(),
                exercisePromptAr = "أضف صفاً جديداً للجدول للأسبوع 2 بعنوان 'التنسيق بـ CSS'.",
                exercisePromptEn = "Add a new table row for Week 2 titled 'Styling with CSS'.",
                exerciseSolutionHintAr = "أضف <tr><td>2</td><td>التنسيق بـ CSS</td></tr> قبل </table>.",
                exerciseSolutionHintEn = "Append <tr><td>2</td><td>Styling with CSS</td></tr> before </table>.",
                starterCode = """
<div style="font-family:sans-serif;padding:12px;">
  <h3>مهام اليوم</h3>
  <ol>
    <li>قراءة الدرس</li>
    <li>تجربة الكود</li>
  </ol>
</div>
                """.trimIndent(),
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("touch index.html", "ls -l index.html"),
                    explanationAr = "ينشئ ملف HTML فارغاً ويعرض صلاحياته وحجمه.",
                    explanationEn = "Creates an empty HTML file and inspects its permissions and size.",
                    expectedOutput = "-rw-r--r-- 1 user user 0 index.html"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "html_b2_q1",
                        questionAr = "لماذا نضيف السمة alt داخل وسم <img>؟",
                        questionEn = "Why is the alt attribute important on <img>?",
                        optionsAr = listOf("لتسريع السيرفر", "لقارئات الشاشة وعند تعذر تحميل الصورة", "لتغيير لون الخلفية", "لتشفير الصورة"),
                        optionsEn = listOf("To speed up servers", "For screen readers & fallback text", "To style borders", "To encrypt images"),
                        correctIndex = 1,
                        explanationAr = "السمة alt ضرورية لإمكانية الوصول (TalkBack) وتظهر إذا تعذر تحميل الصورة.",
                        explanationEn = "alt provides accessible descriptions for screen readers and displays when an image fails to load."
                    )
                )
            ),
            LessonItem(
                id = "html_int_1",
                sectionId = SectionId.HTML,
                levelId = LevelId.INTERMEDIATE,
                order = 3,
                titleAr = "HTML الدلالي (Semantic HTML) والوسوم الحديثة",
                titleEn = "Semantic HTML5 Landmarks",
                summaryAr = "استخدام header, nav, main, article, section, footer لتحسين SEO والوصول.",
                summaryEn = "Use header, nav, main, article, section, and footer for SEO and screen readers.",
                explanationAr = "الاعتماد على <div> فقط يجعل بنية الصفحة مبهمة لمحركات البحث وقارئات الشاشة. HTML5 يوفر وسوماً دلالية واضحة مثل <header> للترويسة و<nav> للقائمة و<main> للمحتوى الرئيسي و<article> للمقالات و<footer> للتذييل.",
                explanationEn = "Relying solely on <div> hides document meaning from search engines and assistive tech. Semantic landmarks like <header>, <nav>, <main>, <article>, and <footer> give clear structure.",
                practicalExampleTitleAr = "هيكل مدونة تقنية",
                practicalExampleTitleEn = "Tech Blog Layout",
                practicalCode = """
<div style="font-family:sans-serif;padding:12px;">
  <header style="border-bottom:1px solid #334155;padding-bottom:8px;">
    <strong>مدونة المطورين</strong>
    <nav><a href="#home">الرئيسية</a> | <a href="#articles">المقالات</a></nav>
  </header>
  <main style="margin:12px 0;">
    <article>
      <h2>لماذا الوسوم الدلالية مهمة؟</h2>
      <p>ترفع ترتيب البحث وتساعد ذوي الإعاقة البصرية.</p>
    </article>
  </main>
  <footer style="font-size:12px;opacity:0.7;">© 2026 CodeForge</footer>
</div>
                """.trimIndent(),
                exercisePromptAr = "أضف وسماً دلالياً <aside> يحتوي على نصيحة جانبية للقارئ.",
                exercisePromptEn = "Add an <aside> element inside <main> with a quick reader tip.",
                exerciseSolutionHintAr = "ضع <aside>نصيحة: استخدم وسم main مرة واحدة فقط في الصفحة.</aside>.",
                exerciseSolutionHintEn = "Add <aside>Tip: Use only one main landmark per page.</aside>.",
                starterCode = """
<main style="font-family:sans-serif;padding:12px;">
  <article>
    <h2>مقال تجريبي</h2>
    <p>حوّل هذا التخطيط باستخدام section و footer.</p>
  </article>
</main>
                """.trimIndent(),
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("grep -n '<main>' index.html"),
                    explanationAr = "يبحث داخل الملف عن السطر الذي يحتوي على وسم <main> مع إظهار رقم السطر.",
                    explanationEn = "Searches index.html for the <main> tag and prints matching line numbers.",
                    expectedOutput = "4:<main>"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "html_i1_q1",
                        questionAr = "أي وسم مخصص لروابط التنقل الرئيسية؟",
                        questionEn = "Which semantic tag wraps primary navigation links?",
                        optionsAr = listOf("<section>", "<nav>", "<aside>", "<figure>"),
                        optionsEn = listOf("<section>", "<nav>", "<aside>", "<figure>"),
                        correctIndex = 1,
                        explanationAr = "<nav> مخصص لقوائم الروابط التنقلية.",
                        explanationEn = "<nav> explicitly identifies navigation link blocks."
                    )
                )
            ),
            LessonItem(
                id = "html_int_2",
                sectionId = SectionId.HTML,
                levelId = LevelId.INTERMEDIATE,
                order = 4,
                titleAr = "النماذج (Forms) والتحقق المدمج من الإدخال",
                titleEn = "Interactive Forms & Native Validation",
                summaryAr = "بناء نماذج تسجيل واستبيانات مع label وinput وrequired وpattern.",
                summaryEn = "Build accessible forms with labels, input types, required, and pattern.",
                explanationAr = "النماذج تجمع بيانات المستخدم عبر <form> و<label for='...'> المرتبط بـ id الحقل. توفر HTML5 تحققاً فورياً مثل type='email' وrequired وminlength وpattern دون كتابة سطر JavaScript واحد.",
                explanationEn = "Forms collect user input via <form> and paired <label for='...'> elements. HTML5 attributes like type='email', required, minlength, and pattern validate data natively.",
                practicalExampleTitleAr = "نموذج تسجيل دورة",
                practicalExampleTitleEn = "Course Enrollment Form",
                practicalCode = """
<form style="font-family:sans-serif;padding:12px;display:flex;flex-direction:column;gap:8px;" onsubmit="event.preventDefault();alert('تم الإرسال!');">
  <label for="name">الاسم الكامل:</label>
  <input id="name" type="text" required minlength="3" placeholder="أحمد علي" style="padding:8px;"/>
  <label for="mail">البريد الإلكتروني:</label>
  <input id="mail" type="email" required placeholder="dev@example.com" style="padding:8px;"/>
  <button type="submit" style="padding:10px;background:#0284c7;color:#fff;border:none;border-radius:6px;">سجّل مجاناً</button>
</form>
                """.trimIndent(),
                exercisePromptAr = "أضف قائمة منسدلة <select> لاختيار المسار (HTML أو CSS أو JS).",
                exercisePromptEn = "Add a <select> dropdown to choose a learning track (HTML, CSS, JS).",
                exerciseSolutionHintAr = "استخدم <select><option>HTML</option><option>CSS</option></select>.",
                exerciseSolutionHintEn = "Insert <select><option>HTML</option><option>CSS</option></select>.",
                starterCode = """
<form style="font-family:sans-serif;padding:12px;">
  <label for="user">اسم المستخدم:</label><br/>
  <input id="user" type="text" required /><br/><br/>
  <button type="submit">إرسال</button>
</form>
                """.trimIndent(),
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("grep -E 'input|select' form.html"),
                    explanationAr = "يستخرج جميع حقول الإدخال والقوائم من ملف النموذج باستخدام تعبير نمطي.",
                    explanationEn = "Extracts all input and select elements using extended regex grep.",
                    expectedOutput = "<input id=\"name\" type=\"text\" required />"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "html_i2_q1",
                        questionAr = "كيف نربط وسم <label> بحقل <input> لسهولة الوصول؟",
                        questionEn = "How do you associate a <label> with an <input>?",
                        optionsAr = listOf("عبر السمة name", "مطابقة for مع id الحقل", "وضع title", "عبر class"),
                        optionsEn = listOf("Using name", "Matching for with input id", "Using title", "Using class"),
                        correctIndex = 1,
                        explanationAr = "السمة for في <label> يجب أن تطابق id في <input>.",
                        explanationEn = "The label's `for` attribute must match the input's `id`."
                    )
                )
            ),
            LessonItem(
                id = "html_adv_1",
                sectionId = SectionId.HTML,
                levelId = LevelId.ADVANCED,
                order = 5,
                titleAr = "إمكانية الوصول (ARIA) وSEO المتقدم والـ Canvas",
                titleEn = "ARIA Accessibility, Meta SEO & Canvas",
                summaryAr = "تطبيق معايير WCAG وسمات ARIA والبيانات الوصفية ووسم Canvas.",
                summaryEn = "Apply WCAG accessibility, ARIA attributes, OpenGraph meta tags, and HTML5 Canvas.",
                explanationAr = "المواقع الاحترافية تدعم قارئات الشاشة عبر aria-label وaria-live وrole، وتضيف وسوم OpenGraph للمشاركة، وتستفيد من <canvas> و<svg> للرسوم التفاعلية.",
                explanationEn = "Production apps leverage aria-label, aria-live, and semantic roles for assistive tech, OpenGraph meta tags for rich link previews, and <canvas>/<svg> for crisp interactive graphics.",
                practicalExampleTitleAr = "بطاقة تفاعلية متوافقة مع ARIA",
                practicalExampleTitleEn = "ARIA-Accessible Status Widget",
                practicalCode = """
<div style="font-family:sans-serif;padding:12px;">
  <button aria-label="تحديث الحالة" onclick="document.getElementById('status').textContent='تم الحفظ بنجاح ✓';" style="padding:8px 14px;">حفظ</button>
  <p id="status" role="status" aria-live="polite" style="color:#10b981;font-weight:bold;">جاهز</p>
  <svg width="140" height="40"><rect width="140" height="40" rx="8" fill="#0ea5e9"/><text x="20" y="25" fill="#fff">SVG Badge</text></svg>
</div>
                """.trimIndent(),
                exercisePromptAr = "أضف زراً ثانياً بسمة aria-label يغيّر نص #status إلى 'تم المسح'.",
                exercisePromptEn = "Add a second button with aria-label that updates #status to 'Cleared'.",
                exerciseSolutionHintAr = "استخدم onclick=\"document.getElementById('status').textContent='تم المسح';\".",
                exerciseSolutionHintEn = "Set onclick=\"document.getElementById('status').textContent='Cleared';\".",
                starterCode = """
<div style="font-family:sans-serif;padding:12px;">
  <div role="alert" aria-live="assertive" id="msg">انقر على الزر لتجربة ARIA</div>
  <button aria-label="إعلان تنبيه" onclick="document.getElementById('msg').textContent='إشعار فوري!';">تنبيه</button>
</div>
                """.trimIndent(),
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("find . -name '*.html' | xargs wc -l"),
                    explanationAr = "يبحث عن كل ملفات HTML في المشروع ويحسب عدد الأسطر في كل ملف.",
                    explanationEn = "Finds all HTML files recursively and counts lines in each file.",
                    expectedOutput = "  42 ./index.html\n  42 total"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "html_a1_q1",
                        questionAr = "ما فائدة aria-live='polite'؟",
                        questionEn = "What does aria-live='polite' do?",
                        optionsAr = listOf("يحسّن ألوان CSS", "يُعلم قارئ الشاشة بالتغييرات دون مقاطعة المستخدم", "يعطل JavaScript", "يضغط الصور"),
                        optionsEn = listOf("Improves CSS colors", "Announces dynamic text updates politely to screen readers", "Disables JS", "Compresses images"),
                        correctIndex = 1,
                        explanationAr = "يعلن التحديثات الديناميكية في الصفحة لقارئات الشاشة عندما يتوقف القارئ.",
                        explanationEn = "It announces dynamic DOM updates cleanly when the screen reader finishes speaking."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject(
                id = "html_proj_beg",
                sectionId = SectionId.HTML,
                levelId = LevelId.BEGINNER,
                titleAr = "مشروع المبتدئ: صفحة سيرة ذاتية كاملة",
                titleEn = "Beginner Capstone: Personal CV Page",
                briefAr = "صمم صفحة سيرة ذاتية بـ HTML تحتوي على عنوان رئيسي، نبذة، قائمة مهارات، وجدول خبرات.",
                briefEn = "Build a complete CV page using headings, bio paragraph, skills list, and experience table.",
                requirementsAr = listOf("عنوان h1 باسمك", "قائمة مهارات ul", "جدول خبرات من صفين على الأقل"),
                requirementsEn = listOf("h1 heading with your name", "ul skills list", "Experience table with >= 2 rows"),
                starterCode = "<div style='font-family:sans-serif;padding:16px;'>\n  <h1>اسمك هنا</h1>\n  <p>مطور طموح</p>\n</div>",
                sandboxMode = SandboxMode.WEB_PREVIEW
            ),
            LevelProject(
                id = "html_proj_int",
                sectionId = SectionId.HTML,
                levelId = LevelId.INTERMEDIATE,
                titleAr = "مشروع المتوسط: بوابة تسجيل مؤتمر تقني",
                titleEn = "Intermediate Capstone: Tech Event Portal",
                briefAr = "ابْنِ صفحة هبوط دلالية (header, main, footer) تتضمن نموذج تسجيل متكاملاً مع التحقق.",
                briefEn = "Build a semantic landing page with header, main, footer, and a validated registration form.",
                requirementsAr = listOf("استخدام header وmain وfooter", "نموذج يحتوي على اسم وبريد وزر إرسال", "ربط label بـ input"),
                requirementsEn = listOf("Use header, main, footer", "Form with name, email, submit", "Paired label and input"),
                starterCode = "<header><h2>مؤتمر البرمجة</h2></header>\n<main><form><label for='e'>Email</label><input id='e' type='email' required/><button>Join</button></form></main>",
                sandboxMode = SandboxMode.WEB_PREVIEW
            ),
            LevelProject(
                id = "html_proj_adv",
                sectionId = SectionId.HTML,
                levelId = LevelId.ADVANCED,
                titleAr = "مشروع المتقدم: لوحة إعلانات متوافقة مع ARIA وSVG",
                titleEn = "Advanced Capstone: Accessible ARIA + SVG Dashboard",
                briefAr = "أنشئ لوحة حالة تفاعلية تدعم قارئات الشاشة بوسوم ARIA ورسوم SVG حية.",
                briefEn = "Create an accessible live status widget using ARIA live regions and inline SVG graphics.",
                requirementsAr = listOf("منطقة aria-live", "أزرار بسمة aria-label", "رسم SVG مدمج"),
                requirementsEn = listOf("aria-live status region", "aria-label buttons", "Inline SVG graphic"),
                starterCode = "<div style='padding:12px;'>\n  <div id='out' aria-live='polite'>الحالة: متصل</div>\n  <button aria-label='تحديث' onclick=\"document.getElementById('out').textContent='تم التحديث';\">تحديث</button>\n</div>",
                sandboxMode = SandboxMode.WEB_PREVIEW
            )
        )
    )
}
