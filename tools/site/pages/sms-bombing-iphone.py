"""An OTP flood on an iPhone: the app cannot help there, so this page gives the iPhone's own settings.
Every menu name is taken from Apple's support pages for the iOS version named beside it; every
outside claim is quoted in sms-bombing-iphone.sources.md."""

PAGE = {
    'path': 'sms-bombing-iphone/',
    'title': 'SMS bombing on iPhone: how to stop the OTP alerts',
    'description': 'OTP bombing on an iPhone: how to screen unknown senders, turn off their notifications, find the codes you do want and undo it all later. For iOS 26 and 27.',
    'h1': 'SMS bombing on an iPhone: how to stop the OTP alerts',
    'lede': 'Anti SMS Bomb, the app this site is about, is for Android only. It cannot help on an iPhone. The iPhone\'s own settings can make a flood of login codes bearable: they do not stop the codes arriving, but they can stop them buzzing. These are the steps, checked against Apple\'s support pages.',
    'kind': 'help',
    'nav': 'SMS bombing on an iPhone',
    'summary': 'The iPhone settings that stop a flood of login codes buzzing, where the codes you do want end up, and how to undo each setting afterwards.',
    'region': 'IN',
    'checked': '25 December 2026',
    'checked_line': 'Last checked {checked} against Apple\'s support pages for iOS 26 and iOS 27. Written for India.',
    'share': 'OTP flood on an iPhone? How to make it quiet with the iPhone\'s own settings:',
    'howto': True,
    'finale': ('For an Android phone in the family', 'Anti SMS Bomb is for Android only; there is no iPhone version. On Android it switches sound off while the codes are flooding in, clears their alerts, and switches sound back on afterwards. Free, no ads, no internet access.'),
    'body': '''
<h2>First, the three things that keep you safe</h2>
<ul>
<li><strong>Never share a code</strong> with anyone who calls or messages, whatever reason they give.</li>
<li><strong>Check your bank and UPI apps directly</strong>, not through any link in a message.</li>
<li><strong>If money has moved</strong>, call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>The full list, in order, is on <a href="/otp-flood-what-to-do/">what to do right now</a>.</p>

<h2>Quiet the codes, step by step</h2>
<p>Steps 2 to 4 were checked against Apple's pages for iOS 26 and iOS 27. Step 5 is the same on iOS 18, 26 and 27.</p>
<ol class="steps">
<li>
<h3>Check which iOS your iPhone has</h3>
<p>Open Settings, tap General, then About, and read the number beside iOS Version. If it is 18, read the note on iOS 18 below the steps, then come back to step 5.</p>
</li>
<li>
<h3>Send unknown senders to their own list</h3>
<p>Open Messages, tap the Filter button (at the top right of the conversation list on iOS 26), tap Manage Filtering, and turn on <strong>Screen Unknown Senders</strong>.</p>
<p>Apple says this setting "is off by default in iOS 26". With it on, "messages from unknown senders will appear in the Unknown Senders filter". Nothing is deleted. Unknown, in Apple's words, is "anyone you haven’t previously interacted with in Messages or someone who isn’t in your contacts". That describes the companies in a flood.</p>
</li>
<li>
<h3>Turn off notifications for those senders</h3>
<p>On the same screen, tap <strong>Allow Notifications</strong> and turn off <strong>Time Sensitive</strong>.</p>
<p>This is the step that makes the phone quiet. Apple explains: "Notifications are on by default for Time Sensitive messages, such as verification codes, alerts or urgent requests." While a type is allowed, its messages "will show notifications and appear in your conversation list for eight hours". The other types Apple lists for iOS 26 are Personal, Transactions and Promotions, and the options vary by country. India is one of the three countries where Apple says you can make this choice.</p>
<p>With Time Sensitive off, a real alert from an unknown sender is silent too. Keep checking your bank app yourself.</p>
</li>
<li>
<h3>Know where to find a code you do want</h3>
<p>A code you ask for yourself, from a sender the iPhone counts as unknown, now arrives without a sound in the same list as the flood. To find it, open Messages, tap the Filter button, then <strong>Unknown Senders</strong>.</p>
<p>For a sender you rely on, such as your bank, open its conversation there and tap <strong>Mark as Known</strong>. Its messages then show in your main list. Until you do, Apple says, "any future messages are filtered to Unknown Senders". On iOS 26, replying to a sender does not mark it as known.</p>
</li>
<li>
<h3>If codes still buzz, use a Focus that lets your people through</h3>
<p>Open Settings, tap Focus, then Do Not Disturb, then People. Tap Allow Notifications From and add the people who must be able to reach you. To switch it on, open Control Centre, tap Focus, then tap Do Not Disturb.</p>
<p>A Focus covers apps as well as people. Under Apps you can add any app that must still alert you, such as your bank's. Apple notes that you can also turn on Time Sensitive Notifications there, which "allows all apps to send time-sensitive notifications immediately". Leave that off while the flood lasts.</p>
</li>
<li>
<h3>If calls are coming too</h3>
<p>The iPhone can silence calls from numbers that are not in your contacts. The setting, and what you give up by using it, are on <a href="/call-bombing/">what to do about the calls</a>.</p>
</li>
</ol>

<h2>On iOS 18</h2>
<p>The switch has another name. Apple's guide for iOS 18 gives the route as Settings, Apps, Messages, then <strong>Filter Unknown Senders</strong> under Message Filtering. It says of unknown senders: "Their messages are filtered to another folder, and you don’t get notified about them." To find a code, tap Filters at the top left of the conversation list, then Unknown Senders. We did not check versions older than iOS 18.</p>
<p>On iOS 18, 26 and 27 there is also a blunt option: Settings, Notifications, Messages, then turn off Allow Notifications. Apple says you "stop getting notified about activity in the Messages app while continuing to receive messages". That silences texts from everyone, your family included.</p>

<h2>When the flood is over, undo each setting</h2>
<ul>
<li><strong>Time Sensitive:</strong> go back to Allow Notifications and turn it on again. Otherwise the next code you ask for from a new company will arrive without a sound.</li>
<li><strong>Screen Unknown Senders:</strong> turn it off on the same screen. On iOS 26 it is also under Settings, Apps, Messages.</li>
<li><strong>The Focus:</strong> open Control Centre, tap Focus, then tap Do Not Disturb to turn it off.</li>
<li><strong>Messages notifications:</strong> if you turned Allow Notifications off, turn it back on.</li>
<li><strong>Unknown callers:</strong> set it back as the calls page describes.</li>
</ul>

<h2>What these settings cannot do</h2>
<p>They do not stop the messages being sent or delivered. Blocking does not either, because there is no single sender: Cyble's researchers counted "~843 vulnerable, cataloged API endpoints from legitimate organizations" in the bombing tools they studied. The codes keep arriving and collect in Unknown Senders. <a href="/sms-bomber-protection/">What works and what does not</a> looks at the other things people try, and <a href="/report-sms-bombing-india/">how to report it in India</a> has the two routes.</p>

<h2>If someone in your family has an Android phone</h2>
<p>Anti SMS Bomb is for Android only, and there is no iPhone version. If someone in your family has an Android phone and gets a flood like this, it may help them: it notices an OTP flood, switches notification sound off while it lasts and clears the alerts. It cannot stop the messages being sent, and every message stays in the inbox. It is free and open source: <a href="[[PLAY:sms-bombing-iphone]]">Anti SMS Bomb on Google Play</a>. The settings route for Android is on <a href="/silence-otp-flood-android/">silencing an OTP flood on Android</a>.</p>
''',
    'faq': [
        ('How do I stop SMS bombing on an iPhone?',
         'You cannot stop the messages being sent. On iOS 26 or iOS 27 you can stop them buzzing: in Messages, turn on Screen Unknown Senders, then under Allow Notifications turn off Time Sensitive. The codes still arrive, without a sound, in the Unknown Senders list.'),
        ('Is there an app to stop OTP bombing on iPhone?',
         'Anti SMS Bomb, the app this site is about, is for Android only and has no iPhone version. On an iPhone, use the settings built into Messages and Focus that this page describes.'),
        ('Why is my iPhone getting hundreds of verification codes?',
         'This is what an SMS bombing tool does: someone enters your number, and the tool asks a long list of real companies to text you a login code. Never share any of the codes, and check your bank and UPI apps directly.'),
        ('Where do OTPs go when I filter unknown senders on iPhone?',
         'They go to the Unknown Senders list. Open Messages, tap the Filter button, then Unknown Senders. To keep a sender such as your bank in your main list, open its conversation there and tap Mark as Known.'),
        ('Does blocking the senders stop OTP spam messages on iPhone?',
         'No. Each code comes from a different real company, so blocking one sender does nothing about the next. Screening unknown senders and turning off their notifications quiets all of them at once.'),
        ('How do I get message notifications back after the flood?',
         'Go back to Allow Notifications on the Manage Filtering screen in Messages and turn Time Sensitive on again. If you used a Focus, open Control Centre, tap Focus, then tap Do Not Disturb to turn it off.'),
    ],
    'sources': [
        ('Apple Support: View conversations from unknown senders in Messages on your iPhone',
         'https://support.apple.com/en-in/125068',
         'Written for iOS 26; published 14 April 2026. Screen Unknown Senders, what counts as an unknown sender, the Time Sensitive default, the four notification types, Mark as Known and the countries where the choice is offered are from this page.'),
        ('Apple iPhone User Guide for iOS 27: Screen and filter text messages on iPhone',
         'https://support.apple.com/guide/iphone/screen-and-filter-texts-iph203ab0be4/27/ios/27',
         'Read 25 December 2026. The route through the Filter button and Manage Filtering, Allow Notifications, the Unknown Senders list and Mark as Known on iOS 27 are from this page.'),
        ('Apple iPhone User Guide for iOS 26: Screen and filter text messages on iPhone',
         'https://support.apple.com/guide/iphone/screen-and-filter-texts-iph203ab0be4/26/ios/26',
         'Read 25 December 2026. The same route on iOS 26, and the place of the Filter button at the top right of the conversation list.'),
        ('Apple iPhone User Guide for iOS 18: Block, filter, and report messages on iPhone',
         'https://support.apple.com/guide/iphone/block-filter-and-report-messages-iph203ab0be4/18.0/ios/18.0',
         'Read 25 December 2026. Filter Unknown Senders on iOS 18, the quotation about not being notified, and where to find the Unknown Senders list.'),
        ('Apple iPhone User Guide for iOS 27: Allow or silence notifications for a Focus on iPhone',
         'https://support.apple.com/guide/iphone/allow-or-silence-notifications-for-a-focus-iph21d43af5b/27/ios/27',
         'Read 25 December 2026. Choosing people and apps for a Focus and the Time Sensitive Notifications quotation. The iOS 26 and iOS 18 versions of the page give the same route.'),
        ('Apple iPhone User Guide for iOS 27: Turn on or schedule a Focus on iPhone',
         'https://support.apple.com/guide/iphone/turn-a-focus-on-or-off-iph5c3f5b77b/27/ios/27',
         'Read 25 December 2026. Turning a Focus on and off in Control Centre. The iOS 26 and iOS 18 versions of the page say the same.'),
        ('Apple iPhone User Guide for iOS 27: Stop, mute, and change message notifications on iPhone',
         'https://support.apple.com/guide/iphone/stop-mute-and-change-notifications-iph62faab6a4/27/ios/27',
         'Read 25 December 2026. Turning off Allow Notifications for Messages, and turning it back on. The iOS 26 and iOS 18 versions of the page give the same route.'),
        ('Apple Support: Find the software version on your iPhone, iPad or iPod touch',
         'https://support.apple.com/en-in/109065',
         'Published 13 October 2026. Where to read the iOS version.'),
        ('Apple Support: Manage unknown callers on iPhone',
         'https://support.apple.com/en-in/111106',
         'Published 17 September 2026. Silencing calls from numbers that are not in your contacts.'),
        ('Reserve Bank of India: BE(A)WARE, a booklet on modus operandi of financial fraudsters',
         'https://www.rbi.org.in/commonman/Upload/english/Content/PDFs/English%20BEAWARE.pdf',
         'Read 25 December 2026. The advice never to share an OTP with anyone, and never to click on links sent by SMS, is from this booklet.'),
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. It gives cybercrime.gov.in and 1930 as the route once fraud has occurred.'),
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The count of endpoints belonging to legitimate organisations is from this report.'),
    ],
}
