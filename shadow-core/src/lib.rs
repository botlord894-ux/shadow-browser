//! Shadow Browser security core. Step 1 stub: basic URL analysis.
//! Later: UniFFI bindings, hashing, header/CSP/cookie analysis.

#[derive(Debug, PartialEq, Eq)]
pub enum Verdict {
    Allow,
    Warn(String),
    Block(String),
}

/// Heuristic URL check. This is not a guarantee a site is safe.
pub fn analyze_url(url: &str) -> Verdict {
    let lower = url.trim().to_ascii_lowercase();
    if lower.starts_with("javascript:") || lower.starts_with("data:") {
        return Verdict::Block("Script or data URLs are not allowed".into());
    }
    let (insecure, rest) = if let Some(r) = lower.strip_prefix("https://") {
        (false, r)
    } else if let Some(r) = lower.strip_prefix("http://") {
        (true, r)
    } else {
        return Verdict::Warn("Unrecognised URL scheme".into());
    };
    let authority = rest.split(['/', '?', '#']).next().unwrap_or("");
    if authority.contains('@') {
        return Verdict::Warn("URL contains credentials; host may be disguised".into());
    }
    let host = authority.split(':').next().unwrap_or("");
    if !host.is_ascii() || host.split('.').any(|l| l.starts_with("xn--")) {
        return Verdict::Warn("Domain uses non-ASCII or punycode characters (possible homograph)".into());
    }
    if insecure {
        return Verdict::Warn("Connection is not encrypted (HTTP)".into());
    }
    Verdict::Allow
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn https_ok() { assert_eq!(analyze_url("https://example.com/a"), Verdict::Allow); }
    #[test]
    fn http_warns() { assert!(matches!(analyze_url("http://example.com"), Verdict::Warn(_))); }
    #[test]
    fn js_blocked() { assert!(matches!(analyze_url("javascript:alert(1)"), Verdict::Block(_))); }
    #[test]
    fn userinfo_warns() { assert!(matches!(analyze_url("https://google.com@evil.test/"), Verdict::Warn(_))); }
    #[test]
    fn punycode_warns() { assert!(matches!(analyze_url("https://xn--pple-43d.com"), Verdict::Warn(_))); }
}
