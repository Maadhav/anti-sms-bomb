"""Call bombing alongside OTP bombing: what to do about the calls. Setting names are taken from
Google's and Apple's own help pages; every outside claim is quoted in call-bombing.sources.md."""

PAGE = {
    'path': 'call-bombing/',
    'title': 'Call bombing with OTP bombing: how to handle the calls',
    'description': 'When an SMS bomber also floods you with calls: how to let only your contacts ring on Android and iPhone, what each setting does, and where to report it.',
    'h1': 'Call bombing with OTP bombing: what to do about the calls',
    'lede': 'The tools that send OTP floods can place calls too. Anti SMS Bomb does not handle calls: during a flood it leaves them ringing on purpose. Here is how to quiet the calls yourself without missing the people who matter.',
    'kind': 'guide',
    'nav': 'Call bombing',
    'summary': 'How to let only your contacts ring on Android and iPhone while a call flood lasts, what each setting really does, and where to report the calls.',
    'body': '''
<h2>Why the calls come with the texts</h2>
<p>Many bombing tools do both. Cyble's researchers, who studied these tools in February 2026, found "Combined SMS, OTP, voice call, and email bombing". CloudSEK describes the result as "a flood of messages and/or calls being sent to the target phone number".</p>

<h2>Before anything else</h2>
<p>India's Department of Telecommunications warns that "Scammers may combine this attack with fraud attempts." So treat the calls with care. One Indian cyber-safety article puts the rule plainly: "Do not answer unknown calls. If you do answer, never share OTPs, passwords, PINs, or any personal information." Then open your bank and UPI apps yourself and check them. If money has moved, call 1930 or file at cybercrime.gov.in. <a href="/otp-flood-or-fraud/">Is an OTP flood a sign of fraud?</a> explains what to look for.</p>

<h2>On Android: let only the people you choose ring</h2>
<p>Use Do Not Disturb, set so that calls from people you pick still come through. Google's Android Help gives the route:</p>
<ol>
<li>Open the Settings app and tap <strong>Modes</strong>, then <strong>Do Not Disturb</strong>.</li>
<li>Under "Notification filters", open <strong>People</strong>. Google describes it as: "People: Block or allow calls, messages, or conversations."</li>
<li>Choose who is allowed to call you. For a call flood, that means only people you know.</li>
<li>Check <strong>Allow repeat callers</strong>. Google explains that it exists "To let a call through if the same person calls twice in 15 minutes". A call bomber ringing again and again from one number would get through that way, so turn it off while the calls last.</li>
</ol>
<p>Two cautions from the same help page: "Some of these steps only work on Android 14 and up." and "Settings can vary by phone." On older phones and some brands, look for Do Not Disturb under Sound and vibration, or Sound.</p>
<p><strong>What does not do the job:</strong> the "Unknown" switch under Blocked numbers in Google's Phone app. Google is clear about its limits: "This will block calls from private or unidentified numbers. You will still receive calls from phone numbers that are not stored in your contacts."</p>

<h2>On iPhone: silence callers who are not in your contacts</h2>
<p>Apple's support page gives the route: go to Settings, then Apps, then Phone, and "Scroll to Screen Unknown Callers, then select Never, Ask Reason for Calling or Silence." Choose <strong>Silence</strong>. In Apple's words, "Silence automatically silences these calls and sends them to voicemail." Unknown here means "phone numbers that aren't saved in your contacts".</p>
<p>The other way is a Focus. In Settings, tap Focus, choose Do Not Disturb, then People, and allow calls only from the people you pick. Apple notes that a Focus can also "allow repeated calls (two or more calls from the same person within 3 minutes)". As on Android, leave that off while a call flood lasts.</p>

<h2>What you give up, and when to switch it back</h2>
<p>While either setting is on, anyone not in your contacts cannot ring you: a delivery, a hospital, your bank's fraud team. So save the numbers that matter first, and switch the setting off once the calls stop.</p>
<p>Do not turn the phone off instead. The same cyber-safety article warns: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable."</p>

<h2>Report the calls</h2>
<p>In India, Chakshu on the Sanchar Saathi portal takes reports of suspected fraud that reached you "through Call, SMS or WhatsApp", and has a separate form for unwanted commercial calls. Note the numbers and times before you start. <a href="/report-sms-bombing-india/">How to report it in India</a> has both routes and what to have ready.</p>

<h2>What Anti SMS Bomb does while this is going on</h2>
<p>It deals with the texts only. While flood OTPs keep arriving it switches notification sound off and clears their alerts, and it deliberately leaves calls and alarms ringing, so that a real call can still reach you. It does not block, screen or silence calls, so the steps above are yours to take. For the OTP side of the flood, start with <a href="/otp-flood-what-to-do/">what to do right now</a>, or <a href="[[PLAY:call-bombing]]">get the app on Google Play</a>.</p>
''',
    'faq': [
        ('Does Anti SMS Bomb stop call bombing?',
         'No. It handles OTP message alerts only, and it leaves calls ringing on purpose. To quiet a call flood, use Do Not Disturb on Android or Silence Unknown Callers on iPhone so that only your contacts can ring.'),
        ('How do I stop call bombing on Android?',
         'You cannot stop the calls being placed, but you can stop them ringing. Turn on Do Not Disturb, allow calls only from your contacts under People, and turn off Allow repeat callers until the calls stop.'),
        ('Does blocking unknown numbers stop call bombing?',
         'Not on Google\'s Phone app. Its Unknown setting only blocks private or unidentified numbers, and calls from ordinary numbers that are not in your contacts still ring.'),
        ('Should I answer the calls?',
         'No. Do not answer unknown calls during a flood, and if you do, never share an OTP, password or PIN with the caller.'),
    ],
    'sources': [
        ('Google Android Help: Limit interruptions with Modes and Do Not Disturb on Android',
         'https://support.google.com/android/answer/9069335?hl=en',
         'Read 25 December 2026. The route through Modes and People, the Allow repeat callers setting and the two cautions about Android versions and phone makers are from this page.'),
        ('Google Phone app Help: Block or unblock a phone number',
         'https://support.google.com/phoneapp/answer/6325463?hl=en',
         'Read 25 December 2026. The limits of the Unknown setting are quoted from this page.'),
        ('Apple Support: Manage unknown callers on iPhone',
         'https://support.apple.com/en-in/111106',
         'Read 25 December 2026. The Screen Unknown Callers setting and what Silence does are quoted from this page.'),
        ('Apple Support: Allow or silence notifications for a Focus on iPhone',
         'https://support.apple.com/guide/iphone/allow-or-silence-notifications-for-a-focus-iph21d43af5b/ios',
         'Read 25 December 2026. Choosing people for a Focus and the repeated calls option are from this page.'),
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The finding that tools combine SMS, OTP, voice call and email bombing is from this report.'),
        ('CloudSEK: Rogue scripts are exploiting OTP verification APIs',
         'https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions',
         'Published 28 August 2023. The description of a flood of messages and calls is from this report.'),
        ('CyberMithra: "OTP Bombing: The New Cyber Fraud"',
         'https://cybermithra.in/2026/07/26/otp-bombing/',
         'Published 26 July 2026. The advice on unknown calls and on not switching the phone off is from this article.'),
        ('Sanchar Saathi: Chakshu, Report Suspected Fraud Communication',
         'https://sancharsaathi.gov.in/sfc/',
         'Page last updated 16 December 2026. The channels Chakshu covers are quoted from this page.'),
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The warning that scammers may combine the attack with fraud attempts is from it.'),
    ],
    'checked': '25 December 2026',
}
