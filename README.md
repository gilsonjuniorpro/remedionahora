# Remédio na Hora

**Remédio na Hora** is a Jetpack Compose Android demo for medication reminders. One install lets you switch between **Paciente** and **Cuidador**, with an offline mock backend planned so demos need no cloud account.

Application ID: `com.remdionahora`

> **Phase 1 (today):** Full offline demo loop — Paciente (search/sort/refill/skip/history/status) + Cuidador (search/notes/confirm-all/pending total) + reset/network/CI/About.
> **Phase 2 (later):** swap mock repositories for a real API without rewriting the UI loop.

---

## What the app does

| Role | Available now | Coming next |
|------|---------------|-------------|
| **Paciente** | Medication list + detail, search, sort, refill/skip, history clear, low/out-of-stock/schedule filters, empty/a11y states | Remote reminders / push |
| **Cuidador** | Dependents list + detail, search, sort, pending filter, remote confirm (single + all), notes clear, empty/a11y states | Push / multi-device sync |

The last selected demo profile is persisted with **DataStore** on device.

---

## Screenshots

Captured on a Pixel 10 Pro (`docs/screenshots/`). All images render at the same width in three columns.

| Profile selection | About demo | Paciente · medications |
|:---:|:---:|:---:|
| <img src="docs/screenshots/01-profile-selection.png" width="280" alt="Profile selection"/> | <img src="docs/screenshots/02-about-demo.png" width="280" alt="About demo"/> | <img src="docs/screenshots/03-patient-medications.png" width="280" alt="Paciente medications"/> |

| Paciente · medication detail | Cuidador · dependents | Cuidador · dependent detail |
|:---:|:---:|:---:|
| <img src="docs/screenshots/04-medication-detail.png" width="280" alt="Medication detail"/> | <img src="docs/screenshots/05-caregiver-dependents.png" width="280" alt="Caregiver dependents"/> | <img src="docs/screenshots/06-dependent-detail.png" width="280" alt="Dependent detail"/> |

With a device or emulator connected (API 34+):

```bash
./scripts/capture-demo-screenshots.sh
```

Optional: set `ANDROID_SERIAL` when more than one adb device is attached.

| File | Screen |
|------|--------|
| `docs/screenshots/01-profile-selection.png` | Demo profile selection |
| `docs/screenshots/02-about-demo.png` | About the demo |
| `docs/screenshots/03-patient-medications.png` | Paciente · medication list |
| `docs/screenshots/04-medication-detail.png` | Paciente · medication detail |
| `docs/screenshots/05-caregiver-dependents.png` | Cuidador · dependents list |
| `docs/screenshots/06-dependent-detail.png` | Cuidador · dependent detail |

---

## Architecture

```text
app/
  feature/          # UI + ViewModels by role (patient, caregiver, profile selection)
  core/
    demo/           # Demo session, reset, network simulator
    medication/     # Patient medication catalog (mock API)
    caregiver/      # Caregiver dependents catalog (mock API)
    di/             # Hilt modules
    navigation/     # Typed Compose Navigation routes
    ui/             # Shared demo hub scaffold
```

### Design choices

- **UDF ViewModels** – UI state via `StateFlow`; screens collect with lifecycle awareness.
- **Domain / data split** – repositories hide persistence; future mock APIs sit behind the same contracts.
- **Hilt + KSP** – constructor injection for ViewModels and singletons.
- **Typed navigation** – `@Serializable` routes with Compose Navigation.

---

## Tech stack

| Area | Choice |
|------|--------|
| Language | Kotlin 2.2.x |
| UI | Jetpack Compose + Material 3 |
| Build | Android Gradle Plugin 9.5.x |
| DI | Hilt |
| Navigation | Navigation Compose (typed routes) |
| Persistence | DataStore Preferences (demo session) |
| Async | Kotlin Coroutines + Flow |
| Tests | JUnit 4, Truth, kotlinx-coroutines-test |

`minSdk` 34 · `targetSdk` / `compileSdk` 37 · `applicationId` `com.remdionahora`

---

## Getting started

### Requirements

- JDK 11+
- Android Studio (recent stable) or command-line SDK
- Emulator or device running API 34+

### Run

```bash
./gradlew :app:installDebug
```

### Unit tests

```bash
./gradlew testDebugUnitTest
```

### CI

Pull requests and pushes to `main` run **Android CI** (GitHub Actions):
`:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:jacocoTestReport`, and `:app:lintDebug`.
JaCoCo HTML/XML reports are uploaded as the `jacoco-report` artifact.

### Stacked PR helper

`scripts/ship-stacked-pair.sh <feat-branch> <test-branch>` waits for CI, merges the feat PR, retargets the test PR to `main`, and merges it.

---

## Status board

After every merged PR, update this README and the Cursor status canvas
(`remedio-na-hora-status.canvas.tsx`) so the demo loop, persistence, and
quality sections match what landed on `main`.

---

## Roadmap

### Phase 1 — offline demo loop

- [x] Hilt application + typed navigation
- [x] Paciente / Cuidador profile selection with DataStore restore
- [x] Medication mock catalog + patient list
- [x] Dose schedule labels + mark as taken
- [x] Low-stock filter
- [x] Caregiver dependents + pending filter
- [x] Demo reset + controllable latency/failures
- [x] GitHub Actions CI (assemble + unit tests + lint)
- [x] Caregiver remote dose confirmation
- [x] Filtered empty states + TalkBack liveRegion / filter state
- [x] Demo screenshot capture script for README assets
- [x] Patient medication name search
- [x] Patient medication sort orders
- [x] Patient medication stock refill
- [x] Caregiver confirm-all pending doses
- [x] Patient last-taken dose label after mark
- [x] Manual list refresh action
- [x] Caregiver dependent name search
- [x] Patient skip/defer dose
- [x] About demo screen
- [x] Patient dose event history
- [x] Caregiver dependent notes
- [x] Patient action status messages
- [x] Caregiver pending total summary
- [x] Patient low-stock count banner
- [x] Stacked PR helper script

- [x] Phase 1 demo polish complete
- [x] Patient medication detail screen

- [x] Clear patient dose history
- [x] Caregiver dependent sort by pending
- [x] Demo latency presets (0/250/1000/2000 ms)
- [x] Patient out-of-stock filter
- [x] Patient schedule-only filter
- [x] Caregiver clear dependent notes
- [x] Medication detail mark / refill / skip
- [x] Caregiver dependent detail
- [x] JaCoCo unit coverage in CI

- [x] Caregiver relationship filter
- [x] Caregiver notes-only filter and notes count
- [x] Clear all caregiver notes
- [x] Dose history respects search
- [x] Scheduled medication count
- [x] About BuildConfig version
- [x] Medication detail action status messages

### Phase 2 — real API

- Flip mock data sources for HTTP-backed repositories
- Keep Compose screens and ViewModels; introduce DTOs + auth

---

## License

Private project unless otherwise stated by the repository owner.
