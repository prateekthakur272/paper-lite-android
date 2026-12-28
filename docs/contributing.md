# Contributing

Thanks for contributing to Paperlite!

## Development Workflow
1. Fork the repository and create a feature branch from `main`.
2. Keep changes focused and follow the existing Clean Architecture layers (`domain`, `data`, `presentation`).
3. Use the uniform 24×24 vector drawable icons in `app/src/main/res/drawable/` instead of emojis or raw unicode glyphs.
4. Keep colors centralized in `presentation/theme/Color.kt` and read dark-mode state from `LocalIsDarkTheme.current`.
5. Run checks before opening a pull request:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
   ```
6. Open a pull request describing what changed and why.
