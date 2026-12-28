# Releasing & Signing

Paperlite supports both **local release signing** (`key.properties`) and **CI release signing** (environment variables via GitHub Actions).

## 1. Local Signing

Create a keystore (keep it safe and never commit it):

```bash
keytool -genkeypair -v \
  -keystore release.jks \
  -alias paperlite \
  -keyalg RSA -keysize 2048 -validity 10000
```

Create `key.properties` in the project root (already ignored by `.gitignore`):

```properties
storeFile=release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=paperlite
keyPassword=YOUR_KEY_PASSWORD
```

Build a signed release APK:

```bash
./gradlew :app:assembleRelease -PversionName=1.0.0 -PversionCode=1
```

## 2. GitHub Actions Release Signing

Add the following **Repository Secrets** in GitHub (`Settings → Secrets and variables → Actions`):

| Secret | Description |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded contents of `release.jks` (`base64 -i release.jks \| pbcopy` on macOS) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

## 3. Publishing a Release

Push a tag starting with `v`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Tags containing a hyphen (e.g. `v1.1.0-beta.1`) are automatically marked as **pre-releases**.

The [Release workflow](../.github/workflows/release.yml) will:
1. Verify all signing secrets exist.
2. Derive `versionName` from the tag and `versionCode` from `github.run_number`.
3. Run unit tests (`:app:testDebugUnitTest`).
4. Build the signed release APK (`:app:assembleRelease`).
5. Generate `SHA256SUMS.txt` and verify the signature with `apksigner`.
6. Publish the GitHub Release with auto-generated release notes.
7. Delete the temporary keystore from the runner.
