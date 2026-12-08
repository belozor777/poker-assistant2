# Progress
- v0.2 compiled and launched on phone. v0.3/v0.4 failed on AndroidX dependency configuration; v0.5 enabled AndroidX and added category evaluator/tests.
- 1.0-rc1 integrates dashboard, SQLite archive, local OCR and candidate card text extraction, rule-based post-game review, practice prioritized by saved category mistakes, PiP and in-app collapsible study panel, encrypted archive backup through system file picker. Existing app ID/database retained.
- Not implemented: continuous screen capture, external live recommendations, full visual card detection, actual language model training/integration, cloud account synchronization. Backup can be saved by user to a supported cloud provider but is not automatic sync. No guarantee of profitability.
- Release candidate only: CI and device acceptance pending. Existing plaintext JSON export remains available. Verify backups with synthetic data and keep previous backup before updating.

- 1.5 RC1: CI succeeded (47990839962); replay OCR and synthetic neural laboratory.
- 1.6 RC1: dynamic in-app current-hand metrics and street transitions; CI pending. No third-party current-hand screen analysis.

- 1.11 RC1 failed compilation; RC2 corrects reported errors, adds freshness guards and exact heads-up river.
- 1.12 RC1 adds conservative recognition diagnostics and multiway educational equity, synthetic tests; Android CI and device acceptance pending.

- 1.12 RC1 CI succeeded (47995850663). 1.13 RC1 adds opt-in adaptive decision education and confidence feedback, tests pending.

- 1.14 RC1 adds Kuhn CFR, cognitive reminders, candidate neural quiz scheduler with chronological validation; not full Hold'em GTO. CI pending.
