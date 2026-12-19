# Te-Ecclesia Mobile — Project Map

> Living architectural reference for `Te-Ecclesia-mobile`. Read this FIRST before exploring the codebase. Update this file whenever you add, rename, or remove modules, routes, screens, DI bindings, or shared utilities.

---

## 1. Module Inventory (`settings.gradle.kts`)

| Feature / Layer | Modules | Purpose |
| --- | --- | --- |
| **App Shell** | `:teEcclesiaApp`, `:androidShared`, `:androidApp`, `:androidAppKids` | App entry point, Nav3 host, Koin assembly, Android/iOS & Kids flavor wrappers |
| **Design System** | `:designSystem` | `Theme` (`Theme.colorScheme`/`Theme.typography`), reusable components, strings (`values/strings.xml` + `values-ar/strings.xml`), utils |
| **Shared** | `:shared:sharedDomain`, `:shared:sharedData` | `BaseRepository` (`tryToExecute`), `PageQuery`, `BasePagedData`, `AppFlavorConfig`, shared exceptions |
| **Logging** | `:logging` | Logging setup & `loggingModule` |
| **Lookups** | `:lookups:lookupsDomain`, `:lookups:lookupsData` | Deacons school levels, years, educational stages |
| **Home** | `:home:homeApi`, `:home:homePresentation` | Home screen & dashboard |
| **Identity** | `:identity:identityApi`, `:identity:identityDomain`, `:identity:identityData`, `:identity:identityPresentation` | Auth, registration/deletion/edit requests, profile, attendance, admin settings |
| **Notifications** | `:notifications:notificationsApi`, `:notifications:notificationsDomain`, `:notifications:notificationsData`, `:notifications:notificationsPresentation` | Notifications list & admin push notification sender |
| **Exams** | `:exams:examsApi`, `:exams:examsDomain`, `:exams:examsData`, `:exams:examsPresentation` | Online & direct-grade exams, question bank, topics/lessons, grading, insights, gradebook, Excel export/import, offline Room draft cache |
| **Materials** | `:materials:materialsApi`, `:materials:materialsDomain`, `:materials:materialsData`, `:materials:materialsPresentation` | Study materials, attachments, offline media cache, storage usage, activity log, insights |

---

## 2. Mandatory Wiring Checklists

### Adding a New Screen / Route (Nav3)
1. **Route**: Declare `@Serializable data class/object MyRoute(...) : NavKey` in `<feature>/<feature>Api/.../Routes.kt`.
2. **Nav3 Entry**: Register `entry<MyRoute> { ... }` in `<feature>/<feature>Presentation/.../api/<Feature>FeatureApiImpl.kt`.
3. **Nav3 Polymorphic Serializer (CRITICAL — runtime crash if missed)**: Register `subclass(MyRoute::class, MyRoute.serializer())` in `teEcclesiaApp/src/commonMain/kotlin/com/teEcclesia/util/buildNavigationSerializerConfig.kt`.
4. **Koin DI**: Register `viewModel { ... }` in `<feature>/<feature>Presentation/.../di/<feature>PresentationModule.kt` (assembled in `teEcclesiaApp/.../di/appModule.kt`).
5. **Bottom Bar Visibility**: If it is a root tab or hides/shows the bottom bar, update `teEcclesiaApp/src/commonMain/kotlin/com/teEcclesia/appEntryPoint/EntryPoint.kt` and `AppBottomNavigationBar.kt`.
6. **4-File Screen Pattern**: `MyScreen.kt`, `MyViewModel.kt`, `MyUiState.kt`, `MyInteractionListener.kt` (no default listener method bodies, `private @Preview` wrapped in `Theme`).

### Adding a New DTO & Repository Method
1. **Domain Model**: 1 class/enum per file in `<feature>Domain/.../model/` (NO default argument values).
2. **Repository Interface**: Declare method in `<feature>Domain/.../repository/` (NO default parameter values; paginated methods use `PageQuery`).
3. **DTO + Colocated Mapper**: 1 DTO class per file in `<feature>Data/.../dataSource/remote/dto/` with `@SerialName("...")` on every property. Put `toDomain()` / `toDto()` extension functions **in the same DTO file** (never in a separate `*Mapper.kt`).
4. **Repository Impl**: Implement using `BaseRepository.tryToExecute { ... }`.

### Adding Strings
- Add identical keys to BOTH `designSystem/src/commonMain/composeResources/values/strings.xml` (English) and `values-ar/strings.xml` (Arabic).
- Use explicit indexed placeholders (`%1$s`, `%2$d`) only; format floats/doubles in Kotlin first; never use backslash-escaped quotes (`\"` / `\'`).

---

## 3. Shared Utilities & Patterns

| Utility / Pattern | Location | Purpose |
| --- | --- | --- |
| `ExcelFileSaver.saveExcelFile(name, bytes)` | `designSystem/.../utils/ExcelFileSaver.kt` | Cross-platform `.xlsx` save via `FileKit.openFileSaver` |
| `FileKit.openFilePicker(...)` | `io.github.vinceglb:filekit-dialogs` | Cross-platform file picker (Android initialized in `MainActivity.kt`) |
| `ExcelFileValidator.validate(name, size)` | `examsDomain/.../validation/ExcelFileValidator.kt` | Validates `.xlsx` extension, non-empty, `<= 5 MB` |
| `DirectGradeValidator.validateScoreInput(...)` | `examsDomain/.../validation/DirectGradeValidator.kt` | Validates numeric score (`0..maxScore`, max 2 decimals) |
| `downloadExcelBytes` / `uploadExcelFile` | `examsData/.../repository/ExamRepositoryImpl.kt` | Ktor `.xlsx` download & multipart upload with `120_000L` ms timeout |
| `UiText` & `getLocalizedErrorMessage(throwable)` | `designSystem/.../utils/UiText.kt`, `getLocalizedErrorMessage.kt` | ViewModel snackbars (`UiText.StringRes`, `UiText.DynamicString`) |
| `BaseViewModel`, `Effector`, `ResultStore` | `designSystem/.../navigation/` | Navigation (`navigate`, `popBackStack("key" to value)`), `createPaginator` |
| `PagedData`, `Paginator`, `PaginationTrigger` | `designSystem/.../utils/pagination/` | Standard pagination contract |
| `OfflineMediaStorage` / `ImageCompressor` | `designSystem/.../utils/` | Offline file caching & JPEG compression |
| `ScreenHeader`, `AppButton`, `FilterChip`, `BottomSheet`, `CustomTextField` | `designSystem/.../components/` | Standard UI components (always use `Theme.colorScheme` / `Theme.typography`) |

---

## 4. Feature Route & Screen Index

### Exams (`exams/examsApi/.../Routes.kt`)
- **Admin**: `AdminExamLevelsRoute`, `AdminLevelExamsRoute`, `AddExamRoute`, `AddEditBankQuestionRoute`, `ManageTopicsRoute`, `AdminExamManagersRoute`, `AdminExamInsightsRoute` (tabs: `INSIGHTS`, `GRADEBOOK`, `SUBMISSIONS`), `AdminExamSubmissionsRoute`, `AdminGradeSubmissionRoute`, `AdminImportDirectGradesRoute`, `AdminImportManualGradesRoute`, `AdminImportQuestionsRoute`.
- **Student**: `MyExamsRoute`, `TakeExamRoute` (with Room offline draft cache), `StudentExamResultRoute`.
- **Refresh Keys**: `AdminExamSubmissionsViewModel.SUBMISSION_GRADED`, `AdminImportDirectGradesViewModel.DIRECT_GRADES_IMPORTED`.

### Materials (`materials/materialsApi/.../Routes.kt`)
- `MyMaterialsRoute`, `MaterialDetailsRoute`, `AdminMaterialEditorRoute`, `AdminMaterialInsightsRoute`, `AdminLevelActivityLogRoute`, `AdminStorageUsageRoute`.

### Identity (`identity/identityApi/.../Routes.kt`)
- Auth: `LoginRoute`, `SignUpRoute`, `VerifyPhoneRoute`, `PendingApprovalRoute`, `ForgotPasswordRoute`, `VerifyPhoneResetPasswordRoute`, `VerifyEmailResetPasswordRoute`, `CreateNewPasswordRoute`, `ForceUpdateRoute`.
- Users & Profile: `ProfileRoute`, `ViewProfileDetailsRoute`, `AdminControlRoute`, `RegistrationRequestsRoute`, `ReviewAndEditRequestRoute`, `DeletionRequestsRoute`, `ReviewDeletionRequestRoute`, `EditSuggestionsRoute`, `AddUserRoute`, `EditUserRoute`, `UsersSearchRoute`.
- Attendance & Lookups: `AttendanceServicesRoute`, `AttendanceEventsRoute`, `AttendanceRegisterRoute`, `AttendanceHistoryRoute`, `AttendanceExportRoute`, `MyAttendanceRoute`, `AcademicYearSettingsRoute`, `DeaconsSchoolLevelsSettingsRoute`, `DeaconsSchoolYearsSettingsRoute`.

### Home & Notifications
- `HomeRoute`, `NotificationsRoute`, `SendNotificationRoute`.

---

## 5. Build & Verification Commands
- Android Debug APK + Detekt: `./gradlew assembleDebug` (also runs `:detekt` across all modules; target 0 code smells).
- Pre-release check: ALWAYS verify `BASE_URL` in `local.properties` (and `iosApp/Configuration/Config.xcconfig` for iOS) points to production HTTPS before any release build.
