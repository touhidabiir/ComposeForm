# `:core:location`

An Android library module (namespace `com.touhid.composeform.location`) that gives any feature the device's location. It uses Google Play's fused location provider. It offers two entry points:

| Entry point | Use it from | What it does |
| --- | --- | --- |
| `rememberLocationRequester(onResult)` | A composable screen | Asks for the permission and to turn location on when needed, then gets one position. Every `request()` ends in exactly one `onResult`. |
| `LocationTracker` (inject it) | A ViewModel, repository or worker | Reports what's possible right now: `hasPermission()`, `currentLocation()`, `updates()`. Never asks the user anything. |

Only a composable can ask for a permission, because Android needs an Activity on screen to show the prompt. So the rule is: **the ViewModel decides when a location is needed, the screen gets it, and the result goes back to the ViewModel.** `:feature:login:ui`'s OTP screen (`OtpScreen` + `OtpViewModel`) works this way and is a complete example.

## Setup

In your feature's `ui/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":core:location"))
}
```

That's all. `:app` already depends on this module, so:
- Hilt already sees the `LocationTracker` binding.
- The `ACCESS_FINE_LOCATION`/`ACCESS_COARSE_LOCATION` permissions from this module's manifest are already merged into the app.

## The API

```kotlin
interface LocationTracker {
    fun hasPermission(): Boolean
    suspend fun currentLocation(timeout: Duration = 15.seconds): LocationOutcome
    fun updates(interval: Duration): Flow<GeoPoint>
}

sealed interface LocationOutcome {
    data class Found(val point: GeoPoint) : LocationOutcome
    data object NoPermission : LocationOutcome   // the user refused the permission
    data object Disabled : LocationOutcome       // location is off and the user didn't turn it on
    data object Unavailable : LocationOutcome    // no position in time (indoors, no signal); retrying may work
}

data class GeoPoint(val latitude: Double, val longitude: Double, val accuracyMeters: Float?)

@Composable
fun rememberLocationRequester(onResult: (LocationOutcome) -> Unit): LocationRequester
class LocationRequester { fun request() }
```

`currentLocation()` stops by itself once it has a position or the timeout passes. It falls back to the last known position, and it stops early if its coroutine is cancelled.

## Getting the location on a screen

### 1. ViewModel: ask through state, receive the result

```kotlin
data class VisitState(
    val location: GeoPoint? = null,
    // One-shot: "screen, please get the location". Cleared by onLocationRequestStarted().
    val needsLocation: Boolean = false,
    // Why there's no location, when the user is waiting for one.
    val locationProblem: LocationOutcome? = null,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class VisitViewModel @Inject constructor(
    private val repository: VisitRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VisitState())
    val state: StateFlow<VisitState> = _state.asStateFlow()

    init {
        // Start as the screen opens, so the location is usually ready before Submit is tapped.
        _state.update { it.copy(needsLocation = true) }
    }

    // The screen has started the request; clear the flag so it doesn't run twice.
    fun onLocationRequestStarted() {
        _state.update { it.copy(needsLocation = false) }
    }

    fun onLocationResult(outcome: LocationOutcome) {
        when (outcome) {
            is LocationOutcome.Found ->
                _state.update { it.copy(location = outcome.point, locationProblem = null) }
            LocationOutcome.NoPermission,
            LocationOutcome.Disabled,
            LocationOutcome.Unavailable ->
                _state.update { it.copy(locationProblem = outcome) }
        }
    }

    fun onSubmit() {
        val location = _state.value.location
        if (location == null) {
            // No location yet: ask again. This asks for permission again if needed.
            _state.update { it.copy(needsLocation = true) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            // Pass plain Doubles down: domain modules can't see GeoPoint (see "Rules" below).
            repository.submitVisit(location.latitude, location.longitude)
            _state.update { it.copy(isSubmitting = false) }
        }
    }
}
```

### 2. Screen: run the request when the ViewModel asks

```kotlin
import com.touhid.composeform.location.LocationOutcome
import com.touhid.composeform.location.rememberLocationRequester

@Composable
internal fun VisitScreen(viewModel: VisitViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val location = rememberLocationRequester(onResult = viewModel::onLocationResult)

    LaunchedEffect(state.needsLocation) {
        if (state.needsLocation) {
            viewModel.onLocationRequestStarted()
            location.request()
        }
    }

    // ... the rest of your UI ...

    state.locationProblem?.let { problem ->
        AppText(
            text = when (problem) {
                LocationOutcome.NoPermission -> stringResource(R.string.visit_location_no_permission)
                LocationOutcome.Disabled -> stringResource(R.string.visit_location_off)
                else -> stringResource(R.string.visit_location_unavailable)
            },
        )
    }
    AppButton(text = stringResource(R.string.visit_submit), onClick = viewModel::onSubmit)
}
```

### What `request()` does for you

1. **Permission missing:** shows the system prompt.
   - If the user said no before, it first shows an `AppAlertDialog` explaining why.
   - If they chose "Don't allow" for good, it shows a dialog offering to open the app's settings instead.
2. **Location switched off:** shows Play services' one-tap "turn on location" dialog.
3. **Then:** calls `LocationTracker.currentLocation()` and passes the outcome to `onResult`.

Your screen never handles the permission itself. The built-in dialogs use this module's own `location_*` strings.

## Without a screen: inject `LocationTracker`

Use this where nobody can be asked, for example adding coordinates during a background sync after permission was granted on some screen.

```kotlin
class VisitSync @Inject constructor(
    private val tracker: LocationTracker,
) {
    suspend fun currentPoint(): GeoPoint? {
        if (!tracker.hasPermission()) return null
        return (tracker.currentLocation(timeout = 10.seconds) as? LocationOutcome.Found)?.point
    }
}
```

### Continuous updates

`updates(interval)` emits a position every `interval` while the flow is collected, and stops the GPS requests when collection stops. It throws `SecurityException` if the permission is missing, so check `hasPermission()` first. Alternatively, run `rememberLocationRequester` once on the screen before starting.

```kotlin
@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val tracker: LocationTracker,
) : ViewModel() {

    private val _points = MutableStateFlow<List<GeoPoint>>(emptyList())
    val points: StateFlow<List<GeoPoint>> = _points.asStateFlow()

    private var tracking: Job? = null

    // Call once the screen's LocationRequester has reported Found, so the permission is granted.
    fun startTracking() {
        if (tracking != null || !tracker.hasPermission()) return
        tracking = tracker.updates(interval = 30.seconds)
            .onEach { point -> _points.update { it + point } }
            .launchIn(viewModelScope)  // stops when the ViewModel is cleared
    }

    fun stopTracking() {
        tracking?.cancel()
        tracking = null
    }
}
```

## Testing

- **ViewModel tests:** the ViewModel never touches Android location APIs in the screen-driven pattern. Call `onLocationResult(...)` with whichever outcome you want to test:
  ```kotlin
  viewModel.onLocationResult(LocationOutcome.Found(GeoPoint(23.81, 90.41, accuracyMeters = 5f)))
  viewModel.onLocationResult(LocationOutcome.NoPermission)
  ```
- **Classes that inject `LocationTracker`:** it's an interface, so pass a fake:
  ```kotlin
  class FakeLocationTracker(var outcome: LocationOutcome) : LocationTracker {
      override fun hasPermission() = outcome != LocationOutcome.NoPermission
      override suspend fun currentLocation(timeout: Duration) = outcome
      override fun updates(interval: Duration): Flow<GeoPoint> =
        (outcome as? LocationOutcome.Found)?.let { flowOf(it.point) } ?: emptyFlow()
  }
  ```

## Rules

- **The ViewModel never asks for the permission.** It only sets `needsLocation`; the screen calls `request()`.
- **Clear `needsLocation` when the screen starts the request** (`onLocationRequestStarted()`). Otherwise a recomposition or a configuration change runs it again.
- **Handle every outcome.** `request()` always ends in exactly one `onResult`, so the ViewModel never waits forever, but it must show something useful for `NoPermission`, `Disabled` and `Unavailable`.
- **Pass coordinates into `domain` and `data` as plain `Double`s,** as `LoginRepository.verifyOtp(phoneNumber, otp, latitude, longitude)` does. A `domain` module may depend only on `:core:model`, so it can't use `GeoPoint`.
- **Your own messages go in your feature's `strings.xml`,** with its prefix (like `login_location_*`). Don't add feature messages to this module.

## What's inside

| File | Visibility | What it is |
| --- | --- | --- |
| `LocationTracker.kt` | public | The interface above. |
| `LocationOutcome.kt`, `GeoPoint.kt` | public | The result types. |
| `LocationRequester.kt` | public | `rememberLocationRequester` and the permission, settings and turn-on flow. |
| `FusedLocationTracker.kt` | internal | The `LocationTracker` implementation, on `FusedLocationProviderClient`. |
| `LocationModule.kt` | internal | Binds `LocationTracker` as a `@Singleton`, plus `LocationEntryPoint`, which lets the composable reach it without a ViewModel. |
| `res/values/strings.xml` | — | The built-in dialogs' `location_*` strings. |
| `AndroidManifest.xml` | — | `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` (either is enough). |
