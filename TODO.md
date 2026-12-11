# Before and after going public

Delete this file once everything is checked.

## Needs the owner
- [ ] **Choose and add a `LICENSE`** (none yet; without one nobody may legally reuse the code). Bundled fonts/icons keep their own licenses in `android/src/main/assets/licenses/`.
- [ ] Settings → Code security: enable **private vulnerability reporting** (referenced by `SECURITY.md`).
- [ ] Add a public support contact; the legal pages only point to the Google Play listing.
- [ ] Publish `docs/legal/` (GitHub Pages or flugel.dev) and use that URL in the Play Console privacy-policy field.
- [ ] Make the repository public (Settings → Danger zone) and set the website field.
- [ ] Tag a release (v1.0.5) and attach a signed APK; never commit the keystore.

## Security settings (could not be changed from the assistant session; do them in Settings → Code security)
- [ ] Enable **secret scanning** and **push protection**, **Dependabot alerts**, and **private vulnerability reporting**.
- [ ] Protect `main` (require pull request / CI, block force-push).
- [ ] Pin third-party GitHub Actions in `.github/workflows/ci.yml` to commit SHAs (they use version tags now).
- [ ] Never publish an APK built with `-PlocalInstall` (it signs release with the debug key); sign releases with your own keystore kept outside the repo.
- [ ] Optional: enable Gradle dependency verification (`gradle --write-verification-metadata sha256`).

## Engineering
- [ ] Add the Gradle wrapper (`gradle wrapper`) so the README can say `./gradlew`; none is committed.
- [ ] Add a cross-platform `scripts/build-native.sh` (current script is Windows PowerShell only).
- [ ] Add an Android build job to CI (needs NDK + Rust Android targets); the CI today covers only the Rust engine and replay tool.
- [ ] Add unit tests for the engine beyond the 3 existing ones, and Android tests.
- [ ] Add `CODE_OF_CONDUCT.md` if you expect outside contributors.
- [ ] Translate the legal pages for the other languages the app supports (only pt-BR and en exist).
