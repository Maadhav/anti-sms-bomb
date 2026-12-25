"""How Anti SMS Bomb decides what is a flood. Every statement here comes from the repository;
the claims and the lines they rest on are listed in how-it-works.sources.md."""

PAGE = {
    'path': 'how-it-works/',
    'title': 'How Anti SMS Bomb decides what is a flood',
    'description': 'The whole rule behind the app: what counts as an OTP, how many from how many senders make a flood, what happens next and what is kept.',
    'h1': 'How Anti SMS Bomb decides what is a flood',
    'lede': 'The app counts one thing: one-time codes, and how many different senders they come from. '
            'When enough arrive from enough senders in a short time, it calls that a flood and quietens the phone. '
            'This page is the whole rule, with links to the code it comes from.',
    'kind': 'guide',
    'nav': 'How it decides',
    'summary': 'The rule the app uses to call something a flood, what it does then, and what it keeps.',
    'body': '''
<h2>What counts as an OTP</h2>
<p>A message counts as an OTP when it carries a plausible code and says, in some language, that the code is for verifying or signing in. Amounts, account numbers, dates, phone numbers, order numbers and postal codes are not codes. A bank alert or a promotion that merely mentions "OTP" is not an OTP message either.</p>
<p>The check uses only the wording of the message. It happens on your phone, in memory, and the text is then dropped. It is a judgement, not a certainty: the app cannot know whether you asked for a code. On wording it had not seen before, it caught 85 to 88 percent of OTPs in three blind tests, with about 2 percent false alarms in the last. That is plenty for spotting a flood, which needs a handful of hits among dozens, but single messages will be misjudged now and then.</p>

<h2>How many make a flood</h2>
<p>A flood is several OTPs from several different senders in a short time. You pick how eager the app is, under Settings, "When to step in":</p>
<ul>
  <li><strong>Early:</strong> 3 OTPs from 3 senders within 5 minutes. Signing in to three services in a row can set it off.</li>
  <li><strong>Balanced</strong>, the setting the app starts with: 5 OTPs from 4 senders within 2 minutes.</li>
  <li><strong>Heavy floods only:</strong> 8 OTPs from 6 senders within 1 minute.</li>
</ul>
<p>The number of different senders matters more than the raw count. A real flood brings codes from dozens of brands, while two or three sign-ins of your own in a row never reach four senders. There is one shortcut: if a great many OTPs arrive in the same window, the sender mix stops mattering. That is 5 at Early, 8 at Balanced and 12 at Heavy floods only.</p>

<h2>Why the first few still ring</h2>
<p>A flood only shows itself once several codes have arrived. The ones that came before the threshold have already made their sound, and so has the one that tipped it. The app never goes back and holds those. With Balanced you should expect to hear the first five.</p>

<h2>What it does once a flood starts</h2>
<ol>
  <li><strong>Sound goes off.</strong> It asks Android to keep notification sound and vibration off while flood OTPs keep arriving. This applies to every app's notifications, not only the flood's. Calls and alarms still ring.</li>
  <li><strong>Sound comes back by itself</strong> 45 seconds after the last flood OTP, even if the flood is still counted as open.</li>
  <li><strong>The alerts are cleared.</strong> Each held OTP alert is removed from the notification shade about 6 seconds after it arrives. The wait is deliberate: Android treats an app that dismisses alerts within 5 seconds as suspicious.</li>
  <li><strong>Nothing is deleted.</strong> Every message stays in your SMS app or WhatsApp. The app cannot stop them being sent or delivered.</li>
  <li><strong>It tells you.</strong> One silent notification while the flood is held, a summary when it ends, and a list in the app of who sent what and when.</li>
</ol>

<h2>When a flood is over</h2>
<p>Floods come in waves, so the app keeps a flood open until 5 minutes pass without a new OTP. For a day afterwards it uses the Early rule whatever you chose, because floods tend to come back. Stopping a flood by hand does not switch that on.</p>

<h2>On Android 15 and later</h2>
<p>Android 15 and later hide the content of alerts the system thinks are sensitive. In testing that was most messages with a number in them, not only OTPs. The app does not work around this.</p>
<p>An alert it cannot read is weaker evidence, because it might be anything. So OTPs it can read are judged by the setting you chose, and all alerts together, readable or hidden, by a stricter rule: 5 alerts from 4 conversations within 5 minutes at Early, 8 from 6 within 2 minutes at Balanced, and 12 from 8 within 1 minute at Heavy floods only. A few unreadable messages can never tip the ordinary rule, yet a wall of them is still caught. The app tells you when detection is approximate for this reason.</p>
<p>The build on <a href="[[REPO]]">GitHub</a> can also read incoming texts if you allow it, which makes detection exact again on these phones. The Google Play version leaves that out and works from alerts alone.</p>

<h2>Senders you always let through</h2>
<p>Open a flood in the app, tap a sender, and choose to always let it through. OTPs from that sender always alert: they are never held and are not counted towards a flood. This works on phones where Android shows the app who the sender is.</p>

<h2>When it gets it wrong</h2>
<p>A busy few minutes of real sign-ins can look like a flood. Tap Stop on the flood notification, or Pause in the app, and everything alerts normally for 10 minutes.</p>

<h2>The practice flood</h2>
<p>The app can send itself 10 practice OTP alerts, one a second, so you can hear what it does without anyone attacking you. Nothing is sent to anyone, your real messages are not touched, and a practice flood is not added to your record. You can watch the same rehearsal on the <a href="/">front page of this site</a>.</p>

<h2>What it keeps</h2>
<p>The sender and time of each OTP, for 30 days, on your phone, so you can review a flood. Never the message text or the code. You can delete the record in Settings. The app has no internet permission, so none of this can leave the phone. More on that in the <a href="/faq/">questions and answers</a>.</p>

<p>If a flood is hitting your phone right now, start with <a href="/otp-flood-what-to-do/">what to do in the next ten minutes</a>. To try the app: <a href="[[PLAY:how-it-works]]">Anti SMS Bomb on Google Play</a>.</p>
''',
    'faq': [
        ('How many OTPs make a flood?',
         'At the Balanced setting, which the app starts with, 5 OTPs from 4 different senders within 2 minutes. '
         'Early is 3 from 3 within 5 minutes, and Heavy floods only is 8 from 6 within 1 minute.'),
        ('Why did my phone still ring at the start of a flood?',
         'A flood can only be recognised once several codes have arrived. The ones before the threshold ring as normal, and so does the one that tips it.'),
        ('When does the sound come back?',
         'By itself, 45 seconds after the last flood OTP. The flood is counted as over once 5 minutes pass without a new OTP.'),
    ],
    'sources': [
        ('BurstEngine.java: when a run of OTPs is a flood',
         '[[REPO]]/blob/main/app/src/main/java/dev/quietguard/core/BurstEngine.java',
         'The rule itself, including readable and unreadable messages and trusted senders.'),
        ('Settings.java: the thresholds for each setting',
         '[[REPO]]/blob/main/app/src/main/java/dev/quietguard/Settings.java',
         'Early, Balanced and Heavy, the stricter rule for hidden alerts, the 5-minute quiet period and the day on alert.'),
        ('Guard.java: what the app does during a flood',
         '[[REPO]]/blob/main/app/src/main/java/dev/quietguard/Guard.java',
         'The 6-second wait before clearing an alert and the 45 seconds before sound returns.'),
        ('OtpClassifier.java: what counts as an OTP',
         '[[REPO]]/blob/main/app/src/main/java/dev/quietguard/core/OtpClassifier.java',
         'What makes a message an OTP and what does not.'),
        ('README: what it does and cannot do',
         '[[REPO]]/blob/main/README.md',
         'The steps during a flood, the limits, Android 15 and later, and privacy.'),
        ('PRODUCT-DIRECTION.md: why it is built this way',
         '[[REPO]]/blob/main/PRODUCT-DIRECTION.md',
         'The table of thresholds, the blind-test figures and the known limits.'),
        ('strings.xml: the wording inside the app',
         '[[REPO]]/blob/main/app/src/main/res/values/strings.xml',
         'The settings, the practice flood and what the record keeps, as the app itself says them.'),
    ],
    'checked': '25 December 2026',
}
