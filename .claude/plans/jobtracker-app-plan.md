# JobTracker: implementation plan

Status: **final, all questions answered (section 9)**. No code is written yet.

Rules source: `.claude/rules/*.md`. They were written for the Splitline project, so names are adapted:
`SplitlineApp` → `JobTrackerApp`, `SplitlineTheme` → `JobTrackerTheme`, `splitline.*` convention plugins → `jobtracker.*`,
`RunDatabase` → `JobTrackerDatabase`. Package root stays `com.kiras.<feature>.<layer>`.

---

## 1. Goal

An Android app (Kotlin, Jetpack Compose, Material 3) for tracking job applications:

- A **table** of vacancies with columns:
  1. Country of the vacancy (company)
  2. Company name
  3. Site where the vacancy was found
  4. Link to the vacancy (opens in the browser)
  5. CV: an attached file that opens directly from the app
  6. Extra (Q8): position title, date applied, salary, notes
- Per-vacancy **progress checkboxes**: CV sent, 1st stage, 2nd stage, final stage, offer, plus a **Rejected** flag.
- **Add / edit / delete** vacancies.
- **Export to Excel** (`.xlsx`) of all data.
- **Response diagram**: pie chart of interview-stage proportions, with a **country filter**.

## 2. Current project state

- Single `:app` module from the Android Studio template (`com.kiras.jobtracker`), AGP 9.4.1, Kotlin 2.2.10,
  Compose BOM 2026.02.01, minSdk 28, target/compile SDK 37, Java 11.
- No `build-logic`, no Koin, Room, Navigation or serialization yet.
- The template `ui/theme` package in `:app` moves to `:core:presentation:designsystem`.

## 3. Module structure (per `module-structure.md`)

```
build-logic/convention
  jobtracker.android.application.compose   -> :app
  jobtracker.android.library               -> :data, :database
  jobtracker.android.library.compose       -> core UI modules
  jobtracker.android.feature.ui            -> :presentation
  jobtracker.android.room                  -> modules using JobTrackerDatabase / DAOs
  jobtracker.jvm.library                   -> :domain

:app                                  JobTrackerApp (startKoin), MainActivity, NavigationRoot, appModule
:core:domain                          Result, EmptyResult, DataError (Local), Error, util
:core:database                        JobTrackerDatabase, entity/VacancyEntity, dao/VacancyDao
:core:presentation:designsystem       JobTrackerTheme, Color.kt, Typography, Icons.kt, shared components
:core:presentation:ui                 UiText, ObserveAsEvents, DataError.asUiText(), shared formatters, error strings

:vacancy:domain                       Vacancy, InterviewStage, StageProgression, CvFile, VacancyRepository, CvFileStorage, VacancyExporter
:vacancy:data                         VacancyRepositoryImpl, InternalCvFileStorage, XlsxVacancyExporter, mappers, di/vacancyDataModule
:vacancy:presentation                 vacancy_list (table), vacancy_edit (add/edit), util/Routes.kt, di/vacancyPresentationModule

:statistics:domain                    StageStatistics model, StatisticsRepository
:statistics:data                      StatisticsRepositoryImpl (reads VacancyDao), di/statisticsDataModule
:statistics:presentation              statistics screen (pie chart + country filter), components/PieChart.kt
```

Dependency rules: presentation never depends on data, features never depend on each other.
`statistics` reads the same Room table through `:core:database`, so it does not import `vacancy`.
Because of that, the stage-derivation logic needed by both features (`InterviewStage`, "furthest stage")
goes to `:core:domain` instead of `:vacancy:domain`.

Not created: `:core:data` (nothing shared yet; add when needed).

## 4. Domain model (`:vacancy:domain`)

```
typealias VacancyId = String          // UUID

data class Vacancy(
    id: VacancyId,
    countryCode: String,              // ISO 3166-1 alpha-2, e.g. "DE"; shown as flag + name (Q3)
    companyName: String,
    positionTitle: String,
    sourceSite: String,               // free text, e.g. "LinkedIn" (Q4)
    link: String,
    cv: CvFile,                       // required (Q13)
    appliedDate: LocalDate?,
    salary: String?,                  // free text, e.g. "70-80k EUR gross" (Q12)
    notes: String?,
    isCvSent: Boolean,
    isFirstStagePassed: Boolean,
    isSecondStagePassed: Boolean,
    isFinalStagePassed: Boolean,
    hasOffer: Boolean,
    isRejected: Boolean,
    createdAt: Instant,
    updatedAt: Instant
)

data class CvFile(displayName, mimeType, sizeBytes)        // file lives in app storage

enum class InterviewStage { NOT_SENT, CV_SENT, FIRST_STAGE, SECOND_STAGE, FINAL_STAGE, OFFER }
```

- Stages are a **linear funnel** (Q2): checking a stage also checks all earlier ones; unchecking a stage also
  unchecks all later ones. Logic lives in a domain class `StageProgression` (pure Kotlin, unit-testable).
- `isRejected` is a separate flag: the process ended at the current stage. Allowed at any stage except Offer;
  shown in the table and the chart.
- `Vacancy.currentStage()`: the furthest checked stage. Used by the chart and as a status column.
- Errors: `DataError.Local` with `DISK_FULL`, `FILE_NOT_FOUND`, `FILE_TOO_LARGE`, `UNKNOWN` (extended as needed).
- No use cases unless real logic appears (per `domain-layer.md`). Candidate: `ExportVacanciesUseCase` only if
  export combines more than the repository; ask before adding.

## 5. Data layer

### Room (`:core:database`)
- `VacancyEntity` (stage booleans + rejected as columns, CV columns, applied date as epoch day),
  `VacancyDao` with `Flow<List<VacancyEntity>>` observe query, upsert, delete, `observeCountries()`.
- Mappers in `mappers/VacancyEntityMappers.kt` (`toVacancy()`, `toVacancyEntity()`).
- Rule says "every query filters by userId": the app is local single-user (Q1), so there is no `userId`,
  no login and no sync.
- Room schema export enabled from version 1 for future migrations.

### CV files (`InternalCvFileStorage`)
- **One file per vacancy** (Q6). Pick with `ActivityResultContracts.OpenDocument` (PDF, DOC, DOCX).
- Copy the bytes into `filesDir/cvs/<uuid>.<ext>` (random name, so a newly picked file can be staged before
  the vacancy is saved) so the file stays available even if the original
  is moved or deleted.
- Open with `Intent.ACTION_VIEW` through a `FileProvider` URI + `FLAG_GRANT_READ_URI_PERMISSION`.
  If no viewer app is installed → `XEvent.ShowError(UiText)`.
- CV is required (Q13), so it can be replaced but not removed. Replacing deletes the old file; deleting a
  vacancy deletes its file after the undo window.

### Excel export (`XlsxVacancyExporter`)
- Saved automatically to **Downloads** (Q7) as `JobTracker_<yyyy-MM-dd_HH-mm>.xlsx`:
  - API 29+: `MediaStore.Downloads` insert (no permission needed).
  - API 28 (minSdk): `WRITE_EXTERNAL_STORAGE` with `maxSdkVersion="28"`, requested at runtime only on API 28,
    file written to `Environment.DIRECTORY_DOWNLOADS`.
- After export a snackbar shows "Saved to Downloads" with a **Share** action (`ACTION_SEND` chooser with the
  file URI + `FLAG_GRANT_READ_URI_PERMISSION`).
- Columns: Country, Company, Position, Site, Link (hyperlink), Date applied, Salary, CV file name,
  CV sent, 1st stage, 2nd stage, Final stage, Offer, Rejected, Current stage, Notes, Created, Updated.
  Booleans written as Yes/No. Header row bold + frozen, autofilter.
- Library: **fastexcel** (`org.dhatim:fastexcel`), small and pure Java. Apache POI is avoided: very large and has
  known Android problems. Fallback if fastexcel fails on Android: write SpreadsheetML by hand via `ZipOutputStream`.
- Runs on `Dispatchers.IO`; launched on the application `CoroutineScope` so it finishes if the screen closes.

## 6. Presentation (MVI, per `presentation-mvi.md`)

### Navigation (`NavigationRoot` in `:app`)
`VacancyGraphRoute` → `VacancyListRoute` (start), `VacancyEditRoute(vacancyId: String?)`;
`StatisticsGraphRoute` → `StatisticsRoute`. A **bottom navigation bar** (Q6b) switches Table ↔ Statistics;
it is hidden on the edit screen. The bottom bar lives in `:app` (`NavigationRoot`), since it spans both features.

### `vacancy_list` (the table)
- Layout (Q9): horizontally scrollable table, Company column pinned on the left.
- Compose has no data-table widget: `LazyColumn` of rows; header + every row share one horizontal `ScrollState`
  so columns stay aligned.
- Cells: country flag + name, company, position, site, link (tap → browser), date applied, salary,
  CV (tap → open file; empty → attach), 5 stage checkboxes editable inline (`OnStageToggle`, linear funnel),
  Rejected toggle. Notes are shown only on the edit screen (too long for a cell).
- Row tap → edit screen; swipe or long-press → delete with undo snackbar.
- Top bar: Export to Excel. FAB: add vacancy.
- Country filter (Q8b): a row of flag chips above the table ("All" + every country that has vacancies).
  No search or sorting in v1; rows ordered by `createdAt` descending.

### `vacancy_edit`
- Form: country picker (searchable list of flag + English name, from `Locale.getISOCountries()`; flag emoji
  built from the ISO code), company, position title, site (free text), link (URL validation),
  date applied (Material 3 `DatePicker`), salary (free text), notes (multiline), CV attach/replace,
  stage checkboxes, Rejected. Save / Delete.
- Required fields (Q13): company, country, link, CV. Save is disabled until all four are valid.
- Add mode: stage checkboxes and Rejected are shown **disabled**. They become enabled only once the vacancy
  is saved (edit mode and the table). A new vacancy therefore always starts at `NOT_SENT`.
- `SavedStateHandle` keeps the form across process death.

### `statistics`
- Pie chart drawn with Compose `Canvas` (no chart library needed: one pie), legend with count + percent.
- Slices (Q5): Not sent, CV sent, 1st stage, 2nd stage, Final stage, Offer, and **Rejected as its own slice**.
  A rejected vacancy counts only in Rejected, not in the stage where it stopped. Empty slices are hidden.
- Country filter: "All countries" + one flag chip per country that has vacancies.
- Empty state when no vacancies match.

### Design system
- Material 3, light + dark theme following the system (Q10), `MaterialTheme.colorScheme` only.
- **Default system font** (Q10): `Typography` in the design system uses `FontFamily.Default` (no Poppins);
  typography roles only, no `.sp` outside `Typography`.
- English only: one `strings.xml` per module, no translations.
- Shared components (used by both features) go to `:core:presentation:designsystem/components`.

## 7. Dependencies to add (`libs.versions.toml`)

Koin (core, android, compose, compose-viewmodel), Room (runtime, ktx, compiler via KSP), KSP plugin,
Navigation Compose, kotlinx-serialization (plugin + json), `java.time` (minSdk 28 allows it), fastexcel.
Test: JUnit4 + kotlinx-coroutines-test (per `testing.md`).

## 8. Implementation order

1. ✅ `build-logic` convention plugins + version catalog; split `:app` into the module layout.
2. ✅ `:core:domain`, `:core:presentation:ui`, `:core:presentation:designsystem` (move theme).
3. ✅ `:core:database` (entity, DAO, database) + Koin `coreDatabaseModule`.
4. ✅ `:vacancy` domain/data: repository, CV storage, FileProvider.
5. ✅ `vacancy_list` table screen + `vacancy_edit` screen + navigation.
6. ✅ Excel export.
7. ✅ `:statistics` feature: pie chart + country filter.
8. ✅ Polish: empty states, error snackbars, dark theme check, strings.
9. ✅ Tests (JVM unit tests, `./gradlew test`).

## 9. Decisions

| # | Topic | Decision |
|---|-------|----------|
| Q1 | Users / sync | One local user. No login, no cloud sync or backup |
| Q2 | Stages | Linear funnel with auto-check, plus a separate Rejected flag |
| Q3 | Country | Searchable picker from the ISO list, shown as flag + name. No "Remote" option |
| Q4 | Site | Free text |
| Q5 | Pie chart | Rejected is its own slice. Country filter uses flag chips |
| Q6 | CV | One file per vacancy, copied into app storage. PDF / DOC / DOCX |
| Q6b | Navigation | Bottom bar: Table / Statistics |
| Q7 | Excel | Saved automatically to Downloads, with a Share action afterwards |
| Q8 | Extra fields | Position title, date applied, salary, notes |
| Q8b | Table tools | Country filter only (no search or sorting in v1) |
| Q9 | Table layout | Horizontally scrollable table, Company column pinned |
| Q10 | Look | Default system font, English only, light + dark theme (follows system) |
| Q11 | Tests | Later, not in v1 |
| Q12 | Salary | Free text |
| Q13 | Required fields | Company, country, link, CV. Stage checkboxes are disabled until the vacancy is created |

## 10. Implementation notes (deviations from the sections above)

- Step 4: stage flags live in `StageProgress` (`:core:domain`, package `stage`) instead of separate booleans on
  `Vacancy`; `Vacancy.progress: StageProgress`. `StageProgression` (toggle / setRejected) is there too, so
  `:statistics` can reuse it without depending on `:vacancy`.
- Step 4: CV files are limited to 20 MB. Unreferenced files in `filesDir/cvs` older than 24 h are removed by
  `VacancyRepository.deleteUnusedCvFiles()` (call it when the table screen starts).
- Step 4: the FileProvider is a subclass `CvFileProvider` (authority `<applicationId>.cv_file_provider`), so the
  Excel export can add its own provider in step 6 without a manifest merge conflict.
- Step 4: new `DataError.Local` cases `FILE_ACCESS_FAILED`, `UNSUPPORTED_FILE_TYPE`.
- Step 5: `deleteVacancy` removes only the row; the CV file stays so Undo can restore the vacancy, and
  `deleteUnusedCvFiles()` (run when the table screen starts) removes it later. Undo re-inserts the deleted vacancy.
- Step 5: delete in the table is a long-press menu (no swipe: it would fight the horizontal table scroll);
  the edit screen has a Delete icon with a confirmation dialog.
- Step 5: the bottom navigation bar (Table / Statistics) is added in step 7, together with the Statistics screen.
- Step 5: `CountryUi` + country formatters live in `:core:presentation:ui` (also used by statistics).
- Step 5: `XScreen` takes a `SnackbarHostState` besides `state` and `onAction` (needed for Undo snackbars).
- Step 5: the CV FileProvider needs the `FILE_PROVIDER_PATHS` meta-data in the manifest; the static
  `FileProvider.getUriForFile` does not read the subclass constructor's resource id.
- Step 6: export lives in `VacancyRepository.exportVacancies()` (no use case): `XlsxVacancyWriter` (fastexcel 0.20.4,
  Java 8 bytecode, OK on API 28) + `DownloadsFileWriter` (MediaStore on API 29+, public Downloads + FileProvider on 28).
  File name `JobTracker_yyyy-MM-dd_HH-mm-ss.xlsx`; header row + Company column frozen, autofilter, link as hyperlink.
- Step 6: one provider `VacancyFileProvider` (authority `<applicationId>.vacancy_file_provider`) serves CV files and,
  on API 28, the exported file. `WRITE_EXTERNAL_STORAGE` (maxSdk 28) is requested only on API 28 when exporting.
- Step 6: the share intent carries the file URI as `ClipData` so the share sheet can read the file name.
- Step 7: statistics domain = `ResponseSlice` (6 stages + REJECTED), `ResponseStatistics`, `ResponseStatisticsCalculator`
  (rejected counts only in REJECTED), `StatisticsRepository` (reads `VacancyDao` directly, no dependency on `:vacancy`).
- Step 7: chart colors = dataviz reference categorical palette slots 1–7 in fixed order per slice (light and dark
  variants), provided by `LocalChartSeriesColors` from `JobTrackerTheme`. The validator could not be run (no Node.js);
  the palette's adjacent pairs are pre-validated, the donut wrap-around pair (violet/blue) is not, so slices have
  2dp surface gaps and the legend shows label + count + percent.
- Step 7: the country chip row moved to the design system as generic `FilterChipRow` + `FilterChipOption`
  (used by both features). The statistics screen has no `XEvent` (no one-shot events).
- Step 7: bottom bar (`BottomNavigationBar` in `:app`) is shown only on the table and statistics screens;
  `NavigationRoot` consumes its insets so inner Scaffolds don't add a second bottom gap.
- Step 8: lint is clean of errors (`./gradlew lintDebug`): event handlers read strings via `LocalResources`, `UiText.asString`
  takes `Resources`, "N vacancies" uses plurals, `toUri()` from core-ktx, redundant activity label removed.
- Step 8: window background matches the theme in light and dark (`values-night/themes.xml`), no white flash on start.
- Step 8: table checkboxes have TalkBack labels ("<stage>, <company>"); "Date applied" only allows today or earlier.
- Step 8: verified on emulator: phone layout (1080x2400), edit of an existing vacancy, date picker, link opening,
  form restore after process death.
- Step 9: 58 unit tests (JUnit4 + runTest, hand-written fakes): `StageProgressionTest`, `StageProgressTest`,
  `ResponseStatisticsCalculatorTest`, `LinkValidationTest`, `VacancyListViewModelTest`, `VacancyEditViewModelTest`,
  `StatisticsViewModelTest`. Fakes in `fakes/`, `MainDispatcherRule` + test data factory in `testutil/`.
- Step 9: link validation moved from `android.util.Patterns` to pure Kotlin (`util/LinkValidation.kt`, `java.net.URI`).
- Step 9: `VacancyEditViewModel` reads its id with `savedStateHandle.get(VacancyEditRoute::vacancyId.name)` instead of
  `toRoute()`, because `toRoute()` builds an `android.os.Bundle` that is not available in JVM unit tests.
- Not covered: Room DAO and repository/file storage/export (need instrumented tests on a device), Compose UI tests.

## 11. Changes after v1

- "Recruiter contacted me first" (`Vacancy.isRecruiterContact`): checkbox on the add/edit form above the link field.
  When checked, the vacancy link is optional (saved as an empty string and can be added later); a link that is typed
  must still be valid. CV stays required. Shown as a read-only "Recruiter" column (✓) in the table and a
  "Recruiter contacted first" Yes/No column in the Excel export; no link button / hyperlink when the link is empty.
  Room schema v2 with `AutoMigration(1 → 2)` (column default 0), verified on existing v1 data.
