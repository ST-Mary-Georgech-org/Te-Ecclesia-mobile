package com.teEcclesia.exams.presentation.screen.takeExam

import androidx.navigation3.runtime.NavKey
import com.teEcclesia.designsystem.navigation.DispatcherProvider
import com.teEcclesia.designsystem.navigation.ResultStore
import com.teEcclesia.designsystem.navigation.SnackBarEvent
import com.teEcclesia.designsystem.navigation.SnackBarManager
import com.teEcclesia.designsystem.navigation.effector.Effect
import com.teEcclesia.designsystem.navigation.effector.Effector
import com.teEcclesia.exams.domain.model.LocalExamAnswer
import com.teEcclesia.exams.domain.model.LocalExamDraft
import com.teEcclesia.exams.domain.model.LocalExamDraftStatus
import com.teEcclesia.exams.domain.model.QuestionType
import com.teEcclesia.exams.domain.model.ResourceLinkInteractionType
import com.teEcclesia.exams.domain.model.TakeExam
import com.teEcclesia.exams.domain.model.TakeExamQuestion
import com.teEcclesia.shared.domain.config.AppFlavorConfig
import com.teEcclesia.shared.domain.utils.getNow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class TakeExamViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var defaultTestDispatcher: TestDispatcher
    private lateinit var snackBarManager: SnackBarManager

    @BeforeTest
    fun setup() {
        testDispatcher = UnconfinedTestDispatcher()
        defaultTestDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        snackBarManager = SnackBarManager()
        stopKoin()
        startKoin {
            modules(
                module {
                    single<Effector> {
                        object : Effector {
                            override val effect: Flow<Effect> = emptyFlow()
                            override suspend fun navigate(route: NavKey, forceNavigate: Boolean) = Unit
                            override suspend fun popBackStack() = Unit
                            override suspend fun resetTo(route: NavKey, forceNavigate: Boolean) = Unit
                            override suspend fun resetTo(routes: List<NavKey>, forceNavigate: Boolean) = Unit
                        }
                    }
                    single { snackBarManager }
                    single { ResultStore() }
                    single<DispatcherProvider> {
                        object : DispatcherProvider {
                            override val main: CoroutineDispatcher = testDispatcher
                            override val io: CoroutineDispatcher = testDispatcher
                            override val default: CoroutineDispatcher = defaultTestDispatcher
                        }
                    }
                }
            )
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `countdown uses effectiveEndAt even when exam endAt is in the past`() = runTest(testDispatcher) {
        val nowInstant = Clock.System.now()
        val pastEndAt = (nowInstant - 10.minutes).toLocalDateTime(TimeZone.currentSystemDefault())
        val futureEffectiveEndAt = (nowInstant + 30.minutes).toLocalDateTime(TimeZone.currentSystemDefault())
        val exam = createExam(endAt = pastEndAt, effectiveEndAt = futureEffectiveEndAt)
        val repo = FakeExamRepository(takeExam = exam)

        val vm = createViewModel(repo)
        val remaining = vm.state.value.remainingSeconds
        assertNotNull(remaining)
        assertTrue(remaining > 25 * 60L, "Expected remaining seconds > 1500, got $remaining")
        assertFalse(vm.state.value.isSubmitting)
    }

    @Test
    fun `onOpenResourceUrl exempts single return without incrementing leaveCount or reshuffling`() = runTest(testDispatcher) {
        val exam = createExam()
        val repo = FakeExamRepository(takeExam = exam)
        val vm = createViewModel(repo)
        val initialOrder = vm.state.value.exam?.questions?.map { it.id }

        vm.onOpenResourceUrl()
        assertTrue(vm.state.value.isOpeningResourceUrl)
        assertNotNull(vm.state.value.resourceLinkOpenedAt)
        assertEquals(1, repo.recordedInteractions.size)
        assertEquals(ResourceLinkInteractionType.OPENED, repo.recordedInteractions.first().first)

        vm.onReturnedFromBackground()
        assertFalse(vm.state.value.isOpeningResourceUrl)
        assertEquals(0, vm.state.value.leaveCount)
        assertEquals(initialOrder, vm.state.value.exam?.questions?.map { it.id })
    }

    @Test
    fun `subsequent unexempted return increments leaveCount and reshuffles questions while preserving answers`() = runTest(testDispatcher) {
        val exam = createExam()
        val repo = FakeExamRepository(takeExam = exam)
        val vm = createViewModel(repo)
        val initialOrder = vm.state.value.exam?.questions?.map { it.id }
        vm.onTextAnswerChange(101L, "A")

        vm.onOpenResourceUrl()
        vm.onReturnedFromBackground()
        assertEquals(0, vm.state.value.leaveCount)

        vm.onReturnedFromBackground()
        assertEquals(1, vm.state.value.leaveCount)
        val newOrder = vm.state.value.exam?.questions?.map { it.id }
        assertNotEquals(initialOrder, newOrder)
        assertEquals("A", vm.state.value.answers[101L]?.text)
    }

    @Test
    fun `app kill draft recovery reshuffles questions and preserves answers by questionId`() = runTest(testDispatcher) {
        val exam = createExam()
        val initialOrder = exam.questions.map { it.id }
        val existingDraft = LocalExamDraft(
            userId = "user-1",
            exam = exam,
            answers = mapOf(
                102L to LocalExamAnswer(
                    questionId = 102L,
                    text = "Saved essay answer",
                    selectedBoolean = null,
                    selectedOptionIds = emptyList(),
                    matchedPairs = emptyMap(),
                    orderedOptionIds = emptyList(),
                    blankAnswers = emptyMap(),
                    uploadedFileRelativePath = null,
                    uploadedFileUrl = null,
                    uploadedFileName = null,
                    uploadedFileMimeType = null,
                    uploadedFileSizeBytes = null,
                    audioDurationSeconds = null,
                    pendingMedia = null
                )
            ),
            backgroundLeaveCount = 0,
            killCount = 0,
            isSessionActive = true,
            status = LocalExamDraftStatus.IN_PROGRESS,
            pendingSubmissionReason = null,
            pendingSubmittedAt = null,
            resourceLinkOpenedAt = null,
            resourceLinkCopiedAt = null,
            lastUpdatedAt = getNow()
        )
        val repo = FakeExamRepository(takeExam = exam, localDraft = existingDraft)

        val vm = createViewModel(repo)
        assertEquals(1, vm.state.value.killCount)
        assertEquals("Saved essay answer", vm.state.value.answers[102L]?.text)
        assertNotEquals(initialOrder, vm.state.value.exam?.questions?.map { it.id })
    }

    @Test
    fun `silent resource tracking swallows network errors without emitting error snackbar`() = runTest(testDispatcher) {
        val exam = createExam()
        val repo = FakeExamRepository(
            takeExam = exam,
            interactionFailure = RuntimeException("Network offline")
        )
        val vm = createViewModel(repo)

        val emittedEvents = mutableListOf<SnackBarEvent>()
        val collectJob = launch(testDispatcher) {
            snackBarManager.snackBarEvent.collect { emittedEvents.add(it) }
        }

        vm.onOpenResourceUrl()
        assertNotNull(vm.state.value.resourceLinkOpenedAt)
        assertNotNull(repo.localDraft?.resourceLinkOpenedAt)
        assertTrue(emittedEvents.none { !it.isSuccess })

        collectJob.cancel()
    }

    private fun createViewModel(repo: FakeExamRepository): TakeExamViewModel {
        return TakeExamViewModel(
            examId = 1L,
            examTitle = "Test Exam",
            isPreview = false,
            examRepository = repo,
            appFlavorConfig = AppFlavorConfig(
                isDebug = true,
                isKidsVersion = false,
                isCameraSupported = false,
                isIdentityDocumentUploadEnabled = false
            )
        )
    }

    private fun createExam(
        endAt: LocalDateTime? = null,
        effectiveEndAt: LocalDateTime? = null
    ): TakeExam {
        val nowInstant = Clock.System.now()
        val start = (nowInstant - 30.minutes).toLocalDateTime(TimeZone.currentSystemDefault())
        val resolvedEnd = endAt ?: (nowInstant + 30.minutes).toLocalDateTime(TimeZone.currentSystemDefault())
        val resolvedEffectiveEnd = effectiveEndAt ?: resolvedEnd
        return TakeExam(
            id = 1L,
            attemptId = "attempt-1",
            title = "Test Exam",
            description = "Instructions",
            totalScore = 30.0,
            showQuestionPoints = true,
            startAt = start,
            endAt = resolvedEnd,
            durationMinutes = 60,
            startedAt = start,
            effectiveEndAt = resolvedEffectiveEnd,
            resourceUrl = "https://example.com/study-guide",
            resourceLabel = "Study Guide",
            questions = listOf(
                createQuestion(101L, 1),
                createQuestion(102L, 2),
                createQuestion(103L, 3)
            )
        )
    }

    private fun createQuestion(id: Long, order: Int) = TakeExamQuestion(
        id = id,
        questionType = QuestionType.ESSAY,
        questionText = "Question $id",
        questionOrder = order,
        scaledPoints = 10.0,
        hint = null,
        imageUrl = null,
        options = emptyList(),
        matchingLeftItems = emptyList(),
        matchingRightItems = emptyList(),
        blankCount = 0,
        allowedFileTypes = null,
        maxAudioDurationSeconds = null
    )
}
