# Sources for /call-bombing/

Every quotation on the page, and every statement the page makes in its own words that rests on an outside source. Quotations were checked by script against the text of each page as fetched on 25 December 2026 (curl, then tags stripped).

## Quotations (word for word on the page)

- **Tools place calls too**
  - Quote: "Combined SMS, OTP, voice call, and email bombing"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **Calls with the texts**
  - Quote: "a flood of messages and/or calls being sent to the target phone number"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **Treat the calls with care**
  - Quote: "Scammers may combine this attack with fraud attempts."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Unknown calls**
  - Quote: "Do not answer unknown calls. If you do answer, never share OTPs, passwords, PINs, or any personal information."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Android: People filter**
  - Quote: "People: Block or allow calls, messages, or conversations."
  - From: https://support.google.com/android/answer/9069335?hl=en
- **Android: repeat callers**
  - Quote: "To let a call through if the same person calls twice in 15 minutes"
  - From: https://support.google.com/android/answer/9069335?hl=en
- **Android: version caution**
  - Quote: "Some of these steps only work on Android 14 and up."
  - From: https://support.google.com/android/answer/9069335?hl=en
- **Android: maker caution**
  - Quote: "Settings can vary by phone."
  - From: https://support.google.com/android/answer/9069335?hl=en
- **Android: limits of the Unknown setting**
  - Quote: "This will block calls from private or unidentified numbers. You will still receive calls from phone numbers that are not stored in your contacts."
  - From: https://support.google.com/phoneapp/answer/6325463?hl=en
- **iPhone: the setting**
  - Quote: "Scroll to Screen Unknown Callers, then select Never, Ask Reason for Calling or Silence."
  - From: https://support.apple.com/en-in/111106
- **iPhone: what Silence does**
  - Quote: "Silence automatically silences these calls and sends them to voicemail."
  - From: https://support.apple.com/en-in/111106
- **iPhone: what unknown means**
  - Quote: "phone numbers that aren't saved in your contacts"
  - From: https://support.apple.com/en-in/111106
- **iPhone: repeated calls in a Focus**
  - Quote: "allow repeated calls (two or more calls from the same person within 3 minutes)"
  - From: https://support.apple.com/guide/iphone/allow-or-silence-notifications-for-a-focus-iph21d43af5b/ios
- **Do not turn the phone off**
  - Quote: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Chakshu covers calls**
  - Quote: "through Call, SMS or WhatsApp"
  - From: https://sancharsaathi.gov.in/sfc/

## Statements in the page's own words

- **Android route: Settings, Modes, a mode, Notification filters**
  - Supporting passage: "Open your device's Settings app. Tap Modes select a mode. Under “Notification filters,” choose what to block or allow."
  - From: https://support.google.com/android/answer/9069335?hl=en
- **On older Android versions Do Not Disturb is under Sound and vibration, or Sound**
  - Supporting passage: "Tap Sound & vibration Do Not Disturb Turn on automatically"
  - From: https://support.google.com/android/answer/9069335?hl=en
- **iPhone route: Settings, Apps, Phone**
  - Supporting passage: "Go to Settings, then tap Apps. Tap Phone or FaceTime."
  - From: https://support.apple.com/en-in/111106
- **iPhone Focus route: Settings, Focus, a Focus, People**
  - Supporting passage: "Tap People (or tap Choose People), then do one of the following"
  - From: https://support.apple.com/guide/iphone/allow-or-silence-notifications-for-a-focus-iph21d43af5b/ios
- **A Focus can allow calls from chosen groups of people**
  - Supporting passage: "You can also turn on options to allow calls from certain groups of people"
  - From: https://support.apple.com/guide/iphone/allow-or-silence-notifications-for-a-focus-iph21d43af5b/ios
- **Chakshu has a separate form for unwanted commercial calls**
  - Supporting passage: "Report Spam (UCC)"
  - From: https://sancharsaathi.gov.in/sfc/

## Statements about the app

Taken from the repository: thresholds and timings from `app/src/main/res/values/strings.xml` (Balanced: 5 OTPs from 4 senders within 2 minutes; sound returns 45 seconds after the last flood OTP; a flood is over after 5 minutes without one; calls and alarms still ring), no internet permission from the manifest, Android 8 and later from `minSdk 26`.
