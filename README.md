# Sigmoid Mobile App Architecture Guide

Welcome to the **Sigmoid** consensus forecasting mobile app! This document serves as a comprehensive reference manual for both human developers and future AI coding agents to navigate, maintain, and expand the codebase.

Sigmoid is a transparent, offline-first consensus forecasting and predictive modeling application designed for high accuracy tracking. It follows a clean separation of concerns using the **MVVM (Model-View-ViewModel)** architectural pattern.

---

## 📂 Codebase Directory & File Structure

Below is an overview of the key directories and files where important features and states reside:

```text
/app/src/main/java/com/example/
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          # Room SQLite Database initialization
│   │   ├── MarketDao.kt            # Data Access Object for local prediction markets cache
│   │   └── Models.kt               # Local SQLite entity representations (MarketEntity, VoteEntity, etc.)
│   │
│   └── repository/
│       └── MarketsRepositoryImpl.kt # Repository implementation coordinating network sync & DB caching
│
├── domain/
│   ├── model/
│   │   ├── Enums.kt                # NEW: Type-safe, solid Enums (MarketCategory, SortOption, TimeRange, etc.)
│   │   └── Models.kt               # Pure Kotlin business models (Market, Vote, Comment, Submission)
│   │
│   └── usecase/
│       ├── CastVoteUseCase.kt      # Use cases containing domain rules
│       ├── GetMarketsUseCase.kt
│       ├── GetSubmissionsUseCase.kt
│       └── SubmitMarketUseCase.kt
│
├── presentation/
│   ├── ui/
│   │   ├── components/
│   │   │   ├── Cards.kt            # Specialized forecast and vote presentation cards
│   │   │   └── Dialogs.kt          # Modal bottom sheets (Vote confirmation & Search filters)
│   │   │
│   │   └── screens/
│   │       ├── HomeScreen.kt       # Dashboard feed displaying featured prediction tracks
│   │       ├── ExploreScreen.kt    # Deep searching, multi-criteria filtering, and category tab navigation
│   │       ├── MarketDetailScreen.kt # Expanded analysis of a forecast, commentary timeline, and user arguments
│   │       ├── ProfileScreen.kt    # User's historical forecasts ledger and active submission listings
│   │       └── SubmissionStatusScreen.kt # Interactive state simulator representing the review pipeline
│   │
│   ├── SigmoidApp.kt               # Master App entry containing Scaffold, Navigation backstack, and Bottom Bar tabs
│   └── SigmoidViewModel.kt         # The Single Source of Truth state manager utilizing Kotlin Coroutines and StateFlow
│
└── ui/
    └── theme/
        ├── Color.kt                # Dark & light Material 3 color palettes
        ├── DesignTokens.kt         # NEW: Centralized layout dimensions, padding, radii, and typography tokens
        ├── Theme.kt                # Compose MaterialTheme setup with LocalThemeIsDark CompositionLocal
        └── Type.kt                 # Headings, body, labels, and monospace text styles
```

---

## 🛠️ Key Design & Solidity Improvements

### 1. Robust Type-Safe Enums (`Enums.kt`)
To eliminate hardcoded magic strings and fragile indexes, we introduced robust type-safe Kotlin Enums. Any state comparison or query filtering should use:
- **`MarketCategory`**: Defines categories like `POLITICS`, `ECONOMY`, `SPORTS`, `TECHNOLOGY`, with explicit associated display names and database values.
- **`SortOption`**: Defines options for list sort pipelines (`MOST_ACTIVE`, `ENDING_SOON`, `MOST_VOTES`, `NEWEST`).
- **`TimeRange`**: Defines time filter spans (`ALL_TIME`, `PAST_24H`, `PAST_7D`, `PAST_30D`).
- **`OutcomeType`**: Restricts outcome structures strictly to `BINARY` (Yes/No) or `MULTIPLE`.
- **`ApprovalState`**: Governs the submission pipeline lifecycle (`SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`), complete with indices and descriptive statuses.

### 2. Centralized Styling System (`DesignTokens.kt`)
All composable views adhere to cohesive styling standards. When customizing margins, corners, and fonts, reference the **`DesignTokens`** object:
- **Spacing**: Use `DesignTokens.SpacingMedium` (16.dp), `DesignTokens.SpacingNormal` (12.dp), `DesignTokens.SpacingExtraSmall` (8.dp) to align components inside cards.
- **Card Corner Radii**: Use standard sizes like `DesignTokens.CardRadiusNormal` (16.dp) or `DesignTokens.CardRadiusLarge` (24.dp).
- **Minimum Tap Targets**: Interactive elements and buttons must occupy a touch target of at least `DesignTokens.TouchTargetMin` (48.dp) to guarantee touch precision.
- **Typography Sizing**: Prefer `DesignTokens.FontSizeTitleLarge` (20.sp), `DesignTokens.FontSizeBody` (13.sp), or `DesignTokens.FontSizeCaption` (11.sp).

---

## 💡 Developer & Agent Playbook

When modifying or introducing a new feature:
1. **Model Updates**: Put core business representations in `domain/model/Models.kt` or `Enums.kt`.
2. **Local Persistence Cache**: If you change the fields of prediction entities, update the DB entity mappings in `data/local/Models.kt` and the standard SQL queries in `data/local/MarketDao.kt`.
3. **VM State Management**: Expose reactive states inside `SigmoidViewModel` using `StateFlow` and read them with `collectAsStateWithLifecycle` inside composable views to avoid recomposition lags.
4. **Compile Frequently**: Run `compile_applet` after updates to verify the project builds seamlessly.
