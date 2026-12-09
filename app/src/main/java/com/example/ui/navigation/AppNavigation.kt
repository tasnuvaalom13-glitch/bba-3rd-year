package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ThemePreference
import com.example.model.SavedItemType
import com.example.model.SourceMode
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AiQuizScreen
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.BookStyleAnswerScreen
import com.example.ui.screens.BooksAndNotesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamPrepScreen
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.screens.MathSolverScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubjectsScreen
import com.example.viewmodel.DataUiState
import com.example.viewmodel.StudyViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

enum class AppSection(
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector
) {
    DASHBOARD("Dashboard", "ড্যাশবোর্ড", Icons.Filled.Dashboard),
    SUBJECTS("My Subjects", "বিষয়সমূহ", Icons.Filled.ViewModule),
    AI_TEACHER("AI Teacher", "AI শিক্ষক", Icons.Filled.AutoAwesome),
    MATH_SOLVER("Math Solver", "ম্যাথ সলভার", Icons.Filled.Calculate),
    BOOK_STYLE_ANSWER("Book Style Answer", "বইয়ের মতো উত্তর", Icons.Filled.Description),
    BOOKS_AND_NOTES("My Books & Notes", "বই ও নোট", Icons.Filled.MenuBook),
    FORMULA_LIBRARY("Formula Library", "সূত্র ভান্ডার", Icons.Filled.Functions),
    EXAM_PREP("Exam Preparation", "পরীক্ষা প্রস্তুতি", Icons.Filled.School),
    AI_QUIZ("AI Quiz", "AI কুইজ", Icons.Filled.Quiz),
    PROGRESS("My Progress", "আমার অগ্রগতি", Icons.Filled.BarChart),
    SETTINGS("Settings", "সেটিংস", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    currentUser: FirebaseUser,
    viewModel: StudyViewModel,
    themePreference: ThemePreference,
    onThemeChange: (ThemePreference) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(currentUser.uid) {
        viewModel.syncUserOnSignIn(currentUser)
    }

    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val subjectProgressState by viewModel.subjectProgressList.collectAsStateWithLifecycle()
    val booksState by viewModel.booksState.collectAsStateWithLifecycle()
    val chunksState by viewModel.bookChunksState.collectAsStateWithLifecycle()
    val savedItemsState by viewModel.savedItemsState.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val recentActivityState by viewModel.recentActivityState.collectAsStateWithLifecycle()
    val bookmarkedFormulasState by viewModel.bookmarkedFormulasState.collectAsStateWithLifecycle()

    val teacherState by viewModel.teacherState.collectAsStateWithLifecycle()
    val mathState by viewModel.mathState.collectAsStateWithLifecycle()
    val bookStyleState by viewModel.bookStyleState.collectAsStateWithLifecycle()
    val lessonState by viewModel.subjectLessonState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val examState by viewModel.examState.collectAsStateWithLifecycle()
    val uploadState by viewModel.bookUploadState.collectAsStateWithLifecycle()

    val profile = (userProfileState as? DataUiState.Success)?.data
    val subjectProgress = (subjectProgressState as? DataUiState.Success)?.data ?: emptyList()
    val books = (booksState as? DataUiState.Success)?.data ?: emptyList()
    val chunks = (chunksState as? DataUiState.Success)?.data ?: emptyList()
    val savedItems = (savedItemsState as? DataUiState.Success)?.data ?: emptyList()
    val quizResults = (quizResultsState as? DataUiState.Success)?.data ?: emptyList()
    val recentActivity = (recentActivityState as? DataUiState.Success)?.data ?: emptyList()
    val bookmarkedFormulas = (bookmarkedFormulasState as? DataUiState.Success)?.data ?: emptyList()

    var currentSection by remember { mutableStateOf(AppSection.DASHBOARD) }
    var activeSubjectDetailCode by remember { mutableStateOf<String?>(null) }
    var bookUploadSubjectPref by remember { mutableStateOf("232501") }

    if (currentSection != AppSection.DASHBOARD) {
        BackHandler {
            if (currentSection == AppSection.SUBJECTS && activeSubjectDetailCode != null) {
                activeSubjectDetailCode = null
            } else {
                currentSection = AppSection.DASHBOARD
            }
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    val navigateTo: (AppSection) -> Unit = { target ->
        currentSection = target
        if (target != AppSection.SUBJECTS) {
            activeSubjectDetailCode = null
        }
    }

    val screenContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
                when (currentSection) {
                    AppSection.DASHBOARD -> DashboardScreen(
                        profile = profile,
                        subjectProgress = subjectProgress,
                        books = books,
                        savedItems = savedItems,
                        quizResults = quizResults,
                        recentActivity = recentActivity,
                        bookmarkedFormulas = bookmarkedFormulas,
                        onNavigate = navigateTo,
                        onOpenSubject = { code ->
                            activeSubjectDetailCode = code
                            currentSection = AppSection.SUBJECTS
                        }
                    )
                    AppSection.SUBJECTS -> SubjectsScreen(
                        selectedSubjectCode = activeSubjectDetailCode,
                        onSelectSubject = { activeSubjectDetailCode = it },
                        subjectProgressList = subjectProgress,
                        books = books,
                        lessonState = lessonState,
                        onAddManualChapter = viewModel::addManualChapter,
                        onToggleChapterComplete = viewModel::toggleChapterCompleted,
                        onExtractSyllabus = viewModel::extractChaptersFromSyllabusInput,
                        onGenerateLesson = viewModel::generateSubjectLesson,
                        onSaveLesson = { code, ch, title, content, cites ->
                            viewModel.saveStudyItem(
                                type = SavedItemType.SAVED_ANSWER,
                                subjectCode = code,
                                chapter = ch,
                                title = title,
                                question = null,
                                content = content,
                                sourceMode = SourceMode.SMART.name,
                                citations = cites
                            )
                        },
                        onOpenTeacherForSubject = { code, ch ->
                            viewModel.updateTeacherContext(
                                subjectCode = code,
                                chapter = ch,
                                preset = teacherState.preset,
                                sourceMode = teacherState.sourceMode
                            )
                            currentSection = AppSection.AI_TEACHER
                        },
                        onOpenQuizForSubject = { code, ch ->
                            viewModel.updateQuizConfig(
                                subjectCode = code,
                                chapter = ch,
                                format = quizState.format,
                                difficulty = quizState.difficulty,
                                count = quizState.count
                            )
                            currentSection = AppSection.AI_QUIZ
                        },
                        onOpenBookUploadForSubject = { code ->
                            bookUploadSubjectPref = code
                            currentSection = AppSection.BOOKS_AND_NOTES
                        }
                    )
                    AppSection.AI_TEACHER -> AiTeacherScreen(
                        state = teacherState,
                        onUpdateContext = viewModel::updateTeacherContext,
                        onAskQuestion = viewModel::askBengaliTeacher,
                        onClearChat = viewModel::clearTeacherChat,
                        onSaveAnswer = { title, content, cites ->
                            viewModel.saveStudyItem(
                                type = SavedItemType.SAVED_ANSWER,
                                subjectCode = teacherState.selectedSubjectCode,
                                chapter = teacherState.selectedChapter.ifBlank { null },
                                title = title,
                                question = teacherState.lastPrompt,
                                content = content,
                                sourceMode = teacherState.sourceMode.name,
                                citations = cites
                            )
                        }
                    )
                    AppSection.MATH_SOLVER -> MathSolverScreen(
                        state = mathState,
                        onUpdateInput = viewModel::updateMathInput,
                        onExtractImage = viewModel::extractMathFromImage,
                        onRunKotlinCalculator = viewModel::runDeterministicCalculator,
                        onSolveWithAi = viewModel::solveMathWithAi,
                        onSaveSolution = { title, content, cites ->
                            viewModel.saveStudyItem(
                                type = SavedItemType.MATH_SOLUTION,
                                subjectCode = mathState.selectedSubjectCode,
                                chapter = null,
                                title = title,
                                question = mathState.problemInput,
                                content = content,
                                sourceMode = mathState.sourceMode.name,
                                citations = cites
                            )
                        }
                    )
                    AppSection.BOOK_STYLE_ANSWER -> BookStyleAnswerScreen(
                        state = bookStyleState,
                        onUpdateConfig = viewModel::updateBookStyleConfig,
                        onExtractImage = viewModel::extractBookStyleQuestionFromImage,
                        onGenerate = viewModel::generateBookStyleAnswer,
                        onTransform = viewModel::transformBookStyleAnswer,
                        onSaveAnswer = { title, content, cites ->
                            viewModel.saveStudyItem(
                                type = SavedItemType.SAVED_ANSWER,
                                subjectCode = bookStyleState.selectedSubjectCode,
                                chapter = null,
                                title = title,
                                question = bookStyleState.questionInput,
                                content = content,
                                sourceMode = bookStyleState.sourceMode.name,
                                citations = cites
                            )
                        }
                    )
                    AppSection.BOOKS_AND_NOTES -> BooksAndNotesScreen(
                        books = books,
                        chunks = chunks,
                        savedItems = savedItems,
                        uploadState = uploadState,
                        initialSubjectCode = bookUploadSubjectPref,
                        onInspectPdfPages = viewModel::inspectPdfPageCount,
                        onGetDocName = viewModel::getDocumentDisplayName,
                        onUploadDocument = viewModel::uploadAndProcessDocument,
                        onDeleteBook = viewModel::deleteBook,
                        onSaveNote = { item ->
                            viewModel.saveStudyItem(
                                id = item.id,
                                type = item.resolvedType(),
                                subjectCode = item.subjectCode,
                                chapter = item.chapter,
                                title = item.title,
                                question = item.question,
                                content = item.content,
                                sourceMode = item.sourceMode,
                                citations = item.citations,
                                bookmarked = item.bookmarked
                            )
                        },
                        onToggleBookmark = viewModel::toggleBookmarkSavedItem,
                        onDeleteSavedItem = viewModel::deleteSavedItem
                    )
                    AppSection.FORMULA_LIBRARY -> FormulaLibraryScreen(
                        bookmarkedFormulas = bookmarkedFormulas,
                        onToggleBookmark = viewModel::toggleFormulaBookmark,
                        onOpenCalculator = { subjCode, calcType ->
                            viewModel.updateMathInput(
                                subjectCode = subjCode,
                                problem = mathState.problemInput,
                                sourceMode = mathState.sourceMode,
                                calcType = calcType
                            )
                            currentSection = AppSection.MATH_SOLVER
                        }
                    )
                    AppSection.EXAM_PREP -> ExamPrepScreen(
                        state = examState,
                        onUpdateConfig = viewModel::updateExamConfig,
                        onGenerateExam = viewModel::generateExamPractice,
                        onToggleReveal = viewModel::toggleExamAnswerReveal,
                        onToggleSelfCorrect = viewModel::toggleExamSelfCorrect,
                        onFinishExam = viewModel::finishModelTest
                    )
                    AppSection.AI_QUIZ -> AiQuizScreen(
                        state = quizState,
                        onUpdateConfig = viewModel::updateQuizConfig,
                        onStartQuiz = viewModel::startQuiz,
                        onSelectAnswer = viewModel::selectQuizAnswer,
                        onSubmitQuestion = viewModel::submitQuizQuestion,
                        onMoveIndex = viewModel::moveToQuizIndex,
                        onFinishQuiz = viewModel::finishAndSaveQuiz
                    )
                    AppSection.PROGRESS -> ProgressScreen(
                        profile = profile,
                        subjectProgress = subjectProgress,
                        quizResults = quizResults,
                        recentActivity = recentActivity
                    )
                    AppSection.SETTINGS -> SettingsScreen(
                        profile = profile,
                        themePreference = themePreference,
                        onThemeChange = onThemeChange,
                        onSaveStudyPrefs = viewModel::updateProfileGoalAndSource,
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        }
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(268.dp)) {
                        DrawerHeader()
                        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                            AppSection.entries.forEach { sec ->
                                NavigationDrawerItem(
                                    selected = currentSection == sec,
                                    onClick = { navigateTo(sec) },
                                    icon = { Icon(sec.icon, contentDescription = null) },
                                    label = {
                                        Text(
                                            text = sec.titleEn,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            ) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "${currentSection.titleEn} • ${currentSection.titleBn}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        screenContent()
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(288.dp)) {
                        DrawerHeader()
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp)
                        ) {
                            AppSection.entries.forEach { sec ->
                                NavigationDrawerItem(
                                    selected = currentSection == sec,
                                    onClick = {
                                        navigateTo(sec)
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = { Icon(sec.icon, contentDescription = null) },
                                    label = {
                                        Text("${sec.titleEn} (${sec.titleBn})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    },
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .testTag("nav_drawer_${sec.name.lowercase()}")
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            ) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_menu_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open navigation menu")
                                }
                            },
                            title = {
                                Text(
                                    text = currentSection.titleEn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    bottomBar = {
                        val bottomTabs = listOf(
                            AppSection.DASHBOARD,
                            AppSection.SUBJECTS,
                            AppSection.AI_TEACHER,
                            AppSection.MATH_SOLVER,
                            AppSection.BOOKS_AND_NOTES
                        )
                        NavigationBar {
                            bottomTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentSection == tab,
                                    onClick = { navigateTo(tab) },
                                    icon = { Icon(tab.icon, contentDescription = tab.titleEn) },
                                    label = {
                                        Text(
                                            text = when (tab) {
                                                AppSection.DASHBOARD -> "Home"
                                                AppSection.SUBJECTS -> "Subjects"
                                                AppSection.AI_TEACHER -> "Teacher"
                                                AppSection.MATH_SOLVER -> "Math"
                                                AppSection.BOOKS_AND_NOTES -> "Books"
                                                else -> tab.titleEn
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        screenContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "BBA ACCOUNTING AI",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "NU Bangladesh • 3rd Year Honours",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()
    }
}
