"""SMS bomber protection: an honest look at each thing people try. Every outside claim is in the
sources list and quoted word for word in sms-bomber-protection.sources.md."""

PAGE = {
    'path': 'sms-bomber-protection/',
    'title': 'SMS bomber protection: what works and what does not',
    'description': 'How to stop an SMS bomber: an honest look at blocking, DND, protect-my-number sites, reporting and apps during an OTP bombing. What helps, what does not.',
    'h1': 'SMS bomber protection: what works and what does not',
    'lede': 'We have not found anything a person on the receiving end can do to stop an SMS bomber sending. The messages come from real companies, one each. What you can do is stay safe while it happens, make the phone bearable, and stop your important accounts depending on SMS.',
    'kind': 'guide',
    'nav': 'What works against an SMS bomber',
    'summary': 'Blocking, DND, protect-my-number sites, reporting, a new number, authenticator apps and flood-quieting apps, with an honest verdict on each.',
    'region': 'IN',
    'body': '''
<h2>First, the three things that keep you safe</h2>
<ul>
<li><strong>Never share a code</strong> with anyone who calls or messages, whatever reason they give.</li>
<li><strong>Check your bank and UPI apps directly</strong>, not through any link in a message.</li>
<li><strong>If money has moved</strong>, call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>Everything below is about the nuisance. These three are about your money. The full list, in order, is on <a href="/otp-flood-what-to-do/">what to do right now</a>.</p>

<h2>Blocking the senders</h2>
<p><strong>Verdict: does not work.</strong> There is no single sender. An SMS bomber asks a long list of real companies to text you a code, once each. In February 2026, Cyble's researchers counted "~843 vulnerable, cataloged API endpoints from legitimate organizations" in the tools they examined. Block one and the next arrives from somebody else. <a href="/what-is-sms-bombing/">How the tools work</a> explains why.</p>

<h2>DND and the do-not-disturb register</h2>
<p><strong>Verdict: does not stop OTPs.</strong> Registering for DND with your operator or through TRAI is about promotional messages. Login codes are a different category, and the regulator does not let anyone opt out of them. TRAI's explanation, in its February 2025 rules: "As transactional and service communication with inferred consent as well as government communication are in the interest of the customers, it is not desirable to allow the customers to block or opt-out from such communication." An amendment in September 2026 lists OTPs for app login, password reset and two-factor authentication as service messages that are not promotional and do not need your explicit consent.</p>
<p>That rule exists to protect you: it is why your own bank's code reaches you. It is also why DND cannot help in a flood.</p>

<h2>Silent mode or Do Not Disturb on the phone</h2>
<p><strong>Verdict: works for the noise, at a cost.</strong> The phone goes quiet, and so does everything else: the call from your family, the alert from your bank. You also have to remember to switch it back. Do not go further and turn the phone off. One Indian cyber-safety writer warns: "Do not switch your phone off or put it in Airplane Mode. Criminals often benefit when victims become unreachable."</p>

<h2>"Protect my number" forms on SMS bomber sites</h2>
<p><strong>Verdict: a poor trade for most people.</strong> Some websites that offer bombing tools also offer to "protect" a number if you type it in. Each list covers only that site's own tool, and joining means handing the site your number. India's telecom department gives one line of advice on this: "Don't share your number on unknown websites."</p>
<p>There is a reason. Cyble found that web-based bombing services run a data-collection model in which "users’ phone numbers are systematically harvested for secondary exploitation". A protection form on the same kind of site is one more box asking for your number.</p>
<p>If you know which site is being used on you and decide to join its list anyway, <a href="/sms-bomber-protect-list/">the protect lists page</a> has the ten forms we found, what each asks for, and five rules for doing it carefully.</p>

<h2>Reporting it</h2>
<p><strong>Verdict: worth doing, will not stop this flood.</strong> In India you can report suspected fraud messages and calls on Chakshu, on the Sanchar Saathi portal. The department is open about what happens next: "Rather than acting on individual report, DoT uses the crowd sourced data to carry out analysis and to zero down on misuse of telecom resources." Report it so that it is counted. <a href="/report-sms-bombing-india/">How to report it in India</a> has both routes.</p>

<h2>Changing your number</h2>
<p><strong>Verdict: last resort.</strong> A new number helps only until the person who is doing this learns it, and it costs you every account tied to the old one. Consider it only when floods keep coming back for weeks.</p>

<h2>Moving important logins off SMS</h2>
<p><strong>Verdict: the most useful thing you can do on a quiet day.</strong> A flood buries real codes. Cyble lists this among the effects on people: "Legitimate messages are buried under spam, potentially leading to missed important notifications." Where your bank, email or payment app offers an authenticator app or a passkey, switch to it. Then signing in does not depend on finding one text among hundreds.</p>

<h2>An app that quiets the flood</h2>
<p><strong>Verdict: helps with the noise, and only the noise.</strong> No app can stop the messages being sent or delivered, and you should distrust any that claims to. <a href="/">Anti SMS Bomb</a> is ours, so read this as a description, not a review.</p>
<ul>
<li>It notices a flood: at its Balanced setting, 5 OTPs from 4 different senders within 2 minutes. That means the first few codes still ring.</li>
<li>It switches notification sound and vibration off while flood OTPs keep arriving, and clears their alerts from the shade. Calls and alarms still ring.</li>
<li>Sound comes back by itself 45 seconds after the last flood OTP. The flood is treated as over after 5 minutes without one.</li>
<li>Every message stays in your inbox. It never deletes or blocks anything.</li>
<li>It is free and open source, about 460 KB, for Android 8 and later, and it has no internet permission.</li>
<li>It does not handle calls. For those, see <a href="/call-bombing/">what to do about the calls</a>.</li>
</ul>
<p><a href="[[PLAY:sms-bomber-protection]]">Get it on Google Play</a>, or <a href="[[REPO]]">read the source on GitHub</a>.</p>
''',
    'faq': [
        ('How do I stop an SMS bomber?',
         'You cannot stop the sending from your side, because every message comes from a different real company. Do not share any code, check your bank and UPI apps directly, silence the notifications until it passes, and report it.'),
        ('Does DND stop OTP bombing?',
         'No. DND registration covers promotional messages. Login codes are treated as transactional or service messages, and TRAI does not allow them to be blocked through DND.'),
        ('Is there an anti SMS bomber app that blocks the messages?',
         'No app can stop the messages being sent or delivered. Anti SMS Bomb is an Android app that switches notification sound off and clears the OTP alerts while a flood lasts. The first few codes still ring and every message stays in your inbox.'),
        ('Do the protection lists on SMS bomber websites work?',
         'At best against the one tool on the website that keeps the list, and joining means giving that website your number. The telecom department advises against sharing your number on unknown websites, and researchers have found that bombing websites harvest the numbers entered into them. If you decide to join one anyway, the protect lists page on this site shows how to do it carefully.'),
        ('Should I change my number after being SMS bombed?',
         'Only as a last resort. It helps until the person doing it learns the new number, and you have to update every account linked to the old one.'),
    ],
    'sources': [
        ('Cyble: SMS and OTP bombing campaigns found evolving across multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The count of endpoints, the harvesting of phone numbers by web-based bombing services and the buried-messages quotation are from this report.'),
        ('TRAI: Telecom Commercial Communications Customer Preference (Second Amendment) Regulations, 2025',
         'https://trai.gov.in/sites/default/files/2025-02/Regulation_12022025.pdf',
         'Dated 12 February 2025. The quotation about not allowing customers to block transactional and service communication is from its explanatory memorandum, paragraph 13.'),
        ('TRAI: Telecom Commercial Communications Customer Preference (Third Amendment) Regulations, 2026',
         'https://www.trai.gov.in/sites/default/files/2026-09/Regulation_18092026.pdf',
         'Dated 18 September 2026. It lists OTPs for authentication, such as app login, password reset and two-factor authentication, under service messages.'),
        ('Department of Telecommunications, India: "Beware of SMS Bombarding"',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'Advisory dated 19 March 2026. The advice not to share your number on unknown websites is from it.'),
        ('Sanchar Saathi: Chakshu, Report Suspected Fraud Communication',
         'https://sancharsaathi.gov.in/sfc/',
         'Page last updated 16 December 2026. The quotation about individual reports is from this page.'),
        ('CyberMithra: "OTP Bombing: The New Cyber Fraud"',
         'https://cybermithra.in/2026/07/26/otp-bombing/',
         'Published 26 July 2026. The advice not to switch the phone off or use Airplane Mode is from this article.'),
    ],
    'checked': '25 December 2026',
}
