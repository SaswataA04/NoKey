# Nokey

Speak instead of typing, in any Android app. A small mic button floats above the keyboard whenever one is open: tap it,
talk, tap done, and the text is typed where the cursor is. Everything runs on the phone, with Telegram's
TinyASR


![Tap the mic button, talk, and the text is in the message](docs/dictation.png)

- **Private.** Your voice never leaves the phone. The internet is used only to download languages.
- **Works in the keyboard you already have.** Tap the button, or hold it while you talk. Drag it wherever you like.
- **75 languages.** English is built in; others are about 30 MB each. Choose several and Nokey tells them apart.
- **Knows your words.** Add names and terms it should recognise.
- **Stays away** from passwords and number fields.



## Build

You need Flutter 3.50 or newer, the Android SDK with its NDK, and [Rust](https://rustup.rs) with the Android targets:

```bash
rustup target add aarch64-linux-android x86_64-linux-android
```

Then:

```bash
flutter build appbundle    # build/app/outputs/bundle/release/app-release.aab, for Google Play
flutter build apk          # build/app/outputs/flutter-apk/app-release.apk, to install by hand
```

Gradle builds the speech engine with cargo as part of either one.

Release builds are signed with `android/nokey.jks`, whose password is in `android/key.properties`
(`storeFile=nokey.jks` and `password=...`). Neither is checked in. Keep a copy of both somewhere safe: updates must be
signed with the same key. Without them, a release build is signed with the debug key, which Google Play refuses.

With only Docker installed, put `tool/dev` in front of a command to run it in a ready-made toolchain, for example
`tool/dev flutter build apk`.

## Tests

```bash
flutter test                                                # screens
cd android && ./gradlew :app:testDebugUnitTest              # text clean-up
cd native && cargo test --release                           # engine
```

`native/engine/examples/eval.rs` measures accuracy over a list of recordings, `bench.rs` the cost on a device.

## Release

Every push to `main` is tested, built, uploaded to Google Play and sent for review by
[`release.yml`](.github/workflows/release.yml). A push that changes only documentation or the store listing is not.

- **Track.** `PLAY_TRACK` in the workflow: `alpha` is the closed test, `production` is everyone.
- **Version.** `1.0.N`, where N is the build. For a new `1.1`, change the version in `pubspec.yaml`.
- **Optional update** (the default). Google Play's update screen shows once when the app is opened, and can be closed.
- **Required update.** Put `[must-update]` in the message of any commit in the push, or run the workflow by hand and tick
  the box. Closing Play's update screen then closes the app. This can't be changed once a version is uploaded, and a
  later version without it is optional again. The mic button keeps working either way.

The repository secrets are `NOKEY_KEYSTORE_BASE64`, `NOKEY_KEYSTORE_PASSWORD` and `PLAY_SERVICE_ACCOUNT_JSON`.

## How it works

| Part | Where |
| --- | --- |
| Notices the keyboard, runs a dictation from tap to text | `android/.../bubble/NokeyService.kt` |
| The button and the recording pill | `android/.../bubble/Bubble.kt` |
| Types into the field | `android/.../bubble/Inserter.kt` |
| Microphone, engine thread, language packs, text clean-up | `android/.../speech/` |
| TinyASR behind JNI | `native/engine/` |
| The app's screens | `lib/` |

- **One accessibility service does it all.** It sees the keyboard's window, draws the button as an accessibility overlay
  (so no "display over other apps" permission) and may use the microphone while another app is in front. It reads no
  screen content; for the field being typed in it asks for its type, and for the characters next to the cursor, to get
  spaces and capitals right.
- **Typing** goes through the same connection a keyboard uses (Android 13+). On Android 11 and 12 it sets the field's
  text. When neither works, the text goes to the clipboard and the button says so. It is in the app's history too.
- **Hidden** for passwords, numbers, phone numbers and dates, and on the lock screen.
- **Transcription** runs sentence by sentence while you talk, so little is left to do at the end. The words shown while
  you speak come from a second, rougher pass and are never what gets typed.
- **Languages:** the English pack is in the app; the rest are downloaded from a pinned Hugging Face revision and checked
  against `packs.json`. With several languages chosen, the first four seconds or so decide which one is spoken.

## Licence

Nokey is under the [MIT licence](LICENSE). It includes TinyASR and its models (Apache-2.0), Silero VAD (MIT) and
Instrument Sans (SIL OFL 1.1).
