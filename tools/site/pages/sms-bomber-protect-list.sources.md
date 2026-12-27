# Sources for /sms-bomber-protect-list/

Every quotation on the page and where it is from. Each protect form was fetched on 27 December 2026
(curl, then tags stripped) and the quotations were checked by script against that text. Nothing was
submitted to any form, and no bombing tool was run, so the page makes no claim that any list is
honoured.

## Quotations (word for word on the page)

- **mytoolstown.com** (https://mytoolstown.com/smsbomber/protect)
  - "This protection list will NEVER be cleared and provides permanent protection on our platform."
  - "You may still receive SMS from other sites & apps."
- **greatonlinetools.com** (https://greatonlinetools.com/smsbomber/protect)
  - "After protecting your number, you can still receive messages from other sites."
- **khojotech.in** (https://khojotech.in/smsbomber/protect-number)
  - "This protection only applies to our platform."
  - "It won't stop calls or messages from third-party tools."
  - "This protection is irreversible and cannot be removed later for your safety."
- **smsbomber.com** (https://smsbomber.com/index.php/protect-your-number)
  - "Once protected, it cannot be used for new SMS sessions on this platform."
- **callbomber.in** (https://callbomber.in/number-protector.php)
  - "Numbers in our protection list will be blocked from bombing."
- **getsmshelper.com** (https://getsmshelper.com/sms-bomber-protection/)
  - "Apna number list mein add karein taaki koi bhi hamara tool use karke aapko spam SMS na bhej sakay."
  - The English after it on the page is our translation.
- **smsbomberz.com** (https://smsbomberz.com/sms-bomber-protection/)
  - "Complete verification to confirm you own the number and want to enable protection."
- **mybombitup.com** (https://mybombitup.com/protect-me/)
  - "With the help of our Protection list, you can keep yourself safe from any BombitUP attacks without turning your notifications off or putting your phone on silent."
- **smsbomber.pro.in** (https://smsbomber.pro.in/shield-number/)
  - "This feature gives users a simple way to add their number to a protection list and keep it outside supported website activities."
- **callbomberz.in** (https://www.callbomberz.in/protect)
  - "This protection cannot be removed later."
- **Department of Telecommunications** (https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf)
  - "Don't share your number on unknown websites"
  - Checked for /sms-bomber-protection/ on 25 December 2026; the advisory is a one-page picture.
- **Cyble** (https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/)
  - "users’ phone numbers are systematically harvested for secondary exploitation"
  - Checked for /sms-bomber-protection/ on 25 December 2026.

## Statements in the page's own words

- **What each form asks for.** Read from the form's fields in the page as fetched. Three ask for a
  name as a required field: callbomberz.in ("Enter your full name"), smsbomber.pro.in ("Enter your
  full name") and the Google Form set into mybombitup.com ("Your Name", required, with "Enter Your
  Number with the Country Code").
- **Human check.** reCAPTCHA is loaded by the mytoolstown.com form; Cloudflare Turnstile by
  greatonlinetools.com, callbomber.in and callbomberz.in. On the other six we found neither in the
  page as fetched; one may still appear when the form is sent.
- **"None of the forms on this page asked for money when we read them."** No form has a payment
  field and no page's text mentions a price or payment.
- **"Several of these sites offer an app to download."** Four of the ten pages carry a link to an
  APK: smsbomberz.com, smsbomber.pro.in, mybombitup.com and getsmshelper.com.
- **"One site suggests checking its list by running its tool on your own number."** mybombitup.com:
  "To confirm if you have been added to the sheet, visit BombitUP, enter your number, and try to
  send a few SMS messages."
- **Whether a site using a tool's name is run by that tool's makers** was not established for any
  of them. The page names each form by its website and makes no claim about who is behind it.

## Statements about the app

From the repository: no internet permission in the manifest; it never deletes a message; what it
does during a flood is as on the other pages (see `how-it-works.sources.md`).
