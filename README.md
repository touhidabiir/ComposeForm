# ComposeForm

ComposeForm renders a fully interactive form from a JSON schema — no per-screen Compose UI code needed. You write (or fetch from an API) a JSON document describing fields, options, styling, layout, and conditional visibility; `parseFormSchema` turns it into a `FormSchema`, and `FormRenderer` draws it.

## Quick start

```kotlin
val schema = parseFormSchema(jsonString)

FormRenderer(
    schema = schema,
    onSubmit = { values -> /* Map<String, FormValue> of submitted data */ },
)
```

`FormValue` is `Text(value)` / `Option(id, value)` / `Options(selected: List<Option>)` — to get the plain answered value per field instead of pattern-matching yourself, call `values.toPlainValues()` for a flattened `Map<String, String>` (or `formValue.toPlainString()` for a single one). See [`formbuilder/README.md`](formbuilder/README.md) for the full JSON schema reference.

## Modules

The app is organised as feature slices on top of a thin shared `core`. Each business feature owns its `domain` (models + repository interfaces), `data` (API, DTOs, repository implementations), `ui` (screens, ViewModels, host Activity) and, when other modules open its screens, `navigation` (destinations). Data two features share moves into a core slice. The build enforces the dependency rules between them.

| Module | Description | Docs |
|---|---|---|
| `:app` | The application shell: launcher, the `@HiltAndroidApp` entry point, the `Navigator` implementation, the demo server-driven form flow (`DemoFormApi`), and the Hilt config `:core:network` needs (base URL, token storage). | [`CLAUDE.md`](CLAUDE.md) |
| `:feature:lead:{domain,data,ui,navigation}` | The lead dashboard. | [`CLAUDE.md`](CLAUDE.md) |
| `:feature:acquisition:{domain,data,ui,navigation}` | The acquisition approval list and detail/decision flow. | [`CLAUDE.md`](CLAUDE.md) |
| `:feature:specificform:{domain,data,ui,navigation}` | The server-driven "specific form": renders a `:formbuilder` schema, uploads the answers or saves them on the device, and lists saved forms to upload or reopen. | [`CLAUDE.md`](CLAUDE.md) |
| `:feature:login:{domain,data,ui,navigation}` | Sign-in: phone number, then OTP (read from the SMS); starts the session. | [`CLAUDE.md`](CLAUDE.md) |
| `:feature:webview:{ui,navigation}` | In-app web pages (`WebPageDestination(url, title)`), e.g. the privacy policy, instead of an external browser. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:lead:{domain,data}` | Core slice: lead types both features show, and their wire DTOs + mappers. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:location` | The device's location: `LocationTracker` (one fix or updates) and `rememberLocationRequester` (asks for permission and to turn location on, then gets the fix). | [`core/location/README.md`](core/location/README.md) |
| `:core:session:{domain,data}` | Core slice: the signed-in session (tokens, user, user type, the day it started), written by sign-in and read by `:app`. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:model` | `AppResult`/`AppError`, the result type every repository returns. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:network` | The HTTP client: main `Retrofit`, auth and token refresh, interceptors, `safeApiCall`. The only module that builds a client; feature `data` modules declare their own endpoints on it. | [`core/network/README.md`](core/network/README.md) |
| `:core:network-mock` | Canned backend responses (`MockDataInterceptor`) for the app's `mock` build flavor, so the app runs with no server. Only that flavor includes it, so no `sit`/`uat`/`prod` APK contains mock code. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:database` | Room infrastructure: `buildRoomDatabase` and `safeDbCall`. No tables; each `data` module that stores data locally declares its own entities, DAOs and database. | [`core/database/README.md`](core/database/README.md) |
| `:core:navigation` | `Destination`/`Navigator`/`DestinationHandler`: how one module opens another feature's screens without depending on its `ui`. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:designsystem` | All Material3-based UI, plus the app theme. The only module allowed to depend on Material3 — everything else goes through its wrapped components (`AppText`, `AppButton`, `AppScaffold`, etc.). | [`core/designsystem/README.md`](core/designsystem/README.md) |
| `:common` | Compose helpers and strings shared by more than one feature. | [`CLAUDE.md`](CLAUDE.md) |
| `:core:camera` | Photo capture with CameraX: `PhotoCapture` to embed in a Compose screen, `OpenPhotoCapture` to open it from any Activity/Fragment (XML screens included). The caller picks the front or back camera; the screen has a flash on/off button. | [`core/camera/README.md`](core/camera/README.md) |
| `:formbuilder` | Parses a JSON form schema (`kotlinx.serialization`) and renders it using `:core:designsystem`'s components. | [`formbuilder/README.md`](formbuilder/README.md) |

## Build flavors

`:app` has four flavors: `mock` (canned responses, no server), `sit`, `uat` and `prod` (each calls its own backend). Each combines with `debug`/`release`, e.g. `./gradlew :app:assembleMockDebug` or `./gradlew :app:assembleProdRelease`; `mock`, `sit` and `uat` have their own application ID, so all four install side by side. See "Build flavors" in [`CLAUDE.md`](CLAUDE.md).

Shared build setup lives in convention plugins under `build-logic/` (see [`build-logic/README.md`](build-logic/README.md)). A shareable write-up of the architecture, with diagrams, is in [`docs/architecture.docx`](docs/architecture.docx).

See [`CLAUDE.md`](CLAUDE.md) for the full architecture, build/test commands, and the build-enforced module boundaries.
