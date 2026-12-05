pub mod voxel;

use jni::objects::JObject;
use jni::sys::{jint, jstring};
use jni::JNIEnv;
use crate::voxel::{terrain_height, Chunk, CHUNK_SIZE};

fn status_string(mut env: JNIEnv, value: &str) -> jstring {
    env.new_string(value).expect("JNI string").into_raw()
}

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_MainActivity_rustStatus(
    env: JNIEnv,
    _this: JObject,
) -> jstring {
    status_string(env, "Endzr Rust-Voxel-Kern verbunden")
}

#[no_mangle]
pub extern "system" fn Java_git_artdeell_mojo_LauncherActivity_rustStatus(
    env: JNIEnv,
    _this: JObject,
) -> jstring {
    status_string(env, "Endzr Rust-Voxel-Kern verbunden")
}

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_NativeWorldActivity_nativeHeight(
    _env: JNIEnv,
    _this: JObject,
    seed: jni::sys::jlong,
    x: jint,
    z: jint,
) -> jint {
    terrain_height(seed as u64, x, z) as jint
}

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_NativeWorldActivity_nativeBlock(
    _env: JNIEnv,
    _this: JObject,
    seed: jni::sys::jlong,
    x: jint,
    y: jint,
    z: jint,
) -> jint {
    if y < 0 || y >= 64 { return 0; }
    let h = terrain_height(seed as u64, x, z) as i32;
    if y > h { if y <= 24 { 4 } else { 0 } }
    else if y == h { 1 }
    else if y + 3 >= h { 2 }
    else { 3 }
}

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_MainActivity_rustEngineInfo(
    env: JNIEnv,
    _this: JObject,
) -> jstring {
    status_string(
        env,
        "Endzr Native Voxel Engine | Chunk 16x64x16 | Rust",
    )
}

#[no_mangle]
pub extern "system" fn Java_git_artdeell_mojo_EndzrWorldActivity_nativeHeight(
    _env: JNIEnv,
    _this: JObject,
    seed: jni::sys::jlong,
    x: jint,
    z: jint,
) -> jint {
    terrain_height(seed as u64, x, z) as jint
}

#[no_mangle]
pub extern "system" fn Java_git_artdeell_mojo_EndzrWorldActivity_nativeBlock(
    _env: JNIEnv,
    _this: JObject,
    seed: jni::sys::jlong,
    x: jint,
    y: jint,
    z: jint,
) -> jint {
    if y < 0 || y >= 64 { return 0; }
    let h = terrain_height(seed as u64, x, z) as i32;
    if y > h { if y <= 24 { 4 } else { 0 } }
    else if y == h { 1 }
    else if y + 3 >= h { 2 }
    else { 3 }
}
