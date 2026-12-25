# Sources for /sms-bomber-protection/

Every quotation on the page, and every statement the page makes in its own words that rests on an outside source. Quotations were checked by script against the text of each page as fetched on 25 December 2026 (curl, then tags stripped).

## Quotations (word for word on the page)

- **Why blocking fails**
  - Quote: "~843 vulnerable, cataloged API endpoints from legitimate organizations"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **Why DND does not cover OTPs**
  - Quote: "As transactional and service communication with inferred consent as well as government communication are in the interest of the customers, it is not desirable to allow the customers to block or opt-out from such communication."
  - From: https://trai.gov.in/sites/default/files/2025-02/Regulation_12022025.pdf
  - Note: PDF fetched with curl on 25 December 2026; text extracted with pypdf.
- **Do not turn the phone off**
  - Quote: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable."
  - From: https://cybermithra.in/2026/07/26/otp-bombing/
- **Protect-my-number forms**
  - Quote: "Don't share your number on unknown websites"
  - From: https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf
  - Note: The advisory is a one-page picture. Its footer lines are in the PDF text; the six numbered panels were read from the rendered page (saved copy of the PDF fetched in this session).
- **Bombing websites harvest numbers**
  - Quote: "users’ phone numbers are systematically harvested for secondary exploitation"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **What reporting does**
  - Quote: "Rather than acting on individual report, DoT uses the crowd sourced data to carry out analysis and to zero down on misuse of telecom resources."
  - From: https://sancharsaathi.gov.in/sfc/
- **Why to move logins off SMS**
  - Quote: "Legitimate messages are buried under spam, potentially leading to missed important notifications."
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/

## Statements in the page's own words

- **Login codes are a different category from promotional messages, and need no explicit consent**
  - Supporting passage: "OTP from banks, non-bank-entities like e-commerce, apps login etc."
  - From: https://trai.gov.in/sites/default/files/2025-02/Regulation_12022025.pdf
- **DND's full block leaves out transactional and service messages sent under inferred consent**
  - Supporting passage: "“Fully blocked” means stoppage of all types of commercial communication requiring explicit consent except commercial communication sent under inferred consent and Government Message or Government Voice Call"
  - From: https://trai.gov.in/sites/default/files/2025-02/Regulation_12022025.pdf
- **Chakshu takes reports of suspected fraud messages and calls**
  - Supporting passage: "Chakshu facilitates citizens to report the suspected fraud communications"
  - From: https://sancharsaathi.gov.in/sfc/
- **Cyble's statement about harvesting is made of web-based bombing services**
  - Supporting passage: "Although these websites present themselves as benign prank tools, they operate a predatory data-collection model"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/
- **A September 2026 amendment lists OTPs for app login, password reset and two-factor authentication as service messages that are not promotional and need no explicit consent**
  - Supporting passage (scanned PDF, read by text extraction, so spacing is imperfect): "OTPsfor authentication, such as app login, password reset, two-factor authentication etc., and such messages or voice calls are not promotional in nature and do not require Explicit Consent"
  - From: https://www.trai.gov.in/sites/default/files/2026-09/Regulation_18092026.pdf
  - Note: the same amendment says existing FULLY BLOCK preferences are migrated to BLOCK PROMO. The page does not rely on that.

## Statements about the app

Taken from the repository: thresholds and timings from `app/src/main/res/values/strings.xml` (Balanced: 5 OTPs from 4 senders within 2 minutes; sound returns 45 seconds after the last flood OTP; a flood is over after 5 minutes without one; calls and alarms still ring), no internet permission from the manifest, Android 8 and later from `minSdk 26`.
