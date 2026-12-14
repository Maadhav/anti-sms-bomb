# Contributing

Thank you for looking. Three kinds of help matter most.

## 1. A message the app got wrong

An OTP it did not recognise, or an ordinary message it treated as one. Open an issue with the
"Message judged wrongly" form and paste the message **with every digit of the code, amounts,
names and account numbers changed**. The wording and the sender ID are what matter. Fixed cases
become lines in the test corpora (`app/src/test/resources/*.tsv`: verdict, channel, sender,
text, separated by tabs), so they stay fixed.

## 2. How it behaves on your phone

SMS apps and Android versions differ a great deal in how they post alerts. The "Device report"
form asks for the phone, Android version, SMS app and what the practice flood did.

## 3. Code

```sh
./gradlew :app:testFullDebugUnitTest :app:lintPlayRelease :app:assembleFullDebug
```

`core/` is plain Java with no Android in it and is where the rules live; start there.
`CLAUDE.md` lists what was learned about Android's behaviour on real devices and where each
piece of the app is.

## Rules that are not up for discussion

- **Never test with a real bombing tool, never call any service's OTP endpoint, never send
  messages to other people.** Use `tools/e2e.py`, the emulator's `adb emu sms send`, or the
  practice flood. Reports or patches that came from running a bomber will be closed.
- The app never gets the internet permission, and never gains analytics, ads or network
  libraries.
- It never deletes, blocks or stores message text.
- It does not work around Android's hiding of alert content. A hidden alert is treated as hidden.

## Security problems

Please report them privately: see [`SECURITY.md`](SECURITY.md).

By contributing you agree that your contribution is licensed under GPL-3.0-or-later.
