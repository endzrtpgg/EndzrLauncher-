pub mod voxel;

use jni::objects::JObject;
use jni::sys::jstring;
use jni::JNIEnv;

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
pub extern "system" fn Java_de_endzr_launcher_MainActivity_rustEngineInfo(
    env: JNIEnv,
    _this: JObject,
) -> jstring {
    status_string(
        env,
        "Endzr Native Voxel Engine | Chunk 16x64x16 | Rust",
    )
}
