"""Someone in the middle of a flood: what to do, in order. The page most visitors need first."""

PAGE = {
    'path': 'otp-flood-what-to-do/',
    'title': 'Hundreds of OTPs you did not ask for? What to do right now',
    'description': 'Your phone is being flooded with login codes from companies you never contacted. Six steps, in order: what to check, what never to do, and how to make the phone bearable.',
    'h1': 'Hundreds of OTPs you did not ask for: what to do right now',
    'lede': 'Someone has put your number into an "SMS bomber". It makes dozens or hundreds of real companies text you a login code, all at once. A code that only arrives on your phone is no use to anyone else. The risk is a flood being used as cover for something else, so do these in order, and tick each one off.',
    'kind': 'help',
    'nav': 'What to do right now',
    'summary': 'Six steps for the next ten minutes: what to check, what never to do, and how to make the phone bearable.',
    'region': 'IN',
    'checked': '25 December 2026',
    'checked_line': 'Last checked {checked}. Written for India; the first three steps apply anywhere.',
    'share': 'Getting hundreds of OTPs you did not ask for? What to do right now:',
    'medium': 'what-to-do',
    'howto': True,
    'bar': [('', '/report-sms-bombing-india/', 'Reporting it in India')],
    'finale': ('Quiet until it passes', 'Free, about 460 KB, no ads and no internet access. The app switches sound off while the codes are flooding in, clears their alerts, and switches sound back on afterwards.'),
    'body': '''
  <ol class="steps">
    <li>
      <h3>Do not share any code with anyone</h3>
      <p>Nobody genuine will phone or message you asking for an OTP "to stop the messages". If someone does, that call is the scam the flood was meant to set up.</p>
    </li>
    <li>
      <h3>Check your money, directly</h3>
      <p>Open your bank and UPI apps yourself, not through any link, and look for anything you did not do. A flood buries real alerts: India&#39;s telecom department warns that "critical messages like OTPs, calls, or alerts are missed or delayed".</p>
    </li>
    <li>
      <h3>Do not tap links in the messages</h3>
      <p>Do not reply to them either. Most of the texts are genuine codes from genuine companies, but you cannot tell at a glance which one is not.</p>
    </li>
    <li>
      <h3>If money has moved or an account has changed, report it now</h3>
      <p>In India, call <strong>1930</strong> or file a complaint at <a href="https://cybercrime.gov.in">cybercrime.gov.in</a>, and call your bank. Do it as soon as you notice. <a href="/report-sms-bombing-india/">More on reporting</a>.</p>
    </li>
    <li>
      <h3>Make the phone bearable</h3>
      <p>Blocking will not help: every sender is a different, real company. Silent mode or Do Not Disturb works, but it silences everything and you have to remember to turn it off. <a href="/">Anti SMS Bomb</a> does the same job by itself, only while the codes are flooding in, and clears their alerts.</p>
    </li>
    <li>
      <h3>Wait it out, and expect it may come back</h3>
      <p>A flood ends when the tool has worked through its list of companies. It can be started again, so keep the first two steps in mind for the next day or two.</p>
    </li>
  </ol>

  [[WHATSAPP]]

  <h2>Why blocking and DND do not fix it</h2>
  <p>You are not being texted by one spammer. You are being texted once each by a long list of banks, shops, delivery apps and others whose "send me a code" button has been pressed with your number. Block one and the next ninety-nine still arrive. Do Not Disturb hides the noise but also hides the call from your bank or your family.</p>

  <h2>Be careful who you give your number to</h2>
  <p>The telecom department's advice is short: "Don't share your number on unknown websites." That includes websites that offer bombing tools and, on another page, offer to "protect" your number if you type it in.</p>

  <h2>If you install the app in the middle of a flood</h2>
  <p>It needs one permission, notification access, which you switch on in Android's settings. It then has to see a few more codes arrive before it can tell that a flood is under way, so the next handful will still ring. After that the phone goes quiet until the flood has passed. It cannot stop the messages being sent, and it does not delete them.</p>
''',
    'sources': [
        'Department of Telecommunications, India: <a href="https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf">"Beware of SMS Bombarding"</a>, advisory dated 19 March 2026. Both quotations above are from it.',
        'Sanchar Saathi: <a href="https://sancharsaathi.gov.in/sfc/">Chakshu, Report Suspected Fraud Communication</a>.',
        'CyberMithra: <a href="https://cybermithra.in/2026/07/26/otp-bombing/">"OTP Bombing: The New Cyber Fraud"</a>, July 2026, on floods used as a distraction.',
    ],
}
