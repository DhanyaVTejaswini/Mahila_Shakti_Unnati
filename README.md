# Mahila-Shakti Unnati

Native Android app scaffolded in Kotlin with Jetpack Compose.

## What is included

- First-time SHG onboarding with group setup and optional PIN
- PIN login flow
- Dashboard with savings, loans, members, and pending totals
- Members list and add-member validation
- Weekly savings entry with duplicate-week protection
- Loan creation with eligibility, amount, rate, and tenure validation
- Loan detail and repayment tracking
- Export summary with Android share sheet and clipboard copy
- Financial tips, settings, and help screens

## Open in Android Studio

1. Open this folder as a project.
2. Let Android Studio sync Gradle.
3. Run the `app` configuration on an emulator or Android device.

This workspace did not have Java or Gradle available on PATH, so the project was prepared for Android Studio sync rather than compiled locally here.

## Next production steps

- Replace the in-memory ViewModel store with Room entities/DAO/repository.
- Store PIN with Android Keystore instead of plain in-memory state.
- Add UI and DAO tests for duplicate member, duplicate savings week, active loan blocking, and repayment completion.
