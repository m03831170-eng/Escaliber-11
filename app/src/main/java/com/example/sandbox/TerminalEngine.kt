package com.example.sandbox

data class TerminalEntry(
    val id: Long,
    val prompt: String,
    val command: String,
    val output: String,
    val isError: Boolean = false
)

class TerminalEngine {
    private data class VFile(
        var content: String = "",
        var permissions: String = "-rw-r--r--"
    )

    private var cwd = "/home/learner"
    private val dirs = mutableSetOf("/", "/home", "/home/learner", "/home/learner/.ssh", "/home/learner/storage")
    private val files = mutableMapOf(
        "/home/learner/readme.txt" to VFile("Welcome to CodeForge Terminal Simulator!\nTry: ls, pwd, mkdir, touch, grep, git, pkg, curl"),
        "/home/learner/app.log" to VFile("INFO Server booted\nWARN Cache cold\nERROR Connection timeout\nINFO Retry succeeded\nERROR Invalid token"),
        "/home/learner/.ssh/id_ed25519.pub" to VFile("ssh-ed25519 AAAAC3NzaC1lZDI1NTE5 learner@codeforge")
    )
    private var gitInitialized = false
    private val gitStaged = mutableSetOf<String>()
    private val gitCommits = mutableListOf<String>()
    private val installedPackages = mutableSetOf("bash", "coreutils")

    fun currentPrompt(): String {
        val shortDir = if (cwd == "/home/learner") "~" else cwd.removePrefix("/home/learner/")
        return "learner@codeforge:$shortDir$"
    }

    fun listCurrentDirectoryFiles(): List<String> {
        val prefix = if (cwd == "/") "/" else "$cwd/"
        val subDirs = dirs.filter { it != cwd && it.startsWith(prefix) && !it.removePrefix(prefix).contains('/') }
            .map { it.removePrefix(prefix) + "/" }
        val subFiles = files.keys.filter { it.startsWith(prefix) && !it.removePrefix(prefix).contains('/') }
            .map { it.removePrefix(prefix) }
        return (subDirs + subFiles).sorted()
    }

    fun execute(rawInput: String): Pair<String, Boolean> {
        val line = rawInput.trim()
        if (line.isEmpty()) return "" to false

        if (line == "clear") return "__CLEAR__" to false

        // Handle output redirection > or >>
        val appendMatch = Regex("^(.*?)>>\\s*([^\\s]+)\\s*$").find(line)
        val writeMatch = if (appendMatch == null) Regex("^(.*?)>\\s*([^\\s]+)\\s*$").find(line) else null

        val commandPart = when {
            appendMatch != null -> appendMatch.groupValues[1].trim()
            writeMatch != null -> writeMatch.groupValues[1].trim()
            else -> line
        }

        // Split pipeline stages outside quotes
        val stages = splitOutsideQuotes(commandPart, '|')
        var pipedInput: String? = null
        var lastError = false

        for (stage in stages) {
            val (out, err) = executeSingleCommand(stage.trim(), pipedInput)
            pipedInput = out
            lastError = err
            if (err) break
        }

        val finalOutput = pipedInput.orEmpty()
        if (!lastError && (appendMatch != null || writeMatch != null)) {
            val targetRaw = (appendMatch ?: writeMatch)!!.groupValues[2]
            val targetPath = resolvePath(targetRaw)
            val parent = targetPath.substringBeforeLast('/', "/")
            if (parent.isNotEmpty() && !dirs.contains(parent) && parent != "/") {
                return "bash: $targetRaw: No such file or directory" to true
            }
            val existing = files[targetPath]?.content.orEmpty()
            val newContent = if (appendMatch != null && existing.isNotEmpty()) {
                "$existing\n$finalOutput"
            } else {
                finalOutput
            }
            files[targetPath] = VFile(newContent, files[targetPath]?.permissions ?: "-rw-r--r--")
            return "" to false
        }

        return finalOutput to lastError
    }

    private fun executeSingleCommand(cmdLine: String, stdin: String?): Pair<String, Boolean> {
        val tokens = tokenize(cmdLine)
        if (tokens.isEmpty()) return "" to false
        val cmd = tokens[0]
        val args = tokens.drop(1)

        return when (cmd) {
            "help" -> (
                "Available commands:\n" +
                    "  pwd, ls [-l|-la], cd <dir>, mkdir [-p] <dir>, touch <file>\n" +
                    "  cat <file>, echo <text> [>|>> file], cp <src> <dst>, mv <src> <dst>, rm [-r] <target>\n" +
                    "  chmod <mode> <file>, chown <owner> <file>, grep [-i|-n|-c|-E] <pat> [file]\n" +
                    "  find [dir] [-name pat], wc -l, head, tail, sort, uniq\n" +
                    "  git [init|status|add .|commit -m msg|log], ssh, curl -I, ping, crontab -l\n" +
                    "  pkg [update|install <pkg>], termux-setup-storage, sshd, php, node, whoami, uname -a, clear"
                ) to false

            "pwd" -> cwd to false
            "whoami" -> "learner" to false
            "date" -> "Mon Dec 14 07:30:00 UTC 2026" to false
            "uname" -> if (args.contains("-a")) "Linux codeforge 6.1.0-android #1 SMP aarch64 GNU/Linux" to false else "Linux" to false

            "ls" -> {
                val showLong = args.any { it.startsWith("-") && (it.contains("l")) }
                val showAll = args.any { it.startsWith("-") && (it.contains("a")) }
                val pathArg = args.firstOrNull { !it.startsWith("-") }
                val target = if (pathArg != null) resolvePath(pathArg) else cwd
                if (!dirs.contains(target)) {
                    if (files.containsKey(target)) {
                        val f = files[target]!!
                        return (if (showLong) "${f.permissions} 1 learner learner ${f.content.length} ${target.substringAfterLast('/')}" else target.substringAfterLast('/')) to false
                    }
                    return "ls: cannot access '$pathArg': No such file or directory" to true
                }
                val prefix = if (target == "/") "/" else "$target/"
                val childDirs = dirs.filter { it != target && it.startsWith(prefix) && !it.removePrefix(prefix).contains('/') }
                    .map { it.removePrefix(prefix) }
                    .filter { showAll || !it.startsWith(".") }
                    .sorted()
                val childFiles = files.keys.filter { it.startsWith(prefix) && !it.removePrefix(prefix).contains('/') }
                    .map { it.removePrefix(prefix) }
                    .filter { showAll || !it.startsWith(".") }
                    .sorted()
                val lines = mutableListOf<String>()
                if (showAll && showLong) {
                    lines += "drwxr-xr-x 2 learner learner 4096 ."
                    lines += "drwxr-xr-x 2 learner learner 4096 .."
                }
                childDirs.forEach { d ->
                    lines += if (showLong) "drwxr-xr-x 2 learner learner 4096 $d/" else "$d/"
                }
                childFiles.forEach { fName ->
                    val f = files["$prefix$fName"]!!
                    lines += if (showLong) "${f.permissions} 1 learner learner ${f.content.length} $fName" else fName
                }
                lines.joinToString("\n") to false
            }

            "cd" -> {
                val targetArg = args.firstOrNull() ?: "/home/learner"
                val resolved = resolvePath(targetArg)
                if (dirs.contains(resolved)) {
                    cwd = resolved
                    "" to false
                } else {
                    "bash: cd: $targetArg: No such file or directory" to true
                }
            }

            "mkdir" -> {
                val createParents = args.contains("-p")
                val targets = args.filter { !it.startsWith("-") }
                if (targets.isEmpty()) return "mkdir: missing operand" to true
                for (t in targets) {
                    val resolved = resolvePath(t)
                    if (createParents) {
                        var cur = ""
                        for (seg in resolved.split("/").filter { it.isNotEmpty() }) {
                            cur += "/$seg"
                            dirs.add(cur)
                        }
                    } else {
                        val parent = resolved.substringBeforeLast('/', "/")
                        if (parent.isNotEmpty() && !dirs.contains(parent) && parent != "/") {
                            return "mkdir: cannot create directory '$t': No such file or directory" to true
                        }
                        dirs.add(resolved)
                    }
                }
                "" to false
            }

            "touch" -> {
                val targets = args.filter { !it.startsWith("-") }
                if (targets.isEmpty()) return "touch: missing file operand" to true
                for (t in targets) {
                    val resolved = resolvePath(t)
                    val parent = resolved.substringBeforeLast('/', "/")
                    if (parent.isNotEmpty() && !dirs.contains(parent) && parent != "/") {
                        return "touch: cannot touch '$t': No such file or directory" to true
                    }
                    files.putIfAbsent(resolved, VFile())
                }
                "" to false
            }

            "echo" -> args.joinToString(" ") to false

            "cat" -> {
                if (args.isEmpty()) return (stdin.orEmpty()) to false
                val target = resolvePath(args[0])
                val file = files[target] ?: return "cat: ${args[0]}: No such file or directory" to true
                file.content to false
            }

            "cp" -> {
                if (args.size < 2) return "cp: missing file operand" to true
                val src = resolvePath(args[0])
                val dst = resolvePath(args[1])
                val file = files[src] ?: return "cp: cannot stat '${args[0]}': No such file" to true
                val finalDst = if (dirs.contains(dst)) "$dst/${src.substringAfterLast('/')}" else dst
                files[finalDst] = file.copy()
                "" to false
            }

            "mv" -> {
                if (args.size < 2) return "mv: missing file operand" to true
                val src = resolvePath(args[0])
                val dst = resolvePath(args[1])
                val file = files.remove(src) ?: return "mv: cannot stat '${args[0]}': No such file" to true
                val finalDst = if (dirs.contains(dst)) "$dst/${src.substringAfterLast('/')}" else dst
                files[finalDst] = file
                "" to false
            }

            "rm" -> {
                val recursive = args.any { it.contains("r") }
                val targets = args.filter { !it.startsWith("-") }
                if (targets.isEmpty()) return "rm: missing operand" to true
                for (t in targets) {
                    val resolved = resolvePath(t)
                    if (files.containsKey(resolved)) {
                        files.remove(resolved)
                    } else if (dirs.contains(resolved)) {
                        if (!recursive) return "rm: cannot remove '$t': Is a directory" to true
                        dirs.removeAll { it == resolved || it.startsWith("$resolved/") }
                        files.keys.removeAll { it.startsWith("$resolved/") }
                    } else {
                        return "rm: cannot remove '$t': No such file or directory" to true
                    }
                }
                "" to false
            }

            "chmod" -> {
                if (args.size < 2) return "chmod: missing operand" to true
                val mode = args[0]
                val target = resolvePath(args[1])
                val file = files[target] ?: return "chmod: cannot access '${args[1]}': No such file" to true
                file.permissions = when {
                    mode == "+x" || mode == "755" -> "-rwxr-xr-x"
                    mode == "700" -> "-rwx------"
                    mode == "644" -> "-rw-r--r--"
                    mode == "600" -> "-rw-------"
                    else -> "-rwxr-xr-x"
                }
                "" to false
            }

            "chown" -> {
                if (args.size < 2) return "chown: missing operand" to true
                val target = resolvePath(args[1])
                if (!files.containsKey(target) && !dirs.contains(target)) {
                    return "chown: cannot access '${args[1]}': No such file" to true
                }
                "" to false
            }

            "grep" -> {
                val ignoreCase = args.any { it.startsWith("-") && it.contains("i") }
                val lineNumbers = args.any { it.startsWith("-") && it.contains("n") }
                val countOnly = args.any { it.startsWith("-") && it.contains("c") }
                val nonFlags = args.filter { !it.startsWith("-") }
                if (nonFlags.isEmpty()) return "grep: missing pattern" to true
                val pattern = nonFlags[0]
                val text = if (nonFlags.size >= 2) {
                    val target = resolvePath(nonFlags[1])
                    files[target]?.content ?: return "grep: ${nonFlags[1]}: No such file" to true
                } else {
                    stdin ?: return "grep: missing file or piped input" to true
                }
                val regex = runCatching {
                    if (ignoreCase) Regex(pattern, RegexOption.IGNORE_CASE) else Regex(pattern)
                }.getOrElse { Regex(Regex.escape(pattern)) }
                val matches = text.lines().mapIndexedNotNull { idx, l ->
                    if (regex.containsMatchIn(l)) {
                        if (lineNumbers) "${idx + 1}:$l" else l
                    } else null
                }
                if (countOnly) matches.size.toString() to false else matches.joinToString("\n") to false
            }

            "find" -> {
                val baseArg = args.firstOrNull { !it.startsWith("-") } ?: "."
                val base = resolvePath(baseArg)
                val nameIdx = args.indexOf("-name")
                val namePat = if (nameIdx >= 0 && nameIdx + 1 < args.size) args[nameIdx + 1] else null
                val nameRegex = namePat?.let {
                    Regex("^" + Regex.escape(it).replace("\\*", ".*") + "$")
                }
                val prefix = if (base == "/") "/" else "$base/"
                val matched = (dirs + files.keys).filter { it == base || it.startsWith(prefix) }
                    .map {
                        if (baseArg == ".") {
                            if (it == base) "." else "." + it.removePrefix(base)
                        } else it
                    }
                    .filter { path ->
                        if (nameRegex == null) true
                        else nameRegex.matches(path.substringAfterLast('/'))
                    }
                    .sorted()
                matched.joinToString("\n") to false
            }

            "wc" -> {
                val text = stdin ?: args.firstOrNull { !it.startsWith("-") }?.let { files[resolvePath(it)]?.content }
                if (text == null) return "wc: missing input" to true
                val lines = if (text.isEmpty()) 0 else text.lines().size
                if (args.contains("-l")) "$lines" to false else "$lines ${text.split(Regex("\\s+")).filter { it.isNotEmpty() }.size} ${text.length}" to false
            }

            "head" -> (stdin ?: args.firstOrNull()?.let { files[resolvePath(it)]?.content }.orEmpty())
                .lines().take(5).joinToString("\n") to false

            "tail" -> (stdin ?: args.firstOrNull()?.let { files[resolvePath(it)]?.content }.orEmpty())
                .lines().takeLast(5).joinToString("\n") to false

            "sort" -> (stdin ?: args.firstOrNull()?.let { files[resolvePath(it)]?.content }.orEmpty())
                .lines().sorted().joinToString("\n") to false

            "uniq" -> (stdin ?: "").lines().distinct().joinToString("\n") to false

            "git" -> handleGit(args)

            "pkg" -> handlePkg(args)

            "termux-setup-storage" -> "Storage permission simulated ✓\nLinked ~/storage -> /sdcard (shared)" to false

            "sshd" -> "OpenSSH daemon (sshd) listening on port 8022 (simulated)" to false

            "ssh" -> "Connected securely via SSH (simulated session)\nWelcome to CodeForge Remote Host!" to false

            "ping" -> {
                val host = args.lastOrNull { !it.startsWith("-") } ?: "example.com"
                "PING $host (93.184.216.34): 56 data bytes\n64 bytes from $host: icmp_seq=0 ttl=57 time=14.2 ms\n--- $host ping statistics ---\n1 packets transmitted, 1 received, 0% packet loss" to false
            }

            "curl" -> {
                val url = args.lastOrNull { !it.startsWith("-") } ?: "https://codeforge.dev"
                "HTTP/2 200 OK\ncontent-type: text/html; charset=utf-8\nx-powered-by: CodeForge-Simulator\nurl: $url" to false
            }

            "crontab" -> {
                if (args.contains("-l")) {
                    "0 2 * * * /home/learner/backup.sh\n*/15 * * * * /home/learner/healthcheck.sh" to false
                } else {
                    "crontab: simulated schedule active (use crontab -l)" to false
                }
            }

            "php" -> {
                if (args.contains("-v")) "PHP 8.3.1 (cli) — Simulated in CodeForge" to false
                else if (args.contains("-l")) "No syntax errors detected" to false
                else "PHP Development Server listening on http://127.0.0.1:8000 (simulated)" to false
            }

            "node" -> {
                if (args.contains("-v")) "v22.0.0 (simulated)" to false
                else "Node.js sandbox evaluated expression successfully." to false
            }

            else -> "bash: $cmd: command not found (type 'help' for supported commands)" to true
        }
    }

    private fun handleGit(args: List<String>): Pair<String, Boolean> {
        val sub = args.firstOrNull() ?: return "usage: git <init|status|add|commit|log>" to true
        return when (sub) {
            "init" -> {
                gitInitialized = true
                "Initialized empty Git repository in $cwd/.git/" to false
            }
            "status" -> {
                if (!gitInitialized) return "fatal: not a git repository (run git init)" to true
                val untracked = listCurrentDirectoryFiles().filter { !it.endsWith("/") && !gitStaged.contains(it) }
                "On branch main\nStaged: ${gitStaged.ifEmpty { setOf("none") }.joinToString(", ")}\nUntracked: ${untracked.ifEmpty { listOf("none") }.joinToString(", ")}" to false
            }
            "add" -> {
                if (!gitInitialized) return "fatal: not a git repository (run git init)" to true
                val target = args.getOrNull(1) ?: "."
                if (target == ".") {
                    gitStaged.addAll(listCurrentDirectoryFiles().filter { !it.endsWith("/") })
                } else {
                    gitStaged.add(target)
                }
                "Staged changes for commit." to false
            }
            "commit" -> {
                if (!gitInitialized) return "fatal: not a git repository" to true
                val mIdx = args.indexOf("-m")
                val msg = if (mIdx >= 0 && mIdx + 1 < args.size) args[mIdx + 1] else "chore: update"
                val hash = Integer.toHexString((msg.hashCode() and 0xfffffff) or 0x1000000).take(7)
                gitCommits.add(0, "$hash $msg")
                gitStaged.clear()
                "[main $hash] $msg" to false
            }
            "log" -> {
                if (!gitInitialized) return "fatal: not a git repository" to true
                if (gitCommits.isEmpty()) "No commits yet" to false
                else gitCommits.joinToString("\n") { "commit $it" } to false
            }
            else -> "git: '$sub' is not a git command in simulator" to true
        }
    }

    private fun handlePkg(args: List<String>): Pair<String, Boolean> {
        val sub = args.firstOrNull() ?: return "usage: pkg <update|install|list-installed>" to true
        return when (sub) {
            "update", "upgrade" -> "Checking Termux mirrors...\nAll packages are up to date." to false
            "install" -> {
                val pkgs = args.drop(1).filter { !it.startsWith("-") }
                if (pkgs.isEmpty()) return "pkg install: specify package name" to true
                installedPackages.addAll(pkgs)
                pkgs.joinToString("\n") { "Setting up $it (Termux simulated)... Done ✓" } to false
            }
            "list-installed" -> installedPackages.sorted().joinToString("\n") to false
            else -> "pkg: unknown subcommand '$sub'" to true
        }
    }

    private fun resolvePath(raw: String): String {
        val normalizedInput = when {
            raw == "~" -> "/home/learner"
            raw.startsWith("~/") -> "/home/learner/" + raw.removePrefix("~/")
            raw.startsWith("/") -> raw
            cwd == "/" -> "/$raw"
            else -> "$cwd/$raw"
        }
        val stack = mutableListOf<String>()
        for (part in normalizedInput.split("/")) {
            when (part) {
                "", "." -> Unit
                ".." -> if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
                else -> stack.add(part)
            }
        }
        return "/" + stack.joinToString("/")
    }

    private fun splitOutsideQuotes(input: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inSingle = false
        var inDouble = false
        for (ch in input) {
            when {
                ch == '\'' && !inDouble -> { inSingle = !inSingle; cur.append(ch) }
                ch == '"' && !inSingle -> { inDouble = !inDouble; cur.append(ch) }
                ch == delimiter && !inSingle && !inDouble -> {
                    result.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotEmpty()) result.add(cur.toString())
        return result
    }

    private fun tokenize(input: String): List<String> {
        val tokens = mutableListOf<String>()
        val cur = StringBuilder()
        var inSingle = false
        var inDouble = false
        for (ch in input) {
            when {
                ch == '\'' && !inDouble -> inSingle = !inSingle
                ch == '"' && !inSingle -> inDouble = !inDouble
                ch.isWhitespace() && !inSingle && !inDouble -> {
                    if (cur.isNotEmpty()) {
                        tokens.add(cur.toString())
                        cur.clear()
                    }
                }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotEmpty()) tokens.add(cur.toString())
        return tokens
    }
}
