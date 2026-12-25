"""Will calling Jio, Airtel, Vi or BSNL stop an OTP flood? What the operator carries, what DND and
1909 cover, and what each operator's own pages say. Every outside claim is in the sources list and
quoted word for word in jio-airtel-vi-otp-flood.sources.md."""

PAGE = {
    'path': 'jio-airtel-vi-otp-flood/',
    'title': 'Can Jio, Airtel, Vi or BSNL stop an OTP flood?',
    'description': 'Complaining to Jio, Airtel, Vi or BSNL is very unlikely to stop OTP bombing, and DND (1909) does not block OTP messages. What your operator can do.',
    'h1': 'Can Jio, Airtel, Vi or BSNL stop an OTP flood?',
    'lede': 'Almost certainly not. We have not found a published way, at any of the four operators, to have login codes held back, and DND does not cover them: TRAI\'s own DND page says OTPs "will not be blocked". This page sets out what the operator\'s part is, what its spam protection says it does, and the few things still worth doing with it.',
    'kind': 'help',
    'nav': 'Can your operator stop it?',
    'summary': 'What Jio, Airtel, Vi and BSNL can and cannot do about a flood of login codes, why DND and 1909 leave OTPs alone, and what is still worth asking your operator for.',
    'region': 'IN',
    'checked_line': 'Last checked {checked} against TRAI\'s pages and each operator\'s own website. Written for India.',
    'share': 'Can Jio, Airtel, Vi or BSNL stop an OTP flood? What DND and 1909 really cover:',
    'body': '''
<h2>First, the three things that keep you safe</h2>
<ul>
<li><strong>Never share a code</strong> with anyone, including a caller who says they are from your operator.</li>
<li><strong>Check your bank and UPI apps directly</strong>, not through a link in any message.</li>
<li><strong>If money has moved</strong>, call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>The full list, in order, is on <a href="/otp-flood-what-to-do/">what to do right now</a>.</p>

<h2>What your operator's part is</h2>
<p>Your operator does not write the codes and does not decide to send them. In a flood, a tool has put your number into the login forms of many companies, and each company's system has asked for one code to be sent to you. The operator carries it. <a href="/what-is-sms-bombing/">What SMS bombing is</a> explains the tools.</p>
<p>Under TRAI's rules, a company that sends such messages registers with an operator, and the operator has to see that they go out "only using registered headers". The header is the sender name you see. The same rules have the name end in a letter for the kind of message: -P for promotional, -S for service, -T for transactional, -G for government. A login code is the -S or -T kind, and that matters for DND.</p>

<h2>Does DND or 1909 stop OTP messages?</h2>
<p>No. DND is a register of your preferences about commercial calls and messages. You set it by calling or texting 1909, on your operator's app or website, or in TRAI's DND app. It is for promotions. TRAI's DND page says what is left alone: "OTPs, transactional alerts via calls and SMS from your bank, delivery updates, calls and SMS from your saved contacts etc. will not be blocked."</p>
<p>That is deliberate. Explaining its February 2025 rules, TRAI wrote that letting people block these messages "may result in loss of critical and important information for the recipient". Its September 2026 amendment lists OTPs for app login, password reset and two-factor authentication as service messages, and says the setting that blocks all promotions "shall not block transaction and service type of Commercial Communications and Government Communications".</p>
<p>Jio says the same on its own DND settings page: "Irrespective of preferences settings you will continue to receive transactional calls/SMSs and communication from government."</p>
<p>1909 also takes complaints about unsolicited commercial communication. The rules' definition of that "does not include" "any transactional message or transactional voice call" or "any service message or service voice call". We have not found a TRAI or operator page that says a complaint about login codes will be acted on.</p>

<h2>What each operator's spam protection says it does</h2>
<p>Where the operators' own pages describe protection, it is a warning label or a block on dangerous links. None of the pages we read says it holds back codes sent by registered companies.</p>
<h3>Airtel</h3>
<p>Airtel says its network "displays suspected spam calls/SMS received by Airtel customers in real time on their phone as ‘Airtel Warning: SPAM’", on VoLTE smartphones, and blocks a link it judges malicious when you tap it. For anything it has not labelled, its page says "you can block the number directly from your handset". In February 2026 it announced a Fraud Alert that warns you when a bank OTP arrives during a call it considers risky.</p>
<h3>Jio</h3>
<p>We have not found a page on jio.com that describes a network spam warning for messages. Its scam-safety page has one line on codes: "Guard Your OTPs: Never share OTPs, even if urgent."</p>
<h3>Vi</h3>
<p>Vi's page says its filter "detects and flags suspicious SMSs as 'Suspected SPAM'", and that this works on every type of handset. It is plain about the limit: "Messages or calls are only blocked when confirmed as fraudulent; otherwise, they are flagged for user awareness."</p>
<h3>BSNL</h3>
<p>We have not found a page on BSNL's website that describes a spam warning for messages. The site gives 1503 for calls from a BSNL mobile and an email address for complaints about unsolicited commercial communication. The FAQ on BSNL's portal for registered senders says a valid complaint "shall not include" "Any transactional message or transactional voice call".</p>

<h2>What a customer-care call can and cannot do</h2>
<p>It can register or change your DND preference: TRAI's rules let you give it to a customer-care executive. It can take a complaint about promotional spam.</p>
<p>It cannot, as far as we can find, switch login codes off. We have not found a published way, on any of the four operators' websites, to have service or transactional messages held back, even for an hour. If the person on the line offers to activate DND, you now know what that covers.</p>
<p>Be careful with calls that come the other way. Jio's scam page warns of "scammers increasingly impersonating service providers". If someone rings during a flood, says they are from your operator and asks for a code, hang up.</p>

<h2>What is still worth doing with your operator</h2>
<ul>
<li><strong>If your SIM suddenly loses service</strong> during or after a flood, call your operator from another phone, and call your bank. Vi's advice for a phone that suddenly shows "No service" is to "contact your operator immediately and block the SIM". <a href="/otp-flood-or-fraud/">Is an OTP flood a sign of fraud?</a> explains why.</li>
<li><strong>If a caller asked for a code, or a message in the flood carries a link</strong>, report that call or message. Airtel's and Vi's spam pages both link to the same place for reporting fraud: the telecom department's Chakshu page. <a href="/report-sms-bombing-india/">How to report it in India</a> has the steps and what to expect.</li>
<li><strong>Set DND to block promotions</strong> if you have not. It is for the advertising on ordinary days, and will not touch the flood.</li>
</ul>

<h2>For the noise</h2>
<p>We have not found anything on your side of the network that stops the sending, so what is left is making the phone bearable until it passes. <a href="/silence-otp-flood-android/">How to silence an OTP flood on Android</a> covers the phone's own settings.</p>
<p><a href="/">Anti SMS Bomb</a> is our Android app for this, so read this as a description, not a review. It cannot stop the messages being sent or delivered either. It notices a flood (at its Balanced setting, 5 OTPs from 4 different senders within 2 minutes), switches notification sound off while the codes keep arriving, and clears their alerts. The first few codes still ring, calls and alarms still ring, and every message stays in your inbox. It is free, open source and has no internet permission. <a href="[[PLAY:jio-airtel-vi-otp-flood]]">Get it on Google Play</a>, or <a href="[[REPO]]">read the source on GitHub</a>.</p>
''',
    'faq': [
        ('Can Airtel block OTP messages if I complain?',
         "We have not found any Airtel page that offers to hold back login codes. Airtel's spam protection puts a warning label on suspected spam calls and SMS, and blocks links it judges malicious. The codes in a flood come from many different registered companies, one each."),
        ('How do I stop SMS bombing on Jio?',
         "We have not found anything a Jio customer can do to stop the sending, or any Jio page that offers to hold back login codes. Jio's DND settings page says transactional messages keep arriving whatever you choose. Do not share any code, check your bank and UPI apps directly, and silence the message alerts until it passes."),
        ('Does DND stop OTP messages?',
         "No. DND is for promotional calls and messages. TRAI's DND page says OTPs will not be blocked."),
        ('Will sending an SMS to 1909 stop OTPs?',
         "No. 1909 is the number for setting your DND preference and for complaints about unsolicited commercial communication. TRAI's definition of that term does not include transactional or service messages, and login codes are one or the other."),
        ('Does Vi block OTP spam?',
         'Vi Protect flags suspicious messages as Suspected SPAM, and Vi says messages are blocked only when confirmed as fraudulent. We have not found any Vi page that offers to hold back genuine login codes.'),
        ('What can BSNL do about an OTP flood?',
         "We have not found a BSNL page that offers anything for login codes. BSNL's site gives 1503 for calls from a BSNL mobile and an email address for complaints about unsolicited commercial communication. The FAQ on its portal for registered senders says a valid complaint does not include transactional messages."),
    ],
    'sources': [
        ('TRAI: Do Not Disturb (DND), on its Network Anubhav site',
         'https://anubhav.trai.gov.in/citizen/dnd/login',
         'Read on 25 December 2026. The list of what DND does not block, which begins with OTPs, is under "Know more about DND" on this page.'),
        ('TRAI: Telecom Commercial Communications Customer Preference (Second Amendment) Regulations, 2025',
         'https://trai.gov.in/sites/default/files/2025-02/Regulation_12022025.pdf',
         'Dated 12 February 2025. Registered headers (regulation 3), the letter that ends a sender name (Schedule I), the definition of unsolicited commercial communication, DND through 1909 and through customer care (Schedule II) and the quotation about losing critical information (explanatory memorandum, paragraph 13) are from it.'),
        ('TRAI: Telecom Commercial Communications Customer Preference (Third Amendment) Regulations, 2026',
         'https://www.trai.gov.in/sites/default/files/2026-09/Regulation_18092026.pdf',
         'Dated 18 September 2026. It lists OTPs for authentication under service messages, and the quotation about what BLOCK PROMO leaves alone is Note-3 of its Schedule II.'),
        ('Jio: DND settings page',
         'https://myjio-trueconnect.jio.com/preference',
         'Read on 25 December 2026. The note about transactional calls and SMS appears above the settings once the page has loaded.'),
        ('Jio: "Tackle cyber scams like a pro"',
         'https://www.jio.com/help/helpful-tips/mobile/tackle-cyber-scams-like-a-pro/',
         'Read on 25 December 2026. The line about guarding OTPs and the warning about scammers impersonating service providers are from it.'),
        ('Airtel: Spam Fighting Network',
         'https://www.airtel.in/spam-fighting-network/',
         'Read on 25 December 2026. The spam warning label, the blocking of malicious links, the advice to block from the handset and the link to the government reporting page are from it.'),
        ('Airtel: "Airtel launches new AI-powered protection from ‘frauds caused by OTP leakages’"',
         'https://www.airtel.in/press-release/02-2026/airtel-launches-new-ai-powered-protection-from-frauds-caused-by-otp-leakages/',
         'Press release dated 11 February 2026. It describes the Fraud Alert.'),
        ('Vi: Vi Protect',
         'https://www.myvi.in/spam-protection',
         'Read on 25 December 2026. The Suspected SPAM flag, the answers about handsets and about what is blocked, and the link to the government reporting page are from it.'),
        ('Vi: "How to Get Protected from SIM Cloning"',
         'https://www.myvi.in/blog/how-to-get-protected-from-sim-cloning',
         'Published 11 March 2026. The advice to contact your operator and block the SIM is from it.'),
        ('BSNL: Contact BSNL Support',
         'https://bsnl.co.in/contact-support',
         'Read on 25 December 2026. The mobile helpline number and the email address for UCC complaints are from it.'),
        ('BSNL: DLT portal, frequently asked questions',
         'https://www.ucc-bsnl.co.in/faq/',
         'Read on 25 December 2026. This is the portal where companies register as senders with BSNL. The wording about a valid complaint is from its section on complaint registration.'),
        ('Sanchar Saathi: Chakshu, Report Suspected Fraud Communication',
         'https://sancharsaathi.gov.in/sfc/',
         'Page last updated 16 December 2026. This is the page that the Airtel and Vi spam pages link to for reporting.'),
    ],
    'checked': '25 December 2026',
}
