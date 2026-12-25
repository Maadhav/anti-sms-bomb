"""Making an Android phone quiet during an OTP flood, by hand: the SMS app's notifications, Do Not
Disturb, Notification cooldown, what spam protection does, and how to undo it all. Menu names are
taken from Google's and the phone makers' own help pages; every one is listed with its supporting
passage in silence-otp-flood-android.sources.md."""

PAGE = {
    'path': 'silence-otp-flood-android/',
    'title': 'How to stop OTP message notifications on Android',
    'description': 'Phone buzzing non-stop with OTP messages? How to mute SMS notifications on Samsung, Redmi, realme, vivo and OnePlus, keep calls ringing, and undo it later.',
    'h1': 'How to stop OTP message notifications on an Android phone',
    'lede': 'Your phone keeps buzzing with login codes you never asked for, and you want it quiet without missing calls or WhatsApp. Nothing in the phone\'s settings stops the messages being sent. What you can switch off is the noise. These steps come from Google\'s and the phone makers\' own help pages, and the last section is how to switch everything back on.',
    'kind': 'help',
    'nav': 'Silence OTP alerts on Android',
    'summary': 'How to mute your SMS app or use Do Not Disturb during an OTP flood on Samsung, Redmi, realme, vivo, OnePlus and other Android phones, and how to switch it all back on.',
    'region': 'IN',
    'howto': True,
    'checked_line': 'Last checked {checked}. Menu names are from the makers\' own help pages and can change with a software update.',
    'share': 'Phone buzzing with OTP messages? How to make an Android phone quiet again:',
    'body': '''
<h2>First, three things that matter more</h2>
<ul>
<li><strong>Never share a code</strong> with anyone who calls or messages, whatever reason they give.</li>
<li><strong>Check your bank and UPI apps directly</strong>, not through a link in any message.</li>
<li><strong>If money has moved</strong>, call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>The full list, in order, is on <a href="/otp-flood-what-to-do/">what to do right now</a>.</p>

<h2>The quickest way: switch off the SMS app's alerts</h2>
<p>This quietens texts only. Calls and WhatsApp come from other apps, so they keep ringing. The texts still arrive and wait in your SMS app.</p>
<ol class="steps">
<li>
<h3>Touch and hold one of the code alerts</h3>
<p>Swipe down from the top of the screen. Google's Android Help gives the next move: "Touch and hold the notification, and then tap Settings".</p>
</li>
<li>
<h3>Turn off the app's notifications</h3>
<p>Google again: "To turn off all notifications, turn off All notifications." Check it is the whole app, not one sender: Google Messages can also silence a single conversation, and a flood comes from many senders.</p>
</li>
<li>
<h3>If that menu does not appear, go through Settings</h3>
<p>Open Settings, tap Notifications, then App notifications. Your SMS app will be under "Most recent". Tap it and turn its notifications off. Google's caution: "Settings can vary by phone."</p>
</li>
<li>
<h3>Set an alarm to undo it</h3>
<p>Nothing switches this back on for you, and until then a real bank code arrives in silence. Xiaomi's help page says: "Disabling notifications for the specific app may result in missing important notifications, please choose carefully."</p>
</li>
</ol>
<p>Some phones also offer Silent instead of off: no sound or vibration, but the alerts still show when you swipe down.</p>

<h2>The same switch, brand by brand</h2>
<p>Not sure which app handles your texts? Look in Settings, Apps, Default apps, SMS app. A Samsung phone may use Samsung's Messages or Google Messages, which Google calls "The default messaging app on select Samsung devices".</p>
<ul>
<li><strong>Samsung Galaxy:</strong> Settings, Apps, your SMS app, Notifications, then the "Show notifications" switch.</li>
<li><strong>Redmi and other Xiaomi HyperOS phones:</strong> Settings, "Notifications &amp; status bar", "App notifications", then the switch beside the app.</li>
<li><strong>OnePlus</strong> (OxygenOS 14 manual): swipe left on the alert, then "Set as silent" or "Turn off notifications".</li>
<li><strong>realme:</strong> press and hold the SMS app's icon, then App Info, "Manage notifications", and turn off "Allow notifications".</li>
<li><strong>vivo:</strong> Settings, "Notifications &amp; status bar" (on some vivo phones, Notifications), then the app's switch.</li>
<li><strong>Google Messages, any phone:</strong> profile photo or icon, "Messages settings", Notifications.</li>
<li><strong>OPPO and others:</strong> the name varies. Use touch and hold, as above.</li>
</ul>

<h2>Do Not Disturb, with your contacts still ringing</h2>
<p>Do Not Disturb silences everything except what you allow, and it can end by itself. These are Google's steps; it says some need Android 14 or later.</p>
<ol>
<li>Open Settings, tap <strong>Modes</strong>, then <strong>Do Not Disturb</strong>. No Modes menu? Look under "Sound &amp; vibration".</li>
<li>Under "Notification filters", open <strong>People</strong> and choose whose calls still ring. Google's page does not list the choices; the makers below name theirs.</li>
<li>Open <strong>Apps</strong> and allow WhatsApp and anything else you need to hear. Leave the SMS app out.</li>
<li>Tap <strong>Duration for Quick Settings</strong> and pick a set time, such as "For 2 hours".</li>
<li>Swipe down from the top of the screen and tap <strong>Do Not Disturb</strong>.</li>
</ol>
<ul>
<li><strong>Samsung:</strong> Settings, Notifications, "Do not disturb", then set Calls to "Favorite contact only".</li>
<li><strong>Xiaomi HyperOS 2 and 3:</strong> press and hold the Do Not Disturb icon in Control Center, then set "Notify about calls" to "From contacts only" or "From starred contacts only".</li>
<li><strong>OnePlus:</strong> Settings, "Sounds &amp; vibration", Do Not Disturb, then "Contacts" and "Apps".</li>
<li><strong>realme:</strong> called "Quiet Time", in Settings. Calls can come from "no one, everyone, contacts or favourites".</li>
<li><strong>vivo:</strong> Settings, "Sounds &amp; vibration", Do Not Disturb.</li>
</ul>
<p>The cost is the same: a real bank code is silent too. If calls are part of the flood, see <a href="/call-bombing/">what to do about the calls</a>.</p>

<h2>Notification cooldown, if your phone has it</h2>
<p>Google describes a setting made for this: "Your device minimizes sound interruptions and pop-ups on the screen when you get too many notifications within a short time span." Calls and alarms are exceptions. Look in Settings, Notifications, under "General". Google does not say which phones have it.</p>

<h2>What spam protection does in a flood</h2>
<p>Leave it on, but do not count on it. Google says its filter in Google Messages looks for "known spam patterns in your messages from unknown senders" and can hide a suspected message in the "Spam &amp; blocked" folder. Its help page does not mention login codes, and a flood is made of genuine codes from genuine companies (<a href="/what-is-sms-bombing/">how the tools work</a>).</p>
<p>Do not report the codes as spam either. Google: "When you report a conversation as spam, you also block the sender". You may need a code from that company next week. Samsung's Messages app has its own "Block numbers and spam" list, filled one number at a time.</p>

<h2>When it is over, switch everything back on</h2>
<ol>
<li>Go back to the screen you used and turn the SMS app's notifications on again.</li>
<li>In Google Messages, also check: profile photo or icon, "Messages settings", Notifications, "Show unused categories", expand "Default settings", and see that <strong>Incoming messages</strong> is on.</li>
<li>Turn off Do Not Disturb: swipe down from the top of the screen and tap it.</li>
<li>Blocked any senders in Google Messages? Tap your profile photo or icon, then "Spam &amp; blocked", select the sender and tap Unblock.</li>
<li>Test it: ask someone to text you, and check that the phone sounds.</li>
</ol>

<h2>By hand, or let an app do it</h2>
<p>Everything above is a switch you flip yourself. Apart from a timed Do Not Disturb and Notification cooldown, it stays on until you undo it, for real messages as well as the flood.</p>
<p><a href="/">Anti SMS Bomb</a> is our app, so read this as a description, not a review. It does the muting only while a flood lasts. At its Balanced setting it steps in after 5 OTPs from 4 different senders within 2 minutes, so the first few codes still ring. It then keeps notification sound and vibration off for every app while flood OTPs keep arriving, clears their alerts, and puts sound back by itself 45 seconds after the last one. Calls and alarms still ring. It cannot stop the messages being sent, and it never deletes or blocks them.</p>
<p><a href="[[PLAY:silence-otp-flood-android]]">Get it on Google Play</a>, <a href="[[REPO]]">read the source on GitHub</a>, or see <a href="/how-it-works/">how it decides what is a flood</a>. On an iPhone? See <a href="/sms-bombing-iphone/">the same job for iPhone</a>.</p>
''',
    'faq': [
        ('My phone keeps buzzing with OTP messages. How do I stop the notifications?',
         'Touch and hold one of the alerts, tap Settings, and turn off all notifications for your SMS app. The messages still arrive in the app, but the phone stays quiet. Turn the notifications back on when the flood is over.'),
        ('How do I mute SMS notifications on Android without missing calls?',
         'Turn off notifications for the SMS app only. Calls and WhatsApp come from other apps, so they keep ringing. The other way is Do Not Disturb with calls from your contacts or starred contacts allowed.'),
        ('How do I turn off message notification sound on a Samsung phone?',
         'Samsung gives this route: Settings, Apps, your messaging app, Notifications, then the Show notifications switch. Samsung adds that menus may vary by model and software version.'),
        ('How do I turn off message notifications on Redmi, realme, vivo or OnePlus?',
         'On Xiaomi HyperOS, open Settings, then the notifications menu, then App notifications, and use the switch beside your SMS app. On realme, press and hold the app icon, then App Info and Manage notifications. On OnePlus, swipe left on the alert and choose Turn off notifications; on vivo the switch is in the notifications menu of Settings.'),
        ('Does Do Not Disturb stop OTP messages?',
         'No. The messages still arrive, and Do Not Disturb only keeps the phone from sounding. A real code from your bank is silent too, so open your SMS app when you are expecting one.'),
        ('Does spam protection in Google Messages stop SMS bomber notifications?',
         'Do not count on it. Google describes the filter as looking for known spam patterns, and its help page does not mention login codes. A flood is made of genuine codes sent by real companies.'),
    ],
    'sources': [
        ('Google Android Help: Control notifications on Android',
         'https://support.google.com/android/answer/9079661?hl=en',
         'Read 25 December 2026. Touch and hold on a notification, All notifications, App notifications and "Most recent", the Silent choice, Notification cooldown and the caution that settings vary by phone are from this page.'),
        ('Google Android Help: Limit interruptions with Modes and Do Not Disturb on Android',
         'https://support.google.com/android/answer/9069335?hl=en',
         'Read 25 December 2026. Modes, Notification filters (People and Apps), Duration for Quick Settings, switching Do Not Disturb on and off from the top of the screen, and the note about Android 14 are from this page.'),
        ('Google Messages Help: Change Messages notifications and settings',
         'https://support.google.com/messages/answer/6080337?hl=en',
         'Read 25 December 2026. The route to Notifications inside Google Messages, the Incoming messages category, silencing a single conversation and where Android names the SMS app are from this page.'),
        ('Google Messages Help: How Google protects your privacy with spam and scam protection',
         'https://support.google.com/messages/answer/9327903?hl=en',
         'Read 25 December 2026. What the filter looks for and the folder for suspected spam are from this page. It does not mention one-time codes.'),
        ('Google Messages Help: Report spam in Google Messages',
         'https://support.google.com/messages/answer/9061432?hl=en',
         'Read 25 December 2026. The statement that reporting a conversation as spam also blocks the sender is quoted from this page.'),
        ('Google Messages Help: Block senders and report spam in Google Messages',
         'https://support.google.com/messages/answer/7029021?co=GENIE.Platform%3DAndroid',
         'Read 25 December 2026. The steps to unblock a sender are from this page.'),
        ('Google Messages Help: Google Messages on Samsung devices',
         'https://support.google.com/messages/answer/10324785?hl=en',
         'Read 25 December 2026. The statement that Google Messages is the default messaging app on select Samsung devices is quoted from this page.'),
        ('Samsung India Support: How to manage the notifications and permissions of apps through settings on a Galaxy phones',
         'https://www.samsung.com/in/support/mobile-devices/how-to-manage-the-notifications-and-permissions-of-apps-through-settings-on-a-galaxy-phone/',
         'Last updated 23 September 2024. The route through Apps to the "Show notifications" switch, and the note that menus vary by model and software version, are from this page.'),
        ('Samsung India Support: How to use the Do not disturb mode on your Galaxy phone',
         'https://www.samsung.com/in/support/mobile-devices/how-to-use-the-do-not-disturb-mode-on-your-galaxy-phone/',
         'Last updated 17 December 2021. Where Do not disturb is, and the favourite contacts example, are from this page.'),
        ('Samsung US Support: Block a phone number or contact on your Galaxy phone',
         'https://www.samsung.com/us/support/answer/ANS10002869/',
         'Read 25 December 2026. The "Block numbers and spam" list in the Samsung Messages app is described on this page. It is Samsung\'s page for the United States; we found no matching page for India.'),
        ('Xiaomi Support: How to manage app notifications on the REDMI Note 11?',
         'https://www.mi.com/global/support/article/KA-116260/',
         'Read 25 December 2026. The Xiaomi HyperOS route to App notifications and the warning about missing important notifications are from this article.'),
        ('Xiaomi Support: REDMI Watch 6 FAQ',
         'https://www.mi.com/global/support/faq/details/KA-694585/',
         'Read 25 December 2026. Question 78 describes the Do Not Disturb settings of HyperOS 2 and HyperOS 3 phones, including "Notify about calls" and its choices.'),
        ('OnePlus: OxygenOS 14.0 User Manual',
         'https://service.oneplus.com/content/dam/support/user-manuals/common/OxygenOS_14.0_User_Manual.pdf',
         'PDF dated 25 January 2024. "Viewing notifications" and "Do Not Disturb" are the sections used. We did not find a manual for a later OxygenOS version at the same address.'),
        ('realme India Support: Can\'t receive notifications after off the screen',
         'https://www.realme.com/in/support/kw/doc/2059670',
         'Updated 2 April 2025. The route from the app icon to App Info, Manage notifications and Allow notifications is from this article.'),
        ('realme India Support: How to Use Quiet Time on your realme Smartphone',
         'https://www.realme.com/in/support/kw/doc/2020735',
         'Updated 8 July 2025. Quiet Time, where it is, and who can be allowed to call are from this article.'),
        ('vivo: phone user manual, file PD2405F',
         'https://in-exstatic-vivofs.vivo.com/gdHFRinHEMrj3yPG/1736324435975/fa46b9bfabcff339da339aa9b9be4e15.pdf',
         'PDF dated 8 January 2025, on vivo\'s India file server. The app notification switch and the place of Do Not Disturb are from it.'),
        ('vivo: phone user manual, file PD2346F',
         'https://asia-exstatic-vivofs.vivo.com/PSee2l50xoirPK7y/1727424675246/a2d6a31198407f8dcca15154c49be848.pdf',
         'PDF dated 18 September 2024. It gives the same switch under a menu called Notifications, which is why the page gives both names.'),
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. That a flood is made of messages from many legitimate organisations is from this report.'),
    ],
    'checked': '25 December 2026',
}
