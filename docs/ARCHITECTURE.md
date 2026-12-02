# Architecture
Kotlin UI -> Browser Controller (GeckoRuntime/GeckoSession) -> GeckoView. Shadow Security (Rust, JNI/UniFFI) sits beside the controller and returns allow/warn/block verdicts.
