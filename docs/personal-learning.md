# Personal learning / Персональное обучение

Обязательная часть MVP: архив всех доступных завершенных раздач, включая fold, без отбора по результату. Источники: разрешенный экспорт истории, ручной ввод, импорт скриншотов завершенных раздач. Не обещать полноту при неполных исходных данных.

## Data model
- Stable hand ID, session ID, timestamp, game variant, stakes, position, effective stack.
- Hero cards, board by street, ordered actions and bet sizes, pot, result, net chips, optional monetary result, source and confidence; unknown fields remain null.
- Optional local screenshots; deduplication and correction of recognition errors.
- Separate versioned analysis: decision quality, pot odds, assumptions, uncertainty, recurring errors, training topics. Never treat a win as proof of a good decision.

## Storage
Android Room/SQLite, private app storage; export/import JSON and CSV, optional user-controlled backup, deletion, no personal hand history or credentials in public GitHub. Offline-first. No automatic upload without consent.

## Personalization
Aggregate VPIP, PFR, aggression and position/street statistics with denominators and sample size; distinguish results from decision quality; personalized exercises and retrieval of relevant historical hands for post-game coaching. Start with rules/statistics and retrieval rather than automatic model weight updates. Evaluate candidate changes on held-out later hands before adopting them; version profiles and analysis. No guaranteed profitability. No real-time assistance against unsuspecting players or circumvention of platform rules.

## Acceptance criteria
Persist wins, losses and folds across app restarts; import without duplication; preserve unknown fields; export and restore; correct/delete a hand; generate a profile with sample counts and uncertainty; analyze completed hands separately from live games.

Status: requirements only; implementation and tests pending.
