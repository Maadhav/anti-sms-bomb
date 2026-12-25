"""What is SMS bombing (OTP bombing)? An explainer. Every outside claim is in the sources list and
quoted word for word in what-is-sms-bombing.sources.md."""

PAGE = {
    'path': 'what-is-sms-bombing/',
    'title': 'What is SMS bombing (OTP bombing)? How it works',
    'description': 'SMS bombing floods one phone with real login codes from real companies. How SMS bomber tools work, what they can and cannot do to you, and how it ends.',
    'h1': 'What is SMS bombing (OTP bombing)?',
    'lede': 'SMS bombing, also called OTP bombing or OTP spam, is when someone uses a tool to make a long list of real companies text one phone number a login code at the same time. The tool does not need to touch your phone. It only needs your number.',
    'kind': 'guide',
    'nav': 'What SMS bombing is',
    'summary': 'How SMS bomber tools work, why every message is genuine, what a flood can and cannot do to you, and how long it lasts.',
    'body': '''
<h2>How an SMS bomber works</h2>
<p>An SMS bomber is a small program and a long list. The list is other companies' "send me a code" addresses: the sign-up forms and login pages that text you a one-time password (OTP). The person using the tool types in your number, and the tool presses that button on every entry in the list.</p>
<p>The companies did nothing wrong on purpose. Their forms simply let anyone ask for a code as often as they like. The security firm CloudSEK, which found tools naming Indian companies in August 2023, put it this way: "These APIs allow anyone to send unlimited OTP SMSes to any number without any rate limiting or CAPTCHA protection".</p>
<p>The lists are long. In February 2026, Cyble's researchers examined about 20 of the most active tool repositories and counted "~843 vulnerable, cataloged API endpoints from legitimate organizations". India was the second most targeted country in their sample: "Iran-focused endpoints dominate the observed sample at 61.68% (~520 endpoints), followed by India at 16.96% (~143 endpoints)."</p>

<h2>Why every message is genuine</h2>
<p>You are not being texted by one spammer. You are being texted once each by a bank, a shopping site, a food delivery app, a travel site and many others, because each of them has been asked to send your number a code. Every SMS comes from a real sender and carries a real, working code.</p>
<p>That is why the usual defences fail. Block one sender and the rest still arrive. <a href="/sms-bomber-protection/">What works and what does not</a> goes through each option.</p>

<h2>Who does it, and why</h2>
<p>Often it is someone who already has your number. Cyble describes the history like this: "What began in the early 2020s as isolated SMS bombing pranks among tech-savvy individuals has evolved into a sophisticated ecosystem of automated harassment tools." CloudSEK notes that for a prank "only the friend’s number would be used".</p>
<p>It costs the person doing it nothing. In CloudSEK's words, "all these tools are free because the major chunk of cost is taken up by the sms sending APIs which are owned by the brands".</p>
<p>Sometimes there is more behind it. India's Department of Telecommunications warns that "Scammers may combine this attack with fraud attempts." See <a href="/otp-flood-or-fraud/">is an OTP flood a sign of fraud?</a></p>

<h2>What it can do to you</h2>
<ul>
<li><strong>Bury what matters.</strong> The telecom department's advisory says: "Your phone gets flooded with constant alerts and vibrations. Important messages get buried under spam."</li>
<li><strong>Delay real codes and alerts.</strong> From the same advisory: "Critical messages like OTPs, calls, or alerts are missed or delayed. This can disrupt banking, login access, or emergency communication."</li>
<li><strong>Wear the phone down.</strong> "The phone may slow down, freeze, or overheat due to excessive messages. Battery drains quickly from continuous activity."</li>
<li><strong>Bring calls as well.</strong> Cyble found tools offering "Combined SMS, OTP, voice call, and email bombing". If calls are part of it, see <a href="/call-bombing/">what to do about the calls</a>.</li>
</ul>

<h2>What it cannot do</h2>
<p>The tool only makes companies send you texts. It cannot read them. A code that arrives on your phone and is seen by nobody else opens nothing, and it expires unused.</p>
<p>The risk starts when a code leaves your phone: when someone phones and talks you into reading one out, or when you tap a link in one of the messages. So the first rule in any flood is the same: never share a code with anyone, and open your bank and UPI apps yourself to check them.</p>

<h2>How long it lasts</h2>
<p>As long as the person running the tool wants. CloudSEK's description of the tools: "The tool will continue sending messages until a preset limit is reached or until the user decides to stop the operation manually." A flood can be over in minutes, and it can be started again the next day. One account from July 2026 describes a man receiving more than a hundred OTPs a day for two days.</p>

<h2>What to do if it is happening to you</h2>
<p>Do not share any code with anyone who calls. Check your bank and UPI apps directly. In India, if money has moved, call 1930 or use cybercrime.gov.in straight away. The steps, in order, are on <a href="/otp-flood-what-to-do/">what to do right now</a>, and the reporting routes are on <a href="/report-sms-bombing-india/">how to report it in India</a>.</p>
<p>Nothing on your side can stop the messages being sent. For the noise, <a href="/">Anti SMS Bomb</a> is a free Android app that notices a flood, switches notification sound off while it lasts and clears the OTP alerts. The first few codes still ring, because a flood only shows itself once several have arrived, and every message stays in your inbox. <a href="[[PLAY:what-is-sms-bombing]]">Get it on Google Play</a> or <a href="[[REPO]]">read the source</a>.</p>
''',
    'faq': [
        ('Is SMS bombing the same as OTP bombing?',
         'Yes. SMS bombing, OTP bombing, OTP spam and OTP flood all describe the same thing: a tool makes many real companies send one phone number a login code at the same time.'),
        ('Has my phone been hacked if I am getting hundreds of OTPs?',
         'The flood itself does not need access to your phone, only your number. It can still be cover for a fraud attempt, so do not share any code, do not tap links in the messages, and check your bank and UPI apps directly.'),
        ('Can someone get into my accounts with these OTPs?',
         'Not with codes that only you see. A code becomes useful to someone else only if it reaches them, for example if you read it out to a caller. Never share a code with anyone, whoever they say they are.'),
        ('How long does an SMS bombing attack last?',
         'Until the tool reaches the limit it was given or the person running it stops it. That can be a few minutes or several hours, and it can be started again later.'),
        ('Why can I not block the messages?',
         'Because there is no single sender to block. Each message comes from a different real company, sent once, because that company was asked to send your number a code.'),
    ],
    'sources': [
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The count of about 843 endpoints across about 20 repositories, the share for India, the history of the tools and the combined SMS and call bombing are from this report.'),
        ('CloudSEK: Rogue scripts are exploiting OTP verification APIs',
         'https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions',
         'Published 28 August 2023. The quotations about unlimited OTP requests, pranks, the tools being free and how long a tool keeps sending are from this report.'),
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The four quotations about buried messages, delayed alerts, the phone slowing down and fraud attempts are from it.'),
        ('CyberMithra: "OTP Bombing: The New Cyber Fraud"',
         'https://cybermithra.in/2026/07/26/otp-bombing/',
         'Published 26 July 2026. The account of more than a hundred OTPs a day for two days is from this article.'),
    ],
    'checked': '25 December 2026',
}
