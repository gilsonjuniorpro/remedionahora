# Remédio na Hora

**Remédio na Hora** is a Jetpack Compose Android demo for medication reminders. One install lets you switch between **Paciente** and **Cuidador**, with an offline mock backend planned so demos need no cloud account.

Application ID: `com.remdionahora`

> **Phase 1 (today):** demo shell with profile selection and session restore.  
> **Phase 1 (next):** medication catalog, dose schedule, stock alerts, caregiver dependents.  
> **Phase 2 (later):** swap mock repositories for a real API without rewriting the UI loop.

---

## What the app does

| Role | Available now | Coming next |
|------|---------------|-------------|
| **Paciente** | Demo hub placeholder after profile selection | Medication list, schedules, taken doses, low stock |
| **Cuidador** | Demo hub placeholder after profile selection | Dependents, remote dose confirmation, late alerts |

The last selected demo profile is persisted with **DataStore** on device.

---

## Architecture

```text
app/
  feature/          # UI + ViewModels by role (patient, caregiver, profile selection)
  core/
    demo/           # Demo profile session (DataStore)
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

---

## Status board

After every merged PR, update this README and the Cursor status canvas
(`remedio-na-hora-status.canvas.tsx`) so the demo loop, persistence, and
quality sections match what landed on `main`.

---

## Roadmap

### Phase 1 — demo shell (in review)

- [x] Hilt application + typed navigation
- [x] Paciente / Cuidador profile selection with DataStore restore
- [ ] Medication mock catalog + patient list
- [ ] Dose schedule + mark as taken
- [ ] Caregiver dependents + late alerts
- [ ] Demo reset + controllable latency/failures

### Phase 2 — real API

- Flip mock data sources for HTTP-backed repositories
- Keep Compose screens and ViewModels; introduce DTOs + auth

---

## License

Private project unless otherwise stated by the repository owner.
