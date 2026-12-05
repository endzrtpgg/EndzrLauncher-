use jni::objects::JObject;
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_MainActivity_rustStatus(
    mut env: JNIEnv,
    _this: JObject,
) -> jstring {
    env.new_string("Rust-Kern verbunden").expect("JNI string").into_raw()
}
