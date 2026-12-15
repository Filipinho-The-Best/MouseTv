# Mouse TV 2.0 — Architecture

## Product direction

Mouse TV is a controller-mapping app for Android phones, tablets, Android TV and Google TV. It maps supported physical inputs (mouse, keyboard, gamepad and custom HID controls) to configurable actions, including virtual touch controls where Android permits them.

The product has two adaptive experiences backed by one shared mapping core:
- **TV:** 10-foot interface, D-pad navigation, remote-friendly focus, large controls.
- **Mobile/tablet:** touch-first interface, compact editor and portrait/landscape layouts.

Visual direction: **gamer** — dark surfaces, strong contrast, restrained neon accent, clear status indicators and minimal clutter.

## Existing code baseline

The current `main` branch is an experimental Java Android app (package `com.mousetv.bridge`) with:
- `MainActivity`: settings and experimental key-to-coordinate mapping.
- `BridgeService`: AccessibilityService, mouse overlay capture and gesture dispatch.
- `ShizukuTap`: experimental privileged input injection.
- Shizuku API/provider dependencies.
- TV and launcher intent filters.

These components are a working-history baseline, not a finished universal mapper. Preserve behavior that passes device tests; do not delete or replace the old implementation until its replacement is verified.

## Architecture principles

1. **Shared core, adaptive UI.** Mapping rules and profiles must not depend on TV/mobile screens.
2. **Input adapters.** Each hardware family has a dedicated adapter that normalizes Android input events.
3. **Explicit output capabilities.** Touch injection, accessibility gestures and privileged injection are separate backends. Select only a backend that is available and authorized.
4. **No root assumption.** Root is not required or assumed. Shizuku/ADB are optional setup paths, not hidden requirements.
5. **Capability-aware UX.** Show which inputs and output actions are supported on the current device. Never imply universal compatibility.
6. **Local-first.** Profiles and settings are stored locally. No account or network dependency for core mapping.
7. **Safe sessions.** Mapping starts/stops visibly; provide a persistent stop action and never capture typed text or unrelated app content.
8. **Incremental migration.** Keep the existing Java bridge as a compatibility layer while new Kotlin packages are introduced and tested.

## Target package layout

```text
app/
  src/main/
    java/com/mousetv/
      app/                 # Application, startup, navigation
      core/
        model/             # Device, mapping, action, profile models
        input/             # Normalized input events and routing
        mapping/           # Rules, bindings, validation
        output/            # Output capability contracts and dispatch
      data/
        local/             # Room database, DAOs, migrations
        repository/        # Profile and settings repositories
      device/
        mouse/             # Mouse adapter
        keyboard/          # Keyboard adapter
        gamepad/           # Gamepad buttons, hats and axes
        hid/               # Generic HID discovery where supported
      service/
        accessibility/     # Accessibility gesture backend
        overlay/           # In-game editor and virtual controls
        shizuku/            # Optional privileged backend
      feature/
        home/
        devices/
        editor/
        profiles/
        settings/
      ui/
        theme/              # Gamer design system
        tv/                 # TV-specific focus/navigation
        mobile/             # Touch-first adaptive components
    res/
```

This is the **target layout**, not a claim that these packages already exist.

## Core domain model

- `InputDeviceInfo`: stable device identifier, display name, source types, capabilities and connection state.
- `InputEvent`: normalized key, pointer, button, hat-switch or axis event with timestamps and device identity.
- `MappingProfile`: profile ID, name, optional game/package association and ordered bindings.
- `Binding`: input trigger + output action + activation policy.
- `OutputAction`: tap, long-press, swipe, virtual button, directional axis or mapped system action, subject to platform capability.
- `OutputCapability`: whether a backend can perform a given action on this device/Android version.

## Runtime flow

```text
Hardware
  -> Android Input APIs
  -> Device adapters
  -> Normalized InputEvent
  -> MappingEngine
  -> OutputAction
  -> Selected output backend
  -> Target app (only where Android permits)
```

The overlay editor is a separate UI surface. It edits profile coordinates and bindings; it does not own input routing.

## Platform constraints to validate

- Android's public APIs expose many mouse, keyboard and game-controller events, but not every device exposes every control.
- Accessibility `dispatchGesture` can perform gestures under an enabled accessibility service, but it is not a universal low-level input injection API.
- Shizuku grants access to selected system services under its authorization model; hidden/framework APIs and input injection behavior can vary by Android release and OEM.
- Overlay windows require user-granted permission or an eligible accessibility overlay type, and TV OEM behavior can differ.
- Android TV launchers, focus navigation and available permissions differ from mobile builds.
- Some games prohibit remapping or may reject synthetic input. Users should follow each game's rules.

All backend capabilities must be tested on physical devices and reported honestly in the UI.

## Migration strategy

1. Add automated tests for current coordinate parsing, profile serialization and event-to-action rules.
2. Introduce Kotlin domain models and interfaces without changing the current UI.
3. Wrap the existing Java accessibility and Shizuku implementations behind output interfaces.
4. Add normalized mouse and keyboard input adapters; verify on TV and mobile.
5. Add gamepad buttons and analog axes with dead-zone and calibration support.
6. Add Room-backed profiles and migration from current SharedPreferences.
7. Build the visual editor and adaptive TV/mobile interfaces.
8. Retire legacy code only after equivalent tests pass on target hardware.

## Definition of done for the foundation

- Project builds with the existing Android Gradle setup.
- Existing experimental behavior remains available.
- New domain models and interfaces have unit tests.
- Device capabilities are displayed accurately.
- No claim of universal game compatibility.
