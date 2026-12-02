# `:core:camera`

An Android library module (namespace `com.touhid.composeform.camera`) for taking a photo with CameraX from a Compose screen. It's kept out of `:common` so that only the modules that take photos get CameraX on their classpath.

`PhotoCapture` is a full camera screen you put in your own composable. It handles:
- **Permission:** asks for `CAMERA`, explains why, and offers the app's Settings page after "Don't allow" for good.
- **The camera:** the live image, a flash button (off → auto → on, shown only when the camera has a flash) and a capture button.
- **Saving:** writes the photo to a file you choose, and calls you back only once the file is complete.

Your screen and ViewModel only decide when to show the camera and what to do with the photo. This guide covers Compose screens only.

## Setup

In your feature's `ui/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":core:camera"))
    // Only if you show the photo with AsyncImage (see "Showing the photo"):
    implementation(libs.coil.compose)
}
```

Nothing else is needed:
- **No Hilt:** the module has nothing to inject.
- **Manifest:** its `CAMERA` permission and `android.hardware.camera.any` (`required="false"`) reach the app through your feature's dependency.

## The API

```kotlin
@Composable
fun PhotoCapture(
    newFile: () -> File,            // called once per capture: return a new file each time
    onCaptured: (File) -> Unit,     // the photo is completely written
    onError: (Throwable) -> Unit,   // capture failed; the partial file is already deleted
    modifier: Modifier = Modifier,
    lens: CameraLens = CameraLens.Back,
    onBackClick: (() -> Unit)? = null,  // non-null shows a back arrow at the top start
)

enum class CameraLens { Back, Front }
```

| `lens` | Layout |
| --- | --- |
| `CameraLens.Back` (default) | The camera image fills a black screen, with the flash and capture buttons over it at the bottom. |
| `CameraLens.Front` | The image sits in a box on a white screen, above the Bangla selfie instructions and the buttons. Most front cameras have no flash, so the flash button usually doesn't show. |

The user can't switch cameras. If the device lacks the requested camera, the other one (and its layout) is used. A device with no camera at all shows a "camera unavailable" message.

## Where to save the photo

`newFile` must return a **new** file on every call. Put it in app-specific storage, which needs no storage permission:

```kotlin
// filesDir: kept until you delete it. Use it for photos that must survive until they're uploaded.
fun newPhotoFile(context: Context): File =
    File(context.filesDir, "photos").apply { mkdirs() }
        .let { File(it, "visit_${System.currentTimeMillis()}.jpg") }

// cacheDir: Android may delete it when space runs low. Fine for a photo used right away.
File(context.cacheDir, "selfie_${System.currentTimeMillis()}.jpg")
```

Delete a photo yourself once you no longer need it, for example after a successful upload.

## Taking a photo from a screen

Show `PhotoCapture` on top of your screen while the ViewModel says the camera is open. Everything stays in one screen and one ViewModel.

### 1. ViewModel

Keep the photo as a path `String` in state, not a `File`: it's a plain value, easy to save and to send down to `domain`.

```kotlin
data class VisitState(
    val isCameraOpen: Boolean = false,
    val photoPath: String? = null,
    val photoError: Boolean = false,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class VisitViewModel @Inject constructor(
    private val repository: VisitRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VisitState())
    val state: StateFlow<VisitState> = _state.asStateFlow()

    fun onTakePhotoClick() {
        _state.update { it.copy(isCameraOpen = true, photoError = false) }
    }

    fun onCameraClosed() {
        _state.update { it.copy(isCameraOpen = false) }
    }

    fun onPhotoCaptured(file: File) {
        // Retaking replaces the old photo: delete it so it doesn't pile up in storage.
        _state.value.photoPath?.let { File(it).delete() }
        _state.update { it.copy(photoPath = file.absolutePath, isCameraOpen = false) }
    }

    fun onPhotoError() {
        // Keep the camera open so the user can try again; the screen shows a message.
        _state.update { it.copy(photoError = true) }
    }

    // One-shot: cleared once shown, so the next failure shows again.
    fun onPhotoErrorShown() {
        _state.update { it.copy(photoError = false) }
    }

    fun onSubmit() {
        val path = _state.value.photoPath ?: return
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            repository.submitVisit(photoPath = path)
            _state.update { it.copy(isSubmitting = false) }
        }
    }
}
```

### 2. Screen

```kotlin
import com.touhid.composeform.camera.CameraLens
import com.touhid.composeform.camera.PhotoCapture
import com.touhid.composeform.camera.R as CameraR
import com.touhid.composeform.designsystem.components.surface.AppSnackbarHost
import com.touhid.composeform.designsystem.components.surface.rememberAppSnackbarHostState

@Composable
internal fun VisitScreen(viewModel: VisitViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = rememberAppSnackbarHostState()

    Box(Modifier.fillMaxSize()) {
        if (state.isCameraOpen) {
            // System Back closes the camera, the same as its back arrow.
            BackHandler(onBack = viewModel::onCameraClosed)

            PhotoCapture(
                newFile = { newPhotoFile(context) },
                onCaptured = viewModel::onPhotoCaptured,
                onError = { viewModel.onPhotoError() },
                lens = CameraLens.Back,
                onBackClick = viewModel::onCameraClosed,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            VisitForm(
                photoPath = state.photoPath,
                onTakePhotoClick = viewModel::onTakePhotoClick,
                onSubmit = viewModel::onSubmit,
            )
        }

        // Over the camera too, so a failed capture is visible.
        AppSnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }

    // PhotoCapture doesn't show capture errors itself. The module's string fits, so reuse it.
    val captureFailed = stringResource(CameraR.string.camera_capture_failed)
    LaunchedEffect(state.photoError) {
        if (state.photoError) {
            viewModel.onPhotoErrorShown()
            snackbar.showMessage(captureFailed)
        }
    }
}
```

For a selfie, pass `lens = CameraLens.Front`. The front layout already shows the selfie instructions.

Want the camera on a route of its own in your feature's `NavHost` instead? Use the same calls, then pass the result back to the previous screen when `onCaptured` fires, with `navController.previousBackStackEntry?.savedStateHandle?.set("photoPath", file.absolutePath)` followed by `popBackStack()`.

### Showing the photo

```kotlin
// With Coil (add libs.coil.compose):
AsyncImage(
    model = File(photoPath),
    contentDescription = stringResource(R.string.visit_photo),
    contentScale = ContentScale.Crop,
    modifier = Modifier.size(120.dp),
)
```

`AsyncImage` and `Image` are Foundation or Coil, not Material3, so any module may use them directly.

## Testing

- **ViewModel tests:** the ViewModel never touches the camera. Call `onPhotoCaptured(File(...))` with a temporary file, or `onPhotoError()`, and assert on the state.
- **Previews:** `PhotoCapture` needs a real camera, so don't put it in a `@Preview`. Preview your own screen with `isCameraOpen = false`. The module's own `PhotoCapturePreviews.kt` covers the camera layouts.

## Rules

- **Return a new file from every `newFile()` call.** Returning the same file overwrites the previous photo.
- **Use `filesDir`/`cacheDir`, never shared storage.** App-specific storage needs no storage permission.
- **Don't ask for `CAMERA` yourself.** `PhotoCapture` asks, and it re-checks every time the screen resumes, for when the user comes back from Settings.
- **Handle `onError`.** `PhotoCapture` keeps the camera open but shows nothing itself, so tell the user.
- **Delete photos you replace or no longer need.**
- **Your own texts go in your feature's `strings.xml`.** Reusing the module's public `camera_*` strings through `CameraR` is fine when the wording fits.

## What's inside

| File | Visibility | What it is |
| --- | --- | --- |
| `PhotoCapture.kt` | public | `PhotoCapture`, plus the internal layout for each lens and the "no camera" message. |
| `CameraLens.kt` | public `CameraLens` | Also the internal lookup that picks the camera and checks for a flash. |
| `CameraPermission.kt` | internal | Asks for the permission and shows the "why" screen, or the Settings button after a permanent denial. |
| `CameraFeed.kt` | internal | CameraX's `PreviewView` in `AndroidView`, tied to the lifecycle. |
| `CaptureButton.kt`, `FlashButton.kt` | internal | The two buttons. Flash cycles off → auto → on. |
| `CapturePhotoToFile.kt` | internal | The only code that writes a photo. It resumes once the file is saved and deletes a partial file on failure. |
| `OpenPhotoCapture.kt`, `PhotoCaptureActivity.kt` | public contract / internal Activity | For XML Activities and Fragments only; not covered here. |
| `res/values/strings.xml` | — | The `camera_*` strings. |
