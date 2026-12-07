# Ryft — legal and distribution notice

**This document is not legal advice.** It records the practical issues this fork creates so you can make an informed decision and talk to a lawyer before distributing the app. No one can guarantee that a modified client will not lead to a complaint, account block, takedown, or claim. Read this before you install the APK on a phone you rely on or share it with anyone.

## 1. What Ryft is

Ryft is an **unofficial, modified build of Signal Android**. It adds a theme engine, Ryft branding and extra launcher icons. It is **not affiliated with, endorsed by, sponsored by, or supported by Signal Messenger LLC or Signal Technology Foundation.** Do not present it as an official Signal app.

The protocol, cryptography, networking, database and message-handling code is upstream Signal Android code, unchanged by this fork, so the client can interoperate with the Signal service and other Signal clients. That does not make the distribution authorized — see section 3.

## 2. Copyright, licence and trademarks

- **Source licence.** Signal Android is licensed under the **GNU Affero General Public License, version 3 (AGPL-3.0)**. See `LICENSE`. This fork and any APK you build from it remain under the AGPL.
- **Source offer.** If you distribute the APK (to a friend, on a website, in a store, or as a service), AGPL-3.0 requires you to offer the complete corresponding source code of the version you distributed, including your modifications, under the same licence. Keep the `LICENSE`, copyright headers and `NOTICE` file intact. Do not remove the upstream authorship notices.
- **Trademarks.** "Signal", the Signal logo, and related names and designs are trademarks of Signal Technology Foundation. Signal's trademark policy asks people not to use its marks in a way that suggests endorsement, and its Terms of Service say you may not use its copyrights, trademarks, domains, logos or trade dress without written permission. This fork:
  - removes the Signal logo from the launcher icon and replaces the app name with "Ryft";
  - keeps the word "Signal" only where it names the network/service the app connects to, or in copyright and licence attribution. Those references are descriptive, not a claim of affiliation.
  - **Do not** use the Signal name or logo in the app's icon, store listing, domain, social handle, or marketing. Do not call the app "Signal Ryft", "Ryft Signal", or similar.
- **Name clearance.** Other companies also use the name "Ryft", including in payments and data. This document does not clear the name for you. Before you publish, search trademark registers and app stores in your jurisdiction, confirm that you may use the name, and pick a different name if you cannot. The name is not a Signal trademark, but that does not make it free of third-party rights.
- **Upstream names in the package.** The debug APK keeps the package prefix `org.thoughtcrime.securesms` with a `.ryft` suffix. A public release should use its own application ID (for example `com.yourname.ryft`) rather than upstream's package name.

## 3. Connecting to Signal's service

Signal's Terms of Service (https://signal.org/legal) grant a limited, revocable licence to use "the Services" and prohibit accessing, using, modifying, distributing, transferring or exploiting them "in unauthorized manners, or in ways that harm Signal, our Services, or systems." Signal has historically opposed third-party clients using its production service (the LibreSignal project was asked to stop using the Signal name and service in 2016), and it can change, expire, rate-limit or block clients and accounts at any time. Unofficial clients can also break when the server changes.

**Practical consequence:** running this build against Signal's production service is a personal, experimental use at your own risk. Your account could be limited or blocked, and messages could be delayed or lost. Do not distribute this APK publicly, sell it, or use it for a commercial service without written permission from Signal. If you need a service you can distribute freely, run your own Signal-compatible server or use a service that permits third-party clients.

## 4. Before you publish a build

1. Change the application ID to a package you control; do not ship `org.thoughtcrime.securesms` or a confusingly similar ID.
2. Sign with your own release key. Never distribute a debug-signed APK as a finished product. Keep the keystore and passwords private and back them up.
3. Replace the app name and all Signal branding, icons and store graphics with your own; do not use Signal's marks.
4. Write and publish your own privacy policy and terms. The app handles phone numbers, contacts, messages and backups. Signal's policy describes Signal's service, not your build.
5. Change or remove donation, subscription and update flows so users are not sent to Signal's payment or update endpoints under a Ryft label. The upstream donation screen donates to Signal, not to you.
6. Remove or replace Signal-specific Firebase/Google API keys, maps keys, and update URLs before a public release.
7. Comply with the distribution channel's rules (Google Play's impersonation and intellectual-property policies, or the rules of any other store), export-control rules, and the privacy/telecom laws that apply where you distribute.
8. Publish the complete AGPL source for the exact binary you distribute and keep the licence and notices.

## 5. What this fork changes

- A new Settings → Theme screen with solid and gradient presets, accent/background/surface/text colours, app-bar gradient, corner style, pure-black mode, reset, and an HSV/hex colour picker.
- Ten additional Ryft launcher icons plus Ryft-styled replacements for the default icon set.
- App display name "Ryft", Ryft monogram icons, and Ryft branding in self-referential UI strings.
- Themes apply to Compose-based screens. Legacy XML screens (registration, passphrase, and some call screens) keep their original Signal colors; this is a deliberate limit to avoid changing the core app.
- The ten alternate launcher icons can be selected on Android 8.0 (API 26) and newer. Android 6.0–7.1 uses the Ryft default launcher icon.
- Help → "Signal service help" opens Signal's service documentation, and "Contact Signal support" opens an email to Signal. Ryft has no independent support channel. Signal support cannot help with Ryft-specific issues.
- Nothing in the networking, cryptography, message, or database layers was intentionally changed.

## 6. The APK in this workspace

The APK produced here is a **debug build**, signed with the Android debug key. It is for testing only. It can be installed alongside official Signal because its application ID ends in `.ryft`. Debug keys are not secret and are not suitable for public distribution. The build is provided **as is, without warranty of any kind**, under the AGPL-3.0. You are responsible for how you use and distribute it.
