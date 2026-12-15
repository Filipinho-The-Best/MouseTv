# Mouse TV 2.0 — Roadmap

## Phase 0 — Baseline and safety
- [x] Inspect the current experimental Java implementation.
- [x] Create an isolated `v2-architecture` branch.
- [x] Document target architecture and migration rules.
- [ ] Confirm current APK build workflow and Gradle wrapper.
- [ ] Record tested devices, Android versions and known regressions.

## Phase 1 — Core foundation
- [ ] Introduce Kotlin source support and package skeleton.
- [ ] Add domain models for devices, normalized events, profiles, bindings and actions.
- [ ] Add unit tests for coordinate conversion, key binding validation and event routing.
- [ ] Define input adapter and output backend interfaces.
- [ ] Wrap existing Java bridge behind a compatibility backend.

## Phase 2 — Hardware input
- [ ] Mouse: pointer position, primary/secondary buttons, wheel and drag where supported.
- [ ] Keyboard: key-down/key-up, modifiers and configurable combinations.
- [ ] Gamepad: buttons, D-pad, triggers, sticks and configurable dead zones.
- [ ] Device screen: connected devices, source types and capability diagnostics.
- [ ] Generic HID: investigate only through supported Android APIs and actual device tests.

## Phase 3 — Mapping and profiles
- [ ] Tap, long-press and swipe actions.
- [ ] Virtual buttons and directional/analog controls.
- [ ] Profile editor with drag-to-position controls.
- [ ] Save/load profiles locally and associate profiles with games.
- [ ] Import/export profile format.

## Phase 4 — Output and overlay
- [ ] Accessibility gesture backend with explicit capability reporting.
- [ ] Optional Shizuku backend with authorization and Android-version checks.
- [ ] Overlay editor and runtime overlay.
- [ ] Visible session state and reliable stop control.
- [ ] Validate behavior separately on TV and mobile.

## Phase 5 — Product experience
- [ ] Gamer visual system with dark UI and restrained neon accents.
- [ ] TV navigation with remote/D-pad focus.
- [ ] Mobile/tablet touch-first layout.
- [ ] Setup wizard and permission diagnostics.
- [ ] Accessibility, localization and performance pass.

## Release gates
A feature is not marked complete until it builds, has relevant tests, and is verified on at least one physical target device. TV and mobile compatibility are tracked independently.
