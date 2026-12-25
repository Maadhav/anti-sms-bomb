"""For people who searched for an SMS bomber and found this site: there is none here, and this is
what the prank looks like from the phone on the other end. No tool is named or linked. Every
outside claim is in the sources list and quoted word for word in sms-bomber.sources.md."""

PAGE = {
    'path': 'sms-bomber/',
    'title': 'Looking for an SMS bomber? This is not one',
    'description': 'This is not an SMS bomber: no online tool, no APK, nothing here sends anything. What an OTP bomber prank looks like from the phone on the other end.',
    'h1': 'Looking for an SMS bomber? This is not one.',
    'lede': 'This is not an SMS bomber, and nothing on this site sends a message to anyone. Anti SMS Bomb is an Android app for the phone on the other end of the prank: it keeps that phone quiet while the codes arrive. Since you are here, this is what the prank looks like from over there.',
    'kind': 'guide',
    'nav': 'Looking for an SMS bomber?',
    'summary': 'There is none here: what the prank looks like from the phone on the other end, and where every number given to a bomber site goes.',
    'region': 'IN',
    'share': 'What an SMS bomber prank looks like from the other phone:',
    'body': '''
<h2>What you were looking for</h2>
<p>You searched for an SMS bomber, or an OTP bomber, or one that works online, or an APK, and a site called Anti SMS Bomb came up. It happens. The word that matters in the name is the first one. There is no box here to type a number into, no download that sends anything, and no list of places that will.</p>
<p>What we do have is the half of the prank you never get to see: the phone on the other end. <a href="/what-is-sms-bombing/">How a flood works</a> has its own page. This one is only about what it is like to be in one.</p>

<h2>The prank, from the other phone</h2>
<p>Nothing on your friend's screen says it is a joke, or that it is you. It says a bank wants to confirm a login. Then a shopping site, a food delivery app and a lender they have never used want the same thing. One person in the middle of a flood, quoted by an Indian cyber-safety writer in July 2026: "I haven’t registered on any new website or app." And then: "What is happening?"</p>
<p>It does not stop at a few. In March 2026 India's Department of Telecommunications put out an advisory called "Beware of SMS Bombarding". It gives the scale, "Bots or scripts send hundreds or thousands of SMS messages rapidly", and lists among the signs: "Missing Important calls or texts amidst spam". So for a while the phone is not much use as a phone. If your friend is paying for something at that moment, the one code they did ask for is somewhere in the pile.</p>
<p>They may try to make it stop. When that writer rang one of the companies named in the codes, the answer was: "Unfortunately, there is very little we can do."</p>

<h2>It looks exactly like the start of a fraud</h2>
<p>This is the part that turns a joke into an evening. From the receiving end, a flood sent for fun and a flood sent to cover a theft look the same. The last of the advisory's six panels reads: "Users experience frustration, anxiety, and possible financial risks. Scammers may combine this attack with fraud attempts." The security firm Cyble, in a report on these tools published in February 2026, lists this among the effects on the person: "Overwhelming authentication requests create security blind spots."</p>
<p>So the sensible thing for your friend to do is assume the worst: share no code with anyone who calls, open the bank and UPI apps and check them, and call 1930 or go to cybercrime.gov.in if money has moved. That is what our page on <a href="/otp-flood-or-fraud/">whether an OTP flood is a sign of fraud</a> tells them. A friend who follows good advice spends your prank checking their accounts.</p>

<h2>Where the numbers go, yours included</h2>
<p>Cyble also looked at what the websites offering this do with the phone numbers they collect: "Although these websites present themselves as benign prank tools, they operate a predatory data-collection model in which users’ phone numbers are systematically harvested for secondary exploitation." The numbers, it goes on, are "used for spam campaigns and scam operations, or monetized through resale as lead lists to third-party spammers and scammers".</p>
<p>That covers your friend's number. It also covers yours. In the report's words, "users inadvertently expose both their targets and themselves to ongoing spam victimization". The prank is over when you close the tab. The word to notice there is "ongoing".</p>
<p>If you were after a download instead, the report has a finding on the tools themselves: "Multi-stage droppers and obfuscation techniques evade antivirus detection at the time of analysis". A file built to get past antivirus runs on your device, not your friend's.</p>

<h2>What this site is instead</h2>
<p><a href="/">Anti SMS Bomb</a> is a free, open-source Android app for the phone on the receiving end. It notices a flood of OTPs, switches notification sound off while it lasts and clears the alerts. It cannot stop the messages being sent, the first few codes still ring, and every message stays in the inbox. The exact rule is on <a href="/how-it-works/">how it decides what is a flood</a>. It has no internet permission and no permission to send SMS, so it could not bomb anyone if it tried. <a href="[[PLAY:sms-bomber]]">Get it on Google Play</a>, or <a href="[[REPO]]">read the source</a> and check.</p>

<h2>Two ways out</h2>
<ul>
<li><strong>If it is being done to you</strong>, start with <a href="/otp-flood-what-to-do/">what to do right now</a>.</li>
<li><strong>If you would still like a send button</strong>, the front page will look for one with you: <a href="/#send-button">Find the send button</a>. It is a slow, thorough search, and it ends by admitting there is none.</li>
</ul>
''',
    'faq': [
        ('Is there an SMS bomber on this site?',
         'No. Nothing on this site sends a message, a call or an email to anyone, and there is nowhere to type a number. Anti SMS Bomb is an app for the person receiving a flood.'),
        ('Does Anti SMS Bomb send messages?',
         'No. The app has no internet permission and no permission to send SMS, so it cannot send a message to anyone. It switches notification sound off and clears OTP alerts on the phone that is being flooded.'),
        ('Can I download an SMS bomber APK here?',
         'No. The only app this site links to is Anti SMS Bomb, which sends nothing. Researchers at Cyble reported that the bombing tools they examined used droppers and obfuscation that evade antivirus detection.'),
        ('Is an online SMS bomber safe to use?',
         'Not for the person using it either. Researchers at Cyble found that web-based bombing services harvest the phone numbers they collect, then use them for spam and scams or sell them on. Their report says users expose both their targets and themselves.'),
        ('Is an SMS bomber prank harmless?',
         'Not from the other end. The person can miss calls and texts, and cannot tell a joke from the start of a fraud, so the safe thing for them is to treat it as real. India\'s Department of Telecommunications lists frustration, anxiety and possible financial risks among the effects.'),
        ('What is an OTP bomber?',
         'Another name for an SMS bomber: a tool that makes many real companies each text one phone number a login code. This site does not have one. It has an app for the phone on the receiving end.'),
    ],
    'sources': [
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The quotations about hundreds or thousands of messages, missed calls and texts, anxiety and financial risks, and scammers combining a flood with fraud are from it. So is the advice to call 1930 or use cybercrime.gov.in.'),
        ('Cyble: "SMS &amp; OTP Bombing Campaigns: Evolving API Abuse Targeting Multiple Regions"',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The harvesting and resale of phone numbers by web-based bombing services, the exposure of both targets and users, the security blind spots and the tools that evade antivirus detection are from this report.'),
        ('CyberMithra: "OTP Bombing: The New Cyber Fraud"',
         'https://cybermithra.in/2026/07/26/otp-bombing/',
         'Published 26 July 2026. The words of a person receiving the codes, the kinds of company the codes came from and the reply from one of those companies are from this article. So is its account of a flood being mistaken for a prank and used to bury a genuine bank alert.'),
    ],
    'checked': '25 December 2026',
}
