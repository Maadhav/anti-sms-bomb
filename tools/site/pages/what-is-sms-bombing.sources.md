# Sources for /what-is-sms-bombing/

Every quotation on the page, and every statement the page makes in its own words that rests on an outside source. Quotations were checked by script against the text of each page as fetched on 25 December 2026 (curl, then tags stripped).

## Quotations (word for word on the page)

- **Why companies' forms can be used this way**
  - Quote: "These APIs allow anyone to send unlimited OTP SMSes to any number without any rate limiting or CAPTCHA protection"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **How long the tools' lists are (about 20 repositories examined)**
  - Quote: "~843 vulnerable, cataloged API endpoints from legitimate organizations"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **India's share of the sample**
  - Quote: "Iran-focused endpoints dominate the observed sample at 61.68% (~520 endpoints), followed by India at 16.96% (~143 endpoints)."
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **Who does it**
  - Quote: "What began in the early 2020s as isolated SMS bombing pranks among tech-savvy individuals has evolved into a sophisticated ecosystem of automated harassment tools."
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **Pranks**
  - Quote: "only the friend’s number would be used"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **It costs the sender nothing**
  - Quote: "all these tools are free because the major chunk of cost is taken up by the sms sending APIs which are owned by the brands"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **Sometimes cover for fraud**
  - Quote: "Scammers may combine this attack with fraud attempts."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Effect: buried messages**
  - Quote: "Your phone gets flooded with constant alerts and vibrations. Important messages get buried under spam."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Effect: delayed alerts**
  - Quote: "Critical messages like OTPs, calls, or alerts are missed or delayed. This can disrupt banking, login access, or emergency communication."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Effect: phone and battery**
  - Quote: "The phone may slow down, freeze, or overheat due to excessive messages. Battery drains quickly from continuous activity."
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Calls as well**
  - Quote: "Combined SMS, OTP, voice call, and email bombing"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **How long it lasts**
  - Quote: "The tool will continue sending messages until a preset limit is reached or until the user decides to stop the operation manually."
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions

## Statements in the page's own words

- **Cyble examined about 20 of the most active tool repositories (report published 11 February 2026)**
  - Supporting passage: "analyzed around 20 of the most active and recently maintained repositories"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **The forms let anyone ask for a code as often as they like**
  - Supporting passage: "Each endpoint lacks adequate rate limiting or CAPTCHA protection, enabling automated exploitation."
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **CloudSEK found tools naming Indian companies (report published 28 August 2023)**
  - Supporting passage: "discovered multiple github repositories with mentions of Indian companies and their APIs"
  - From: https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions
- **One account from July 2026: more than a hundred OTPs a day for two days**
  - Supporting passage: "For the last two days, I’ve been receiving more than a hundred OTP (One-Time Password) messages every day"
  - From: https://cybermithra.in/2026/07/26/otp-bombing/

## Statements about the app

Taken from the repository: thresholds and timings from `app/src/main/res/values/strings.xml` (Balanced: 5 OTPs from 4 senders within 2 minutes; sound returns 45 seconds after the last flood OTP; a flood is over after 5 minutes without one; calls and alarms still ring), no internet permission from the manifest, Android 8 and later from `minSdk 26`.
