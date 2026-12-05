# Endzr development branches

The `main` branch remains unchanged. This branch currently contains two separate experiments:

- A MojoLauncher-based Android launcher build, pinned to MojoLauncher commit `4da9ab78d5c6be0cd77f501f37231fb73e4de31a`.
- An original Rust voxel-engine core in `rust/src/voxel.rs`.

## Native Rust engine milestone 1

- Deterministic 16x64x16 chunks
- Grass, dirt, stone, water and air block types
- Seeded integer terrain generation
- Block and surface-height lookup
- Rust unit tests
- JNI status/engine-info entry points

This is not yet a playable game. Rendering, Android game UI, player movement, touch controls, inventory, persistence, audio and multiplayer are still future work. The native Rust engine is separate from the Mojo launcher experiment. Minecraft Java modpacks are not compatible with this engine by default.

## Mojo experiment

- MojoLauncher source is pinned to commit `4da9ab78d5c6be0cd77f501f37231fb73e4de31a`.
- The Endzr Rust crate exposes JNI methods for the Android activity.
- The build workflow is `.github/workflows/build-mojo-debug-apk.yml`.
- The Mojo-based APK is not the native Rust voxel game.

## Licensing

MojoLauncher is LGPL-3.0. Keep its license and third-party notices with its source and comply with applicable source-code and relinking requirements if distributing a combined build.
