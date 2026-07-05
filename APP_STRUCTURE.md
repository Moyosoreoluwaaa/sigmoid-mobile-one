# Sigmoid Mobile App Architecture & Guidelines

Sigmoid is a collective intelligence and predictive forecasting application focused on real-time event markets. It is designed using Clean Architecture principles combined with Jetpack Compose to deliver a reactive, performant, offline-first mobile platform.

---

## 📂 Project Structure

To maintain a strict separation of concerns, keep files compact (averaging 150–350 lines), and ensure the codebase remains maintainable, the project is structured into three clean logical layers:

```
app/src/main/java/com/example/
├── data/                          # DATA LAYER
│   ├── local/                     # Room SQLite database (Single Source of Truth)
│   ├── model/                     # Entity mappings & local data structures
│   └── repository/                # Repository implementations & data syncer
├── domain/                        # DOMAIN LAYER (Business Logic)
│   ├── model/                     # Core Business Entities (Market, Submission, Comment)
│   └── repository/                # Abstract definitions & use-case contracts
└── presentation/                  # PRESENTATION LAYER (UI & State)
    ├── navigation/                # Type-Safe Jetpack Navigation Compose routes
    ├── ui/                        # Composables, Screens, and Dialogs
    │   ├── components/            # Reusable UI widgets & atomic elements
    │   │   ├── Dialogs.kt         # Create Market Wizard, Cast Vote, Filters sheet dialogs
    │   │   ├── EmptyStates.kt     # Empty, loading, and connection error layouts
    │   │   ├── ExploreMarketItem.kt # Custom-drawn predictive explore list items
    │   │   └── MarketCards.kt     # Featured & regular market card representations
    │   ├── screens/               # Screen-level views
    │   │   ├── AllPredictionsScreen.kt # Logs of all forecasts made by the user
    │   │   ├── ExploreScreen.kt   # Live predictive markets with search & filter chips
    │   │   ├── HomeScreen.kt      # Main onboarding, daily challenges & active trades
    │   │   ├── ProfileScreen.kt   # Dynamic user statistics, achievements, & history
    │   │   ├── MarketDetailScreen.kt # Analytics, custom belief paths canvas, & arguments
    │   │   └── SubmissionStatusScreen.kt # Review pipeline interactive pipeline simulation
    │   └── SigmoidApp.kt          # Main application scaffold & top-level controller
    ├── util/                      # Helper & Utility functions (Color mapping, etc.)
    └── SigmoidViewModel.kt        # Primary presentation state engine (MVVM)
```

---

## 🏛️ Architecture & Principles

### 1. MVVM & Unidirectional Data Flow (UDF)
- **ViewModel** (`SigmoidViewModel.kt`) serves as the single brain driving the UI state. It exposes read-only state using Kotlin `StateFlow`s.
- **UI Screens** consume state reactively via `collectAsStateWithLifecycle()` to preserve resources during background life cycles.
- User interactions always dispatch explicit events back to the ViewModel to guarantee predictable, unidirectional state changes.

### 2. Single Source of Truth (SSOT)
- Sigmoid enforces a local-first offline architecture using a **Room SQLite Database**.
- Any network operations or simulated syncs update the SQLite database first, which then automatically streams updated data to the presentation layer via continuous reactive flow queries.

### 3. File Sizing and Separation Constraints
- To prevent monolithic code files (like the legacy `SigmoidApp.kt` or `SigmoidViewModel.kt` files which spanned thousands of lines), any file in the presentation layer must strive to be **between 150 to 350 lines maximum**.
- **Rule:** Never keep more than one distinct Screen-level layout inside a single file. Screen-level layouts must always reside under `presentation/ui/screens/`.
- **Rule:** Common reusable components or sheets must reside inside modular files under `presentation/ui/components/`.

---

## 🧩 Key Features & Technical Implementations

### Interactive Predictive Market Builder Wizard
- Defined across a multi-step form guided by `CreateMarketWizardDialog` inside `Dialogs.kt`.
- Keeps step state inside `WizardDraft` and allows users to build binary (Yes/No) or custom multiple-choice (up to 4 options) prediction spaces, which then flow through the interactive state submission pipeline.

### Custom Trend Lines Canvas Drawing
- Interactive historical trends are charted using standard Jetpack Compose `Canvas` in `MarketDetailScreen.kt`.
- Draw coordinate ticks, horizontal helper percentage paths, and multi-line bezier curves directly using the `DrawScope` of the Android graphics subsystem, ensuring smooth rendering across varying display densities.

### Infrastructure Sync Emulator
- Located in the "CloudSync" trigger in `SigmoidApp.kt`.
- Allows testers and developers to simulate diverse runtime states: standard network latency fetches, direct connection interruptions (throws IOException), and SQLite cache clear operations.

---

## 🛠️ Developer Guidance for Future Features

If you are a human developer or an AI coding agent tasked with expanding this codebase, strictly respect these guidelines:

1. **Adding a New Screen / Nav Route:**
   - Define a type-safe `@Serializable` destination class/object inside `presentation/navigation/Navigation.kt`.
   - Implement your layout in a new, dedicated screen file inside `presentation/ui/screens/` (e.g. `MyNewScreen.kt`).
   - Declare the route inside `NavHost` in `SigmoidApp.kt` and hook up its navigation parameters.

2. **Styling & Color Consistency:**
   - Always leverage Material Design 3 (`MaterialTheme.colorScheme`).
   - For custom hex string conversions (e.g., Tailwind CSS compatibility mapping), use the `parseTailwindColor` utilities defined in `com.example.presentation.util.ColorUtils`.

3. **Room Database Integration:**
   - Always ensure changes to fields or entities in `domain/model/` are mirrored in the database schema or mapped properly inside the `data/local` DAOs.
