# Endzr Mojo engine migration

This branch keeps the original Endzr project on `main` unchanged while preparing a MojoLauncher-based Android build.

## Current integration

- `mojo-upstream` is pinned to MojoLauncher commit `4da9ab78d5c6be0cd77f501f37231fb73e4de31a` from `v3_openjdk`.
- The Endzr Rust crate exports a JNI status function for Mojo's `LauncherActivity`.
- `patches/mojo-rust-jni.patch` connects the Mojo activity to the Rust library.
- `.github/workflows/build-mojo-debug-apk.yml` builds the ARM64 debug APK and uploads it as `endzr-mojo-debug-apk`.

## Not finished yet

- The first CI attempt stopped during Android SDK setup because setup-android v3 requested Google's retired `tools` package. The workflow now uses setup-android v4.
- The corrected build has not yet been verified.
- Endzr-specific app label, icon, package ID and UI are not migrated yet.
- Rust is currently connected through a small JNI bridge; more launcher-side logic still needs to move into Rust.
- The APK must be installed and tested on the target Android device before calling the migration usable.

## License notes

MojoLauncher is LGPL-3.0. Keep its license and third-party notices with the source and comply with the applicable source-code and relinking requirements if distributing a combined build.
