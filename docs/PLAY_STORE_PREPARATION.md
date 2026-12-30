# Number Fusion: Merge & Evolve — Release & Stage Checklist

## Architecture Overview
- **Game Engine (`com.example.engine`)**: Pure Kotlin, UI-independent 5×5 2048 engine (`GameEngine`, `GameModels`, `BoardSerializer`, `LevelCatalog`).
- **Persistence (`com.example.data`)**: Offline-first Room (`AppDatabase` for level progress, active saves, achievements) + DataStore Preferences (`UserPreferencesRepository` for themes, coins, boosters, audio, haptics, stats).
- **Audio (`com.example.audio`)**: Zero-asset procedural synthesizer (`SoundEngine`) producing original pentatonic chimes, victory fanfares, and calm ambient music.
- **Monetization (`com.example.monetization`)**: Clean `AdManager` interface with `UnconfiguredAdManager` (zero fake ads). Drop in Google AdMob + UMP consent in Stage 7.
- **UI (`com.example.ui`)**: Material 3 Jetpack Compose with 8 unlockable themes, bundled local Fredoka + Nunito fonts, twilight mountain Canvas art, spring animations, confetti, and adaptive layouts.

## Permission Audit (Stage 1)
- **Declared Runtime/Normal Permissions**: **NONE** (completely offline, zero invasive permissions).
- No camera, microphone, location, contacts, or broad storage permissions.

## Stage Progress Checklist
- [x] Stage 1: Core 5×5 game engine, 100 handcrafted validated levels, 8 themes, offline persistence, procedural audio/haptics, all 12 screens, unit tests, adaptive launcher icon, and Privacy Policy draft.
- [ ] Stage 7: Integrate Google AdMob SDK (`play-services-ads`) + UMP consent + official test IDs → production IDs.
- [ ] Stage 8: Host `docs/PRIVACY_POLICY.html` on a public HTTPS URL and complete Play Console Data Safety form.
- [ ] Stage 9–11: Upload signed `.aab`, capture phone/tablet screenshots, submit content rating & target audience declarations.

## Play Store Listing Draft
- **App Title (13 chars, <=30)**: `Number Fusion`
- **Full Name**: `Number Fusion: Merge & Evolve`
- **Short Description**: `Relaxing 5x5 number-merging puzzle. 100 levels, Daily Challenge & Zen mode.`
- **Ads Declaration**: Set accurately before shipping (`No ads` in Stage 1 offline build; change to `Contains ads` once AdMob is integrated).
- **App Access**: All features available offline without login.
