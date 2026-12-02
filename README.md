# Shadow Browser

A cybersecurity-first Android browser. *Browse Beyond the Surface.*

**Status:** early scaffold (v0.1). Security features are not yet implemented.

## Stack
Kotlin + Jetpack Compose UI → GeckoView (Gecko engine) → `shadow-core` (Rust, via UniFFI).

## Layout
- `app/` Android app
- `shadow-core/` Rust security core
- `docs/` design notes

## Build
```
cargo test --manifest-path shadow-core/Cargo.toml
gradle assembleDebug        # or ./gradlew after running `gradle wrapper`
```

## Roadmap
- v1.0 HTTPS-only, phishing protection, tracker/cookie blocking, private sessions, permissions, download protection, security dashboard
- v1.1 Data Vault, header/CSP/cookie analyzers, certificate inspector, DNS and RDAP
- v1.2+ TLS scan, remaining passive tools, then active tools

## Limits
Shadow reduces risk but cannot detect every malicious site, file or vulnerability.

## Authorized use
Active security tools (port scanning, enumeration) must only be used on systems you own or have written permission to test.

## License
GPL-3.0-or-later. See `LICENSE` and `NOTICE`.
