# Play Console → App content → Data safety

Google's form asks about data that is *collected* (sent off the device) or *shared* (sent to another company).
The app has no internet permission, so the truthful answers are:

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | Not asked once you answer No |
| Do you provide a way for users to request that their data is deleted? | Not asked once you answer No |

From 1.0.1 a person can email one flood's numbers to the developer. The app only opens the
person's own email app with a draft they can read and edit; it transmits nothing itself and still
has no INTERNET permission. Our reading is that the answer above stays **No** (Google's form is
about data the app sends). If Google disagrees, declare "App info and performance → Diagnostics",
collected, optional, for app functionality, and "Personal info → Email address", optional.

What to say if a reviewer asks how the app handles notification content:

> The app reads notifications from the default SMS app and WhatsApp on the device, through the
> notification access the user grants, to recognise one-time-code messages. Processing happens only
> on the device. The app declares no INTERNET permission, so nothing can be transmitted. It stores
> the arrival time and, where visible, the sender name of each recognised alert for 30 days in app-private
> storage, and never stores message text or codes. The user can delete this record in Settings.

# Play Console → App content → other declarations

| Section | Answer |
|---|---|
| Privacy policy | https://codedecoders.io/anti-sms-bomb/privacy |
| App access | All functionality is available without special access (no login) |
| Ads | No, the app does not contain ads |
| Content rating | Category: Utility, Productivity, Communication or Other. Answer No to every content question. Expected rating: Everyone / 3+ |
| Target audience | 13-15, 16-17 and 18 and over (teenagers are common targets of SMS bombing; nothing under 13, so the rules for children's apps do not apply) |
| News app | No |
| Data safety | As above |
| Government app | No |
| Financial features | None |
| Health | None |
| Advertising ID | The app does not use an advertising ID |

# Sensitive permissions

The first release (the "play" build) requests no SMS or call-log permission, so the "SMS and Call
Log permissions" declaration is not needed. It does use notification access; Play has no form for
that, but the listing and the in-app setup screen explain what it is used for, which is what the
User Data policy asks for.
