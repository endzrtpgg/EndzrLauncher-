# Endzr – native Rust voxel engine prototype

Endzr is being developed as an original voxel game engine in Rust. It is not a port of Minecraft's proprietary game code and does not include Minecraft assets.

## Rust engine core (first milestone)
- Deterministic 16x64x16 voxel chunks
- Grass, dirt, stone, water and air block types
- Seeded terrain height generation
- Block and surface-height queries
- JNI bridge for Android integration
- Unit tests for chunk dimensions, deterministic generation and bounds

## Important status
This is an early **engine core**, not yet a playable game. There is currently no renderer, player controller, touch input, inventory UI, audio, save system, multiplayer or Android game screen. The current Mojo-based Android workflow is still a separate launcher/compatibility experiment; it does not turn the original Minecraft game into Rust.

Normal Minecraft Java modpacks do not run inside this native Rust engine. They require a separate Java-compatible runtime and mod loader, or a future compatibility implementation.

## Build and test the Rust core
```sh
cargo test --manifest-path rust/Cargo.toml
cargo build --manifest-path rust/Cargo.toml --release
```

Android ARM64 native library build:
```sh
rustup target add aarch64-linux-android
cargo install cargo-ndk
cargo ndk -t arm64-v8a -o app/src/main/jniLibs build --manifest-path rust/Cargo.toml --release
```

The project contains no Minecraft game assets or credentials.
