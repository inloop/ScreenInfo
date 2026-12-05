# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

ScreenInfo is a single-screen Android tool for developers. It shows the size of the area available to the app (px, dp, inches, cm) as dimension lines with arrows. It also shows screen characteristics (size, density, orientation and aspect ratio qualifiers, diagonal, approximate panel ppi) and 20/16/12sp text samples. Tapping the screen toggles the system bars, and a checkbox toggles the toolbar. The UI is in English, the code is Java (no Kotlin).

## Commands

```bash
./gradlew assembleDebug     # build debug APK
./gradlew installDebug      # install on connected device
./gradlew build             # all variants + lint
./gradlew lintDebug         # lint; abortOnError=false, read app/build/reports/lint-results-debug.*
```

There are no unit or instrumented tests. Verify changes on a device or emulator: toggle the bars, toggle the toolbar, rotate the screen, and check the measured size. Behaviour differs below API 30, below API 35 and on devices with a display cutout.

The lint baseline is about 52 pre-existing warnings (`RtlHardcoded`, `HardcodedText`, `ExtraTranslation` from the qualifier `strings.xml` files, `PxUsage`, `UnusedResources`). Only new warnings matter.

## Build setup

- Gradle 9.9.3, AGP 9.5.3, Kotlin DSL build scripts. All versions live in `gradle/libs.versions.toml`. The SDK levels and the app version are set directly in `app/build.gradle.kts`.
- compileSdk/targetSdk 37, minSdk 23, Java 21 (needs JDK 21, e.g. the JetBrains Runtime from Android Studio).
- The only dependencies are appcompat and core.
- Build cache and configuration cache are enabled in `gradle.properties`.

## Architecture

There are two classes in `app/src/main/java/eu/inloop/screeninfo/`.

**`values-*/strings.xml` qualifier trick.** The Size, Density, Orientation and Aspect Ratio values are not computed in code. Each resource qualifier folder (`values-small` … `values-xlarge`, `values-ldpi` … `values-xxxhdpi`, `values-port`/`land`, `values-long`/`notlong`) defines the same string with its own name, and the system picks the matching one. Add a new bucket by adding a qualifier folder, not code.

**`WidthBox`** is a custom `View` that fills the measured area. It draws the dimension lines `DIMEN_LINE_MARGIN` (52dp) from the right and bottom edges, with arrowheads whose tips touch the view edges. Their labels use the view size (`onSizeChanged`) and `xdpi`/`ydpi` for the inch and cm values. `mode_info_margin` in `values/dimens.xml` keeps the centered hint clear of these lines and labels. Raise it whenever the line margin grows.

**`MainActivity`**

- **Window and insets** (the subtle part):
  - The window is edge-to-edge on all API levels (`WindowCompat.setDecorFitsSystemWindows(false)`; enforced anyway from API 35). The theme sets `windowLayoutInDisplayCutoutMode=shortEdges`, so below API 35 the app also draws under the cutout.
  - One `OnApplyWindowInsetsListener` on the root `LinearLayout` (`R.id.root`) does all inset handling:
    - The root gets padding for the visible system bars only, so `WidthBox` covers the cutout area when the bars are hidden.
    - The info overlay (`R.id.info_overlay`) gets extra padding for the cutout, so the texts never sit under it.
    - When the toolbar is visible, its background extends under the status bar and cutout: padding top and a taller height. The root then gets no top padding.
  - The listener also sets the "Now: …" bar-state text from `WindowInsetsCompat.isVisible`.
- **Toolbar, not a window action bar.** `FullscreenTheme` is `NoActionBar` and `R.id.toolbar` is set as the support action bar.
  - A window action bar (AppCompat's `ActionBarOverlayLayout`) changes the dispatched insets. It merges the cutout into the system bars, adds the action bar height, and on API 31 dispatches fixed values. This broke the measurement, so don't go back to it.
  - Toggling the toolbar must call `ViewCompat.requestApplyInsets(root)`, because the padding depends on the toolbar's visibility.
- **System bars** are toggled with `WindowInsetsControllerCompat` (`BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`). On API 35+ the status bar is transparent, so `updateStatusBarIcons` uses dark icons over the white content and light ones over the green toolbar. Below API 35 the theme's `colorPrimaryDark` status bar and its default icons are kept.
- **Physical size.**
  - The diagonal comes from the real display size: `getMaximumWindowMetrics()` on API 30+, `Display.getRealSize()` below, divided by `xdpi`/`ydpi`.
  - Panel ppi = √(xdpi·ydpi) × native diagonal px / real diagonal px. The native resolution is the largest `Display.getSupportedModes()` entry, because devices may render below panel resolution (e.g. 1080×2410 on a 1280×2856 panel).
  - The geometric mean is used because some devices (e.g. Samsung) do not swap `xdpi`/`ydpi` on rotation. The value is shown as approximate, as it relies on the manufacturer's `xdpi`/`ydpi`.

**Layouts.** `layout/activity_main.xml` and `layout-land/activity_main.xml` share the structure: root → toolbar → `FrameLayout` with `WidthBox` + `info_overlay`. They differ in how the boxes, the `info_layout` include and the `mode_info` hint are arranged (vertical below the info texts vs. horizontal to the right of them). Keep both in sync when changing ids or structure.

## README screenshots

`ScreenInfo1-3.png` (landscape: bars hidden, bars visible, bars + toolbar; 960px wide) are linked from README via GitHub `master` URLs.
