"""Is an OTP flood a sign of fraud? What to check, in order. Every outside claim is in the sources
list and quoted word for word in otp-flood-or-fraud.sources.md."""

PAGE = {
    'path': 'otp-flood-or-fraud/',
    'title': 'Is an OTP flood a sign of fraud? What to check',
    'description': 'Hundreds of OTPs you did not request can be a prank, or cover for a real fraud attempt. What to check first, what a code can do, and when to call 1930.',
    'h1': 'Is an OTP flood a sign of fraud?',
    'lede': 'It can be either: a prank or harassment and nothing more, or cover for an attempt on your money. You cannot tell which from the messages themselves, so for the first ten minutes treat every flood as if it might be the second kind.',
    'kind': 'guide',
    'nav': 'Is an OTP flood fraud?',
    'summary': 'When an OTP flood is only harassment and when it hides something else, what to check in order, and when to call 1930.',
    'region': 'IN',
    'body': '''
<div class="urgent">
<h2>If money has moved, or you shared a code or tapped a link</h2>
<p class="big">Call 1930, or file at cybercrime.gov.in</p>
<p>Do it now, and call your bank so it can block the card or account. The government's own reporting page says: "If you have already lost money, please report at cyber crime helpline 1930 or cybercrime.gov.in".</p>
</div>

<h2>Why a flood is useful to a fraudster</h2>
<p>India's Department of Telecommunications puts it in one line: "Scammers may combine this attack with fraud attempts." A flood does two jobs for them.</p>
<p><strong>It hides things.</strong> The same advisory warns that "Critical messages like OTPs, calls, or alerts are missed or delayed. This can disrupt banking, login access, or emergency communication." The security firm CloudSEK said in 2023 that a flood "could also be used as a veil to hide illegitimate login attempts made by the threat actors". If someone already has your banking password from an earlier leak or phishing message, the alert your bank sends about their login is one text among hundreds. As one Indian cyber-safety article describes it, "The genuine banking alert gets buried among hundreds of irrelevant messages".</p>
<p><strong>It rattles you.</strong> The same article describes the call that follows, from someone pretending to be your bank: "Someone is trying to hack your account. To stop the attack, please tell us the latest OTP you received." It also describes a third route, where criminals "attempt to perform an eSIM activation or SIM swap fraud" while you are distracted.</p>

<h2>One reported case</h2>
<p>On 1 November 2025 the Lokmat Times reported that "a 35-year-old businessman from Satara lost Rs 1.97 lakh". According to the report, he returned a missed call from an unknown number, his phone was then flooded with OTP messages that appeared to come from his bank, and "Amid the chaos, one message carried a phishing link that allowed hackers to take over his phone." The police registered a case.</p>

<h2>What to check, in order</h2>
<ol>
<li><strong>Has anyone called or messaged asking for a code?</strong> That is the fraud. Hang up. As the same article puts it: "Never share an OTP with anyone, regardless of who they claim to be."</li>
<li><strong>Open your bank and UPI apps yourself</strong> and look at recent activity. Do not use a link from any message to get there.</li>
<li><strong>Look through the flood for your own bank.</strong> A message about a login, a new payee or a transfer you did not make is the one that matters.</li>
<li><strong>Do not tap links</strong> in any of the messages. The Lokmat report's advice is the same: "Never click on links from unknown or suspicious messages."</li>
<li><strong>Watch your signal.</strong> If your SIM suddenly stops working during or after a flood, contact your operator and your bank from another phone.</li>
<li><strong>If anything looks wrong</strong>, change the passwords and PINs of your banking apps and call 1930.</li>
</ol>

<h2>What a code can and cannot do</h2>
<p>A code that arrives on your phone and is seen only by you does nothing. It expires. The codes in a flood become dangerous in three ways, and all three need something more than the flood: you read one out to a caller, you tap a link that installs something, or someone takes over your SIM.</p>
<p>One more trap. CloudSEK warns that "if the user tries to clear the notifications manually they might accidently click on a MFA prompt thus granting access to the attacker". Clear alerts slowly, and never approve a sign-in request you did not start.</p>

<h2>Should you switch the phone off?</h2>
<p>No. The same cyber-safety article is direct about it: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable." Silence the message notifications, but stay reachable by your bank and your family.</p>
<p>That is the one part of this an app can help with. <a href="/">Anti SMS Bomb</a> switches notification sound off and clears the OTP alerts while a flood lasts, and leaves calls and alarms ringing. It is not fraud protection: it cannot tell a real attempt from a prank, and everything above still applies. <a href="[[PLAY:otp-flood-or-fraud]]">Get it on Google Play</a>.</p>

<h2>If nothing is wrong</h2>
<p>Then it was probably just the flood. Keep an eye on your accounts for the next few days, because a flood can be started again. The rest of the steps are on <a href="/otp-flood-what-to-do/">what to do right now</a>, and <a href="/report-sms-bombing-india/">how to report it in India</a> covers Chakshu, 1930 and what to have ready.</p>
''',
    'faq': [
        ('I am getting hundreds of OTPs but I have not shared any. Am I safe?',
         'Codes that only you have seen cannot be used by anyone else. Still check your bank and UPI apps directly, do not tap links in the messages, and watch for a message from your own bank about something you did not do.'),
        ('Someone called saying they are from my bank and need the OTP to stop the messages. What should I do?',
         'Hang up. That call is the fraud. No genuine bank or official asks for a code over the phone, and sharing one is how money is lost during a flood.'),
        ('Should I switch my phone off during an OTP flood?',
         'No. Silence the notifications instead. If your phone is off or in Airplane Mode you cannot see a genuine alert from your bank, and you cannot be reached.'),
        ('When should I call 1930?',
         'As soon as money has moved, an account has changed, or you realise you shared a code or tapped a link. You can also file at cybercrime.gov.in. Call your bank as well.'),
        ('Can an OTP flood lead to a SIM swap?',
         'The flood itself cannot move your SIM, but it can distract you while someone attempts it. If your SIM suddenly loses service during or after a flood, contact your operator and your bank from another phone.'),
    ],
    'sources': [
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The quotations about scammers combining the attack with fraud and about critical messages being missed are from it.'),
        ('Sanchar Saathi: Chakshu, Report Suspected Fraud Communication',
         'https://sancharsaathi.gov.in/sfc/',
         'Page last updated 16 December 2026. The instruction to report lost money at 1930 or cybercrime.gov.in is from this page.'),
        ('CloudSEK: Rogue scripts are exploiting OTP verification APIs',
         'https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions',
         'Published 28 August 2023. The quotations about a flood hiding login attempts and about approving a prompt by accident are from this report.'),
        ('CyberMithra: "OTP Bombing: The New Cyber Fraud"',
         'https://cybermithra.in/2026/07/26/otp-bombing/',
         'Published 26 July 2026. The buried banking alert, the caller asking for the latest OTP, the SIM swap route, the rule never to share an OTP and the advice not to switch the phone off are from this article.'),
        ('Lokmat Times: "Businessman loses Rs 1.97 lakh after OTP message flood hacks his phone"',
         'https://www.lokmattimes.com/aurangabad/businessman-loses-rs-197-lakh-after-otp-message-flood-hacks-his-phone',
         'Published 1 November 2025. The case, as the newspaper reported it, and the advice about links are from this report.'),
    ],
    'checked': '25 December 2026',
}
