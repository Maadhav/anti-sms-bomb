"""The "protect my number" forms kept by websites that offer SMS bombing tools: what such a list is,
what it costs, how to join one carefully, and the ten forms we read. The app's Protect lists screen
opens this page. Every quotation is in sms-bomber-protect-list.sources.md, checked against each
page as fetched. Nothing was submitted to any form and no bombing tool was run."""

# Outside links on this page go to websites that also offer bombing tools. They are opened without
# passing on where the visitor came from, and search engines are told not to count them as a vote.
OUT = 'rel="nofollow noopener noreferrer" target="_blank"'


def form(site, url, asks, check, words, care=''):
    """One protect form: who runs it, what it asks for, what it says about itself, and the way in."""
    return f'''
<h3>{site}</h3>
<p><strong>Asks for:</strong> {asks} <strong>Human check:</strong> {check}</p>
<p>{words}</p>{('<p>' + care + '</p>') if care else ''}
<p><a href="{url}" {OUT} data-protect="{site}">Open the protect form on {site}</a></p>'''


FORMS = ''.join([
    form('mytoolstown.com', 'https://mytoolstown.com/smsbomber/protect',
         'country code and mobile number.', 'reCAPTCHA.',
         'In its words: "This protection list will NEVER be cleared and provides permanent protection on our platform." It adds: "You may still receive SMS from other sites &amp; apps."'),
    form('greatonlinetools.com', 'https://greatonlinetools.com/smsbomber/protect',
         'country code and mobile number.', 'Cloudflare Turnstile.',
         'In its words: "After protecting your number, you can still receive messages from other sites."'),
    form('khojotech.in', 'https://khojotech.in/smsbomber/protect-number',
         'country code and mobile number.', 'none that we saw in the page.',
         'In its words: "This protection only applies to our platform." And: "This protection is irreversible and cannot be removed later for your safety."'),
    form('smsbomber.com', 'https://smsbomber.com/index.php/protect-your-number',
         'country and mobile number.', 'none that we saw in the page.',
         'In its words: "Once protected, it cannot be used for new SMS sessions on this platform."'),
    form('callbomber.in', 'https://callbomber.in/number-protector.php',
         'a 10-digit mobile number and a tick agreeing to its terms.', 'Cloudflare Turnstile.',
         'In its words: "Numbers in our protection list will be blocked from bombing."'),
    form('getsmshelper.com', 'https://getsmshelper.com/sms-bomber-protection/',
         'country and mobile number.', 'none that we saw in the page.',
         'In its words, in Hindi: "Apna number list mein add karein taaki koi bhi hamara tool use karke aapko spam SMS na bhej sakay." That is: add your number to the list so that nobody can use our tool to send you spam SMS.'),
    form('smsbomberz.com', 'https://smsbomberz.com/sms-bomber-protection/',
         'a 10-digit Indian mobile number and a tick agreeing to its terms.', 'none that we saw in the page.',
         'It describes a second step: "Complete verification to confirm you own the number and want to enable protection."',
         'We did not go far enough to see what that verification is. If it asks you for a code, stop there.'),
    form('mybombitup.com', 'https://mybombitup.com/protect-me/',
         'your name and your number with the country code, in a Google Form set into the page. Both are required.', 'none that we saw in the page.',
         'In its words: "With the help of our Protection list, you can keep yourself safe from any BombitUP attacks without turning your notifications off or putting your phone on silent."',
         'It asks for a name, which a list of numbers does not need. It also suggests checking that you are on the list by running its tool on your own number. Do not: see rule 5.'),
    form('smsbomber.pro.in', 'https://smsbomber.pro.in/shield-number/',
         'a 10-digit Indian mobile number and your full name. Both are required.', 'none that we saw in the page.',
         'In its words: "This feature gives users a simple way to add their number to a protection list and keep it outside supported website activities."',
         'It asks for a name, which a list of numbers does not need.'),
    form('callbomberz.in', 'https://www.callbomberz.in/protect',
         'a 10-digit Indian mobile number and your full name. Both are required.', 'Cloudflare Turnstile.',
         'In its words: "This protection cannot be removed later."',
         'It asks for a name, which a list of numbers does not need.'),
])


def source(site, url, what):
    return f'<a href="{url}" {OUT}>{site}: its protect form</a>. {what}'


PAGE = {
    'path': 'sms-bomber-protect-list/',
    'title': 'SMS bomber protect lists: what they do and how to join',
    'description': 'Ten SMS bomber sites keep a "protect my number" list. What each list covers, what it asks for, which ones cannot be undone, and the careful way to join.',
    'h1': 'SMS bomber protect lists, all in one place',
    'lede': 'Some websites that offer SMS bombing tools also keep a list of numbers their own tool will not send to. Joining is free and takes a minute. It is also a trade: each list covers one site, and you pay for it with your number. Below are the ten forms we found, what each one asks for and says about itself, and how to use them without giving away more than you have to.',
    'kind': 'help',
    'nav': 'Protect lists',
    'summary': 'The "protect my number" forms on ten SMS bomber sites: what each list covers, what it asks for, which cannot be undone, and how to join carefully.',
    'checked': '27 December 2026',
    'checked_line': 'Each form was read on {checked}. We did not submit a number to any of them and did not run any bombing tool, so we cannot tell you whether a list is honoured.',
    'share': 'Every SMS bomber "protect my number" list in one place, with what each one asks for and covers:',
    'medium': 'protect-list',
    'faq': [
        ('Do SMS bomber protect lists work?',
         'At best, against the tool on the website that keeps the list, and only if that website keeps its word. The sites say so themselves: one writes that its protection "only applies to our platform". We did not test any list, because that would mean running a bombing tool.'),
        ('Is it safe to add my number to a protection list?',
         'It means giving your number to a website that offers a bombing tool. India\'s telecom department advises: "Don\'t share your number on unknown websites". If you decide to do it, type the number and nothing else: no name, no code, no payment, and no app.'),
        ('Can I remove my number from a protect list later?',
         'On several, no. One says: "This protection cannot be removed later." Another says its list "will NEVER be cleared". Treat joining as permanent.'),
        ('Is there one list that covers every SMS bomber?',
         'No. Each of the ten forms on this page covers one website. Bombing is also done with scripts and apps that check no list at all.'),
    ],
    'body': f'''
<h2>First, the three things that keep you safe</h2>
<ul>
<li><strong>Never share a code</strong> with anyone, and never type one into a website you did not mean to sign in to.</li>
<li><strong>Check your bank and UPI apps directly</strong>, not through a link in any message.</li>
<li><strong>If money has moved</strong>, in India call 1930 or file at cybercrime.gov.in straight away, and call your bank.</li>
</ul>
<p>A protect list has nothing to do with any of this. The full list of what to do, in order, is on <a href="/otp-flood-what-to-do/">what to do right now</a>.</p>

<h2>What a protect list is</h2>
<p>A website that offers an SMS bombing tool can keep a list of numbers it will refuse. If your number is on the list, that website's tool is not supposed to start on you. That is all a protect list is: one site's promise about its own tool.</p>
<p>The sites say this themselves. One writes: "This protection only applies to our platform." Another: "After protecting your number, you can still receive messages from other sites." A third: "You may still receive SMS from other sites &amp; apps."</p>
<p>So ten lists means ten forms, and even all ten leave out every tool that keeps no list. The same site that told us its protection covers only its own platform goes on: "It won't stop calls or messages from third-party tools."</p>

<h2>What joining costs you</h2>
<ul>
<li><strong>Your number goes to a website that offers bombing.</strong> India's telecom department has one line on this in its advisory on SMS bombing: "Don't share your number on unknown websites". The security firm Cyble, writing about web-based bombing services, found that "users’ phone numbers are systematically harvested for secondary exploitation".</li>
<li><strong>Often it cannot be undone.</strong> In the sites' own words: "This protection cannot be removed later." "This protection is irreversible and cannot be removed later for your safety." "This protection list will NEVER be cleared and provides permanent protection on our platform."</li>
<li><strong>Nobody can tell you it works.</strong> The only way to test a list is to run a bombing tool, and we will not do that. What you get is the site's word.</li>
</ul>
<p>Our own view has not changed: for most people this is a poor trade, and <a href="/sms-bomber-protection/">what works against an SMS bomber</a> sets out the other options. But people ask for these lists every day, and if you know which site is being used on you, its list may be the one thing that reaches the tool itself. If you are going to join, do it carefully.</p>

<h2>If you decide to join: five rules</h2>
<ol class="steps">
<li><h3>Type your number and nothing else</h3>
<p>Three of the ten forms also ask for your name. A list of numbers does not need one. We would skip those three.</p></li>
<li><h3>Never enter a code</h3>
<p>If a form sends you a code, or asks you for one, close the page.</p></li>
<li><h3>Never pay</h3>
<p>None of the forms on this page asked for money when we read them. If one does, leave.</p></li>
<li><h3>Install nothing</h3>
<p>Several of these sites offer an app to download. You do not need it to be on a list.</p></li>
<li><h3>Do not test it, on yourself or anyone else</h3>
<p>One site suggests checking its list by running its tool on your own number. Every message such a tool causes is a real code from a real company, and sending them to another person is harassment. Fill in the form and leave.</p></li>
</ol>

<h2>The ten forms</h2>
<p>These links open the protect form itself, in a new tab. Every one of these websites also offers a bombing tool, so go to the form, do what you came to do, and close the tab. The forms that ask only for a number come first.</p>
{FORMS}

<h2>What no list covers</h2>
<p>Floods that come from any other tool, and the noise while one is going on. For the noise, <a href="/silence-otp-flood-android/">your phone's own settings</a> can mute your SMS app until it passes.</p>
<p>Anti SMS Bomb does that part by itself on Android: it notices the flood, switches notification sound off while it lasts, clears the flood's alerts from the shade and switches sound back on afterwards. It cannot stop the messages being sent, it never deletes one, and it has no internet permission, so your number never leaves your phone through it. It is free and open source: <a href="[[PLAY:protect-list]]">get it on Google Play</a>.</p>
''',
    'sources': [
        ('Department of Telecommunications: advisory on SMS bombing',
         'https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf',
         'One of its lines of advice: "Don\'t share your number on unknown websites".'),
        ('Cyble: SMS and OTP bombing campaign targeting multiple regions',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'On web-based bombing services: "users’ phone numbers are systematically harvested for secondary exploitation".'),
        source('mytoolstown.com', 'https://mytoolstown.com/smsbomber/protect', 'Country code and number, reCAPTCHA; "This protection list will NEVER be cleared".'),
        source('greatonlinetools.com', 'https://greatonlinetools.com/smsbomber/protect', 'Number, Cloudflare Turnstile; "you can still receive messages from other sites".'),
        source('khojotech.in', 'https://khojotech.in/smsbomber/protect-number', 'Country code and number; "This protection only applies to our platform."'),
        source('smsbomber.com', 'https://smsbomber.com/index.php/protect-your-number', 'Country and number; "it cannot be used for new SMS sessions on this platform".'),
        source('callbomber.in', 'https://callbomber.in/number-protector.php', 'Number and a tick for its terms, Cloudflare Turnstile.'),
        source('getsmshelper.com', 'https://getsmshelper.com/sms-bomber-protection/', 'Country and number; its form speaks of "hamara tool", our tool.'),
        source('smsbomberz.com', 'https://smsbomberz.com/sms-bomber-protection/', 'Indian number and a tick for its terms; describes a verification step.'),
        source('mybombitup.com', 'https://mybombitup.com/protect-me/', 'A Google Form asking for a name and a number; suggests testing with its own tool.'),
        source('smsbomber.pro.in', 'https://smsbomber.pro.in/shield-number/', 'Indian number and full name.'),
        source('callbomberz.in', 'https://www.callbomberz.in/protect', 'Indian number and full name, Cloudflare Turnstile; "This protection cannot be removed later."'),
    ],
}
