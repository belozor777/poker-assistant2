# Progress
- Prior JavaScript core and profile tests passed in run 47981902783. APK build failed because sdkmanager was not on PATH.
- v0.2: added native Kotlin Activity with SQLite archive, JSON import/export, descriptive position statistics, deletion and access to legacy archive for manual export/import. Kept old JavaScript tests and WebView for compatibility. Uses native Android widgets, not Compose yet.
- CI now explicitly installs required SDK packages through setup-android (no obsolete tools package).
- New Kotlin compilation, persistence and device tests pending. No live advice overlay. Screenshot recognition, adaptive coaching, automatic migration, encrypted backups and Compose UI pending.
