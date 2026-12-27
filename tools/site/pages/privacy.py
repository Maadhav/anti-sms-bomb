"""What the website itself records. Every statement about the counting tool is either a setting in
tools/site/analytics.json and docs/assets/count.js, or quoted from PostHog's documentation."""

PAGE = {
    'path': 'privacy/',
    'title': 'What this website records: Anti SMS Bomb',
    'description': 'This website counts visits and clicks without cookies and without knowing who you are. What is recorded, what is not, and how to switch it off.',
    'h1': 'What this website records',
    'lede': 'This page is about the website antismsbomb.xyz. The app is a separate matter: it has no internet permission and sends nothing anywhere. It has <a href="https://codedecoders.io/anti-sms-bomb/privacy">its own privacy policy</a>.',
    'kind': 'guide',
    'nav': 'What this website records',
    'summary': 'The website counts visits and clicks without cookies. What is recorded and what is not.',
    'body': '''
<h2>The short version</h2>
<p>The site counts how many people visit, which pages they read and which buttons they press, so that the pages which help can be told from the ones which do not. It sets no cookies, stores nothing in your browser, shows no ads and has nowhere for you to type your name, number or email.</p>

<h2>What is recorded</h2>
<ul>
  <li>The page you opened, the page that sent you here, and when.</li>
  <li>Your browser, operating system, kind of device, screen size, language and time zone setting.</li>
  <li>What you press on the page: buttons and links, by their wording and where they lead. This includes starting the practice flood, the "Find the send button" search, ticking a step on a help page and the WhatsApp share button.</li>
  <li>Where on a page people click or move the pointer, and how far they scroll.</li>
  <li>How quickly the page loaded.</li>
</ul>

<h2>What is not</h2>
<ul>
  <li>No cookies and nothing kept in your browser. The counting tool is set to a mode that, in its maker's words, "never stores PostHog data in cookies or local/session storage".</li>
  <li>No internet address. The tool is set to discard it, and in this mode an event loses it before anything else is done with it, so your location is not worked out from it either.</li>
  <li>No recording of your screen or of what you type. That feature is switched off, and the site has no text boxes.</li>
  <li>Almost nothing from the app. The app cannot go online, so the website never learns whether you installed it or were ever flooded. There is one exception: if you open <a href="/sms-bomber-protect-list/">the protect lists page</a> from the Protect lists screen in the app, the link carries a tag saying so, and that visit is counted as coming from the app.</li>
</ul>

<h2>How visitors are counted without cookies</h2>
<p>The counting is done by PostHog, on its servers in the European Union. To tell two visitors apart without a cookie it uses what it describes as "a privacy-preserving hash, calculated on PostHog's servers". The site never sees it.</p>

<h2>Switching it off</h2>
<p>Turn on "Do Not Track" in your browser and nothing is counted. A content blocker that blocks PostHog does the same, and every page works without it.</p>

<h2>Links that leave this site</h2>
<p>The Google Play, GitHub and WhatsApp buttons take you to those services, which have their own policies. The Google Play link carries a short tag saying you came from this website, so that installs from here can be told from installs from elsewhere.</p>
<p>The links on <a href="/sms-bomber-protect-list/">the protect lists page</a> go to websites that offer SMS bombing tools. They open in a new tab and are set not to tell those websites which page you came from. Anything you type there goes to that website, not to this one.</p>

<h2>Who to ask</h2>
<p>Questions about this page: <a href="mailto:info@codedecoders.io">info@codedecoders.io</a>, or open an issue on <a href="[[REPO]]">GitHub</a>. For what to do in a flood, see <a href="/otp-flood-what-to-do/">what to do right now</a>; for the app's own answers, see <a href="/faq/">questions and answers</a>.</p>
''',
    'faq': [],
    'sources': [
        ('PostHog: Data collection', 'https://posthog.com/docs/privacy/data-collection',
         'Both quotations, and the statement that events in this mode lose their IP address before any further processing.'),
        ('This site: the counting script', 'https://antismsbomb.xyz/assets/count.js',
         'The settings in use: no cookies or browser storage, screen recording off, surveys off, Do Not Track respected.'),
    ],
    'checked': '27 December 2026',
}
