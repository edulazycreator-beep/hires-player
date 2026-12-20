# Hi-Res Player — Catatan Proyek

## Struktur
- Package: `com.edulazy.hiresplayer` (jangan diubah).
- `ui/theme/Color.kt` — `HiColors`, `HiGradients` (Accent, AccentHorizontal, AccentDiagonal, SurfaceFade, AccentStops).
- `ui/theme/Motion.kt` — `HiMotion` (Fast 160 / Normal 260 / Slow 420 / Stagger 45), `LocalReduceMotion`, `motionMs()`, `rememberPulseState()`, `rememberSpinState()`, `rememberPressScale()`, `rememberEnterProgress(index)`.
- `ui/theme/Glow.kt` — `GlowHalo`, `Modifier.pressScale`, `Modifier.enterStagger`, `PressableBox`.
- `ui/theme/Theme.kt` — `HiTheme` membungkus `ProvideMotionPreferences`.
- Layar: `ui/HomeScreen.kt` (TabBar + Crossfade konten tab + MiniPlayer), `ui/LibraryUi.kt` (LibraryScreen/TrackRow, QueueScreen/QueueRow), `ui/NowPlayingUi.kt`, `ui/EqUi.kt`, `ui/components/Components.kt`.

## Cara build
- Push ke `main` → GitHub Actions `.github/workflows/android.yml` (jangan diubah) → APK debug di-upload ke Releases dengan tag `build-<nomor>`.
- Cek: `github_actions_status(repo, wait=true)`; unduh `https://github.com/edulazycreator-beep/hires-player/releases/download/build-N/app-debug.apk`.
- Dependency hanya yang ada di template (Compose BOM, material3, material-icons-extended, lifecycle, activity-compose) + DataStore yang sudah ada. Tanpa kapt/ksp.

## Keputusan UI
- Semua animasi lewat helper `HiMotion`/`remember*` supaya otomatis ikut `LocalReduceMotion`.
- State “sedang diputar” ditandai warna aksen + bar gradien tipis (`HiGradients.Accent`), bukan hanya warna teks.
- Efek blur/glow memakai radial gradient murah (`GlowHalo`), bukan `Modifier.blur` layar penuh, agar hemat GPU.

## Pelajaran
- Revisi UI macet (161 tool call) → file repo dibaca berulang kali → baca tiap file SEKALI pada rentang yang perlu (github_grep dulu), lalu edit dalam satu commit.
- `github_grep` tanpa `regex=true` mencocokkan teks literal sehingga pola `a|b` tidak ketemu → pakai satu kata kunci atau set `regex: true`.
- `contentPadding` identik di dua LazyColumn tidak bisa dijadikan `old_text` unik → sertakan parameter fungsi di atasnya sebagai konteks.
- Run #47 macet di step `android-actions/setup-android@v3` (unduh cmdline-tools) → job kena `timeout-minutes: 40` → picu run baru dengan commit docs kecil; bila terulang, hapus step `setup-android` karena runner `ubuntu-latest` sudah punya SDK Android.
