package com.example.sandbox

object PhpSimulator {
    data class PhpResult(
        val output: String,
        val hasError: Boolean = false
    )

    fun evaluate(code: String): PhpResult {
        val trimmed = code.trim()
        if (!trimmed.contains("<?php")) {
            return PhpResult("Syntax Warning: PHP block must start with <?php", hasError = true)
        }
        val body = trimmed
            .substringAfter("<?php")
            .substringBeforeLast("?>")
            .trim()

        val vars = mutableMapOf<String, Any>()
        val out = StringBuilder()

        try {
            val statements = splitStatements(body)
            executeBlock(statements, vars, out)
        } catch (e: Exception) {
            return PhpResult("Simulation Parse Notice: ${e.message}", hasError = true)
        }

        val rendered = out.toString().ifBlank { "(No echo output produced)" }
        return PhpResult(rendered, hasError = false)
    }

    private fun executeBlock(
        statements: List<String>,
        vars: MutableMap<String, Any>,
        out: StringBuilder
    ) {
        var i = 0
        while (i < statements.size) {
            val stmt = statements[i].trim()
            i++
            if (stmt.isEmpty() || stmt.startsWith("//") || stmt.startsWith("#")) continue

            when {
                stmt.startsWith("foreach") -> {
                    val match = Regex("^foreach\\s*\\(\\s*\\$(\\w+)\\s+as\\s+\\$(\\w+)\\s*\\)\\s*\\{(.*)}\\s*$", setOf(RegexOption.DOT_MATCHES_ALL)).find(stmt)
                    if (match != null) {
                        val arrName = match.groupValues[1]
                        val itemVar = match.groupValues[2]
                        val innerBody = match.groupValues[3]
                        val list = vars[arrName] as? List<*> ?: emptyList<Any>()
                        val innerStmts = splitStatements(innerBody)
                        for (item in list) {
                            if (item != null) vars[itemVar] = item
                            executeBlock(innerStmts, vars, out)
                        }
                    }
                }
                stmt.startsWith("if") -> {
                    val match = Regex("^if\\s*\\((.*?)\\)\\s*\\{(.*?)}\\s*(?:else\\s*\\{(.*?)}\\s*)?$", setOf(RegexOption.DOT_MATCHES_ALL)).find(stmt)
                    if (match != null) {
                        val cond = evalCondition(match.groupValues[1], vars)
                        val branch = if (cond) match.groupValues[2] else match.groupValues[3]
                        if (branch.isNotBlank()) {
                            executeBlock(splitStatements(branch), vars, out)
                        }
                    }
                }
                stmt.startsWith("echo") -> {
                    val expr = stmt.removePrefix("echo").trim()
                    out.append(evalExpr(expr, vars).toString().replace("\\n", "\n"))
                }
                stmt.startsWith("$") && stmt.contains("=") -> {
                    val name = stmt.substringBefore("=").trim().removePrefix("$")
                    val rhs = stmt.substringAfter("=").trim()
                    vars[name] = evalExpr(rhs, vars)
                }
            }
        }
    }

    private fun evalCondition(cond: String, vars: Map<String, Any>): Boolean {
        val ops = listOf(">=", "<=", "==", "!=", ">", "<")
        for (op in ops) {
            if (cond.contains(op)) {
                val left = evalExpr(cond.substringBefore(op).trim(), vars).toString().toDoubleOrNull() ?: 0.0
                val right = evalExpr(cond.substringAfter(op).trim(), vars).toString().toDoubleOrNull() ?: 0.0
                return when (op) {
                    ">=" -> left >= right
                    "<=" -> left <= right
                    "==" -> left == right
                    "!=" -> left != right
                    ">" -> left > right
                    "<" -> left < right
                    else -> false
                }
            }
        }
        return false
    }

    private fun evalExpr(expr: String, vars: Map<String, Any>): Any {
        val e = expr.trim()
        // Array literal [...]
        if (e.startsWith("[") && e.endsWith("]")) {
            val inner = e.substring(1, e.length - 1)
            return splitTopLevel(inner, ',').map { evalExpr(it, vars) }
        }
        // Concatenation with . outside quotes
        val concatParts = splitTopLevel(e, '.')
        if (concatParts.size > 1) {
            return concatParts.joinToString("") { evalExpr(it, vars).toString() }
        }
        // Arithmetic +, -, *, /
        for (op in listOf('+', '-', '*', '/')) {
            val arithParts = splitTopLevel(e, op)
            if (arithParts.size > 1 && !e.startsWith("\"") && !e.startsWith("'")) {
                val nums = arithParts.map { evalExpr(it, vars).toString().toDoubleOrNull() ?: 0.0 }
                val res = nums.drop(1).fold(nums.first()) { acc, v ->
                    when (op) {
                        '+' -> acc + v
                        '-' -> acc - v
                        '*' -> acc * v
                        '/' -> if (v != 0.0) acc / v else 0.0
                        else -> acc
                    }
                }
                return if (res % 1.0 == 0.0) res.toLong() else res
            }
        }
        // Built-in functions
        val fnMatch = Regex("^(strlen|count|strtoupper|strtolower|htmlspecialchars)\\((.*)\\)$").find(e)
        if (fnMatch != null) {
            val fn = fnMatch.groupValues[1]
            val arg = evalExpr(fnMatch.groupValues[2], vars)
            return when (fn) {
                "strlen" -> arg.toString().length
                "count" -> (arg as? List<*>)?.size ?: 0
                "strtoupper" -> arg.toString().uppercase()
                "strtolower" -> arg.toString().lowercase()
                "htmlspecialchars" -> XssSanitizer.escapeHtml(arg.toString())
                else -> arg
            }
        }
        if ((e.startsWith("\"") && e.endsWith("\"")) || (e.startsWith("'") && e.endsWith("'"))) {
            return e.substring(1, e.length - 1)
        }
        if (e.startsWith("$")) {
            return vars[e.removePrefix("$")] ?: ""
        }
        return e.toLongOrNull() ?: e.toDoubleOrNull() ?: e
    }

    private fun splitStatements(code: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var braceDepth = 0
        var inSingle = false
        var inDouble = false
        for (ch in code) {
            when {
                ch == '\'' && !inDouble -> { inSingle = !inSingle; cur.append(ch) }
                ch == '"' && !inSingle -> { inDouble = !inDouble; cur.append(ch) }
                ch == '{' && !inSingle && !inDouble -> { braceDepth++; cur.append(ch) }
                ch == '}' && !inSingle && !inDouble -> {
                    braceDepth--
                    cur.append(ch)
                    if (braceDepth == 0) {
                        result.add(cur.toString())
                        cur.clear()
                    }
                }
                ch == ';' && braceDepth == 0 && !inSingle && !inDouble -> {
                    result.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotBlank()) result.add(cur.toString())
        return result
    }

    private fun splitTopLevel(input: String, sep: Char): List<String> {
        val parts = mutableListOf<String>()
        val cur = StringBuilder()
        var inSingle = false
        var inDouble = false
        var parenDepth = 0
        var bracketDepth = 0
        for (ch in input) {
            when {
                ch == '\'' && !inDouble -> { inSingle = !inSingle; cur.append(ch) }
                ch == '"' && !inSingle -> { inDouble = !inDouble; cur.append(ch) }
                ch == '(' && !inSingle && !inDouble -> { parenDepth++; cur.append(ch) }
                ch == ')' && !inSingle && !inDouble -> { parenDepth--; cur.append(ch) }
                ch == '[' && !inSingle && !inDouble -> { bracketDepth++; cur.append(ch) }
                ch == ']' && !inSingle && !inDouble -> { bracketDepth--; cur.append(ch) }
                ch == sep && !inSingle && !inDouble && parenDepth == 0 && bracketDepth == 0 -> {
                    parts.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotEmpty()) parts.add(cur.toString())
        return parts
    }
}
