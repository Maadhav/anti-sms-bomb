# Sources for /silence-otp-flood-android/

Every quotation on the page, every menu name the page puts in quotation marks, and every statement the page makes in its own words that rests on an outside source. All of it was checked by script on 25 December 2026: each source address was fetched again with curl (browser user agent), tags were stripped (PDFs through `pdftotext -layout`), white space was collapsed, and each string below was matched exactly against the text of the source it is attributed to. Nothing was matched loosely: quotation marks and apostrophes are as on the source.

Three things to know about the fetching:

- Menu routes on Google's and Samsung's pages are written with small pictures (arrows, icons) between the names. The pictures drop out of the text, so a supporting passage such as "Tap Notifications App notifications." is the page's "Tap Notifications > App notifications."
- support.google.com answers a HEAD request with 404, and samsung.com/in and mi.com answer one with 403. All three answer an ordinary GET with 200, which is what a browser sends. The other sources answer 200 to both.
- realme's support pages build themselves in the browser, so the address on the page answers 200 but carries no article text. The text was read from the address the page itself asks for (named in realme's own script, `useApi.*.js`): a POST to `https://customer-api-in.realme.com/in/knowledge/articleDetail` with the body `{"appCode":"realme","articleCode":"<number at the end of the page address>","area":"IN","queryId":null,"channel":"","index":0,"relatedArticlesSize":0}`. The update dates given for the two realme articles are the `updateTime` in that answer.

## Quotations (word for word on the page)

- **Step 1, the move from the alert itself**
  - Quote: "Touch and hold the notification, and then tap Settings"
  - From: https://support.google.com/android/answer/9079661?hl=en
  - Note: under "Turn notifications on or off for certain apps", "Option 2: On a notification".
- **Step 2, switching the app's alerts off**
  - Quote: "To turn off all notifications, turn off All notifications."
  - From: https://support.google.com/android/answer/9079661?hl=en
- **Google's caution about phone makers**
  - Quote: "Settings can vary by phone."
  - From: https://support.google.com/android/answer/9079661?hl=en
  - Note: the full line is "Important: Settings can vary by phone. For more info, contact your device manufacturer."
- **Why to undo it**
  - Quote: "Disabling notifications for the specific app may result in missing important notifications, please choose carefully."
  - From: https://www.mi.com/global/support/article/KA-116260/
- **Google Messages on Samsung phones**
  - Quote: "The default messaging app on select Samsung devices"
  - From: https://support.google.com/messages/answer/10324785?hl=en
  - Note: one of two list items under "The app is:". The other is "Preloaded on select Samsung devices".
- **Who realme lets through in Quiet Time**
  - Quote: "no one, everyone, contacts or favourites"
  - From: https://www.realme.com/in/support/kw/doc/2020735
  - Note: full sentence: "Allow messages and/or calls from: Allow messages and/or calls to come through from no one, everyone, contacts or favourites."
- **What Notification cooldown does**
  - Quote: "Your device minimizes sound interruptions and pop-ups on the screen when you get too many notifications within a short time span."
  - From: https://support.google.com/android/answer/9079661?hl=en
- **What Google's spam filter looks for**
  - Quote: "known spam patterns in your messages from unknown senders"
  - From: https://support.google.com/messages/answer/9327903?hl=en
  - Note: full sentence: "When spam and scam protection is on, Google Messages filters spam by using machine learning models that operate on your device to detect known spam patterns in your messages from unknown senders."
- **Reporting as spam also blocks**
  - Quote: "When you report a conversation as spam, you also block the sender"
  - From: https://support.google.com/messages/answer/9061432?hl=en
  - Note: the sentence goes on: "and move the message to your "Spam & blocked" folder."

## Menu names the page puts in quotation marks

Each is spelled as on the maker's page.

- "Most recent", "General": https://support.google.com/android/answer/9079661?hl=en
- "Notification filters", "Sound & vibration", "For 2 hours": https://support.google.com/android/answer/9069335?hl=en
- "Messages settings", "Show unused categories", "Default settings": https://support.google.com/messages/answer/6080337?hl=en
- "Spam & blocked": https://support.google.com/messages/answer/9327903?hl=en and https://support.google.com/messages/answer/7029021?co=GENIE.Platform%3DAndroid
- "Show notifications": https://www.samsung.com/in/support/mobile-devices/how-to-manage-the-notifications-and-permissions-of-apps-through-settings-on-a-galaxy-phone/
- "Do not disturb", "Favorite contact only": https://www.samsung.com/in/support/mobile-devices/how-to-use-the-do-not-disturb-mode-on-your-galaxy-phone/
- "Block numbers and spam": https://www.samsung.com/us/support/answer/ANS10002869/
- "Notifications & status bar", "App notifications" (Xiaomi): https://www.mi.com/global/support/article/KA-116260/
- "Notify about calls", "From contacts only", "From starred contacts only": https://www.mi.com/global/support/faq/details/KA-694585/
- "Set as silent", "Turn off notifications", "Sounds & vibration", "Contacts", "Apps" (OnePlus): https://service.oneplus.com/content/dam/support/user-manuals/common/OxygenOS_14.0_User_Manual.pdf
- "Manage notifications", "Allow notifications": https://www.realme.com/in/support/kw/doc/2059670
- "Quiet Time": https://www.realme.com/in/support/kw/doc/2020735
- "Notifications & status bar", "Sounds & vibration" (vivo): https://in-exstatic-vivofs.vivo.com/gdHFRinHEMrj3yPG/1736324435975/fa46b9bfabcff339da339aa9b9be4e15.pdf

## Statements in the page's own words

### Google's Android Help: notifications

From: https://support.google.com/android/answer/9079661?hl=en

- **Swipe down from the top of the screen to reach the alerts**
  - Supporting passage: "To find your notifications, from the top of your screen, swipe down."
- **The route through Settings: Notifications, App notifications, the app under "Most recent", then its switch**
  - Supporting passages: "Tap Notifications App notifications." ; "Under "Most recent," find apps that recently sent you notifications." ; "Turn the app's notifications on or off."
- **Some phones also offer Silent: no sound or vibration, but the alerts still show when you swipe down**
  - Supporting passages: "On some Android devices, you can choose what kind of notifications an app sends you:" ; "Silent: Your phone won't make a sound or vibrate. But the notification will show up when you swipe down from the top of your screen."
- **Notification cooldown is made for a burst of alerts; calls and alarms are exceptions; it is in Settings, Notifications, under "General"**
  - Supporting passages: "To help you manage a sudden influx of notifications, like when you turn off Airplane mode after a flight, use Notification cooldown." ; "Exceptions include calls, alarms, priority conversations, and emergency alerts." ; "Under “General,” tap Notification cooldown."
- **Google does not say which phones have Notification cooldown**
  - The section names no phone and no Android version. The only general warning on the page is "Important: Some of these steps may vary based on your device."

### Google's Android Help: Do Not Disturb

From: https://support.google.com/android/answer/9069335?hl=en

- **Settings, Modes, Do Not Disturb**
  - Supporting passage: "Tap Modes Do Not Disturb Turn on now."
- **Some steps need Android 14 or later**
  - Supporting passage: "Important: Some of these steps only work on Android 14 and up."
- **Where there is no Modes menu, look under "Sound & vibration"**
  - Supporting passage: "Tap Sound & vibration Do Not Disturb Turn on automatically."
  - Note: this is the route Google gives in its section on schedules. It also has a section for Android 8.1 and below, which the page does not use.
- **People is where you choose whose calls ring; Apps is where you allow other apps**
  - Supporting passages: "People: Block or allow calls, messages, or conversations." ; "Apps: Choose which apps can send you notifications."
- **Google's page does not list the choices under People**
  - Checked by script: the words "Starred contacts", "starred contacts" and "Contacts only" do not appear on the page. That is why the page does not name them for stock Android and points to the makers' wording instead.
- **Do Not Disturb can end by itself: Duration for Quick Settings, a set time such as "For 2 hours"**
  - Supporting passages: "Tap Modes Do Not Disturb Duration for Quick Settings." ; "A certain time, like For 2 hours or For 15 minutes"
- **Switching it on and off from the top of the screen**
  - Supporting passage: "To turn Do Not Disturb on or off, swipe down from the top of your screen. Then tap Do Not Disturb"
  - Note: the page tells the reader to switch it on this way, not with "Turn on now", because the duration setting is named "for Quick Settings".

### Google Messages Help

- **Which app is the SMS app: Settings, Apps, Default apps, SMS app**
  - Supporting passage: "Tap Apps Default apps SMS app."
  - From: https://support.google.com/messages/answer/6080337?hl=en
- **Inside Google Messages: profile photo or icon, Messages settings, Notifications**
  - Supporting passages: "Tap your profile photo or icon Messages settings." ; "Tap Notifications Show unused categories."
  - From: https://support.google.com/messages/answer/6080337?hl=en
- **To get alerts back, Incoming messages must be on (Show unused categories, Default settings)**
  - Supporting passages: "Get notifications on your phone from Google Messages:" then "Tap Notifications Show unused categories." ; "Expand Default settings." ; "Turn on Incoming messages."
  - From: https://support.google.com/messages/answer/6080337?hl=en
  - Note: the same list has an entry headed "Stop notifications from other apps:" that ends "Turn off All "Default settings" notifications." Its heading is unclear, so the page does not use it as a way to mute; it uses only the unambiguous "Get notifications" entry, in the section on switching things back on.
- **Google Messages can silence a single conversation**
  - Supporting passage: "Stop message notifications: Tap Notifications Silent."
  - From: https://support.google.com/messages/answer/6080337?hl=en
  - Note: under "Additional controls for notifications, blocking & group messages", which starts "Open a 1:1 conversation or group message."
- **The filter can hide a suspected message in the "Spam & blocked" folder**
  - Supporting passage: "When Google Messages detects suspected spam or scams, it can prevent those messages from being delivered and hide them in the "Spam & blocked" folder."
  - From: https://support.google.com/messages/answer/9327903?hl=en
- **Google's spam protection page does not mention login codes**
  - Checked by script: none of "OTP", "one-time", "One-time", "login code", "verification code", "passcode" appears on the page. Its own summary of what the feature is for: "Spam and scam protection identifies different types of spam and harmful content like scams and phishing attempts."
  - From: https://support.google.com/messages/answer/9327903?hl=en
- **Unblocking a sender: profile photo or icon, Spam & blocked, select, Unblock**
  - Supporting passages: "Tap your Profile photo or icon Spam & blocked." ; "Select the contact from the list." ; "Tap Unblock."
  - From: https://support.google.com/messages/answer/7029021?co=GENIE.Platform%3DAndroid
  - Note: the address carries `co=GENIE.Platform%3DAndroid` because without it a desktop browser is shown the steps for a computer.

### Samsung

- **Settings, Apps, the app, Notifications, then the "Show notifications" switch**
  - Supporting passages: "Step 1. Go to the Settings, and then select the Apps menu." ; "Step 3. Tap on the Notifications." ; "You can activate or deactivate notifications at once by tapping the switch of Show notifications"
  - From: https://www.samsung.com/in/support/mobile-devices/how-to-manage-the-notifications-and-permissions-of-apps-through-settings-on-a-galaxy-phone/ ("Last Update date : Sep 23. 2024")
- **Samsung says menus may vary by model and software version (FAQ answer)**
  - Supporting passage: "Note: Device screenshots and menus may vary depending on the device model and software version."
  - From: https://www.samsung.com/in/support/mobile-devices/how-to-manage-the-notifications-and-permissions-of-apps-through-settings-on-a-galaxy-phone/
- **Do not disturb is under Settings, Notifications; Calls can be set to "Favorite contact only"**
  - Supporting passages: "Step 1. Launch the Settings app, and then select Notifications." ; "Step 2. Select Do not disturb." ; "Step 1. Select from the displayed options: Exceptions, such as Calls, Alarms and sounds or Apps." ; "if you select Favorite contact only in Calls, a call from a number stored as a favorite contact will be able to go through while Do not disturb is on."
  - From: https://www.samsung.com/in/support/mobile-devices/how-to-use-the-do-not-disturb-mode-on-your-galaxy-phone/ ("Last Update date : Dec 17. 2021")
  - Note: this is Samsung India's current page but it is five years old. Samsung's United States page (https://www.samsung.com/us/support/answer/ANS10002889/, read in this session, not cited on the page) reaches the same settings by touching and holding the Do not disturb icon in the quick settings panel and names the section "Calls and messages".
- **Samsung has its own Messages app, with a "Block numbers and spam" list filled one number at a time**
  - Supporting passages: "Blocking numbers via the Samsung Messages app" ; "Tap Block numbers and spam, then tap Block numbers, and then enter your desired number."
  - From: https://www.samsung.com/us/support/answer/ANS10002869/
  - Note: Samsung's page for the United States. No Samsung India page describing the Samsung Messages block list or any spam filter in it was found.

### Xiaomi

- **On Xiaomi HyperOS: Settings, "Notifications & status bar", "App notifications", then the switch beside the app**
  - Supporting passages: "To manage app notifications on your phone with Xiaomi HyperOS, please refer to the following steps:" ; "2. Scroll down to find and tap [Notifications & status bar];" ; "3. Select [App notifications] and you will see a list of apps that are sorted by time received;" ; "toggle the switch next to the specific app"
  - From: https://www.mi.com/global/support/article/KA-116260/
  - Note: the article is written for the REDMI Note 11. Xiaomi publishes the same steps for the POCO M4 5G at https://www.mi.com/uk/support/article/KA-116362/ (read in this session, not cited). The address under mi.com/in for this article answers with Xiaomi India's not-found page, so the global one is cited.
- **On HyperOS 2 and 3: press and hold the Do Not Disturb icon in Control Center, then "Notify about calls"**
  - Supporting passage: "On the phone, go to the Control Center, press and hold the DND (Do Not Disturb) icon to enter the corresponding settings interface, and set [Notify about calls] to [From anyone], [From contacts only], or [From starred contacts only]."
  - From: https://www.mi.com/global/support/faq/details/KA-694585/
  - Note: this is the answer to "Q78: Why does the REDMI Watch 6 not show incoming call notifications when Do Not Disturb mode is enabled on HyperOS 2/HyperOS 3 phones?" It is a watch's help page describing the phone's setting. Xiaomi's own article on Do Not Disturb (https://www.mi.com/global/support/article/KA-06435/) says only to press the volume button and choose the mode, and does not cover who may call.

### OnePlus

From: https://service.oneplus.com/content/dam/support/user-manuals/common/OxygenOS_14.0_User_Manual.pdf (PDF titled "OxygenOS 14.0 User Manual", dated 25 January 2024)

- **Swipe left on the alert, then "Set as silent" or "Turn off notifications"**
  - Supporting passage: "Swipe left on the notification message and tap [icon] to delete it, or tap [icon] to choose "Set as silent" or "Turn off notifications"."
  - Note: the two icons are pictures in the PDF. The script matched the text either side of them: "Swipe left on the notification message and tap" and "to choose "Set as silent" or "Turn off notifications"."
- **Do Not Disturb is under Settings, "Sounds & vibration"; "Contacts" and "Apps" choose who and what still alerts**
  - Supporting passages: ""Settings > Sounds & vibration > Do Not Disturb" to turn "Do Not Disturb" on or off." ; "Tap "Contacts" and select contacts of allowed types." ; "Tap "Apps" and select which apps are allowed to send you notifications while Do Not Disturb is on."
- **The manual is for OxygenOS 14**
  - The addresses of the same pattern for OxygenOS 15.0 and 16.0 answered 404 on 25 December 2026, so the page names the version it relies on.

### realme

- **Press and hold the app's icon, App Info, "Manage notifications", "Allow notifications"**
  - Supporting passage: "Press and hold the app icon on the desktop > App Info > Manage notifications > Turn on Allow notifications and enable lock screen notifications;"
  - From: https://www.realme.com/in/support/kw/doc/2059670 ("Can't receive notifications after off the screen", updateTime 2025-04-02)
  - Note: realme's article is about switching the alerts on. The page uses the same route to switch them off.
- **realme calls Do Not Disturb "Quiet Time", in Settings**
  - Supporting passage: "You can also go to [Settings] > [Quiet Time]."
  - From: https://www.realme.com/in/support/kw/doc/2020735 ("How to Use Quiet Time on your realme Smartphone", updateTime 2025-07-08)
  - Note: the article ends "*Pictures, settings, and paths might differ from those of your phone, but that does not affect the description in this article."

### vivo

- **Settings, "Notifications & status bar", then the app's switch; Do Not Disturb under Settings, "Sounds & vibration"**
  - Supporting passages: "1. Go to Settings > Notifications & status bar, and tap [icon] to switch between the options." ; "2. Turn on or off corresponding app notification switch." ; "Go to Settings > Sounds & vibration > Do Not Disturb, and enable Do Not Disturb."
  - From: https://in-exstatic-vivofs.vivo.com/gdHFRinHEMrj3yPG/1736324435975/fa46b9bfabcff339da339aa9b9be4e15.pdf
  - Note: a vivo phone manual on vivo's India file server. The PDF's title is "PD2405F en_US.html" and it is dated 8 January 2025. It does not give the phone's selling name, so the page says only "vivo".
- **On some vivo phones the menu is called Notifications**
  - Supporting passages: "1. Go to Settings > Notifications > App settings, and tap [icon] to filter apps by different criteria." ; "2. Turn on or off the app notification switch."
  - From: https://asia-exstatic-vivofs.vivo.com/PSee2l50xoirPK7y/1727424675246/a2d6a31198407f8dcca15154c49be848.pdf
  - Note: PDF titled "zPD2346F240416_en_US.html", dated 18 September 2024. A third name exists on older software: vivo India's help answer "How to turn on/off notifications of the apps or games" (https://www.vivo.com/in/support/questionList?categoryId=10088&FAQId=11179, text read from the site's own `questionById` request) says "Settings>Status bar and notification>(Manage notification>)". It is not cited on the page.

### The flood itself

- **A flood comes from many senders, and the codes are genuine messages from genuine companies**
  - Supporting passage: "~843 vulnerable, cataloged API endpoints from legitimate organizations"
  - From: https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/

## Statements about the app

Taken from the repository at commit `23ad6a2`: Balanced is "5 OTPs from 4 senders within 2 minutes." (`app/src/main/res/values/strings.xml`, `level_balanced_sub`); "Notification sounds switch off for every app while flood OTPs keep arriving, and return 45 seconds after the last one. Calls and alarms always ring." (`strings.xml`, `silence_note`; `MUTE_TAIL_MS = 45_000` in `Guard.java`); held alerts are cleared (`CLEAR_DELAY_MS` in `Guard.java`); it cannot "Stop the messages being sent or delivered. They still land in your inbox." (`README.md`).

## Left out because it could not be verified from a maker's page

- The names of the choices under People in stock Android's Do Not Disturb. Google's page does not list them.
- What is shown when you touch and hold an alert on each brand. Only Google's general step and OnePlus's swipe-left step are documented, so the page gives the Settings route as the fallback.
- Any steps for OPPO. support.oppo.com refused the fetch (403) and only old ColorOS manuals turned up in search. The page says the name varies.
- Which phones and Android versions have Notification cooldown.
- Whether Samsung's Messages app filters spam by itself. Samsung's pages describe only a block list.
- The claim that Google Messages is the SMS app on most phones sold in India. No maker's page says so; the page says only what Google says about Samsung devices.
- A current Samsung page for Do Not Disturb in India. The page that exists is dated 2021; it is cited with its date.
