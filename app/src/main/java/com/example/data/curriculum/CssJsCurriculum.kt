package com.example.data.curriculum

import com.example.model.CurriculumSection
import com.example.model.LessonItem
import com.example.model.LevelId
import com.example.model.LevelProject
import com.example.model.QuizQuestion
import com.example.model.SandboxMode
import com.example.model.SectionId
import com.example.model.TerminalLessonExample
import com.example.ui.theme.TrackCssColor
import com.example.ui.theme.TrackJsColor

object CssJsCurriculum {
    val cssSection = CurriculumSection(
        id = SectionId.CSS,
        titleAr = "CSS — التنسيق والتصميم",
        titleEn = "CSS — Styling & Layout",
        subtitleAr = "من الألوان والصندوق المرن إلى Flexbox وGrid والحركات المتقدمة",
        subtitleEn = "From Box Model and colors to Flexbox, Grid, and responsive animations",
        accentColor = TrackCssColor,
        iconTag = "{ }",
        lessons = listOf(
            LessonItem(
                id = "css_beg_1",
                sectionId = SectionId.CSS,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "نموذج الصندوق (Box Model) والألوان",
                titleEn = "The CSS Box Model & Colors",
                summaryAr = "فهم margin وpadding وborder وbox-sizing وتنسيق البطاقات.",
                summaryEn = "Master margin, padding, border, box-sizing, and card styling.",
                explanationAr = "كل عنصر في الصفحة عبارة عن صندوق يتكون من المحتوى ثم الحشوة الداخلية padding ثم الإطار border ثم الهامش الخارجي margin. استخدام box-sizing: border-box يجعل حساب الأبعاد دقيقاً وسهلاً.",
                explanationEn = "Every element is a box composed of content, padding, border, and margin. Setting box-sizing: border-box keeps width and height calculations predictable.",
                practicalExampleTitleAr = "بطاقة أنيقة بحدود دائرية",
                practicalExampleTitleEn = "Styled Rounded Card",
                practicalCode = """
<style>
  .card { box-sizing: border-box; background: #1e293b; color: #f8fafc; padding: 20px; border: 2px solid #38bdf8; border-radius: 14px; margin: 12px; font-family: sans-serif; }
</style>
<div class="card">
  <h3>بطاقة CSS</h3>
  <p>جرّب تعديل padding و border-radius.</p>
</div>
                """.trimIndent(),
                exercisePromptAr = "غيّر لون الإطار إلى #10b981 واجعل الحشوة الداخلية 28px.",
                exercisePromptEn = "Change the border color to #10b981 and increase padding to 28px.",
                exerciseSolutionHintAr = "عدّل border: 2px solid #10b981; و padding: 28px;.",
                exerciseSolutionHintEn = "Update border: 2px solid #10b981; and padding: 28px;.",
                starterCode = "<style>.box{padding:16px;border:2px solid #38bdf8;border-radius:10px;font-family:sans-serif;}</style>\n<div class='box'>صندوق تجريبي</div>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("mkdir styles", "echo 'body { margin: 0; }' > styles/main.css", "cat styles/main.css"),
                    explanationAr = "ينشئ مجلد الأنماط ويكتب قاعدة CSS الأولى في main.css.",
                    explanationEn = "Creates a styles directory and writes the initial CSS rule.",
                    expectedOutput = "body { margin: 0; }"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "css_b1_q1",
                        questionAr = "أي خاصية تضيف مسافة داخلية بين النص وحدود العنصر؟",
                        questionEn = "Which property adds space inside the element's border?",
                        optionsAr = listOf("margin", "padding", "gap", "z-index"),
                        optionsEn = listOf("margin", "padding", "gap", "z-index"),
                        correctIndex = 1,
                        explanationAr = "padding يضيف مسافة داخلية، بينما margin يضيف مسافة خارجية.",
                        explanationEn = "padding controls inner spacing inside the border; margin controls outer spacing."
                    )
                )
            ),
            LessonItem(
                id = "css_int_1",
                sectionId = SectionId.CSS,
                levelId = LevelId.INTERMEDIATE,
                order = 2,
                titleAr = "تخطيط Flexbox و CSS Grid المتجاوب",
                titleEn = "Responsive Flexbox & CSS Grid",
                summaryAr = "محاذاة العناصر بمرونة وبناء شبكات متجاوبة مع كل الشاشات.",
                summaryEn = "Align UI components with Flexbox and build fluid responsive CSS Grids.",
                explanationAr = "Flexbox مثالي لترتيب العناصر في صف أو عمود (display: flex; justify-content; align-items)، بينما CSS Grid مثالي للشبكات ثنائية الأبعاد مع repeat(auto-fit, minmax(120px, 1fr)).",
                explanationEn = "Flexbox excels at 1D row/column alignment, while CSS Grid powers 2D responsive layouts with repeat(auto-fit, minmax(120px, 1fr)).",
                practicalExampleTitleAr = "شبكة بطاقات متجاوبة",
                practicalExampleTitleEn = "Responsive Grid Cards",
                practicalCode = """
<style>
  .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(110px, 1fr)); gap: 10px; font-family: sans-serif; }
  .item { background: #0ea5e9; color: #fff; padding: 16px; border-radius: 10px; text-align: center; font-weight: bold; }
</style>
<div class="grid">
  <div class="item">HTML</div>
  <div class="item">CSS</div>
  <div class="item">JS</div>
</div>
                """.trimIndent(),
                exercisePromptAr = "أضف بطاقة رابعة باسم PHP واجعل المسافة gap: 16px.",
                exercisePromptEn = "Add a fourth PHP card and change gap to 16px.",
                exerciseSolutionHintAr = "أضف <div class='item'>PHP</div> وعدّل gap: 16px;.",
                exerciseSolutionHintEn = "Add <div class='item'>PHP</div> and set gap: 16px;.",
                starterCode = "<style>.row{display:flex;gap:12px;justify-content:space-between;}</style>\n<div class='row'><div>A</div><div>B</div><div>C</div></div>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("grep -c 'display:' styles/main.css"),
                    explanationAr = "يعد عدد المرات التي استُخدمت فيها خاصية display في ملف الأنماط.",
                    explanationEn = "Counts occurrences of the display property in main.css.",
                    expectedOutput = "2"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "css_i1_q1",
                        questionAr = "أي خاصية تتحكم في المسافة بين عناصر Grid أو Flex؟",
                        questionEn = "Which property sets spacing between Flex or Grid items?",
                        optionsAr = listOf("padding", "gap", "float", "position"),
                        optionsEn = listOf("padding", "gap", "float", "position"),
                        correctIndex = 1,
                        explanationAr = "الخاصية gap تحدد الفجوات بين الصفوف والأعمدة مباشرة.",
                        explanationEn = "The gap property cleanly defines gutters between rows and columns."
                    )
                )
            ),
            LessonItem(
                id = "css_adv_1",
                sectionId = SectionId.CSS,
                levelId = LevelId.ADVANCED,
                order = 3,
                titleAr = "المتغيرات (Custom Properties) والحركات (@keyframes)",
                titleEn = "CSS Variables, Transitions & Keyframes",
                summaryAr = "إنشاء ثيمات ديناميكية بمتغيرات CSS وتحريك العناصر بسلاسة.",
                summaryEn = "Build dynamic themes with CSS variables and smooth keyframe animations.",
                explanationAr = "تتيح متغيرات CSS مثل --accent: #00e5ff توحيد الألوان وتبديل الوضع الداكن بسهولة. كما توفر transition و@keyframes حركات سلسة بسرعة 60fps.",
                explanationEn = "CSS custom properties (--accent) centralize design tokens for effortless dark/light theming, while transition and @keyframes enable GPU-friendly animations.",
                practicalExampleTitleAr = "زر متوهج متحرك",
                practicalExampleTitleEn = "Animated Glowing Button",
                practicalCode = """
<style>
  :root { --accent: #10b981; }
  @keyframes pulse { 0%,100% { transform: scale(1); } 50% { transform: scale(1.05); } }
  .btn { background: var(--accent); color: #052e16; border: none; padding: 12px 22px; border-radius: 999px; font-weight: bold; animation: pulse 2s infinite; }
</style>
<button class="btn">ابدأ الآن ⚡</button>
                """.trimIndent(),
                exercisePromptAr = "غيّر قيمة --accent إلى #00e5ff وأبطئ الحركة إلى 3s.",
                exercisePromptEn = "Update --accent to #00e5ff and slow the animation duration to 3s.",
                exerciseSolutionHintAr = "عدّل --accent: #00e5ff; و animation: pulse 3s infinite;.",
                exerciseSolutionHintEn = "Set --accent: #00e5ff; and animation: pulse 3s infinite;.",
                starterCode = "<style>:root{--bg:#6366f1;} .pill{background:var(--bg);color:#fff;padding:10px 18px;border-radius:20px;display:inline-block;}</style>\n<div class='pill'>CSS Tokens</div>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("grep -- '--' styles/main.css"),
                    explanationAr = "يعرض جميع متغيرات CSS المعرّفة التي تبدأ بشرطتين --.",
                    explanationEn = "Lists all CSS custom properties starting with --.",
                    expectedOutput = "--accent: #10b981;"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "css_a1_q1",
                        questionAr = "كيف نستدعي متغير CSS اسمه --primary؟",
                        questionEn = "How do you reference a CSS variable named --primary?",
                        optionsAr = listOf("get(--primary)", "var(--primary)", "\$primary", "@primary"),
                        optionsEn = listOf("get(--primary)", "var(--primary)", "\$primary", "@primary"),
                        correctIndex = 1,
                        explanationAr = "نستخدم الدالة var(--primary) لقراءة قيمة المتغير.",
                        explanationEn = "Use the var(--primary) function to read a CSS custom property."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("css_proj_beg", SectionId.CSS, LevelId.BEGINNER, "مشروع المبتدئ: بطاقة منتج عصرية", "Beginner Capstone: Modern Product Card", "صمم بطاقة منتج مع حشوة وحدود وظل.", "Style a product card with padding, border-radius, and clean typography.", listOf("padding وmargin متناسقة", "حدود دائرية"), listOf("Balanced padding & margin", "Rounded corners"), "<style>.p{padding:20px;border:1px solid #38bdf8;border-radius:16px;font-family:sans-serif;}</style><div class='p'><h3>دورة البرمجة</h3><p>مجاناً</p></div>", SandboxMode.WEB_PREVIEW),
            LevelProject("css_proj_int", SectionId.CSS, LevelId.INTERMEDIATE, "مشروع المتوسط: شبكة معارض متجاوبة", "Intermediate Capstone: Responsive Portfolio Grid", "ابنِ شبكة بطاقات تتكيف تلقائياً مع عرض الشاشة.", "Build an auto-fit CSS Grid layout for portfolio items.", listOf("display: grid", "استخدام gap"), listOf("display: grid", "Use gap"), "<style>.g{display:grid;grid-template-columns:repeat(auto-fit,minmax(100px,1fr));gap:12px;}.c{background:#1e293b;color:#fff;padding:16px;border-radius:12px;}</style><div class='g'><div class='c'>1</div><div class='c'>2</div><div class='c'>3</div></div>", SandboxMode.WEB_PREVIEW),
            LevelProject("css_proj_adv", SectionId.CSS, LevelId.ADVANCED, "مشروع المتقدم: نظام ألوان متحرك بـ Keyframes", "Advanced Capstone: Animated Design Token Banner", "صمم شارة ترحيب بمتغيرات CSS وحركة @keyframes.", "Build a hero badge powered by CSS variables and keyframe animation.", listOf("استخدام :root", "@keyframes"), listOf("Use :root variables", "@keyframes animation"), "<style>:root{--c:#00e5ff;}@keyframes f{0%,100%{opacity:1;}50%{opacity:.5;}}.b{background:var(--c);padding:14px;border-radius:12px;animation:f 2s infinite;}</style><div class='b'>CodeForge</div>", SandboxMode.WEB_PREVIEW)
        )
    )

    val jsSection = CurriculumSection(
        id = SectionId.JAVASCRIPT,
        titleAr = "JavaScript — منطق التفاعل",
        titleEn = "JavaScript — Interactive Logic",
        subtitleAr = "المتغيرات والدوال ومعالجة DOM والبرمجة غير المتزامنة Async/Await",
        subtitleEn = "Variables, functions, DOM manipulation, events, and Async/Await",
        accentColor = TrackJsColor,
        iconTag = "JS",
        lessons = listOf(
            LessonItem(
                id = "js_beg_1",
                sectionId = SectionId.JAVASCRIPT,
                levelId = LevelId.BEGINNER,
                order = 1,
                titleAr = "المتغيرات (let / const) والدوال والشروط",
                titleEn = "Variables (let/const), Functions & Conditionals",
                summaryAr = "تخزين البيانات وكتابة الدوال السهمية واتخاذ القرارات بـ if/else.",
                summaryEn = "Store values with let/const, write arrow functions, and branch with if/else.",
                explanationAr = "استخدم const للقيم الثابتة وlet للقيم المتغيرة. الدوال السهمية (const greet = name => ...) تختصر الكود وتجعله أوضح.",
                explanationEn = "Prefer const for values that aren't reassigned and let for mutable state. Arrow functions provide concise syntax for reusable logic.",
                practicalExampleTitleAr = "حاسبة نقاط الخبرة",
                practicalExampleTitleEn = "XP Score Calculator",
                practicalCode = """
<div id="out" style="font-family:sans-serif;padding:12px;"></div>
<script>
  const calcXp = (lessons, bonus) => lessons * 50 + bonus;
  const total = calcXp(4, 25);
  document.getElementById('out').innerHTML = `<h3>مجموع نقاطك: ${'$'}{total} XP</h3>`;
</script>
                """.trimIndent(),
                exercisePromptAr = "غيّر عدد الدروس إلى 7 وأضف شرطاً يطبع 'ممتاز!' إذا تجاوز المجموع 300.",
                exercisePromptEn = "Change lessons to 7 and display 'Awesome!' when total exceeds 300.",
                exerciseSolutionHintAr = "أضف if (total > 300) { ... }.",
                exerciseSolutionHintEn = "Add an if (total > 300) check.",
                starterCode = "<div id='res' style='font-family:sans-serif;padding:12px;'></div>\n<script>\nconst name = 'مطور';\ndocument.getElementById('res').textContent = 'مرحباً ' + name;\n</script>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("node -e \"console.log(4 * 50 + 25)\""),
                    explanationAr = "ينفذ تعبير JavaScript مباشرة عبر محرك Node.js من الطرفية.",
                    explanationEn = "Evaluates a JavaScript expression directly in the terminal via Node.js.",
                    expectedOutput = "225"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "js_b1_q1",
                        questionAr = "متى نستخدم const بدلاً من let؟",
                        questionEn = "When should you choose const over let?",
                        optionsAr = listOf("عندما لا يُعاد تعيين المتغير", "للأرقام فقط", "داخل الحلقات فقط", "لا فرق بينهما"),
                        optionsEn = listOf("When the variable won't be reassigned", "For numbers only", "Only in loops", "No difference"),
                        correctIndex = 0,
                        explanationAr = "const يمنع إعادة إسناد المتغير مما يقلل الأخطاء.",
                        explanationEn = "const prevents accidental reassignment and communicates intent clearly."
                    )
                )
            ),
            LessonItem(
                id = "js_int_1",
                sectionId = SectionId.JAVASCRIPT,
                levelId = LevelId.INTERMEDIATE,
                order = 2,
                titleAr = "التفاعل مع DOM والمصفوفات (map / filter)",
                titleEn = "DOM Events & Array Methods (map/filter)",
                summaryAr = "تحديث عناصر الصفحة لحظياً ومعالجة قوائم البيانات بـ map وfilter.",
                summaryEn = "Handle click events, update the DOM dynamically, and transform arrays with map/filter.",
                explanationAr = "الدالة map تحول كل عنصر في المصفوفة إلى شكل جديد، بينما filter تحتفظ بالعناصر المطابقة للشرط فقط. بدمجهما مع addEventListener تبني واجهات تفاعلية.",
                explanationEn = "Array.map transforms items cleanly while Array.filter selects matching elements. Combine them with addEventListener to build reactive UI.",
                practicalExampleTitleAr = "تصفية المهام التفاعلية",
                practicalExampleTitleEn = "Interactive Task Filter",
                practicalCode = """
<div style="font-family:sans-serif;padding:12px;">
  <button id="btn">اعرض المهام المنجزة</button>
  <ul id="list"></ul>
</div>
<script>
  const tasks = [{t:'HTML',done:true},{t:'CSS',done:true},{t:'JS',done:false}];
  document.getElementById('btn').addEventListener('click', () => {
    const done = tasks.filter(x => x.done).map(x => `<li>✓ ${'$'}{x.t}</li>`).join('');
    document.getElementById('list').innerHTML = done;
  });
</script>
                """.trimIndent(),
                exercisePromptAr = "أضف مهمة رابعة منجزة باسم 'Terminal' واضغط الزر للتجربة.",
                exercisePromptEn = "Add a fourth completed task 'Terminal' and click the button.",
                exerciseSolutionHintAr = "أضف {t:'Terminal',done:true} إلى مصفوفة tasks.",
                exerciseSolutionHintEn = "Push {t:'Terminal',done:true} into the tasks array.",
                starterCode = "<button id='c'>اضغط +1</button> <span id='n'>0</span>\n<script>\nlet count = 0;\ndocument.getElementById('c').onclick = () => { count++; document.getElementById('n').textContent = count; };\n</script>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("node -e \"console.log([1,2,3,4].filter(n => n%2===0))\""),
                    explanationAr = "يصفّي الأعداد الزوجية من المصفوفة ويطبعها.",
                    explanationEn = "Filters even numbers from an array and prints them.",
                    expectedOutput = "[ 2, 4 ]"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "js_i1_q1",
                        questionAr = "ما ناتج [1, 2, 3].map(x => x * 2)؟",
                        questionEn = "What does [1, 2, 3].map(x => x * 2) return?",
                        optionsAr = listOf("[1, 2, 3]", "[2, 4, 6]", "6", "[2]"),
                        optionsEn = listOf("[1, 2, 3]", "[2, 4, 6]", "6", "[2]"),
                        correctIndex = 1,
                        explanationAr = "map تُرجع مصفوفة جديدة بعد تطبيق الدالة على كل عنصر.",
                        explanationEn = "map returns a new array containing each transformed element."
                    )
                )
            ),
            LessonItem(
                id = "js_adv_1",
                sectionId = SectionId.JAVASCRIPT,
                levelId = LevelId.ADVANCED,
                order = 3,
                titleAr = "البرمجة غير المتزامنة (Promises & Async/Await)",
                titleEn = "Async/Await, Promises & Error Handling",
                summaryAr = "إدارة العمليات غير المتزامنة بـ async/await وtry/catch بأمان.",
                summaryEn = "Handle asynchronous flows cleanly with Promises, async/await, and try/catch.",
                explanationAr = "العمليات الشبكية تستغرق وقتاً، لذا نستخدم async/await مع try/catch لتجنب تجميد الواجهة ومعالجة الأخطاء بوضوح.",
                explanationEn = "Network and I/O calls are asynchronous. Using async/await wrapped in try/catch keeps UI responsive and errors safely caught.",
                practicalExampleTitleAr = "محاكاة جلب بيانات بـ Async/Await",
                practicalExampleTitleEn = "Simulated Async Data Fetch",
                practicalCode = """
<div id="status" style="font-family:sans-serif;padding:12px;">جارٍ الانتظار...</div>
<script>
  const fakeFetch = () => new Promise(res => setTimeout(() => res({user:'أحمد', xp:420}), 600));
  (async () => {
    try {
      const data = await fakeFetch();
      document.getElementById('status').textContent = `تم الجلب: ${'$'}{data.user} (${'$'}{data.xp} XP)`;
    } catch (err) {
      document.getElementById('status').textContent = 'خطأ: ' + err.message;
    }
  })();
</script>
                """.trimIndent(),
                exercisePromptAr = "عدّل مدة الانتظار إلى 200ms وأضف حقل level:'Advanced'.",
                exercisePromptEn = "Reduce delay to 200ms and include level:'Advanced' in the output.",
                exerciseSolutionHintAr = "أضف level:'Advanced' في الكائن المرجع واعرضه في النص.",
                exerciseSolutionHintEn = "Add level:'Advanced' to the resolved object and render it.",
                starterCode = "<div id='s'>...</div>\n<script>\nPromise.resolve('جاهز ✓').then(v => document.getElementById('s').textContent = v);\n</script>",
                sandboxMode = SandboxMode.WEB_PREVIEW,
                terminalExample = TerminalLessonExample(
                    commands = listOf("node -e \"Promise.resolve('OK').then(console.log)\""),
                    explanationAr = "ينفذ Promise بسيطاً ويطبع نتيجته في الطرفية.",
                    explanationEn = "Resolves a Promise and logs its result in the terminal.",
                    expectedOutput = "OK"
                ),
                quiz = listOf(
                    QuizQuestion(
                        id = "js_a1_q1",
                        questionAr = "كيف نلتقط الأخطاء عند استخدام await؟",
                        questionEn = "How do you handle errors when using await?",
                        optionsAr = listOf("if/else فقط", "كتلة try { ... } catch (e) { ... }", "for loop", "break"),
                        optionsEn = listOf("if/else only", "try { ... } catch (e) { ... }", "for loop", "break"),
                        correctIndex = 1,
                        explanationAr = "try/catch تلتقط أي رفض (rejection) داخل دالة async.",
                        explanationEn = "try/catch catches rejected promises cleanly inside async functions."
                    )
                )
            )
        ),
        projects = listOf(
            LevelProject("js_proj_beg", SectionId.JAVASCRIPT, LevelId.BEGINNER, "مشروع المبتدئ: محوّل درجات حرارة", "Beginner Capstone: Temperature Converter", "اكتب دالة تحوّل من مئوي إلى فهرنهايت وتعرض النتيجة.", "Build a C-to-F converter function with live output.", listOf("دالة سهمية", "تحديث النص بالصفحة"), listOf("Arrow function", "DOM update"), "<input id='c' value='25'/><button onclick=\"out.textContent=(c.value*9/5+32)+' °F'\">تحويل</button><div id='out'></div>", SandboxMode.WEB_PREVIEW),
            LevelProject("js_proj_int", SectionId.JAVASCRIPT, LevelId.INTERMEDIATE, "مشروع المتوسط: قائمة مهام تفاعلية", "Intermediate Capstone: Mini Todo List", "أضف مهام جديدة ديناميكياً إلى قائمة ul.", "Add interactive tasks dynamically to a list.", listOf("addEventListener", "تحديث القائمة"), listOf("Event listener", "Dynamic list update"), "<input id='t' placeholder='مهمة'/><button id='add'>إضافة</button><ul id='u'></ul><script>add.onclick=()=>{if(t.value){u.innerHTML+=`<li>${'$'}{t.value}</li>`;t.value='';}}</script>", SandboxMode.WEB_PREVIEW),
            LevelProject("js_proj_adv", SectionId.JAVASCRIPT, LevelId.ADVANCED, "مشروع المتقدم: محاكي مؤقت Async", "Advanced Capstone: Async Timer Flow", "نفّذ تسلسل خطوات غير متزامنة باستخدام async/await.", "Chain sequential async steps using async/await.", listOf("async/await", "try/catch"), listOf("async/await", "try/catch"), "<div id='log'>Start</div><script>const wait=ms=>new Promise(r=>setTimeout(r,ms));(async()=>{await wait(400);log.textContent='Step 1 Done';await wait(400);log.textContent='All Done ✓';})();</script>", SandboxMode.WEB_PREVIEW)
        )
    )
}
