# For a later update: asking Google for the SMS permission

The full build reads each incoming text (RECEIVE_SMS) so that it can tell real OTPs from other
messages on Android 15+ and name the sender. Google Play only allows this permission for apps
that are not the default SMS app after a manual review.

Where: Play Console → App content → Sensitive permissions and APIs → SMS and Call Log permissions.

- **Core functionality to choose:** "Caller ID, spam detection, and/or spam blocking".
- **Permission requested:** RECEIVE_SMS only (not READ_SMS, not SEND_SMS).
- **Why it is needed (paste):**

  > Anti SMS Bomb protects users from OTP flooding ("SMS bombing"), a form of SMS spam in which an
  > attacker triggers hundreds of verification messages to a victim's number. The app must
  > recognise, as each message arrives, whether it is a one-time-code message and which sender it
  > came from, in order to detect a flood and silence it. Since Android 15 the system redacts the
  > content of such notifications from third-party notification listeners, so notification access
  > alone cannot distinguish OTP messages from other traffic. RECEIVE_SMS is used only to classify
  > incoming messages on the device. Message content is never stored and the app has no INTERNET
  > permission, so nothing can leave the device. The permission is optional: the app works without
  > it with reduced accuracy.

- **Video Google asks for:** a screen recording (under a minute is fine) showing: opening the app,
  the in-app explanation before the permission prompt ("Read incoming texts"), granting it, then
  a flood being detected and listed with sender names. Record it on the emulator with
  `tools/e2e.py real_sms_flood` running, so no real messages are involved.
- **Outcome is at Google's discretion** and review can take several weeks. If it is refused, keep
  shipping the build without SMS (`bundlePlayRelease`).

Build to upload for that update: `./gradlew :app:bundleFullRelease` with a higher versionCode.
