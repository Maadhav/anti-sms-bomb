# Anti SMS Bomb

An Android app that takes the noise out of an OTP flood. When someone feeds your number to an
"SMS bomber" and dozens of services send you one-time codes at once, the app notices, switches
notification sounds off, clears the flood's alerts from the notification shade and keeps a list
of who sent them. When the flood stops, sounds come back by themselves.

It runs beside your normal SMS app and WhatsApp. It never deletes, blocks or stores a message,
and it has no internet permission.

<a href="https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme"><img alt="Get it on Google Play" height="80" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png"></a>

**[Install Anti SMS Bomb from Google Play](https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme)**: free, about 460 KB, no ads, no account.
That is the right copy for almost everyone. To see what it does before installing, run the
practice flood in your browser at [antismsbomb.xyz](https://antismsbomb.xyz/).

**In the middle of a flood right now?** Read
[what to do in the next ten minutes](https://antismsbomb.xyz/otp-flood-what-to-do/).

<p>
<img alt="A flood being held" width="24%" src="fastlane/metadata/android/en-US/images/phoneScreenshots/1-holding.png">
<img alt="The record of a flood" width="24%" src="fastlane/metadata/android/en-US/images/phoneScreenshots/2-held.png">
<img alt="All quiet" width="24%" src="fastlane/metadata/android/en-US/images/phoneScreenshots/3-quiet.png">
<img alt="The practice flood" width="24%" src="fastlane/metadata/android/en-US/images/phoneScreenshots/4-practice.png">
</p>

## What it does during a flood

1. **Notices.** It counts OTP messages, and how many different senders they come from. By default
   a flood is 5 OTPs from 4 senders within 2 minutes.
2. **Silences.** It asks Android to keep notification sound and vibration off while flood OTPs keep
   arriving. Calls and alarms still ring. Sound returns 45 seconds after the last flood OTP.
3. **Clears.** Each held OTP alert is removed from the shade about 6 seconds after it arrives.
   The message itself stays in your SMS app or WhatsApp.
4. **Stays on guard.** Floods come in waves, so the flood stays open until 5 minutes pass with no
   OTP. For 24 hours afterwards it steps in earlier (3 OTPs from 3 senders).
5. **Reports.** One silent notification while the flood is held, a summary when it ends, and a
   list in the app of who sent what and when.

## What it cannot do

- Stop the messages being sent or delivered. They still land in your inbox.
- Silence the first few. A flood only shows itself once several OTPs have arrived, so the ones
  before the threshold ring as normal, and so does the one that tips it.
- Mute only the flood. While sound is off, other apps' notifications are silent too.
- Keep the shade clean while texts are still pouring in. Google Messages posts every unread
  conversation's alert again each time a text arrives, and Android flags apps that dismiss an
  alert within 5 seconds, so held alerts come back and are cleared again; the shade settles a few
  seconds after the flood slows. Held alerts can also slide in at the top of the screen briefly,
  and a paired watch may still buzz.
- Be certain. It judges messages by wording and timing. A busy few minutes of real sign-ins can
  look like a flood; **Stop** on the notification or **Pause** in the app lets everything through
  for 10 minutes.
- Protect you from fraud. A flood is sometimes cover for someone trying to get into an account.
  Never share a code, check your bank and payment apps, and report losses (in India: 1930 or
  cybercrime.gov.in).
- Empty the inbox. Google Messages can do that itself: Messages settings, Message organisation,
  "Auto-delete OTPs after 24 hours".

## Protect lists

Some websites that offer SMS bombing tools keep a list of numbers their own tool refuses. People
ask for these lists more than for anything else, so the app has a **Protect lists** screen (on Home,
and after a flood). It says what joining one covers (that website's tool only) and costs (your
number goes to a website that offers bombing, and several say it can never be removed), asks you to
confirm you understand, and then opens
[the page that lists the forms](https://antismsbomb.xyz/sms-bomber-protect-list/) in your browser,
drawn over the app. You fill the forms in yourself. The list lives on the website so that it can
change without an app update, and so that the app stays offline: it never sees your number.

## How it sees messages

| Input | Needs | Gives |
|---|---|---|
| Alerts from the SMS app and WhatsApp | Notification access (required) | Everything the app does. |
| Incoming texts | SMS permission (optional, not in the Google Play build) | Exact detection where Android hides alert content, and sender names on those phones: for the record, and so that "always let through" has a name to go by. Where Android shows the sender in the alert, "always let through" works without this. |

A text and its alert are two views of one message. When texts are read, the text is what counts
and its alert follows the same verdict; the two are matched by the message's own timestamp.

**Android 15 and later hide the content of alerts the system thinks are sensitive**, and in testing
that was most messages with a number in them, not only OTPs. The app does not work around this.
Without SMS access it can only count hidden alerts, so it waits for more of them before stepping
in (Balanced: 8 from 6 conversations in 2 minutes) and tells the user detection is approximate.
With SMS access it reads the text itself and the normal thresholds apply.

## Privacy

- No internet permission. Nothing the app reads can leave the phone. Check it yourself:
  `grep uses-permission app/src/main/AndroidManifest.xml`.
- It keeps the sender and time of each OTP for 30 days, so you can review a flood. It never keeps
  message text or codes. The record can be deleted in Settings.
- Message text is read in memory to decide "is this an OTP" and then dropped.
- The one thing that can reach the developer is a report you send yourself. After a flood the app
  can open your email app with that flood's numbers (how many OTPs, how fast, your phone model and
  settings; never message text, codes or sender names). You read it before it goes.
- The Protect lists screen opens a page of the app's website in your browser. That is the
  browser going online, not the app; what you type into a form there goes to that form's website.
- No ads, no analytics, no account, no third-party libraries. The APK is about 460 KB.

The full policy is in [`store/privacy-policy.html`](store/privacy-policy.html).

## Getting it

- **[Google Play](https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme)**, recommended: one tap to install, updates by itself, and Play Protect
  accepts it. This is the build without SMS reading; it works from alerts alone.
- **Releases on this page**: the full build, with optional SMS reading. It is signed with a
  different key from the copy Play delivers, so one cannot update the other; pick one source. In
  India, Play Protect tends to block apps like this one (notification access, SMS) when they are
  installed from a browser, chat app or file manager, so Play is the practical route there.

## Build from source

You need JDK 17 and the Android SDK with platform 36.

```sh
./gradlew :app:assembleFullDebug       # the full app, debuggable, with adb test hooks
./gradlew :app:assemblePlayRelease     # the Google Play build: no SMS reading
./gradlew :app:assembleFullRelease     # the full app
./gradlew :app:testFullDebugUnitTest   # unit tests
```

Release builds come out unsigned unless you point `ASB_SIGNING` at a properties file with
`storeFile`, `storePassword`, `keyAlias` and `keyPassword` (see the top of `app/build.gradle`).
The version is read from `app/build.gradle`.

`build-local.py` and `tools/test.sh`, `tools/lint.sh` are the maintainer's route without Gradle
(plain `javac`, `aapt2`, `d8`). They expect a toolchain folder at `~/.cache/quietguard-build`: a
JDK 17 under `java/`, the Android SDK under `android-sdk/`, `junit.jar`, `hamcrest.jar` and a
debug keystore. Nothing depends on them; Gradle builds the same app.

## Test on a phone or emulator

```sh
./gradlew :app:assembleFullDebug
adb install -r app/build/outputs/apk/full/debug/app-full-debug.apk
adb shell cmd notification allow_listener io.codedecoders.antismsbomb/dev.quietguard.GuardService
ANDROID_SERIAL=<device> python3 tools/e2e.py              # 19 scenarios, synthetic events only
ANDROID_SERIAL=<device> python3 tools/e2e.py --audible    # also proves silence from Android's alert log
```

`tools/e2e.py` posts local alerts with `cmd notification post` and simulates texts through the
debug receiver. Nothing is sent to anyone. On an emulator it adds two scenarios that inject real
SMS through the emulated modem, so Google Messages and Android's content hiding behave for real.
The script finds `adb` in the toolchain folder described above. `tools/dev.sh` has shortcuts for
building, screenshots and reading app state.

**Never test with real bombing tools, and never trigger real OTPs to anyone's number.** In the
app, **Run a practice flood** does the same rehearsal for an ordinary user: ten harmless alerts
through the real pipeline.

[`VERIFICATION.txt`](VERIFICATION.txt) records what has been tested and, just as plainly, what has
not. [`PRODUCT-DIRECTION.md`](PRODUCT-DIRECTION.md) explains why the app is built this way and what
was decided against.

## Layout

```
app/src/main/java/dev/quietguard/
  core/BurstEngine.java     when a run of OTPs is a flood (pure Java, unit tested)
  core/OtpClassifier.java   is this message an OTP (pure Java, unit tested on labelled corpora)
  core/Sender.java          "JD-SWIGGY-S" -> "SWIGGY"
  Guard.java                inputs -> rule -> actions; the only place they meet
  GuardService.java         notification listener: sees alerts, mutes, clears
  SmsReceiver.java          optional: reads sender and text of incoming SMS
  Alert.java                reads one alert, including Android 15+ hidden content
  Store.java                SQLite record of OTP times and floods
  Settings.java             choices and thresholds
  Notifier.java, Practice.java, Signals.java, Migration.java
  MainActivity.java, *Screen.java, Ui.java, TapeView.java   the interface
  Mascot.java, MascotView.java                              the squirrel, drawn in code
app/src/debug/              adb test hooks (debug builds only)
app/src/play/               manifest overlay that removes SMS reading
app/src/test/               unit tests and the labelled message corpora
fastlane/metadata/          store text and graphics
store/                      listing text, privacy policy, data-safety answers
tools/                      test runner, end-to-end script, dev helpers
```

The app's ID is `io.codedecoders.antismsbomb`; its code lives in the Java package `dev.quietguard`.
Neither should change: the ID is the app's identity on Google Play, and a user's notification-access
grant is tied to the listener's class name.

The test corpora (`app/src/test/resources/*.tsv`, about 1,300 lines) were written for this
project, modelled on common message formats. They contain no real codes or account details.

## Platform notes

- **SMS permission on Play.** An app that is not the default SMS handler needs an approved
  exception to request `RECEIVE_SMS` (the fitting one is "Caller ID, spam detection, and/or spam
  blocking"). Approval is discretionary, which is why the Play build leaves SMS reading out.
- **Android 17.** The system withholds some OTP texts from non-default apps, and all of them from
  apps that target API 37. The alert path does not depend on reading texts, which is why it is the
  primary input.

## Contributing

If the app helped you, two small things help the next person find it: a rating on
[Google Play](https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme) and a star on this repository.

The most useful report is a message the app got wrong: an OTP it missed, or an ordinary message
it took for one. See [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Licence

Copyright (C) 2026 Maadhav Sharma.

The code is free software under the [GNU General Public License](LICENSE), version 3 or (at your
option) any later version. It comes with no warranty. The bundled fonts, Baloo 2 and Mukta, are
under the SIL Open Font License 1.1; their licence texts sit beside them in
`app/src/main/assets/fonts/`.

If you publish a modified build, please give it a different name and icon so people can tell it
from this one.
