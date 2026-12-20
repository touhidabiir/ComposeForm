# `:formbuilder` — JSON-driven dynamic forms

An Android library module (namespace `com.touhid.composeform.formbuilder`) that parses a JSON form schema (`kotlinx.serialization`) and renders it using `:core:designsystem`'s components. Subject to the Material3-free boundary described in `CLAUDE.md` — it depends on `:core:designsystem` only, never Material3 directly.

```
formbuilder/src/main/java/com/touhid/composeform/formbuilder/
├── schema/                  # FormSchema, FormField (sealed interface + 8 types), FormOption, FormInsets,
│                            # FormTextStyle, FormSize, FormOrientation, FormValue — the JSON-facing data model
├── FormSchemaParser.kt      # parseFormSchema(jsonString): FormSchema
├── FormValidator.kt         # internal validate(schema, values): Map<String, String> (field key -> error)
├── FormFieldMappers.kt      # FormTextStyle -> nearest AppTextStyle + color, inputType string -> AppTextFieldType,
│                            # FormSize -> Modifier (fillMaxWidth/Height, fixed dp, or no-op for wrap_content)
├── FormState.kt             # internal FormState (values + touched), rememberSaveable via a kotlinx.serialization Saver
├── FormRenderer.kt          # public FormRenderer(schema, modifier, onSubmit) entry point
└── FormRendererPreviews.kt
```

The rest of this document is a reference for **what the JSON schema supports**.

## Quick start

```kotlin
val schema = parseFormSchema(jsonString)

FormRenderer(
    schema = schema,
    onSubmit = { values -> /* Map<String, FormValue> of submitted data */ },
)
```

`FormValue` is `Text(value)` / `Option(id, value)` / `Options(selected: List<Option>)` — to get the plain answered value per field instead of pattern-matching yourself, call `values.toPlainValues()` for a flattened `Map<String, String>` (or `formValue.toPlainString()` for a single one).

## Top-level schema

Every JSON document is a single object with these properties:

| Property | Type | Default | Description |
|---|---|---|---|
| `fields` | array of fields (required) | — | The fields to render, in order. See [Field types](#field-types). |
| `screenTitle` | string, nullable | `null` | Used as the screen's top app bar title when `FormRenderer` is hosted inside `AppScaffold`/`AppTopBar`. If omitted, the hosting screen falls back to its own default title. |
| `numbered` | boolean | `false` | When `true`, prefixes each answerable field's label with its live serial number (`"1. What is your name?"`). Only counts `inputBox`, `checkbox`, `checkboxGroup`, `radio`, `switch`, and `dropdown` fields — `text` and `submit` are never numbered. The count only includes currently-visible fields, so a field hidden/shown via `visibleWhen` immediately renumbers everything after it. |
| `language` | string | `"en"` | One of `"en"` or `"bn"`. Selects both the numeral script used when `numbered` is `true` (`"bn"` renders question numbers as Bangla numerals, `১, ২, ৩...`, instead of Arabic digits) and the font every field in this schema renders with — `"en"` uses Inter, `"bn"` uses Noto Sans Bengali. Both are bundled variable fonts (no network access or Google Play Services needed). Does not translate any other text; field/option labels are still authored directly in whichever language the JSON already uses. |

## Properties common to every field

Every field, regardless of `type`, accepts:

| Property | Type | Default | Description |
|---|---|---|---|
| `type` | string (required) | — | Discriminator selecting the field's shape. One of `text`, `inputBox`, `checkbox`, `checkboxGroup`, `radio`, `switch`, `dropdown`, `submit`. |
| `key` | string (required) | — | Identifies the field in the submitted data map and in `visibleWhen` references. Must be unique within a schema. |
| `label` | string | `""` | Display text. A blank label is simply skipped (no empty space reserved) — useful when a preceding `text` field supplies the heading for a group instead. |
| `margin` | [`FormInsets`](#forminsets) | all zero | Space *outside* the field, separating it from neighbors. |
| `padding` | [`FormInsets`](#forminsets) | all zero | Space *inside* the field, around its content. |
| `style` | [`FormTextStyle`](#formtextstyle), nullable | `null` | Font size/color/weight for the field's text. |
| `size` | [`FormSize`](#formsize) | width `match_parent`, height `wrap_content` | The field's own width/height. |
| `border` | [`FormBorder`](#formborder), nullable | `null` | Optional border drawn around the field. |
| `visibleWhen` | [`FormVisibilityCondition`](#conditional-visibility-visiblewhen), nullable | `null` | Hides the field unless the condition is satisfied. See [Conditional visibility](#conditional-visibility-visiblewhen). |

### `FormInsets`

```json
{ "top": 8, "bottom": 8, "left": 0, "right": 0 }
```

All four are optional `Int` dp values, default `0`. Any subset may be given — omitted sides stay `0`.

### `FormTextStyle`

```json
{ "size": 16, "color": "#1F1F1F", "weight": "medium" }
```

| Property | Type | Description |
|---|---|---|
| `size` | Int, nullable | Font size in sp, snapped to the app's nearest text style: 22+ `HeadingLarge` (24), 18-21 `Heading` (20), 15-17 `Title` (16), 13-14 `Body` (14), below 13 `Caption` (12); absent = `Body`. |
| `color` | string, nullable | Hex color: `#RRGGBB` or `#AARRGGBB`. |
| `weight` | string, nullable | `bold` or `semibold` picks the bold variant of that style (headings are always bold); any other value keeps the regular one. |

The form can't ask for a size or weight the app doesn't have, so a server-driven form looks like every other screen whatever its JSON says. A `submit` button ignores `style`: buttons have one look across the app.

### `FormSize`

```json
{ "width": "match_parent", "height": "wrap_content" }
```

Each of `width`/`height` is one of:
- `"match_parent"` — fill available space on that axis.
- `"wrap_content"` — size to content (the default for both, except `width` defaults to `match_parent`).
- a numeric string (e.g. `"200"`) — a fixed dp value.

### `FormBorder`

```json
{ "color": "#9E9E9E", "width": 1, "radius": 12 }
```

| Property | Type | Default | Description |
|---|---|---|---|
| `color` | string | `"#000000"` | Hex color. |
| `width` | Int | `1` | Border thickness in dp. |
| `radius` | Int | `0` | Corner radius in dp. |

## Field types

### `text`

A display-only heading/label. No properties beyond the common set above — its whole purpose is `label` + `style`.

### `inputBox`

A text input field.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must be non-blank to pass validation. |
| `inputType` | string | `"text"` | One of `text`, `number`, `email`, `password` — controls keyboard type and (for `password`) masking. Unrecognized values fall back to `text`. |
| `defaultValue` | string | `""` | Pre-filled value. |
| `pattern` | string, nullable | `null` | Regex the value must match (only checked when non-empty). |
| `errorMessage` | string, nullable | `null` | Custom message shown instead of the default one when any validation rule fails. |
| `minLength` / `maxLength` | Int, nullable | `null` | Length bounds. |
| `editable` | Boolean | `true` | `false` blocks typing (keyboard never appears) but keeps the field visually normal — if it also has `pickerScreen`, tapping anywhere on the field (not just the icon) opens the picker. |
| `enabled` | Boolean | `true` | `false` fully disables the field — greyed out, no focus, no typing, and the picker icon (if any) also stops responding. |
| `pickerScreen` | [`FormSchema`](#top-level-schema), nullable | `null` | Opens a picker screen when its trailing icon (or, if `editable: false`, the whole field) is tapped. See [Nested picker screens](#nested-picker-screens-pickerscreen). |

### `checkbox`

A single checkbox.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must be checked to pass validation. |
| `defaultValue` | Boolean | `false` | Initial checked state. |

### `switch`

A toggle switch — same shape as `checkbox`.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must be on to pass validation. |
| `defaultValue` | Boolean | `false` | Initial state. |

### `radio`

A single-select group of options.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must have a selection to pass validation. |
| `options` | array of [`FormOption`](#formoption) (required) | — | The choices. |
| `orientation` | `"vertical"` \| `"horizontal"` | `"vertical"` | Layout direction. Horizontal options are distributed with equal width. |
| `appearance` | `"dot"` \| `"check"` \| `"toggle"` | `"dot"` | `dot` = standard Material radio button; `check` = checkmark-in-circle list item; `toggle` = equal-width pill/chip. |
| `optionsUrl` | string, nullable | `null` | See [Dynamic options (`optionsUrl`)](#dynamic-options-optionsurl) below. |

### `dropdown`

A single-select dropdown menu.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must have a selection to pass validation. |
| `options` | array of [`FormOption`](#formoption) (required) | — | The choices. |
| `optionsUrl` | string, nullable | `null` | See [Dynamic options (`optionsUrl`)](#dynamic-options-optionsurl) below. |

### `checkboxGroup`

A multi-select group of checkboxes.

| Property | Type | Default | Description |
|---|---|---|---|
| `required` | Boolean | `false` | Must have at least one selection to pass validation. |
| `options` | array of [`FormOption`](#formoption) (required) | — | The choices. |
| `orientation` | `"vertical"` \| `"horizontal"` | `"vertical"` | Layout direction. |
| `optionsUrl` | string, nullable | `null` | See [Dynamic options (`optionsUrl`)](#dynamic-options-optionsurl) below. |

### `submit`

The submit button. Disabled automatically while any field in the same schema fails validation; calls the `onSubmit` callback with the current submitted values when tapped.

| Property | Type | Default | Description |
|---|---|---|---|
| `sticky` | Boolean | `false` | `false` (default): the button scrolls with the rest of the form content, exactly like any other field. `true`: the button is pinned to the bottom of the screen, and the remaining fields scroll in the space above it. |
| `appearance` | `"plain"` \| `"stepper"` | `"plain"` | `plain` = today's single-zone button. `stepper` = a pill-shaped button split into a progress zone (`progressText`) and a label zone with a fixed trailing chevron — for survey/wizard-style "next step" buttons. |
| `progressText` | string, nullable | `null` | Only used when `appearance` is `"stepper"` — literal text shown in the left zone (e.g. `"১/১০"`). Not computed automatically; author it directly in the JSON. If `null`, the left zone and divider are omitted. |

## `FormOption`

Used by `radio`, `dropdown`, and `checkboxGroup`:

```json
{ "id": "male", "value": "Male", "default": false, "style": { "weight": "bold" }, "margin": { "top": 4, "bottom": 4 } }
```

| Property | Type | Default | Description |
|---|---|---|---|
| `id` | string (required) | — | Returned in submitted data; not shown to the user. |
| `value` | string (required) | — | The displayed text. |
| `default` | Boolean | `false` | Pre-selects this option (first matching option wins for single-select fields). |
| `style` | [`FormTextStyle`](#formtextstyle), nullable | `null` | Per-option text styling. |
| `margin` / `padding` | [`FormInsets`](#forminsets) | all zero | Per-option spacing — this is what actually creates the gap between adjacent options in a group (the group itself applies no arrangement spacing). |
| `border` | [`FormBorder`](#formborder), nullable | `null` | Per-option border. |

## Nested picker screens (`pickerScreen`)

An `inputBox` field can carry a *complete second `FormSchema`* under `pickerScreen`. Tapping the field's trailing search icon (or, when `editable: false`, anywhere on the field) navigates to a screen that renders that nested schema. Whichever field in the picker schema isn't `text` or `submit` is treated as "the answer" — its submitted value is written back into the field that opened the picker, and the picker screen is popped.

Because the picker's schema is nested directly in the same JSON document (rather than referenced by an ID the app has to know about), adding a new picker-enabled field is a pure JSON/backend change — no app code changes required.

```json
{
  "type": "inputBox", "key": "location", "label": "Location Type", "required": true,
  "pickerScreen": {
    "screenTitle": "Select Location Type",
    "fields": [
      {
        "type": "radio", "key": "location_type", "required": true, "orientation": "vertical", "appearance": "check",
        "options": [
          { "id": "inside_market", "value": "Inside the market" },
          { "id": "beside_road", "value": "Beside the road" }
        ]
      },
      { "type": "submit", "key": "submit", "label": "Confirm" }
    ]
  }
}
```

## Dynamic options (`optionsUrl`)

`radio`, `checkboxGroup`, and `dropdown` fields also accept an `optionsUrl: String?`. Like `nextFormUrl`/`submitUrl` on a page response, this is **inert metadata that `:formbuilder` never reads or acts on** — `FormRenderer` simply renders whatever `options` list the field already has, exactly as if `optionsUrl` weren't there. It exists purely for the hosting app to interpret: read the URL, fetch the options from wherever they really live (a backend, in the demo app's case a stub), and merge them into the schema *before* handing that schema to `FormRenderer`.

This works the same whether the field sits at the top level of a page's schema or is nested inside a `pickerScreen` — e.g. a `spot_code`/`bmcc_code` radio group inside a `pickerScreen`, shipped with `"options": []` because the JSON author doesn't know the values yet, or a plain top-level `gender` radio on the main page whose choices should be extended from a backend:

```json
{
  "type": "radio", "key": "location_type", "required": true,
  "optionsUrl": "demo://options/location-types",
  "options": [
    { "id": "inside_market", "value": "Inside the market" }
  ]
}
```

The app's demo flow (`app/src/main/java/com/touhid/composeform/flow/DemoFormApi.kt`, `FormFlowViewModel.kt`, `MainActivity.kt`) shows the full round trip:

- `FormSchemaOptions.kt` (`:formbuilder`) provides two pure, non-networking helpers: `FormSchema.fieldsWithOptionsUrl()` returns every field key + `optionsUrl` pair among that schema's **immediate** fields only (it does not descend into a nested `pickerScreen` — each schema level is its own independent, lazily-resolved fetch scope); `FormSchema.withOptions(key, options)` returns a copy of the schema with `options` **appended** (not replaced) on the matching field, recursing into `pickerScreen` so it can find a match at any depth.
- `DemoFormApi.fetchOptions(url)` is a stand-in fetch (`delay(...)` + canned data, no real networking) mirroring how `fetchPage`/`submit` stand in for `nextFormUrl`/`submitUrl`.
- Two call sites perform the identical fetch → `withOptions` merge, each scoped to its own schema level: `FormFlowViewModel.loadPage()` for fields on the main page (merged in before the page's `Loading` state resolves to `Page`, reusing the same `Loading`/`Error` states and Retry button already used for `fetchPage` failures), and `MainActivity`'s picker destination for fields inside whichever `pickerScreen` was just opened (its own local "Loading options…" text and Retry button). Both are lazy — resolved right when that schema is about to render — and both re-fetch every time, since revisiting either recomputes/recomposes fresh state.

## Conditional visibility (`visibleWhen`)

Any field can be shown only when another field's current value matches a rule:

```json
{
  "key": "gender",
  "operator": "notEquals",
  "values": ["male"]
}
```

| Property | Type | Description |
|---|---|---|
| `key` | string (required) | The other field's `key` to read the current value from. |
| `operator` | `"equals"` \| `"notEquals"` | `equals` is satisfied when the trigger field's current value (or, for a multi-select trigger, *any* of its selected values) matches *any* entry in `values`. `notEquals` is satisfied when *none* of them do. Both use the full `values` list the same way, whether it has one entry or many — there's no `"in"` operator; put multiple entries under `equals`/`notEquals` directly to match/exclude a set. |
| `values` | array of strings (required) | Comparison value(s) — one entry for a simple equality check, or several to match/exclude a set. For option-based fields (`radio`/`dropdown`/`checkboxGroup`), compare against the option `id`, not `value`. |

If the referenced field has no current value at all (never touched, no default, or itself currently hidden), the condition is **not satisfied** for every operator — including `notEquals`. A field that becomes hidden has its value cleared from the submitted data immediately.

Example (mirrors the shipped demo): a newsletter opt-in only appears once a gender selection has been made and isn't `male`:

```json
{
  "type": "radio", "key": "newsletter", "label": "Subscribe to newsletter?",
  "visibleWhen": { "key": "gender", "operator": "notEquals", "values": ["male"] },
  "options": [
    { "id": "yes", "value": "Yes" },
    { "id": "no", "value": "No" }
  ]
}
```

## Validation rules

| Field type | `required` means |
|---|---|
| `inputBox` | Non-blank. Also independently checks `pattern` (if non-empty), `minLength`, `maxLength` regardless of `required`. |
| `checkbox` / `switch` | Must be checked/on. |
| `radio` / `dropdown` | Must have a selection. |
| `checkboxGroup` | Must have at least one selection. |
| `text` / `submit` | Not applicable — never produce a validation error. |

The `submit` button is disabled whenever any field in the schema currently has a validation error. Per-field error text only appears once that field has been touched, so the button being disabled from the very first frame doesn't create a dead end.

## Full worked example

```json
{
  "screenTitle": "Sign Up",
  "fields": [
    { "type": "text", "key": "heading", "label": "Sign Up", "style": { "size": 24, "weight": "bold" } },
    { "type": "inputBox", "key": "name", "label": "Name", "required": true },
    {
      "type": "inputBox", "key": "email", "label": "Email", "required": true, "inputType": "email",
      "pattern": "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
      "errorMessage": "Enter a valid email address"
    },
    {
      "type": "radio", "key": "gender", "label": "Gender", "required": true, "orientation": "horizontal",
      "options": [
        { "id": "male", "value": "Male" },
        { "id": "female", "value": "Female" }
      ]
    },
    {
      "type": "radio", "key": "newsletter", "label": "Subscribe to newsletter?",
      "visibleWhen": { "key": "gender", "operator": "notEquals", "values": ["male"] },
      "options": [
        { "id": "yes", "value": "Yes", "default": true },
        { "id": "no", "value": "No" }
      ]
    },
    {
      "type": "dropdown", "key": "country", "label": "Country", "required": true,
      "options": [
        { "id": "bangladesh", "value": "Bangladesh" },
        { "id": "india", "value": "India" }
      ]
    },
    { "type": "checkbox", "key": "acceptTerms", "label": "I agree to the terms and conditions", "required": true },
    { "type": "submit", "key": "submit", "label": "Submit" }
  ]
}
```

## Alternate input format: `parseSpecificFormSchema`

Alongside the generic `parseFormSchema`, `formbuilder/.../SpecificFormSchemaParser.kt` exposes a second, one-off entry point — `parseSpecificFormSchema(jsonString: String): FormSchema` — for a specific external JSON format (Bangla survey-style questions) that uses different key names but a similar shape. It maps into the exact same `FormSchema`/`FormField` model as `parseFormSchema`, so `FormRenderer` needs no changes to render either.

| Specific format | Generic equivalent |
|---|---|
| `{ "questions": [...] }` | `{ "fields": [...] }` |
| `question.key` | `field.key` (same name) |
| `question.question` | `field.label` |
| `question.type: "single_choice"` | `type: "radio"` (also the fallback for any unrecognized `type`) |
| `question.type: "multiple_choice"` | `type: "checkboxGroup"` |
| `question.orientation: "horizontal"` / `"vertical"` | `orientation` (identical values, reused as-is) |
| `question.answers: [{key, value}]` | `field.options: [{id, value}]` (`key` → `id`) |
| `question.depends_on: {question, answer}` | `field.visibleWhen: {key, operator: "equals", values: [answer]}` |
| `question.is_dependent`, answer-level `show`/`hide` | *(ignored — redundant with `depends_on`, which alone fully determines `visibleWhen`)* |

Notable differences from `parseFormSchema`:
- Always sets `numbered = true` and `language = "bn"` on the resulting schema (this format is always a numbered Bangla survey).
- Injects default spacing (`margin` on each question and each option) and a default text color (`#262626`) since the format carries no styling info at all.
- Does **not** add a `submit` field — the format has no such concept, so the caller appends one after parsing: `parseSpecificFormSchema(json).copy(fields = schema.fields + FormField.Submit(key = "submit", label = "..."))`.
- `required` is left at the schema default (`false`) on every mapped field, since the format has no equivalent property.

## Where to modify this

| To do this | Edit these files |
|---|---|
| Add a property to an existing field type | `formbuilder/.../schema/FormField.kt` (add the property to the relevant data class), then wire its effect in `formbuilder/FormRenderer.kt`'s `RenderField`. |
| Change how a JSON string/enum maps to a Compose value | `formbuilder/FormFieldMappers.kt`. |
| Change validation rules | `formbuilder/FormValidator.kt`. |
| Change conditional-visibility semantics | `formbuilder/FormFieldVisibility.kt`. |
| Add a brand new field `type` | Add a variant to the `FormField` sealed interface (`FormField.kt`), register its `"type"` discriminator string in `FormFieldSerializer`, add a rendering branch in `FormRenderer.kt`'s `RenderField`. |

For the broader module architecture (why `:core:designsystem`/`:formbuilder`/`:app`/`:core:network` and the feature slices are split the way they are, and the Material3-encapsulation boundary), see [`CLAUDE.md`](../CLAUDE.md).
