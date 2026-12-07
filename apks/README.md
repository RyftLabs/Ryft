# Ryft APK drop

Prebuilt **optimized** APKs for personal testing. All builds are Signal Android 8.38.2 with the Ryft theme engine, multi-point gradient editor, app-wide gradient background, branding, and icon pack.

These use the `ryft` build type: R8-minified, resource-shrunk, non-debuggable, and signed with the project debug key. The debug-only `libsignal_jni_testing.so` (162 MB) and unminified code are gone, so the arm64 APK is roughly half the size of the old debug build and much lighter on a 4 GB phone.

| File | ABI | Size | SHA-256 | Notes |
| --- | --- | ---: | --- | --- |
| `Ryft-8.38.2-arm64-v8a-ryft.apk` | arm64-v8a | 223.3 MiB | `bff55235ba4db920ba947f91fdeadded89c343d389436aa47886ff205173b49e` | **Recommended for the Galaxy A15** |
| `Ryft-8.38.2-armeabi-v7a-ryft.apk` | armeabi-v7a | 207.9 MiB | `b6c581602d23fcd5c6c1eabc80bb80a019973421541377be463ef1110b6dc2c3` | Older 32-bit ARM phones |
| `Ryft-8.38.2-universal-ryft.apk` | universal | 704.3 MiB | `a7066bbe10a597d4ba8b03dd4a377c1158c40cd69107b1def9dc64593293e802` | All ABIs; largest file |
| `Ryft-8.38.2-x86_64-ryft.apk` | x86_64 | 224.9 MiB | `c10a4eb1c98ab8fbf5c13e0e4dfa7f9ed26ed9e6c3229a7b8d9f3fbb191dd7e6` | Emulator / x86 device |
| `Ryft-8.38.2-x86-ryft.apk` | x86 | 216.9 MiB | `193937fd486f50f51dea4ad0dd9ac914172ee48d4fd330783212ede83655d149` | Older emulator / x86 device |

## Install

```bash
# Recommended for most phones, including the Galaxy A15
adb install -r apks/Ryft-8.38.2-arm64-v8a-ryft.apk
```

If Android refuses the update because the previous Ryft build used a different debug key, uninstall the old `org.thoughtcrime.securesms.ryft` package once and install this APK. Ryft uses its own application ID, so it can coexist with official Signal.

## What changed in this build

- **Multi-point gradients.** Tap the gradient bar to add a point exactly where you tap; the new point samples the color at that spot. Tap a point to recolor it, drag its slider to move it, and remove points you do not want. 2–6 points are supported.
- **Main and chat previews.** The Theme screen has a Main/Chat toggle so you can see the gradient on the conversation list chrome and on a chat mock before applying it.
- **Whole-app background.** The gradient is painted under the main list, conversations, and activity window backgrounds, including settings and profile screens. A custom chat wallpaper still wins inside that chat.
- **Gradient angle.** Slider plus Horizontal/Vertical/Diagonal presets.
- **Faster build.** Minified, shrunk, non-debuggable, no debug native test library.

## Read this first

- These are **debug-signed personal-testing builds**, not production or Play Store releases.
- Android may show a debug-build warning because the signing certificate is the Android debug key.
- There are no automatic updates. Install a new APK manually.
- The APKs are intentionally **not committed to Git** because GitHub rejects individual files over 100 MB. They are local build artifacts; rebuild from source or attach them to your own release.
- The profile/send crash you reported is **not yet confirmed fixed by a device log**. This build removes the debug test library and shrinks the app, which is the most likely memory-pressure fix, but test it and send the crash log if it still happens.
- Signal service support cannot help with Ryft-specific issues. See [RYFT_LEGAL.md](../RYFT_LEGAL.md).

## Verify

From inside this folder:

```bash
sha256sum -c <<'SUMS'
bff55235ba4db920ba947f91fdeadded89c343d389436aa47886ff205173b49e  Ryft-8.38.2-arm64-v8a-ryft.apk
b6c581602d23fcd5c6c1eabc80bb80a019973421541377be463ef1110b6dc2c3  Ryft-8.38.2-armeabi-v7a-ryft.apk
a7066bbe10a597d4ba8b03dd4a377c1158c40cd69107b1def9dc64593293e802  Ryft-8.38.2-universal-ryft.apk
193937fd486f50f51dea4ad0dd9ac914172ee48d4fd330783212ede83655d149  Ryft-8.38.2-x86-ryft.apk
c10a4eb1c98ab8fbf5c13e0e4dfa7f9ed26ed9e6c3229a7b8d9f3fbb191dd7e6  Ryft-8.38.2-x86_64-ryft.apk
SUMS
```

Sizes are in MiB.
