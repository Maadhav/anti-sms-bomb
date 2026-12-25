"""Questions and answers about the app. Every answer was checked against the README, the privacy
policy, the app's own wording and the test record; see faq.sources.md."""

PAGE = {
    'path': 'faq/',
    'title': 'Anti SMS Bomb: questions and answers',
    'description': 'Is it an SMS bomber? Does it stop the messages? Does it read my texts? Straight answers about what the Anti SMS Bomb app does and does not do.',
    'h1': 'Anti SMS Bomb: questions and answers',
    'lede': 'Short answers to what people ask most, starting with the one the name invites.',
    'kind': 'guide',
    'nav': 'Questions and answers',
    'summary': 'Straight answers: what the app is, what it cannot do, what it reads and what it keeps.',
    'body': '''
<p>Anti SMS Bomb is a free Android app for the phone on the receiving end of an "SMS bomber". If your phone is being flooded right now, read <a href="/otp-flood-what-to-do/">what to do in the next ten minutes</a> first and come back later.</p>
<p>For the rule the app uses, in full, see <a href="/how-it-works/">how it decides what is a flood</a>. The code is on <a href="[[REPO]]">GitHub</a> and the app is on <a href="[[PLAY:faq]]">Google Play</a>.</p>
''',
    'faq': [
        ('Is this an SMS bomber?',
         'No. It sends nothing: there is no send button, and the app has no internet permission. It is for the phone on the other end. '
         'It notices a flood of one-time codes, switches notification sound off while it lasts and clears those alerts.'),
        ('Does it stop the messages?',
         'No. It cannot stop messages being sent or delivered, and it never blocks or deletes them. They stay in your SMS app and WhatsApp. '
         'What it takes away is the noise and the pile of alerts.'),
        ('Why do the first few codes still ring?',
         'A flood can only be recognised once several codes have arrived. At the Balanced setting, which the app starts with, that is 5 OTPs from 4 different senders within 2 minutes. '
         'The ones before the threshold ring as normal, and so does the one that tips it.'),
        ('Why not just use Do Not Disturb?',
         'Do Not Disturb works, but it silences everything, and you have to remember to switch it on and off yourself. '
         'The app switches sound off by itself, only while flood codes keep arriving, brings it back 45 seconds after the last one, and also clears the flood\'s alerts from the shade. '
         'One thing is the same: while sound is off, other apps\' notifications are silent too. Calls and alarms still ring.'),
        ('Does it read my messages?',
         'It looks at the alerts your SMS app and WhatsApp post, to tell a one-time code from any other message. That check happens in the phone\'s memory and the content is then discarded. '
         'It never keeps message text or codes. The Google Play version cannot read your texts at all. The build on GitHub can, only if you allow it, and treats them the same way.'),
        ('Why does it need notification access?',
         'It is the only way an app can see message alerts, silence them during a flood and clear them without replacing your SMS app. '
         'You switch it on yourself in Android\'s settings, and switching it off there stops the app seeing any alerts.'),
        ('Could it hide a real fraud alert?',
         'It clears only the alerts it judges to be one-time codes in the flood. A real code you asked for during a flood is held like the rest, and is still in your SMS app. '
         'Everything else stays in the shade, but makes no sound while sound is off, and that includes a genuine bank alert. '
         'The app is not fraud protection. If a flood comes with a call asking for a code, do not share it, and check your bank and payment apps directly.'),
        ('Does it work with WhatsApp?',
         'Yes. It watches alerts from WhatsApp and WhatsApp Business as well as your SMS app. '
         'That part has been tested with made-up test alerts, not with codes from the real WhatsApp app, and the project\'s test record says so.'),
        ('Does it handle call bombing?',
         'No. It deals with message alerts only. Calls and alarms ring as normal, including during a flood.'),
        ('Is there an iPhone version?',
         'No. It is an Android app, for Android 8 and later, and an iPhone version is not planned.'),
        ('Is it free, and who makes it?',
         'It is free, with no ads and no account. It is a personal open-source project: all of the code is public on GitHub under the GPL, version 3 or later.'),
        ('What is the difference between the Google Play version and the one on GitHub?',
         'The Google Play version works from alerts alone and cannot read texts. The GitHub build can also read incoming texts if you allow it, '
         'which makes detection exact on Android 15 and later, where Android hides the content of many alerts. '
         'The two are signed with different keys, so one cannot update the other: pick one. '
         'In India, Play Protect tends to block apps like this one when they are installed from a browser, chat app or file manager, so Play is the practical route there.'),
        ('What does it keep, and does anything leave my phone?',
         'It keeps the sender and time of each one-time code for 30 days, on your phone, and you can delete that record in Settings. '
         'Nothing leaves the phone unless you send it yourself: the app has no internet permission. After a flood it offers to open your email app with a short report. '
         'The report lists the app\'s version, your Android version and phone model, the name of your SMS app, your settings, whether Android is hiding alert content, '
         'how long the flood lasted, how many codes were held and from how many senders, how many rang first, and how many arrived each minute. '
         'It never includes message text, codes, sender names or phone numbers, and you read it before deciding whether to send it.'),
        ('What if it gets it wrong?',
         'It judges by wording and timing, so a busy few minutes of real sign-ins can look like a flood. '
         'Tap Stop on the flood notification, or Pause in the app, and everything alerts normally for 10 minutes. '
         'You can also choose "Heavy floods only" in Settings, or mark a sender to always let through.'),
    ],
    'sources': [
        ('README: what it does, what it cannot do, privacy',
         '[[REPO]]/blob/main/README.md',
         'The limits, the two builds, what is kept and the report you can choose to send.'),
        ('Privacy policy',
         'https://codedecoders.io/anti-sms-bomb/privacy',
         'What the app can see, what it keeps and what a flood report contains. The same text is in the repository as store/privacy-policy.html.'),
        ('strings.xml: the wording inside the app',
         '[[REPO]]/blob/main/app/src/main/res/values/strings.xml',
         'The settings, the Stop and Pause actions, WhatsApp Business, and the lines of the flood report.'),
        ('VERIFICATION.txt: what has and has not been tested',
         '[[REPO]]/blob/main/VERIFICATION.txt',
         'WhatsApp alerts were tested with synthetic alerts only.'),
        ('Google Play listing text',
         '[[REPO]]/blob/main/fastlane/metadata/android/en-US/full_description.txt',
         'Why notification access is needed, and that there are no ads, analytics or accounts.'),
        ('Licence',
         '[[REPO]]/blob/main/LICENSE',
         'GNU General Public License; the README states version 3 or any later version.'),
    ],
    'checked': '25 December 2026',
}
