# Ryft APK drop

Prebuilt **debug** APKs for personal testing. All builds are Signal Android 8.38.2 with the Ryft theme engine, branding, and icon pack.

| File | ABI | Size | SHA-256 | Notes |
| --- | --- | ---: | --- | --- |
| `Ryft-8.38.2-arm64-v8a-debug.apk` | arm64-v8a | 455.2 MB | `849fc90e228b003c4d7dac1ac1aa972d3e6acde6312bb8339ac2c5f55cd699f3` | Recommended for modern phones |
| `Ryft-8.38.2-armeabi-v7a-debug.apk` | armeabi-v7a | 426.5 MB | `120ce5ea6d63e651fffb84ab61838f140e74d3624c608abbbcb00b4634ec9b3b` | Older 32-bit ARM phones |
| `Ryft-8.38.2-universal-debug.apk` | universal | 1375.9 MB | `544edc35b806e1b5be728be51d26da899184f5bb98a506d7c96781a801b5fbc8` | All ABIs; largest file |
| `Ryft-8.38.2-x86_64-debug.apk` | x86_64 | 456.6 MB | `b3362cc202fcffd09b7a47b270f60386ddcc43ed1bab175cfbcbfc1b63d71a13` | Emulator / x86 device |
| `Ryft-8.38.2-x86-debug.apk` | x86 | 438.2 MB | `58b5d6ff6c6f136e19adfdd0bcc2474b5fd1e3199bf9594af00cc9e157505719` | Older emulator / x86 device |

## Install

```bash
# Recommended for most phones
adb install -r apks/Ryft-8.38.2-arm64-v8a-debug.apk
```

Ryft uses the `org.thoughtcrime.securesms.ryft` application ID, so it can coexist with official Signal.

## Read this first

- These are **debug-signed personal-testing builds**, not production or Play Store releases.
- Android may show a debug-build warning. If a previous Ryft debug build used a different signing key, uninstall it first.
- There are no automatic updates. Install a new APK manually.
- The APKs are intentionally **not committed to Git** because GitHub rejects individual files over 100 MB. They are local build artifacts; rebuild from source or attach them to your own release.
- Signal service support cannot help with Ryft-specific issues. See [RYFT_LEGAL.md](../RYFT_LEGAL.md).

## Verify

From inside this folder:

```bash
sha256sum -c <<'SUMS'
849fc90e228b003c4d7dac1ac1aa972d3e6acde6312bb8339ac2c5f55cd699f3  Ryft-8.38.2-arm64-v8a-debug.apk
120ce5ea6d63e651fffb84ab61838f140e74d3624c608abbbcb00b4634ec9b3b  Ryft-8.38.2-armeabi-v7a-debug.apk
544edc35b806e1b5be728be51d26da899184f5bb98a506d7c96781a801b5fbc8  Ryft-8.38.2-universal-debug.apk
58b5d6ff6c6f136e19adfdd0bcc2474b5fd1e3199bf9594af00cc9e157505719  Ryft-8.38.2-x86-debug.apk
b3362cc202fcffd09b7a47b270f60386ddcc43ed1bab175cfbcbfc1b63d71a13  Ryft-8.38.2-x86_64-debug.apk
SUMS
```

Use the hashes in the table above. Sizes are in MiB.
