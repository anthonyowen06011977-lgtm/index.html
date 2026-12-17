# CCK-001 / CP-004
SQLite catalog, literal search, bookmarks, summary preference, related cards and offline TTS selection integrated. ECJ Java 17 compile against filtered Android 14 framework passed and CatalogTest passed. Device flow and APK repeatability pending.
CI workflow and device script syntax checked. Awaiting live emulator.
Run 49940502374 built matching APKs but lacked apkanalyzer on PATH. Use SDK aapt. Recovery and export documented.
49940735310 passed catalog, permissions and repeat build. Emulator could not locate reader.ini. Added explicit AVD discovery, early failure and host SQL regression test.
49941683551 located reader but adb was missing from PATH. Provision platform-tools explicitly.
