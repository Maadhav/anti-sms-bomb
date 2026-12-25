# faq/: where each answer comes from

Checked 25 December 2026 against the repository at commit `f80591e`. Line numbers are for that commit.
`strings.xml` is `app/src/main/res/values/strings.xml`.

| Answer | Supporting text | Where |
|---|---|---|
| Not an SMS bomber; sends nothing; no send button | `<string name="detour_over_title">There is no send button</string>` ; "Anti SMS Bomb cannot send anything. It does one job: keeping a phone quiet while someone floods it with OTPs." | `strings.xml` lines 58-59 |
| No internet permission | "No internet permission. Nothing the app reads can leave the phone." ; the Play build's permissions are POST_NOTIFICATIONS and WAKE_LOCK only | `README.md` line 78; `app/src/main/AndroidManifest.xml` lines 3-7 with `app/src/play/AndroidManifest.xml` line 3 |
| Cannot stop the messages; never blocks or deletes; they stay in the SMS app and WhatsApp | "Stop the messages being sent or delivered. They still land in your inbox." ; "It never deletes, blocks or stores a message" | `README.md` lines 42, 8 |
| First few ring; Balanced is 5 from 4 within 2 minutes; the tipping one rings too | "By default a flood is 5 OTPs from 4 senders within 2 minutes." ; "the ones before the threshold ring as normal, and so does the one that tips it." | `README.md` lines 29-30, 43-44 |
| Do Not Disturb silences everything and has to be switched by hand | Same framing as the published help page: "Silent mode or Do Not Disturb works, but it silences everything and you have to remember to turn it off." This is general knowledge about the phone, not a repository fact. | `docs/otp-flood-what-to-do/index.html` (step 5) |
| Sound off only while flood codes keep arriving, back 45 seconds after the last; alerts cleared; other apps silent too; calls and alarms ring | "Notification sounds switch off for every app while flood OTPs keep arriving, and return 45 seconds after the last one. Calls and alarms always ring." ; "Mute only the flood. While sound is off, other apps' notifications are silent too." | `strings.xml` line 198; `README.md` line 45 |
| Reads alerts, in memory, then discards; never keeps text or codes | "Alert content is examined in the phone's memory to decide whether it is an OTP message, then discarded. Alerts from other apps are ignored." ; "The app never keeps the text of any message or any code." | `store/privacy-policy.html` lines 48, 69 |
| Play version cannot read texts; GitHub build can if you allow it | "Nothing else: this version cannot read your texts." ; "Incoming texts: SMS permission (optional, not in the Google Play build)" ; "Each text is examined in memory as it arrives, then discarded." | `app/src/play/res/values/strings.xml` line 7; `README.md` line 65; `store/privacy-policy.html` line 58 |
| Notification access is the only way without replacing the SMS app | "Notification access: needed to see message alerts, silence them during a flood and clear them. This is the only way an app can do this without replacing your SMS app." | `fastlane/metadata/android/en-US/full_description.txt` line 34 |
| Switching it off stops the app seeing alerts | "Switching off notification access in Android settings stops the app seeing any alerts." | `store/privacy-policy.html` line 80 |
| Clears only OTP alerts of the flood | "Each held OTP alert is removed from the shade about 6 seconds after it arrives." | `README.md` line 33 |
| A real code asked for during a flood is held like the rest | "A known OTP always belongs to the flood." ; "It cannot know whether the person asked for the code." | `core/BurstEngine.java` line 107; `core/OtpClassifier.java` line 17 |
| Other alerts stay but are silent, including a genuine bank alert | "While sound is off, every app's notifications are silent, including a genuine bank alert. Calls and alarms are not affected." | `PRODUCT-DIRECTION.md` lines 73-74 |
| Not fraud protection; never share a code; check bank and payment apps | "Protect you from fraud. A flood is sometimes cover for someone trying to get into an account. Never share a code, check your bank and payment apps, and report losses" | `README.md` lines 54-56 |
| Watches WhatsApp and WhatsApp Business | "Alerts from the SMS app and WhatsApp" ; "Including WhatsApp Business." | `README.md` line 64; `strings.xml` line 205 |
| WhatsApp path tested with synthetic alerts only | "WhatsApp OTP alerts from the real WhatsApp app (tested with synthetic alerts only)." (under NOT VERIFIED) | `VERIFICATION.txt` line 84 |
| Does not handle calls; calls and alarms ring | "Calls and alarms still ring." The app's only inputs are message alerts and, optionally, texts. | `README.md` lines 32, 62-65 |
| Android 8 and later | `minSdk 26` | `app/build.gradle` line 15 |
| No iPhone version, not planned | Not in the repository. Stated by the owner's brief for this page; the app is Android only. | (owner) |
| Free, no ads, no account | "free, about 460 KB, no ads, no account" ; "No ads, no analytics, no account." | `README.md` line 13; `full_description.txt` line 31 |
| Open source under the GPL, version 3 or later | "The code is free software under the GNU General Public License, version 3 or (at your option) any later version." | `README.md` lines 195-196 |
| A personal project | "Copyright (C) 2026 Maadhav Sharma." The owner describes it as a personal open-source project. | `README.md` line 193 |
| Play version versus GitHub build; different keys; Play Protect in India | "This is the build without SMS reading; it works from alerts alone." ; "the full build, with optional SMS reading. It is signed with a different key from the copy Play delivers, so one cannot update the other; pick one source. In India, Play Protect tends to block apps like this one (notification access, SMS) when they are installed from a browser, chat app or file manager, so Play is the practical route there." | `README.md` lines 92-97 |
| SMS reading makes detection exact on Android 15 and later | "Exact detection where Android hides alert content" ; "With SMS access it reads the text itself and the normal thresholds apply." | `README.md` lines 65, 74 |
| Keeps sender and time for 30 days; deletable in Settings | "The sender and time of each OTP, for 30 days. Never the message or the code. You can delete the record in Settings." | `strings.xml` line 236 |
| Nothing leaves unless you send it; report opens in your email app | "Nothing, unless you send it yourself." ; "If you tap it, your own email app opens with a draft addressed to us. You can read it, change it, or close it without sending." | `store/privacy-policy.html` lines 72-73 |
| What the report lists | The lines of the draft: "App", "Android", "Phone", "SMS app", "Setting", "Reading texts", "Android hiding alert content", "Clearing held alerts", "Flood lasted", "OTPs held", "Senders", "Rang before the app stepped in", "OTPs each minute, from 5 minutes before" | `strings.xml` line 176 |
| Report never includes message text, codes, sender names or phone numbers | "It never contains message text, codes, sender names or phone numbers." | `store/privacy-policy.html` line 73 |
| Stop or Pause for 10 minutes | "Tap Stop on the flood notification, or Pause in the app, and everything alerts normally for 10 minutes." | `strings.xml` line 232 |
| "Heavy floods only" and always-let-through exist | `<string name="level_heavy">Heavy floods only</string>` ; `<string name="trusted_title">Always let through</string>` | `strings.xml` lines 194, 208 |

The front page has no `#send-button` anchor (the only `id` attributes in `docs/index.html` on 25 December
were `bubble`, `drop` and `drop-far`), so the first answer does not link to one.
