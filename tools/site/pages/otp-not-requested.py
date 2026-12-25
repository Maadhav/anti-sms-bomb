"""Getting OTPs you did not request: what one, a few and dozens each mean, and what to check. Every
outside claim is in the sources list and quoted word for word in otp-not-requested.sources.md."""

PAGE = {
    'path': 'otp-not-requested/',
    'title': 'Getting OTP messages without requesting them? What it means',
    'description': 'Why you are getting OTPs you did not request: one stray code, a few from one company, or dozens at once. Is your phone hacked? What to check, in order.',
    'h1': 'Getting OTP messages without requesting them: what it means',
    'lede': 'A login code you did not ask for usually means someone typed your mobile number into a sign-in or sign-up form, by mistake or on purpose. By itself it does not mean your phone is hacked, and a code that only you have seen is no use to anyone else. What matters is how many came, from how many companies, and whether anyone asks you for one.',
    'kind': 'guide',
    'nav': 'OTPs you did not request',
    'summary': 'What one stray code, a few from one company and dozens from many companies each mean, whether your phone is hacked, and what to check.',
    'region': 'IN',
    'body': '''
<h2>First, the three things that keep you safe</h2>
<ul>
<li><strong>Never share a code</strong> with anyone who calls or messages, whatever reason they give.</li>
<li><strong>Check your bank and UPI apps directly</strong>, never through a link in a message.</li>
<li><strong>If money has moved</strong>, call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>The Reserve Bank of India is blunt about the first: "Bank officials / financial institutions / RBI / any genuine entity never ask customers to share confidential information such as username / password / card details / CVV / OTP."</p>

<h2>One code, once</h2>
<p>Often it is a typing mistake. WhatsApp's help page says of its own codes: "This often happens if another user mistakenly typed your number when trying to enter their own number to register, and can also happen when someone attempts to take over your account."</p>
<p>Two other ordinary causes:</p>
<ul>
<li><strong>Someone at home</strong> whose account uses your number. The US government's sign-in service gives the examples "a spouse, parent, or child".</li>
<li><strong>A number that is new to you.</strong> India's telecom regulator told the Supreme Court in 2023 that a number given up or deactivated "is not allocated to the new subscriber for at least a period of 90 days". After that it can go to someone new, and the last owner's accounts may still text it.</li>
</ul>
<p>What to do: nothing. Google's advice about its own codes fits any stray one: "You can disregard and delete the text code that you received. Do not share any codes received with anyone."</p>

<h2>A few codes from the same company</h2>
<p>Someone is asking that one company again and again: the same person repeating a mistake, or someone trying to get into your account there. How that company signs people in tells you how far they have got.</p>
<ul>
<li><strong>A mobile number and a code, no password.</strong> The code shows only that someone typed your number.</li>
<li><strong>A password, then a code.</strong> Here the code is the second step, asked for after the password. So a sign-in code you did not request can mean someone got past the password. Change it, there and anywhere else you used the same one.</li>
</ul>

<h2>Dozens of codes from many companies at once</h2>
<p>This is not a typing mistake. It is SMS bombing: someone has put your number into a tool that asks a long list of companies to text you. India's Department of Telecommunications describes it: "Bots or scripts send hundreds or thousands of SMS messages rapidly. These messages may include OTPs, ads, or random text."</p>
<p><a href="/what-is-sms-bombing/">What SMS bombing is</a> explains the tools. If it is happening now, go to <a href="/otp-flood-what-to-do/">what to do right now</a>. A flood can also be cover for something else: see <a href="/otp-flood-or-fraud/">is an OTP flood a sign of fraud?</a></p>

<h2>What a code can do in someone else's hands</h2>
<p>A code is the last step of something another person started: a sign-in, a new registration on your number, a payment. On your phone, seen only by you, it does nothing. WhatsApp says of someone trying to take over an account: "Without this code, any user attempting to verify your number can’t complete the verification process".</p>
<p>Handed over, it finishes the job. So the text is not the danger. The call or chat that follows it, asking for the code, is.</p>

<h2>Is my phone hacked?</h2>
<p>Codes you did not request do not show that. Making a company text you takes your number and nothing else, and the telecom department's advisory says where numbers come from: "Attackers obtain your phone number from websites, leaks, or public sources."</p>
<p>What points to the phone itself looks different. The Reserve Bank's signs of a phone being spied on include "Unfamiliar applications are being downloaded on the phone". One real way in, it says, is an app sent to you as a link: "Once the malicious application is downloaded, the fraudster gains complete access to the customer’s device."</p>
<p>So ask one question: have I installed an app from a link someone sent, or a screen-sharing app because a caller asked? If yes, remove it and tell your bank. If no, we cannot promise from here that your phone is clean, but these messages are not a sign that it is not.</p>

<h2>What to check, in order</h2>
<ol>
<li><strong>Has anyone asked you for a code?</strong> Do not give it, whoever they say they are.</li>
<li><strong>Read the message without tapping anything.</strong> Who sent it, and what is it for: a sign-in, a new account, or a payment with an amount?</li>
<li><strong>A bank, card or payment code?</strong> Open your bank and UPI apps yourself and look at recent activity. If anything is wrong, phone the bank on the number from its own website.</li>
<li><strong>A company you have an account with?</strong> Open its app yourself, check where the account is signed in, and change the password if it has one.</li>
<li><strong>A company you have never used?</strong> Ignore the message and delete it.</li>
<li><strong>Count them.</strong> One company is the end of it. Many companies within minutes is a flood: go to <a href="/otp-flood-what-to-do/">what to do right now</a>.</li>
</ol>

<h2>When it is worth worrying</h2>
<ul>
<li>The code is for a payment you are not making.</li>
<li>A message follows saying something changed, such as a password.</li>
<li>Your phone has no network for a long time where it normally works. Ask your operator at once whether a duplicate SIM has been issued.</li>
<li>The same company keeps sending codes for days.</li>
<li>Someone contacts you about a code, in any way, for any reason.</li>
</ul>
<p>None of these proves a loss. Each is a reason to check today. The Reserve Bank suggests a habit for quiet days too: "Regularly check SMS / emails to ensure that no OTP is generated without your prior knowledge." If money has moved, call 1930: <a href="/report-sms-bombing-india/">how to report it in India</a> has the rest.</p>

<h2>If it turns into a flood</h2>
<p>One stray code needs no app. In a flood, nothing on your side can stop the messages being sent. <a href="/">Anti SMS Bomb</a> is our free, open-source Android app, and it deals with the noise only. At its Balanced setting it treats 5 OTPs from 4 different senders within 2 minutes as a flood, switches notification sound off while it lasts and clears the OTP alerts. The first few codes still ring, and every message stays in your inbox. It is not fraud protection. <a href="[[PLAY:otp-not-requested]]">Get it on Google Play</a> or <a href="[[REPO]]">read the source on GitHub</a>.</p>
<p>To mute the alerts by hand, see <a href="/silence-otp-flood-android/">how to silence OTP alerts on Android</a>, or <a href="/sms-bombing-iphone/">SMS bombing on an iPhone</a>.</p>
''',
    'faq': [
        ('Why am I getting OTP messages I did not request?',
         'Usually because someone typed your mobile number into a sign-in or sign-up form, by mistake or on purpose. One code from one company is often a typing mistake. '
         'Dozens from many companies within minutes is SMS bombing, where a tool asks a long list of companies to text you.'),
        ('Is my phone hacked if I get OTPs I did not ask for?',
         'The codes do not show that. Anyone who knows your number can make a company text you, and nothing needs to be on your phone for it. '
         'Signs that point to the phone itself are different: apps you do not recognise, or an app you installed from a link someone sent.'),
        ('Can someone use an OTP that was sent to my phone?',
         'Only if it reaches them. A code that only you have seen cannot be used by anyone else. '
         'Never read one out or forward it, whoever asks and whatever reason they give.'),
        ('Should I change my password after receiving an OTP without requesting it?',
         'If you have an account with that company and it uses a password, yes: open its app or site yourself, change the password and check where the account is signed in. '
         'If you have never used that company, ignore the message and delete it.'),
        ('Why are OTPs coming automatically from many companies at once?',
         'That is SMS bombing, also called OTP bombing. Someone has put your number into a tool that asks many companies to send you a code. '
         'Do not share any code, check your bank and UPI apps directly, and silence the alerts until it passes.'),
        ('I got an OTP for a payment I did not make. What should I do?',
         'Do not share it with anyone. Open your bank or card app yourself, look at recent activity, and phone your bank on the number given on its own website. '
         'If money has already moved, call 1930 or file at cybercrime.gov.in.'),
    ],
    'sources': [
        ('Reserve Bank of India: "BE(A)WARE", a booklet on the modus operandi of financial frauds',
         'https://rbidocs.rbi.org.in/rdocs/content/pdfs/BEAWARE07032022.pdf',
         'Released 7 March 2022. The quotations about genuine entities never asking for an OTP, unfamiliar applications, a malicious app and checking for OTPs generated without your knowledge are from it. So is the advice about a duplicate SIM, screen-sharing apps and the bank\'s own customer care number.'),
        ('WhatsApp Help Center: "Received verification code without requesting it"',
         'https://faq.whatsapp.com/479314433984258/?lang=en',
         'Undated help page, read on 25 December 2026. The quotations about a mistyped number and about what cannot be done without the code are from this page.'),
        ('Login.gov, the US government\'s sign-in service: "I’m receiving one-time codes that I didn’t request"',
         'https://login.gov/help/fraud-concerns/i-am-receiving-security-codes-that-i-did-not-request/',
         'Undated help page, read on 25 December 2026. The examples of someone at home whose account uses your phone are from this page.'),
        ('Supreme Court of India: order in Rajeswari v. Union of India, Writ Petition (Civil) No. 699/2021',
         'https://api.sci.gov.in/supremecourt/2021/13468/13468_2021_3_45_47839_Judgement_30-Oct-2023.pdf',
         'Dated 30 October 2023. It records what the Telecom Regulatory Authority of India told the court: a number that is deactivated or disconnected is not allocated to a new subscriber for at least 90 days.'),
        ('Google Account Help: "When Google might send you a text"',
         'https://support.google.com/accounts/answer/3367674',
         'Undated help page, read on 25 December 2026. The advice to disregard and delete a code you did not request is from this page.'),
        ('Google Account Help: "Turn on 2-Step Verification"',
         'https://support.google.com/accounts/answer/185839',
         'Undated help page, read on 25 December 2026. That a code can be the second step of a sign-in, after the password, is from this page.'),
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The quotations about bots sending hundreds or thousands of messages and about where attackers obtain phone numbers are from it.'),
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. That the tools work through a list of real organisations\' sign-up and login forms is from this report.'),
    ],
    'checked': '25 December 2026',
}
