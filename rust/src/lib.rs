use jni::objects::JClass;
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_de_endzr_launcher_MainActivity_rustStatus(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string("Rust-Kern verbunden").expect("JNI string").into_raw()
}
