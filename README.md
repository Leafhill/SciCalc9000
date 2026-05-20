# SciCalc

A text-editor-style scientific calculator for Android. Each row in the
editor is an independent expression; its result appears in a column on the
right. The bottom half holds a swipeable on-screen keypad with three
pages (digits, scientific functions, extras).

## Project layout

```
SciCalc/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/scicalc/
│       │   ├── MainActivity.kt
│       │   ├── math/            # Tokenizer + recursive-descent evaluator
│       │   ├── ui/              # Compose screens, keypad, theme
│       │   └── viewmodel/       # CalculatorViewModel (editor state)
│       └── res/                 # strings, theme, backup rules
├── build.gradle.kts             # Root Gradle file
├── settings.gradle.kts
├── gradle.properties
└── gradle/
    ├── libs.versions.toml       # Version catalog
    └── wrapper/gradle-wrapper.properties
```

## Tech stack

- Kotlin 2.1, JVM toolchain 17
- Android Gradle Plugin 8.7
- Jetpack Compose (Material 3, BOM 2024.12)
- Single-activity app, MVVM with a `ViewModel` + `StateFlow`
- No third-party math library – expressions are parsed by the built-in
  recursive-descent `Evaluator`

## Supported expression syntax

- Numbers including scientific notation (`1.5e-3`)
- Operators: `+  -  *  /  %  ^` (power is right-associative)
- Parentheses, comma-separated function arguments
- Constants: `pi` (π), `tau`, `e`, `inf`
- Functions:
  - Trig: `sin cos tan asin acos atan atan2`
  - Hyperbolic: `sinh cosh tanh asinh acosh atanh`
  - Log / exp: `ln log log2 log10 exp`
  - Roots / powers: `sqrt cbrt pow`
  - Rounding / misc: `abs floor ceil round min max`
- Angle mode toggle (RAD / DEG) — affects trig + inverse trig

## First-time setup

The Gradle wrapper JAR is intentionally not committed yet. Run **one** of:

```powershell
# Option A – open the folder in Android Studio; it will sync and create
#            gradle/wrapper/gradle-wrapper.jar automatically.

# Option B – generate it from the command line (requires a system Gradle):
gradle wrapper --gradle-version 8.10.2
```

Then build and install on a connected device / emulator:

```powershell
./gradlew installDebug
```

Minimum SDK is 26 (Android 8.0). The app targets SDK 35.

## Adding more keypad pages

Edit `defaultKeypads(...)` in
`app/src/main/java/com/example/scicalc/ui/KeypadPanel.kt`. Each `KeypadPage`
is a title plus a list of rows of `Key`s. A key can dispatch one of:

- `KeyAction.Insert("text")` – literal insert; a `|` character marks the
  cursor target (e.g. `sin(|)` leaves the cursor inside the parens)
- `KeyAction.Backspace`, `KeyAction.Enter`, `KeyAction.Clear`
- `KeyAction.Ans` – inserts the previous line's result
- `KeyAction.ToggleAngleMode`

The pager auto-picks up new pages.

## Adding a new math function

Add a branch in `Evaluator.applyFunction(...)` inside
`app/src/main/java/com/example/scicalc/math/Evaluator.kt`. Optionally
surface it on a keypad page.
