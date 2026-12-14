# NOVA VECTOR — Milestone 2
**Created & Published by Samarth Chougule**  
*A Professional Mobile Vector Design Studio.*

## Project configuration
- Android application ID: `com.nova.vector`
- Language: Java
- Minimum Android: API 23 (Android 6.0)
- Compile / target SDK: 35
- Java toolchain: 17
- Android Gradle Plugin: 8.7.3
- Gradle used by CI: 8.9

## Included in this milestone
1. Android Storage Access Framework font picker.
2. Local copy of selected font and Typeface loading for TTF/OTF files supported by Android.
3. Imported Typeface applied to newly created editable text items.
4. Text items retained as text data in the editor model, not rasterized.
5. Calligraphy mode records touch/stylus positions and pressure samples.
6. Pressure-responsive vector outline geometry, generated as a filled `Path`.
7. Basic geometry unit tests.
8. GitHub Actions workflow to run unit tests and build/upload the debug APK.

## Build using GitHub
1. Create or open your GitHub repository.
2. Upload the contents of this ZIP to the repository root (including the hidden `.github` folder).
3. Open **Actions** and run **NOVA VECTOR Android Build**, or push to `main` / `master`.
4. When the workflow succeeds, open its run and download the `nova-vector-milestone-2-debug-apk` artifact.
5. Extract the artifact ZIP to obtain `app-debug.apk`.

No Android Studio is required for this GitHub Actions build route.

## Current limitations — read before use
This is a milestone build, not the complete application in the master specification.
- Text objects can be created and use the imported Typeface, but there is not yet a full text-selection, kerning, paragraph, text-on-path, or text-to-outline editor.
- Calligraphy uses sampled pressure to construct a variable-width filled vector path. Per-node editing, custom nib-angle profiles, pressure calibration UI, and preset saving are not yet included.
- The current editor has no full object selection/transform panel, multi-layer document model, autosave/project file format, or undo/redo stack.
- No SVG/PNG/PDF export is included in this milestone.
- The project does not include the user's NOVA logo artwork because it was not attached to this build request; default Android launcher artwork is used until supplied.

## Verification status
The ZIP archive was generated and its contents listed successfully. The build has **not** been run in this environment. GitHub Actions is configured to run unit tests and assemble the debug APK; treat the APK as unverified until that workflow completes successfully.
