package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.curriculum.CurriculumCatalog
import com.example.firebase.AiTutorRepository
import com.example.firebase.LearningRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.observeNetworkOnline
import com.example.firebase.signOutUser
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ProfileCertificatesScreen
import com.example.ui.screens.SearchBookmarksScreen
import com.example.ui.screens.SectionDetailScreen
import com.example.ui.screens.TerminalSimulatorScreen
import com.example.ui.theme.CodeForgeTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_TERMINAL = "terminal"
const val ROUTE_SEARCH = "search"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ADMIN = "admin"
const val ROUTE_SECTION = "section/{sectionId}"
const val ROUTE_LESSON = "lesson/{sectionId}/{lessonId}"

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestLanguage by remember { mutableStateOf(AppLanguage.AR) }
    val isOnline by observeNetworkOnline(context).collectAsStateWithLifecycle(initialValue = true)

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            withFrameNanos { }
            kotlinx.coroutines.delay(150)
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        CodeForgeTheme(darkTheme = true, language = guestLanguage) {
            AuthScreen(
                language = guestLanguage,
                isOnline = isOnline,
                credentialManager = credentialManager,
                onToggleLanguage = {
                    guestLanguage = if (guestLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                userEmail = user.email,
                isEmailVerified = user.isEmailVerified,
                isOnline = isOnline,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    userEmail: String?,
    isEmailVerified: Boolean,
    isOnline: Boolean,
    onSignOut: () -> Unit
) {
    val viewModel: AppViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AppViewModel(
                    repository = LearningRepository(db),
                    aiRepository = AiTutorRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val language = AppLanguage.fromCode(profile?.preferredLanguage)
    val darkTheme = profile?.darkTheme ?: true

    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val certificates by viewModel.certificates.collectAsStateWithLifecycle()
    val aiVideoState by viewModel.aiVideoState.collectAsStateWithLifecycle()
    val tutorState by viewModel.tutorState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val isAdmin = (profile?.role == "admin") ||
        (userEmail.equals("cavadocavado598@gmail.com", ignoreCase = true) && isEmailVerified)

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val showTopLevelNav = currentRoute in setOf(ROUTE_HOME, ROUTE_TERMINAL, ROUTE_SEARCH, ROUTE_PROFILE)
    val navItems = listOf(
        Triple(ROUTE_HOME, L10n.navLearn(language), Icons.Default.School),
        Triple(ROUTE_TERMINAL, L10n.navTerminal(language), Icons.Default.Terminal),
        Triple(ROUTE_SEARCH, L10n.navSearch(language), Icons.Default.Bookmark),
        Triple(ROUTE_PROFILE, L10n.navProfile(language), Icons.Default.Person)
    )

    CodeForgeTheme(darkTheme = darkTheme, language = language) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useRail) {
                        NavigationBar {
                            navItems.forEach { (route, label, icon) ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = {
                                        navController.navigate(route) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_$route")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelNav && useRail) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            navItems.forEach { (route, label, icon) ->
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = {
                                        navController.navigate(route) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (!isOnline) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.WifiOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = L10n.offlineBanner(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_HOME
                                ) {
                                    composable(ROUTE_HOME) {
                                        HomeScreen(
                                            sections = sections,
                                            profile = profile,
                                            progressMap = progressMap,
                                            language = language,
                                            darkTheme = darkTheme,
                                            todayDate = viewModel.todayUtcDate(),
                                            onToggleLanguage = { viewModel.toggleLanguage(language) },
                                            onToggleTheme = { viewModel.toggleDarkTheme(darkTheme) },
                                            onOpenSearch = { navController.navigate(ROUTE_SEARCH) },
                                            onSelectSection = { secId ->
                                                navController.navigate("section/$secId")
                                            }
                                        )
                                    }

                                    composable(ROUTE_TERMINAL) {
                                        TerminalSimulatorScreen(language = language)
                                    }

                                    composable(ROUTE_SEARCH) {
                                        SearchBookmarksScreen(
                                            sections = sections,
                                            progressMap = progressMap,
                                            language = language,
                                            onOpenLesson = { secId, lessonId ->
                                                navController.navigate("lesson/$secId/$lessonId")
                                            }
                                        )
                                    }

                                    composable(ROUTE_PROFILE) {
                                        ProfileCertificatesScreen(
                                            profile = profile,
                                            badges = badges,
                                            certificates = certificates,
                                            language = language,
                                            darkTheme = darkTheme,
                                            todayDate = viewModel.todayUtcDate(),
                                            isAdmin = isAdmin,
                                            onUpdateName = { viewModel.updateDisplayName(it, language) },
                                            onToggleLanguage = { viewModel.toggleLanguage(language) },
                                            onToggleDarkTheme = { viewModel.toggleDarkTheme(darkTheme) },
                                            onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                                            onSignOut = onSignOut,
                                            onMessage = { viewModel.showMessage(it) }
                                        )
                                    }

                                    composable(
                                        route = ROUTE_SECTION,
                                        arguments = listOf(navArgument("sectionId") { type = NavType.StringType })
                                    ) { entry ->
                                        val secId = entry.arguments?.getString("sectionId") ?: "html"
                                        val section = sections.firstOrNull { it.id.id == secId } ?: sections.first()
                                        SectionDetailScreen(
                                            section = section,
                                            progressMap = progressMap,
                                            language = language,
                                            onBack = { navController.popBackStack() },
                                            onOpenLesson = { lessonId ->
                                                navController.navigate("lesson/${section.id.id}/$lessonId")
                                            }
                                        )
                                    }

                                    composable(
                                        route = ROUTE_LESSON,
                                        arguments = listOf(
                                            navArgument("sectionId") { type = NavType.StringType },
                                            navArgument("lessonId") { type = NavType.StringType }
                                        )
                                    ) { entry ->
                                        val secId = entry.arguments?.getString("sectionId") ?: "html"
                                        val lessonId = entry.arguments?.getString("lessonId") ?: ""
                                        val found = CurriculumCatalog.findLesson(sections, secId, lessonId)
                                            ?: (sections.first() to sections.first().lessons.first())
                                        val (sec, lesson) = found
                                        LessonDetailScreen(
                                            section = sec,
                                            lesson = lesson,
                                            progress = progressMap[lesson.id],
                                            language = language,
                                            isOnline = isOnline,
                                            aiVideoState = aiVideoState,
                                            tutorState = tutorState,
                                            onBack = { navController.popBackStack() },
                                            onToggleBookmark = { viewModel.toggleBookmark(lesson, language) },
                                            onSaveCode = { code -> viewModel.saveSandboxCode(lesson, code, language) },
                                            onSubmitQuiz = { correct, total ->
                                                viewModel.submitQuizAndComplete(sec, lesson, correct, total, language)
                                            },
                                            onGenerateVideo = { regen ->
                                                viewModel.loadOrGenerateAiVideo(lesson, language, regen)
                                            },
                                            onAskTutor = { q, code ->
                                                viewModel.askAiTutor(lesson, q, code, language)
                                            },
                                            onResetAiState = { viewModel.resetLessonAiState() }
                                        )
                                    }

                                    composable(ROUTE_ADMIN) {
                                        val users by viewModel.adminUsers.collectAsStateWithLifecycle()
                                        val customLessons by viewModel.adminCustomLessons.collectAsStateWithLifecycle()
                                        AdminScreen(
                                            users = users,
                                            customLessons = customLessons,
                                            language = language,
                                            onBack = { navController.popBackStack() },
                                            onCreateLesson = { sec, lvl, tAr, tEn, sAr, sEn, cAr, cEn, code, cmd, out ->
                                                viewModel.createCustomLesson(
                                                    sec, lvl, tAr, tEn, sAr, sEn, cAr, cEn, code, cmd, out, language
                                                )
                                            },
                                            onTogglePublished = { id, pub -> viewModel.toggleCustomLessonPublished(id, pub) },
                                            onDeleteLesson = { id -> viewModel.deleteCustomLesson(id, language) },
                                            onUpdateUserQuota = { uid, limit, role ->
                                                viewModel.updateUserQuotaAndRole(uid, limit, role, language)
                                            }
                                        )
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
