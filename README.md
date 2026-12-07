<div align="center">
  <img src="docs/images/ryft-hero.svg" alt="Ryft — Signal, made yours. A premium theme studio for an unofficial Signal Android fork." width="100%" />
</div>

<h1 align="center">Ryft</h1>

<p align="center"><strong>Signal, made yours.</strong><br/>
An unofficial Signal Android fork with a full theme studio, ten app icons, and Ryft branding — without touching the protocol.</p>

<p align="center">
  <code>Android 6.0+</code>&nbsp;&nbsp;·&nbsp;&nbsp;<code>Signal 8.38.2</code>&nbsp;&nbsp;·&nbsp;&nbsp;<code>AGPL-3.0</code>&nbsp;&nbsp;·&nbsp;&nbsp;<code>Unofficial fork</code>&nbsp;&nbsp;·&nbsp;&nbsp;<code>Debug / personal testing</code>
</p>

> [!IMPORTANT]
> Ryft is **not affiliated with, endorsed by, or supported by Signal Messenger LLC or Signal Technology Foundation.** It connects to Signal’s production service as an unofficial client, so Signal’s Terms of Service still apply. Read **[RYFT_LEGAL.md](RYFT_LEGAL.md)** before installing, sharing, or distributing it.

---

## What Ryft is

Ryft is a modified build of **Signal Android 8.38.2** for people who want Signal’s privacy and messaging model with a more personal look.

It keeps the parts that matter — your Signal account, end-to-end encrypted messages, calls, and the protocol underneath — and changes the part you actually look at: the interface, the launcher icon, and the app’s identity.

It is a **personal-use fork**, not a replacement service. Ryft does not run its own messaging network, and it does not offer Signal accounts or Signal support.

## What Ryft changes

| Area | What you get |
| --- | --- |
| **Theme studio** | A new **Theme** screen in Settings with **6 solid** and **6 gradient** presets, plus a multi-point gradient editor. |
| **Full customization** | Accent, background, surface, text, multi-point gradient colors, gradient angle, an app-wide gradient background, gradient headers, pure black, corner style, reset, and an HSV + hex color picker. |
| **Main and chat previews** | A Main/Chat toggle shows the gradient on the conversation list and on a chat mock before you apply it. |
| **Readable by design** | Text colors are selected using real WCAG contrast ratios, with a 4.5:1 floor for secondary text. |
| **Ten app icons** | Aurora, Sunset, Tide, Ember, Forest, Mono, Bubble, Neon, Sand, and Cosmos colorways. Android 8.0+ can switch between them. |
| **Ryft identity** | Ryft app name, launcher icons, notification marks, lock-screen copy, call labels, update prompts, and self-referential UI strings. |
| **Side-by-side install** | The application ID is `org.thoughtcrime.securesms.ryft`, so Ryft can coexist with official Signal. |
| **Clear support boundaries** | Signal service help and contact links are labelled as Signal support, with an in-app note that Ryft is unofficial. |

<div align="center">
  <img src="docs/images/ryft-themes.svg" alt="Ryft theme studio — six solid and six gradient presets, all customizable." width="100%" />
</div>

### The theme menu

The Theme screen is a native part of Ryft’s settings, not a separate launcher or overlay. Choose a preset, then fine-tune it:

- **Solid presets:** Ryft Blue, Violet, Emerald, Amber, Rose, Slate.
- **Gradient presets:** Aurora, Sunset, Ocean, Nebula, Mint, Candy.
- **Custom colors:** accent, background, surface, and primary text.
- **Gradient points:** tap the bar to add a point exactly where you tap. Each point is a color; drag its slider to move it, tap it to recolor it, and remove points you do not want. The app interpolates a smooth gradient between them.
- **Gradient controls:** app-wide gradient background, header gradient, gradient angle, and vertical / diagonal / horizontal presets.
- **Extra controls:** pure black in dark mode, rounded or sharp corners, reset to the selected preset.
- **Color picker:** HSV sliders plus a hex field for exact colors.

Theme values are stored as key-value settings. They do not alter the message database, encryption, networking, or account data. The gradient is painted under the main list, conversations, and activity window backgrounds, including settings and profile screens. A custom chat wallpaper still wins inside that chat. Registration, passphrase, and some call screens keep their original Signal colors; this is a deliberate limit to avoid changing the core.

<div align="center">
  <img src="docs/images/ryft-icons.svg" alt="Ryft icon pack — ten rounded app icon colorways." width="100%" />
</div>

### Ten ways to say Ryft

The icon pack uses the same adaptive-icon system as the default Ryft launcher icon. Each colorway has its own background and foreground, and the aliases include Samsung minimode metadata and launcher shortcuts.

Android 8.0 (API 26) and newer can select an alternate icon. Android 6.0–7.1 uses the default Ryft icon.

## What stays the same

<div align="center">
  <img src="docs/images/ryft-architecture.svg" alt="Ryft architecture — a new visual layer over Signal's unchanged protocol, encryption, transport and database core." width="100%" />
</div>

Ryft was built as a **presentation layer**, not a protocol fork.

| Area | Status |
| --- | --- |
| Signal protocol | No intentional changes |
| End-to-end encryption | No intentional changes |
| Message, crypto, networking code | No intentional changes |
| Message database and schema | No intentional changes |
| Signal account and registration | Same Signal service |
| Messages, calls, groups, attachments | Same Signal service |
| Upstream Signal features | Retained |
| Signal’s Terms of Service | Still apply |

The theme engine lives in `core/ui` and merges user overrides into the Material 3 color scheme at render time. The app’s XML themes and non-visual code stay untouched, so a theme cannot change how a message is encrypted or delivered.

> This is a code-level statement, not a security audit. If you depend on Signal for sensitive work, use the official Signal client.

## Install

Prebuilt APKs are collected in the local **[`apks/`](apks/)** drop folder. The optimized builds are for personal testing; they are not Play Store or production releases.

| Device | APK |
| --- | --- |
| Modern Android phones, including Galaxy A15 (recommended) | `Ryft-8.38.2-arm64-v8a-ryft.apk` |
| Older 32-bit ARM phones | `Ryft-8.38.2-armeabi-v7a-ryft.apk` |
| Any Android device / emulator | `Ryft-8.38.2-universal-ryft.apk` |
| x86_64 emulator | `Ryft-8.38.2-x86_64-ryft.apk` |
| x86 emulator | `Ryft-8.38.2-x86-ryft.apk` |

The `ryft` build type is R8-minified, resource-shrunk, non-debuggable, and signed with the project debug key. It drops the debug-only `libsignal_jni_testing.so` (162 MB) and unminified code, which makes the arm64 APK about half the size of the old debug build.

```bash
adb install -r apks/Ryft-8.38.2-arm64-v8a-ryft.apk
```

- Ryft uses the `.ryft` application ID and can be installed alongside official Signal.
- The APKs are **debug-signed** even though they are not debuggable. Android may show a debug-build warning. If you already have a Ryft debug build signed with a different key, uninstall it first.
- There are no automatic updates. Install a new APK manually when you build one.
- APK binaries are **not committed to this Git repository** because GitHub rejects individual files over 100 MB. They live in the local `apks/` folder; build from source or attach them to a release yourself.

## Build from source

Ryft uses the upstream Signal Android Gradle project. You need a working Android SDK, JDK, and the repository’s standard build prerequisites.

```bash
git clone https://github.com/RyftLabs/Ryft.git
cd Ryft

# Optimized, minified APK for your connected device / emulator
./gradlew :Signal-Android:assemblePlayProdRyft

# Debug APK, if you need a debuggable build
./gradlew :Signal-Android:assemblePlayProdDebug
```

The app module is named `Signal-Android` in the Gradle task path. The debug variant carries the `.ryft` application ID suffix and the Ryft display name.

## Project notes

- **Status:** development preview / personal testing.
- **Base:** Signal Android 8.38.2.
- **Package:** `org.thoughtcrime.securesms.ryft`.
- **Minimum Android:** 6.0 (API 23).
- **Target Android:** 36.
- **Theme coverage:** Compose-based screens; legacy XML screens keep their built-in colors.
- **Translations:** the default English UI is Ryft-branded. Some non-English translations may still contain upstream Signal wording.
- **Support:** Ryft has no independent support channel. Signal service documentation and Signal support links are provided for Signal-service questions only.

## Legal

Ryft is an unofficial fork of [Signal Android](https://github.com/signalapp/Signal-Android), which is licensed under the **GNU Affero General Public License v3.0**.

- **[RYFT_LEGAL.md](RYFT_LEGAL.md)** — fork notice, trademark and Terms of Service notes, distribution checklist, and the source-offer reminder.
- **[LICENSE](LICENSE)** — the AGPL-3.0 license text.
- **[NOTICE](NOTICE)** — upstream attribution.
- **[README](README.md)** — this page.

If you distribute a modified build, you are responsible for complying with the AGPL, Signal’s terms, trademark law, and the laws of your jurisdiction. The Ryft name has not been legally cleared; do not treat this repository as legal advice or as permission to use Signal’s marks.

### Cryptography Notice

This distribution includes cryptographic software. The country in which you currently reside may have restrictions on the import, possession, use, and/or re-export to another country of encryption software. Before using any encryption software, check your country’s laws, regulations, and policies concerning the import, possession, or use, and re-export of encryption software. See [http://www.wassenaar.org/](http://www.wassenaar.org/) for more information.

The U.S. Government Department of Commerce, Bureau of Industry and Security (BIS), has classified this software as Export Commodity Control Number (ECCN) 5D002.C.1, which includes information security software using or performing cryptographic functions with asymmetric algorithms. The form and manner of this distribution makes it eligible for export under the License Exception ENC Technology Software Unrestricted (TSU) exception (see the BIS Export Administration Regulations, Section 740.13) for both object code and source code.

### License

Copyright 2013 Signal Messenger, LLC  
Ryft modifications copyright 2026 Ryft contributors.

Licensed under the GNU Affero General Public License v3.0: [https://www.gnu.org/licenses/agpl-3.0.html](https://www.gnu.org/licenses/agpl-3.0.html)

Google Play and the Google Play logo are trademarks of Google LLC. Signal is a trademark of Signal Messenger, LLC. Ryft is an independent, unofficial project.

---

<div align="center">
  <sub>Built on Signal. Reimagined as Ryft. No affiliation with Signal Messenger, LLC.</sub>
</div>
