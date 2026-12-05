# Endzr Rust Edition: version support plan

## Product boundary

Endzr Launcher remains the Mojo Launcher application with Mojo's original UI and Java launcher features. The Rust Edition is an additional game-engine path opened from Mojo's menu. It must not replace Mojo's launcher screen, Microsoft account flow, Java runtime management, modpack handling, or renderer selection (including LTW).

## Version support: do not advertise unsupported versions

The current Horizon Android source is pinned by `research-lock.json` to Minecraft Java `26.3` (including its client/server hashes and Java major version). Its Android build packages generated engine tables for that exact version. This is not a generic Java-version loader.

Therefore:
- Horizon's current Android engine target: 26.3 only.
- Minecraft Java 1.21.11: not currently supported by this Horizon source snapshot.
- Mojo's existing Java path remains responsible for 1.21.11 and other Java versions until a Rust engine implementation has been ported and tested for them.

A version must only become selectable in Rust Edition after its protocol, registries, block/entity/item data, world generation, assets, and gameplay behavior have been implemented and tested for that version. A label in a dropdown is not version support.

## Integration architecture

1. Keep Mojo's application ID, launcher activity, account/OAuth callbacks, original UI, and existing Java launch pipeline unchanged.
2. Add a Rust Edition entry to Mojo's existing menu.
3. Integrate Horizon's Android native activity, Rust `cdylib`, required Java bridge/provider classes, Android resources, engine-data packaging, and third-party notices into the same Mojo APK. Do not include Horizon's standalone launcher/home activity.
4. Initially isolate Horizon behind a version capability check. Only 26.3 may be offered by the Rust engine until additional version support exists.
5. Develop 1.21.11 support as a separate compatibility target in the Rust engine. Do not reuse 26.3 data tables or silently translate the version number.
6. Preserve upstream license files and third-party notices. Do not bundle proprietary Minecraft client jars/assets; obtain game-owned files through the user's legitimate installation/account as required by the engine.

## Acceptance checks

- One APK installs as **Endzr Launcher** with the supplied Endzr icon.
- Mojo's original launcher UI and Java functionality still work.
- Microsoft login and OAuth callback remain unchanged.
- Existing renderer choices, including LTW when device-compatible, remain present.
- Rust Edition launches the native 3D engine from inside Mojo.
- A Rust Edition version appears in the selector only after its dedicated version tests pass.
- 1.21.11 test coverage includes startup, resource/registry loading, world creation, block/entity rendering, save/reload, and multiplayer protocol compatibility.
- CI builds and packages all native libraries, engine data, Android components, and notices into the same APK.

## Current implementation status

This document records the integration requirements, not a claim that Horizon is already integrated or that Rust Edition currently runs either version. The existing isometric tile prototype is not an acceptable substitute for the native 3D engine and must not be presented as the finished Rust Edition.
