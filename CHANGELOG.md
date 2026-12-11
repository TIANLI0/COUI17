# Changelog

## Unreleased

- Synced Costben/coui17 through `9f7059fa`. Toolbar keys and sheets keep the COUI press
  springs and use solid fills without halos when blur is disabled. The app bar can record
  its material for controls to reuse while retaining the platform renderer when eligible.
  Rebased patches 0006, 0016, 0025 and 0026.

- Confirmations press with a filled capsule: `ConfirmDialog`, `FormDialog` and a `ChoiceDialog`
  with a confirm button fill their confirming action with the accent, and
  `ConfirmDialog(destructive = true)` fills it red (patch 0031, `WindowAlertDialog(filledDangerButton)`,
  `DialogButtonBarDefaults.dangerFilledButtonColors()`).
- `PanelSheet(fullHeight = true)`: the panel always takes its maximum height, for forms whose
  content changes with a choice inside them.
- `Modifier.shimmer(active)`: a pale band wipes through a label's letters, 1.6 s a sweep with no rest
  (`ShimmerDefaults`, after Happy's shimmer, slopus/happy, MIT); animated in the draw phase inside a
  damage boundary. `InfoChip(working = true)` sweeps its label.

- Spinners and indeterminate progress bars inside a page recorded by a `LayerBackdrop` no longer
  re-render every blur surface over the page on each animation frame (patch 0030,
  `Modifier.damageBoundary`); only a surface whose sampled area contains the indicator updates.

- Synced to upstream `0b3ddb9` (18 commits from `a5c173e`): a ColorOS 17 capsule toast
  (`ToastHost` / `rememberToastHostState` / `Toast`), stacked system-bar styling
  (`CouiSystemBarsEffect`, installed by `COUITheme`), a veil over glass buttons in app bars,
  predictive-back shadow scrim, segmented-tab large-font fixes, pull-to-refresh spinner rework,
  blur performance fixes, and the 4dp status-text gap in `ArrowPreference`. Patches 0015 and 0016
  were rebased onto the new app bar material; 0026 no longer carries the arrow gap upstream now has.

- Aligned with a ColorOS 17.0.1 phone (patch 0026; see UPSTREAM.md): confirmations sit at the
  bottom edge on phones (`AlertDialogStyle.Bottom`, `ConfirmDialog(destructive = …)` for a red
  delete label), dialog buttons take the frosted fill, `FormDialog` fields are underlined and the
  first one opens the keyboard, popup menus sit 12dp from the anchor with neutral selection, sheet
  drag / dismiss / pull-up physics and toolbar geometry match `COUIBottomSheetBehavior`, the large
  title follows the list instead of snapping, and search, button, slider and snackbar parameters
  follow the system values.
- `pageFlingBehavior()`: the friction-only ColorOS list fling (1.6/s above 10,000 px/s, 2.5/s
  below), for a page's main list.
- Local changes to upstream sources are recorded as patches 0005–0008, and
  `tools/check_patches.py` (run in CI and before each sync) fails when the upstream-owned sources
  differ from `UPSTREAM_SHA` plus `patches/`. Before this, the next sync would have reverted
  them.
- Window dialogs and sheets re-sample the host window after it draws, and always end on the
  host's last frame (`HostCaptureScheduler`).
- `GlassGroup` keeps one union shape between member moves, and does not redraw on positioning
  callbacks that change nothing.
- `InputPill` no longer recomposes on each frame of its send-ready animation.
- `BackArrow` mirrors in RTL. `BackArrow` and `ToolbarIcon` take a `modifier`. `COUI17Theme`
  provides localized expand / collapse state words.
- JVM host tests for `coui-ui` (`:coui-ui:testAndroidHostTest`).
- Health-check report: `docs/health-check-2026-11.md`.
- `BasicComponent` takes `titleMaxLines` / `summaryMaxLines`; the `TopTips` close button is
  announced with the localized `LocalSheetCloseLabel` instead of English "Close";
  `LocalSearchBarKeyboardType` picks the `SearchBar` keyboard (patch 0009).
- Dark theme pages are black like ColorOS's default dark style, not `#303030` (patch 0010).
- `coui-nav` from upstream: a back-stack host (`NavDisplay`) whose push / pop, system predictive
  back and in-page swipe drive one position, so the gesture follows the finger. Its swipe leaves
  drags to the page (horizontal scrollers, selection) that claim them first (patch 0011).
- Synced to upstream `a5c173e` (21 commits from `7135f75`): new top-bar forms, `SwipeRevealBox`
  / `SwipeActionItem`, settings-search result cards with pinyin matching, IME bring-into-view in
  scaffolds and fields, glass toolbar keys with red-dot badges, and blur / search-bar / bottom-bar
  fixes. Patches 0004 (title marquee now inside upstream's title cross-fade), 0006 and 0010 were
  rebased onto the new sources.
- `rememberCouiScaleVisibility` / `Modifier.couiScaleVisibility`: the in-place show / hide of a
  floating control (scale, alpha, foreground blur that follows the system blur switch), ported
  from COUI-Kit (patch 0012).
- `GlassMenu(touch = …)`: opened from a long press, the menu opens at the finger, centred on it
  and kept inside the side margins (coui `PreciseClickState`).
- `ChoiceDialog` / `ChoiceEntry`: a centred single-choice dialog; the title stays, the message and
  the options scroll, tapping an option selects it and closes, cancel at the bottom.
- `LocalBottomFloatingNavigationBarMetrics`: `BottomFloatingNavigationBarMetrics.Compact` tightens
  the floating navigation capsule (62dp items, 4dp gaps, 10dp ends; four tabs 280dp instead of
  328dp). The default stays native (patch 0013).
- Under Robolectric, shader / render-effect / Mesh support reports false, so Compose tests can run
  on API 33+ with glass on screen (patch 0014).
- App bar material: the light tint ramp follows COUI's monotone cubic curve, and
  `LocalAppBarMaterialScrollDriven = false` keeps the material on at rest like ColorOS Gallery
  (patch 0015).

## 0.1.0

First release as a standalone repository.

- The seven library modules of [Costben/coui17](https://github.com/Costben/coui17) at `7135f75`
  (`coui-shader`, `coui-blur`, `coui-squircle`, `coui-core`, `coui-ui`, `coui-preference`,
  `coui-icons`) as Android-only Kotlin Multiplatform modules, with four changes (`patches/`,
  described in `UPSTREAM.md`): no hidden-API bypass, a localizable sheet close label, a visible
  dialog button fill without blur, and an optional title marquee.
- New module `coui-patterns`: `COUI17Theme` and `Accent`, the `Page` scaffold with its list
  helpers, `GroupCard`, the button tiers (`SmallButton`, `LinkButton`, `ActionTone`), `PanelSheet`
  / `SheetButtons` / `ConfirmDialog` / `FullScreenDialog`, `GlassMenu` and `rememberPopupGlass`,
  `glassSurface` / `glassHeader`, state views (`LoadingState`, `ErrorState`, `EmptyMessage`,
  `NoticeBanner`, `StatusPill`), `ExpandBody` and `TextInput`; the composer (`InputPill`,
  `ComposerKey`, `RoundIconButton`); dense rows and capsules (`CollapsibleRow`, `InfoChip`,
  `StatFigure`, `StatusDot`, `Modifier.segment`); cards (`ChatBubble`, `AttentionCard`,
  `TimelineCard`), `StepButtons`, `FormDialog`, `groupRowShape` / `LazyGroupRow`, a loading
  state for `SmallButton`, and `LocalOnPageColor` (a `TextInput` fills itself with the card colour
  when it sits directly on the page colour).
- A gallery application.
- Maven publications `io.github.tianli0.coui17:<module>` (local repository).
- CI, and a daily workflow that follows upstream and merges it when it is safe to.
- One corner radius per container for text fields (`PageDefaults.FieldCornerRadius` on the page
  colour) and one shadow for floating controls (`Modifier.floatingHalo`, `glassSurface(halo = true)`).
