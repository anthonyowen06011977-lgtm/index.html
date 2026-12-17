# Cosmic Curiosity

An offline-first Android knowledge application. Independent project CCK-001. No mandatory accounts, subscriptions, paid APIs, telemetry, or external runtime services. Public repository: never commit personal data, credentials, signing keys, or private S-OS materials.

## Read offline

The first launch imports six original editorial cards from app/src/main/assets/cards.tsv into private SQLite storage. The first three retain the CP-002 ordering for bookmark migration. Each tab-separated record has a stable ID, topic, title, attribution and text. Summaries extract the opening sentence. Related ideas share a topic. Search matches literal substrings in English titles, topics and bodies. Clear the query and press Search to reset. Related idea clears both filters. Reading aloud requires an installed English voice marked offline by the device engine.

## Build and verify

Use JDK 17, Gradle 8.9, Android SDK platform 35 and build tools 35.0.0. Set ANDROID_HOME to the SDK. From a clean checkout run

    gradle --no-daemon clean :app:assembleDebug
    sha256sum app/build/outputs/apk/debug/app-debug.apk
    adb install app/build/outputs/apk/debug/app-debug.apk

The minimum Android version is 8.0. The CI workflow in .github/workflows/android.yml records the exact test sequence. Run the device script only on a disposable emulator because it enables airplane mode and changes test bookmarks. Debug builds use a machine-local signing key. Two clean builds with the same toolchain and key should match. Independent runners generate distinct signing keys. Never publish a key. A different signer cannot update an existing installation.

## Export and recovery

Download the cosmic-curiosity-debug artifact from the desired GitHub Actions run. Extract the ZIP and run sha256sum -c apk.sha256 from the extracted root. Archive the APK and receipt together. To recover source at a checkpoint use git worktree add --detach ../reader-recovery COMMIT with the recorded Git commit. Rebuild there using the commands above.

For a private backup of this debug app on a trusted USB-connected device, close the app and run in a local directory outside Git

    adb shell am force-stop org.cosmiccuriosity.app
    adb exec-out run-as org.cosmiccuriosity.app tar cf - databases shared_prefs > reader.tar
    tar tf reader.tar

Check for cards.db and library.xml before replacing any installation. Keep the archive private. To restore your own trusted archive on a fresh installation of the same schema, before first launch, run

    adb shell am force-stop org.cosmiccuriosity.app
    adb shell -T run-as org.cosmiccuriosity.app tar xf - < reader.tar

Launch and check bookmarks and summary preference. These commands require debug run-as support. Automatic Android backup is disabled. Uninstalling erases local data. See CHECKPOINT.md and receipts for verification scope.
