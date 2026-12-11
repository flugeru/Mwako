# Contributing to Mwako

Thanks for helping! Bug reports, device compatibility notes and translations are especially welcome.

## Before opening a pull request

- Open an issue first for anything larger than a small fix.
- Rust detector (`engine/`): run `cargo fmt --manifest-path engine/Cargo.toml`, `cargo clippy --manifest-path engine/Cargo.toml -- -D warnings` and `cargo test --manifest-path engine/Cargo.toml`. CI runs the same checks.
- Strings: add every new string to `android/src/main/res/values/strings.xml` and to each `values-*` folder.
- Gesture bugs: attach a diagnostic recording (Settings → developer options). It contains sensor data and device model, so review it first. The `replay/` tool can replay it against the detector.
- Never commit keystores, `local.properties` or signing passwords.

## Contribuindo (PT-BR)

Abra uma issue antes de mudanças grandes, rode `cargo fmt`, `cargo clippy` e `cargo test` no `engine/` e adicione toda string nova em todos os idiomas. Revise as gravações de diagnóstico antes de anexá-las: elas incluem o modelo do aparelho e dados de sensores.
