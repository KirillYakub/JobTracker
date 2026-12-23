# Daily tasks, redesign and Moko: implementation plan

## 1. Design system ("Sunny desk minimal", canvas https://claude.ai/artifact/3msoGND4Dp3B7uP8sE6Fgo)
- `Color.kt`/`Theme.kt`: primary Grape #6B63C7, secondary Tangerine #F2A488, tertiary Mint #7CC2A0, Sunflower #F4D58A, background Cream #FBF7F0, onSurface Ink #2E2A35, pale containers #EEECFA / #FCEDE6 / #E6F4EC / #FCF3DC; dark scheme on #1C1724.
- `Typography.kt`: Fredoka (display/headline/title) + Nunito (body/label) as font resources, Medium (500) only.
- Shapes: 22dp cards, pill buttons, arch FAB; 1dp borders, 8dp progress lines, light FAB shadow.
- Rating color tokens (Bad tangerine, Normal sunflower, Good mint, Excellent grape).
- Restyle existing screens: vacancy list as cards with a 5-step stage bar; bottom bar with 4 tabs (Vacancies, Tasks, Stats, Rewards).

## 2. Tasks feature (`:tasks:domain`, `:tasks:data`, `:tasks:presentation`)
- Domain: `DailyTask` (date, title, note, isTimed, targetMinutes, accumulatedMillis, runningSinceMillis, completion note), `TaskProgressCalculator` (uncapped %, done at >= 100% or when checked), `TaskRating` (Bad < 50%, Normal 50%, Good 75%, Excellent 100%), `PeriodSummaryCalculator` (week/month: planned, done, skipped, tracked time, avg %, ratings, per day), `DailyTaskRepository`, `ReminderScheduler`, `TaskBackupRepository`.
- Timer: no foreground service; elapsed derived from `runningSinceMillis`; never stops by itself; stop/resume; one running task at a time; time past midnight counts for the start day.
- Data: `DailyTaskEntity` + `DailyTaskDao` in `:core:database` (DB v4, `AutoMigration(3, 4)`), `DailyTaskRepositoryImpl`, mappers, separate task backup file (`TaskBackupDto`, SAF export/import).
- Reminders (WorkManager): 18:00, then hourly until 23:00 while tomorrow has no task; week (Sunday) and month (last day) result notifications; `POST_NOTIFICATIONS` request.
- Presentation: `daily_tasks/` (today/tomorrow/date, add/edit dialog, timer controls, `TaskProgressLine`), `task_timer/`, `task_summary/` (week/month); routes in `util/Routes.kt`, deep links in `NavigationRoot`.

## 3. Moko companion (`:companion:domain`, `:companion:data`, `:companion:presentation`)
- Look: plush purple monster drawn in Compose (gradients, fuzzy edge, small tuft, original belly patch); `MokoAvatar(mood, ...)` in `:core:presentation:designsystem`.
- Mouths: cat "w" default, tiny "o" for surprise, open smile for exciting moments (e.g. after the name is entered).
- Moods: happy, focused/studying, proud, bored, cheering up, sleepy, surprised, excited; picked by a domain `MokoMoodCalculator` from tasks and vacancies.
- First launch (mandatory, no skip): slides in from off-screen, says hello in chat bubbles, asks the name (required), then a step-by-step tour pointing at: add vacancy, change stage, vacancy menu (export/backup), add task, timer and progress line, 18:00 reminder + permission, Stats, Rewards.
- Scripted bubbles with buttons only, offline, English only; name and onboarding-done flag stored locally.
- After onboarding: small avatar on screens + special moments (empty states, timer, reminders, results). Timer: studying pose only.
- Not now: achievements, Moko's room.

## 4. Order of work
1. Design system tokens, fonts, shapes; restyle vacancies, statistics, rewards, bottom bar.
2. Tasks domain + data + DB migration + tests.
3. Tasks screens, timer, summary; reminders and notifications; task backup.
4. Moko drawing and animations; onboarding flow; avatar and special moments.

## 5. Tests
- `TaskProgressCalculatorTest`, `PeriodSummaryCalculatorTest`, `MokoMoodCalculatorTest`, `DailyTasksViewModelTest`, `OnboardingViewModelTest` with fakes in `fakes/` and a fixed `Clock`.
