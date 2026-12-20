# `:core:designsystem`

An Android library module (namespace `com.touhid.composeform.designsystem`) owning all Material3-based UI and the app theme. `:app`, `:formbuilder`, `:common` and every feature `ui` module depend on it.

## Material3 boundary (important, easy to violate accidentally)

`:core:designsystem` is the only module that depends on `androidx.compose.material3`, and as `implementation` (not `api`). The Compose convention plugins give every other Compose module `ui`/`foundation`/`ui-tooling-preview` but never Material3, so Material3 classes are not on their compile classpaths at all — any `import androidx.compose.material3.*` added there will fail to compile. This is deliberate, compiler-enforced encapsulation: all UI must go through `:core:designsystem`'s wrapped components (`AppText`, `AppButton`, `AppScaffold`, etc.), never the raw Material3 APIs. (Foundation primitives — `Column`/`Row`/`Box`/`Modifier.padding`, `Image`, and Coil's `AsyncImage` — are fine for any module to use directly; `Icon` is the one that's Material3-gated and needs `AppIcon`.)

When a module needs a new Material3 primitive it doesn't have a wrapper for yet, add the wrapper to `:core:designsystem` rather than adding a direct dependency elsewhere.

## Internal structure

```
core/designsystem/src/main/java/com/touhid/composeform/designsystem/
├── theme/                  # The design tokens: Spacing.kt (AppSpacing), Typography.kt (AppTextStyle),
│                            # Color.kt (AppColors), AppRadius.kt (AppRadius, AppShape), AppSize.kt (AppIconSize,
│                            # AppBorderWidth, AppSize, AppElevation), DesignTokensPreviews.kt; plus Theme.kt
│                            # (ComposeFormTheme), AppTheme.kt (ComposeFormAppTheme - the light-only policy), Type.kt
└── components/
    ├── text/               # AppText (String or AnnotatedString, in one AppTextStyle - no free size/weight),
    │                        # AppIconLabelValue (icon + value, or label caption stacked above value;
    │                        # AppIconPosition: Start/End/Top/Bottom decides which side the icon sits on;
    │                        # optional subValue renders a second, smaller/muted caption below the value;
    │                        # optional trailingIcon sits next to the value itself, e.g. a copy glyph)
    ├── button/             # AppButton, AppOutlinedButton (+ AppButtonStyle: Primary/Success/Danger,
    │                        # both with an optional leadingIcon slot), AppStepperButton
    ├── layout/             # AppScaffold (topBar + optional bottomBar slot + content), AppPullToRefreshBox
    │                        # (wraps Material3's pull-to-refresh; isRefreshing/onRefresh + a BoxScope content slot)
    ├── input/              # AppTextField (+ AppTextFieldType: Text/Number/Email/Password), AppSearchField
    │                        # (pill-shaped filled search bar - distinct from AppTextField; leadingIcon
    │                        # defaults to none, trailingIcon defaults to none, both nullable composable
    │                        # slots so either/both can be omitted entirely), AppCheckbox,
    │                        # AppRadioButton, AppSwitch, AppDropdown (+ AppDropdownOption),
    │                        # AppRadioToggleChip, AppRadioCheckCircle
    ├── icon/                # AppIcon (non-interactive), AppIconButton (clickable)
    └── surface/             # AppTopBar (+ AppTopBarAction, AppTopBarScrollBehavior), AppCard (optional
                             # topContent slot renders before the padded content column, flush with the
                             # card's own bounds/corners - for a full-bleed banner), AppHorizontalDivider,
                             # AppStatusBadge (+ AppStatusTone: Success/Warning/Error/Info/Neutral - always
                             # shows a status dot), AppChip (selectable pill for filter tabs - no dot,
                             # communicates selection rather than state), AppBottomActionBar (flat elevated
                             # bar for a screen's pinned bottom actions), AppBottomSheet (wraps
                             # ModalBottomSheet, scrollable ColumnScope content slot), AppSnackbar (wraps
                             # SnackbarHostState; showMessage returns AppSnackbarResult - Dismissed/
                             # ActionPerformed - so callers react to e.g. a "Retry" action without seeing
                             # the raw Material3 SnackbarResult), AppProgressDialog (blocking,
                             # non-dismissable spinner overlay - for a reload with existing content behind
                             # it worth protecting from interaction) and AppProgressIndicator (a plain
                             # non-blocking inline spinner - for a screen's very first load, before there's
                             # any content yet), AppAlertDialog (wraps Material3's AlertDialog: title + message +
                             # confirm action with an AppButtonStyle tone, e.g. Danger for a destructive confirm, plus
                             # an optional dismiss action - null dismissText gives an acknowledge-only alert;
                             # dismissible=false blocks back press/outside tap; onDismissClick gives the
                             # dismiss button its own callback when it's a real second choice, e.g.
                             # "Save for later", so backing out stays a separate cancel)
```

## Design tokens

`theme/` holds the only values a design may use, and every component and screen takes its spacing, colors, shapes, sizes and text styles from them: `AppSpacing` (one scale for padding and gaps: `None` 0, `XXS` 2, `XS` 4, `S` 8, `M` 12, `L` 16, `XL` 24, `XXL` 32, `XXXL` 48 dp), `AppTextStyle` (eight styles that each fix size, weight and line height: `HeadingLarge`, `Heading`, `TitleBold`, `Title`, `BodyBold`, `Body`, `CaptionBold`, `Caption`; `toSpanStyle(color)` gives a span in one of them, e.g. a colored bold prefix or a link), `AppColors` (22 colors named by purpose, never by screen, e.g. a rejection banner uses `ErrorContainer`; raw values, all solid, only in its `internal` `AppPalette`; `Success`/`Warning` are for icons and badges, `SuccessText`/`WarningText` for words, `TextHint` for hints only, `Placeholder` for an image not loaded yet; the file needs only Compose's `Color`, so it can be copied into another app), `AppRadius`/`AppShape` (`S` 4, `M` 8, `L` 12, `XL` 16, plus `AppShape.Pill`), and `AppIconSize` (`S` 16, `M` 24, `L` 32, `XL` 40, `XXL` 56)/`AppBorderWidth`/`AppSize`/`AppElevation` (`theme/AppSize.kt`). `Theme.kt`'s light color scheme and `Type.kt`'s Material typography are filled from `AppColors`/`AppTextStyle`, so Material3's own defaults match too. `AppText` (`components/text/AppText.kt`, a `String` or an `AnnotatedString`) is the only way text is drawn, and it has no size or weight parameter, by design: pick the matching `AppTextStyle`. `theme/DesignTokensPreviews.kt` shows every token. A text style or color in a design that isn't a token is rounded to the nearest token, never added as a one-off. `build-logic`'s `checkDesignTokens` task (`DesignTokenCheck.kt`, registered on every Compose module but `:core:designsystem`, and run by `check`, so by `./gradlew build`) fails on a raw `sp`/`Color(0x...)`/`FontWeight.` in code (`-PdesignTokens.strict=false` makes it only warn); a line that genuinely needs a one-off (a chart's own colors) opts out with a trailing `// design-token-ok` comment saying why. Raw `dp` values are not checked: use the spacing and size tokens where one fits, and a plain `dp` where a screen needs its own size (an illustration, a photo, a feature-specific layout).

## Components

Components are organized by category (not a flat package) — when adding a new component, put it under the matching category subpackage, creating a new one if it doesn't fit an existing one.

## Conventions established by existing components

- Each component wraps a Material3 equivalent with a narrowed, opinionated API (e.g. `AppTextStyle` enum instead of raw `TextStyle` passthrough) — don't leak Material3/Foundation types (like `PaddingValues`) through a component's public signature if avoidable (see `AppScaffold`: it absorbs `innerPadding` internally via a `Box` rather than exposing it). A container component's `content` slot should still be typed with that container's actual scope (`AppCard`'s is `ColumnScope`, `AppBottomActionBar`'s is `RowScope`, `AppScaffold`'s is `BoxScope`) — the scope isn't a Material3/Foundation type worth hiding, and exposing the wrong one (or none) either silently breaks `weight`/`align` modifiers at runtime or blocks them outright.
- No component takes a free size or weight for its text. Where a caller genuinely needs to choose, it picks a token: `AppText`'s `style` + `color`, `AppCheckbox`/`AppRadioButton`/`AppRadioCheckCircle`/`AppRadioToggleChip`/`AppSwitch`/`AppDropdown`'s `labelStyle` + `labelColor` (and `AppDropdownOption`'s `style` + `color`), `AppIconLabelValue`'s `labelColor`/`valueStyle`/`valueColor`. Buttons, top bars and dialogs have one look and take none. This is how `:formbuilder` applies the JSON's `style` without the app losing its consistency.
- Spacing, colors, shapes and sizes inside a component come from the tokens (`AppSpacing`, `AppColors`, `AppShape`, `AppSize`...), never hardcoded `dp`/`Color(0x...)` values or `MaterialTheme.colorScheme`.
- Each category subpackage has its own `*Previews.kt` file (not one global previews file) with a private composable carrying stacked `@Preview(name = "Light", ...)` / `@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, ...)` annotations, wrapped in `ComposeFormTheme`.
- Modules outside `:core:designsystem` (e.g. `:app`) can reference `ImageVector` constants from `androidx.compose.material:material-icons-core` (or its superset, `material-icons-extended` — `:app` uses the extended artifact since it needs glyphs like `ContentCopy` outside the curated core set; both are separate artifacts with no Material3 dependency) directly and pass them into a designsystem component (`AppIcon`, `AppIconButton`, `AppTopBarAction`, `AppButton`'s `leadingIcon` slot, etc.) — but any `@Composable` slot lambda a caller *writes* (e.g. `AppIconLabelValue`'s `icon` param) still compiles as part of that caller's own module, so its body must only call designsystem-exposed composables (`AppIcon`, not raw Material3 `Icon`), never Material3 directly.
- Not everything a screen renders belongs in `:core:designsystem`, even when it's visually involved and looks reusable in principle. The boundary's purpose is specifically wrapping Material3 access `:app`/`:formbuilder` can't otherwise reach — a composition already buildable from exposed primitives (`AppText`, `AppIcon`, Foundation `Row`/`Column`/`Box`/`border`/`background`) has no Material3-wrapping reason to move, and "some other screen might want this shape someday" isn't a reason either - that's the same speculative-reuse trap the rest of this doc argues against for ordinary code. Ask two concrete questions instead of a hypothetical one: (1) does it have an *actual* second caller today, not an imagined future one? (2) does it use a Material3-derived default (`MaterialTheme.colorScheme...`) that its real caller(s) actually rely on, rather than always overriding? `AcquisitionApprovalDetailScreen`'s score-band step indicator and its score circle both answer no to both - one caller, always-explicit colors - so both live in their own feature module (`:feature:acquisition:ui`), built from `AppText`/`AppIcon` and the tokens plus plain Foundation shapes.

For the broader module architecture and the other module boundaries, see [`CLAUDE.md`](../../CLAUDE.md).
