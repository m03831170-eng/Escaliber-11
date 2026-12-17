package com.example

import com.example.sandbox.PhpSimulator
import com.example.sandbox.TerminalEngine
import com.example.sandbox.XssSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SandboxEngineTest {
    @Test
    fun terminalEngine_supportsNavigationPipesGrepGitAndTermux() {
        val engine = TerminalEngine()
        assertEquals("/home/learner", engine.execute("pwd").first)

        val (mkdirOut, mkdirErr) = engine.execute("mkdir -p app/src")
        assertFalse(mkdirErr)
        assertEquals("", mkdirOut)

        engine.execute("echo 'ERROR fail' > app/src/test.log")
        engine.execute("echo 'INFO ok' >> app/src/test.log")
        val (pipeOut, pipeErr) = engine.execute("cat app/src/test.log | grep ERROR | wc -l")
        assertFalse(pipeErr)
        assertEquals("1", pipeOut)

        val (gitOut, gitErr) = engine.execute("git init")
        assertFalse(gitErr)
        assertTrue(gitOut.contains("Initialized empty Git repository"))

        val (pkgOut, pkgErr) = engine.execute("pkg install python")
        assertFalse(pkgErr)
        assertTrue(pkgOut.contains("python"))
    }

    @Test
    fun phpSimulator_evaluatesVariablesForeachAndHtmlspecialchars() {
        val code = """
            <?php
            ${'$'}raw = "<script>alert(1)</script>Hi";
            echo htmlspecialchars(${'$'}raw);
            ?>
        """.trimIndent()
        val res = PhpSimulator.evaluate(code)
        assertFalse(res.hasError)
        assertFalse(res.output.contains("<script>"))
        assertTrue(res.output.contains("&lt;script&gt;"))
    }

    @Test
    fun xssSanitizer_stripsDangerousTags() {
        val cleaned = XssSanitizer.sanitizePlainText("<script>alert(1)</script>Hello <b>World</b>")
        assertFalse(cleaned.contains("<script>"))
        assertTrue(cleaned.contains("Hello"))
    }
}
