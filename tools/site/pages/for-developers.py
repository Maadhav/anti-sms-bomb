"""For teams that run a send-OTP endpoint. Every figure and quotation was re-read on the two
reports as published on 25 December 2026; see for-developers.sources.md. The checklist under
"What I would do" is general engineering practice, not a finding of either report."""

PAGE = {
    'path': 'for-developers/',
    'title': "Your OTP endpoint is in somebody's bombing tool",
    'description': 'SMS bombing tools send nothing themselves: they call other companies\' send-OTP endpoints. What two security reports found, and how to get off the list.',
    'h1': "Your OTP endpoint is in somebody's bombing tool",
    'lede': 'An "SMS bomber" is a short script and a long list. The list is other companies\' send-OTP endpoints. '
            'If yours has no limit per phone number, it may already be on one.',
    'kind': 'developers',
    'nav': 'For developers',
    'summary': 'What research says about the endpoints bombing tools abuse, and what a team that runs a send-OTP endpoint can do about it.',
    'body': '''
<p>The script takes a phone number. The list is sign-up forms, login pages and "resend code" buttons that belong to real services. The script calls each one with the victim's number, and a long line of genuine companies each text that person a login code.</p>
<p>I was SMS bombed myself, found no fix, and built a small open-source Android app for the phone on the receiving end. The uncomfortable part of the story is who does the sending. The attacker sends nothing. Your service does.</p>

<h2>How big the lists are</h2>
<p>In a report published on 11 February 2026, Cyble's research team wrote that it "analyzed around 20 of the most active and recently maintained repositories" and found "~843 vulnerable, cataloged API endpoints from legitimate organizations". By region, "Iran-focused endpoints dominate the observed sample at 61.68% (~520 endpoints), followed by India at 16.96% (~143 endpoints)." The abuse ran across "the telecommunications, financial services, e-commerce, ride-hailing, and government sectors".</p>
<p>CloudSEK described the same pattern on 28 August 2023, after finding repositories "with mentions of Indian companies and their APIs". Its chart counted 44 exposed APIs for India. CloudSEK says the counts were collated from the source code of the tools, "some of which are archived now", and that its researchers "refrained from testing these APIs for their current vulnerability status". So read 44 as what the tools listed, not as what was still open.</p>
<p>Both reports give the same reason an endpoint ends up on a list. CloudSEK: "These APIs allow anyone to send unlimited OTP SMSes to any number without any rate limiting or CAPTCHA protection". Cyble: "Each endpoint lacks adequate rate limiting or CAPTCHA protection, enabling automated exploitation."</p>

<h2>Why it is your problem</h2>
<ul>
  <li><strong>You pay for it.</strong> CloudSEK notes that the tools are free to use "because the major chunk of cost is taken up by the sms sending APIs which are owned by the brands", and that "One such OTP sms could cost up to 20 paisa for a brand." Cyble's estimate of the cost per OTP SMS is "$0.05 to $0.20 per message".</li>
  <li><strong>Your name is on it.</strong> The person being flooded sees your brand in the middle of an attack on them. CloudSEK lists the result plainly: "Potential clients could develop a negative sentiment against the company."</li>
  <li><strong>Your real users wait.</strong> Among the operational effects Cyble lists: "Legitimate users are unable to receive verification codes".</li>
  <li><strong>It can be cover for something worse.</strong> CloudSEK points out that "This attack could also be used as a veil to hide illegitimate login attempts", and that someone clearing a wall of notifications by hand can tap an approval prompt by accident.</li>
</ul>

<h2>What the reports recommend</h2>
<p>Cyble puts rate limiting first for anyone who owns such an API, on the grounds that "67% of targeted endpoints lack basic rate controls". Its suggested limits are: "Per-IP Limiting: Maximum 5 OTP requests per hour. Per-Phone Limiting: Maximum 3 OTP requests per 15 minutes. Per-Session Limiting: Maximum 10 total verification attempts". By its analysis that "Would have blocked 81% of observed attack patterns".</p>
<p>Second on Cyble's list is what it calls dynamic CAPTCHA, because "33% of tools exploit hardcoded reCAPTCHA tokens". Further down it lists request pattern analysis and phone number validation.</p>
<p>CloudSEK's list for brands covers the same ground: rate limiting and throttling, CAPTCHA and human verification, abuse detection and blocking, and monitoring and analytics. It adds one cheap check: "Monitor github repositories for mentions of your API in source code of such tools."</p>

<h2>What I would do</h2>
<p>This part is general engineering practice and my own advice. It is not a finding of either report.</p>
<ol>
  <li><strong>Limit per destination number, not only per IP address.</strong> The tools change addresses: Cyble's write-up of how they are set up includes "Proxy Support: Rotation of IP addresses to evade rate limiting". The number being attacked does not change.</li>
  <li><strong>Add a cool-down that grows.</strong> Each resend to the same number should have to wait longer than the last.</li>
  <li><strong>Put a challenge in front of unauthenticated sends.</strong> A CAPTCHA or a proof of work on the second or third request for a number costs a real user seconds and a script far more.</li>
  <li><strong>Watch for bursts across numbers.</strong> One address asking for codes for many numbers, or many addresses asking for one, is not a person signing up. Alert on it, and on your SMS bill.</li>
  <li><strong>Stop sending to numbers that never finish.</strong> A number that has been sent several codes and has never completed sign-up is telling you something.</li>
  <li><strong>Search public code for your own endpoint.</strong> If your send-OTP path turns up in someone else's repository, you have your answer.</li>
</ol>
<p>A check you can run today, against your own endpoint and your own number only: ask for a code for the same number ten times in a minute, from a fresh connection. If ten messages arrive, the endpoint has no limit per number.</p>

<h2>The other end</h2>
<p>For the person being flooded there is no fix, only patience. The messages are genuine, so blocking does nothing. That is what Anti SMS Bomb is for: it notices the flood, switches notification sound off while it lasts and clears the alerts. It cannot stop the messages being sent. It is free, open source and has no internet permission.</p>
<p>How it tells a flood from a busy morning is written up in <a href="/how-it-works/">how it decides what is a flood</a>, and the advice for someone in the middle of one is in <a href="/otp-flood-what-to-do/">what to do right now</a>. The code is on <a href="[[REPO]]">GitHub</a> and the app is on <a href="[[PLAY:for-developers]]">Google Play</a>.</p>
''',
    'faq': [],
    'sources': [
        ('Cyble Research and Intelligence Labs: report on SMS and OTP bombing campaigns',
         'https://cyble.com/blog/sms-otp-bombing-campaign-targeting-multiple-regions/',
         'Published 11 February 2026. The repository and endpoint counts, the regional split, the sectors, the cost per message and the recommended limits are quoted from it.'),
        ('CloudSEK: "Rogue Scripts Are Exploiting OTP Verification APIs To Send Heaps of OTP SMSes, Hold The Potential Of Triggering Service Disruptions"',
         'https://www.cloudsek.com/threatintelligence/rogue-scripts-are-exploiting-otp-verification-apis-to-send-heaps-of-otp-smses-hold-the-potential-of-triggering-service-disruptions',
         'Published 28 August 2023, updated 6 November 2023. The count of 44 APIs for India, the note that they were not re-tested, the cost per message and the mitigation list are quoted from it.'),
        ('Anti SMS Bomb: source code',
         '[[REPO]]',
         'What the app does and does not do.'),
    ],
    'checked': '25 December 2026',
}
