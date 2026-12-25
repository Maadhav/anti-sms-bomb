# Sources for /otp-flood-or-fraud/

Every quotation on the page, and every statement the page makes in its own words that rests on an outside source. Quotations were checked by script against the text of each page as fetched on 25 December 2026 (curl, then tags stripped).

## Quotations (word for word on the page)

- **Where to report lost money**
  - Quote: "If you have already lost money, please report at cyber crime helpline 1930 or cybercrime.gov.in"
  - From: https://sancharsaathi.gov.in/sfc/
- **Flood and fraud**
  - Quote: "Scammers may combine this attack with fraud attempts."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Flood hides alerts**
  - Quote: "Critical messages like OTPs, calls, or alerts are missed or delayed. This can disrupt banking, login access, or emergency communication."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Flood hides login attempts**
  - Quote: "could also be used as a veil to hide illegitimate login attempts made by the threat actors"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **Buried bank alert**
  - Quote: "The genuine banking alert gets buried among hundreds of irrelevant messages"
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **The caller who asks for a code**
  - Quote: "Someone is trying to hack your account. To stop the attack, please tell us the latest OTP you received."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **SIM route**
  - Quote: "attempt to perform an eSIM activation or SIM swap fraud"
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Reported case**
  - Quote: "a 35-year-old businessman from Satara lost Rs 1.97 lakh"
  - From: https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone
- **Reported case: the link**
  - Quote: "Amid the chaos, one message carried a phishing link that allowed hackers to take over his phone."
  - From: https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone
- **Never share a code**
  - Quote: "Never share an OTP with anyone, regardless of who they claim to be."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Do not tap links**
  - Quote: "Never click on links from unknown or suspicious messages."
  - From: https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone
- **Approving a prompt by accident**
  - Quote: "if the user tries to clear the notifications manually they might accidently click on a MFA prompt thus granting access to the attacker"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **Do not turn the phone off**
  - Quote: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/

## Statements in the page's own words

- **Someone may already have your banking password from an earlier leak or phishing message**
  - Supporting passage: "cybercriminals may have already obtained your internet banking username, password, or email credentials through previous phishing attacks or data breaches"
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **He returned a missed call from an unknown number, then the flood began (the report names his bank; the page does not)**
  - Supporting passage: "Moments later, he received a missed call from an unknown number. When he called back, his phone was flooded with OTP messages"
  - From: https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone
- **The police registered a case**
  - Supporting passage: "The Satara police have registered a case and begun an investigation"
  - From: https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone
- **Look through the flood for a genuine message from your own bank**
  - Supporting passage: "Carefully monitor your SMS inbox for genuine banking alerts or transaction notifications."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Change banking passwords and PINs if anything looks wrong**
  - Supporting passage: "Immediately change the passwords and PINs of your internet banking and financial accounts."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **No genuine bank or official asks for a code over the phone (FAQ)**
  - Supporting passage: "No bank, insurance company, government agency, or law enforcement authority will ever ask for your OTP over a phone call."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **A SIM can be taken over while you are distracted**
  - Supporting passage: "A few missed calls or deceptive requests may eventually lead to the victim’s SIM card being deactivated"
  - From: https://cybermithra.in/2026/07/26/otp-bombing/

## Statements about the app

Taken from the repository: thresholds and timings from `app/src/main/res/values/strings.xml` (Balanced: 5 OTPs from 4 senders within 2 minutes; sound returns 45 seconds after the last flood OTP; a flood is over after 5 minutes without one; calls and alarms still ring), no internet permission from the manifest, Android 8 and later from `minSdk 26`.
