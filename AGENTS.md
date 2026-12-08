# Agent instructions

Build a stable Russian-language Android poker study and completed-hand review app. Read docs/personal-learning.md. Preserve existing data and functionality. Work autonomously on reversible changes; ask only for missing access, paid services, irreversible decisions or critical ambiguity. Continue independent work when blocked. Never claim unrun tests passed.

## Roadmap
1. Audit current prototype; run JS tests and fix failures.
2. Configure Android SDK/Gradle and verify debug APK build and CI artifacts.
3. Implement Room/SQLite archive with migration from existing local storage, wins/losses/folds, deduplication, correction, deletion and restart persistence.
4. Add permitted completed-hand history import and screenshot recognition with confidence and manual correction.
5. Implement tested Hold'em hand evaluation and educational probability calculations.
6. Add sample-aware personal statistics, post-game coaching and adaptive exercises based on history; distinguish decision quality from outcomes. Do not promise profit or claim actual model fine-tuning unless implemented and evaluated.
7. Add optional user-controlled private backup, JSON/CSV export/import and Russian UI improvements.
8. Run unit/integration tests, build APK, document installation and remaining device-test requirements.

No real-time assistance against unsuspecting players, platform-rule circumvention, automated betting, or public storage of personal histories, screenshots or secrets. Use synthetic test data. No paid API without approval. Keep progress in docs/progress.md; commit logical changes and prepare a PR for review. Finish when build and available tests pass, archive persists, personalization works and limitations are documented. Report evidence and blockers, not promises.
