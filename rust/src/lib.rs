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
    status_string(env, "Rust-Kern verbunden")
}

#[no_mangle]
pub extern "system" fn Java_git_artdeell_mojo_LauncherActivity_rustStatus(
    env: JNIEnv,
    _this: JObject,
) -> jstring {
    status_string(env, "Endzr Rust-Kern verbunden")
}
