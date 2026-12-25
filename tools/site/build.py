#!/usr/bin/env python3
"""Builds the website into docs/ from the pages below, tools/site/site.css, tools/site/site.js and
the squirrel pictures in tools/site/art/ (written by SiteArt.java). Run tools/site/build.sh.

The pages are plain HTML with no framework. Rules for what they may say are in CLAUDE.md."""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2]
SRC = ROOT / 'tools' / 'site'
DOCS = ROOT / 'docs'
BASE = 'https://antismsbomb.xyz/'
REPO = 'https://github.com/Maadhav/anti-sms-bomb'
CHECKED = '25 December 2026'


def art(name):
    return (SRC / 'art' / f'{name}.svg').read_text()


def play(medium):
    return ('https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb'
            '&amp;referrer=utm_source%3Dsite%26utm_medium%3D' + medium)


def head(title, desc, path, up, extra=''):
    return f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<meta name="description" content="{desc}">
<link rel="canonical" href="{BASE}{path}">
<meta property="og:type" content="website">
<meta property="og:site_name" content="Anti SMS Bomb">
<meta property="og:title" content="{title}">
<meta property="og:description" content="{desc}">
<meta property="og:url" content="{BASE}{path}">
<meta property="og:image" content="{BASE}assets/share.png">
<meta name="twitter:card" content="summary_large_image">
<meta name="theme-color" content="#0f5a5c">
<link rel="icon" href="{up}assets/icon-192.png">
<link rel="preload" href="{up}assets/baloo2.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="{up}assets/site.css">
{extra}</head>
'''


def bar(up, links):
    items = ''.join(f'<a class="{cls}" href="{href}">{text}</a>' for cls, href, text in links)
    return f'''<header class="wrap bar">
    <a class="name" href="{up or './'}"><img src="{up}assets/icon-192.png" alt="" width="34" height="34">Anti SMS Bomb</a>
    <nav>{items}</nav>
  </header>'''


def finale(up, medium, heading, body):
    """The page ends where the app spends most of its life: all quiet."""
    return f'''<div class="field field-quiet finale gap">
  <div class="wrap inner">
    <div class="words">
      <h2>{heading}</h2>
      <p>{body}</p>
      <div class="actions">
        <a class="button" href="{play(medium)}">Get it on Google Play</a>
        <a class="button quiet" href="{REPO}">See the source</a>
      </div>
    </div>
    <div class="mascot">
{art('quiet')}    </div>
  </div>
  <footer class="foot">
    <div class="wrap">
      <ul>
        <li><a href="{up}otp-flood-what-to-do/">In a flood right now</a></li>
        <li><a href="{up}report-sms-bombing-india/">Reporting it in India</a></li>
        <li><a href="https://codedecoders.io/anti-sms-bomb/privacy">Privacy policy</a></li>
        <li><a href="{REPO}">Source code</a></li>
        <li><a href="{REPO}/issues/new/choose">Report a problem</a></li>
      </ul>
      <p>Anti SMS Bomb is free, open-source software under the GPL, version 3 or later. The name and the squirrel are reserved. This site sets no cookies and loads nothing from other websites. No phones were bombed in the making of this app: the tests use pretend floods. Made in India.</p>
    </div>
  </footer>
</div>
<script src="{up}assets/site.js" defer></script>
</body>
</html>
'''


def strip():
    one = '<li><svg viewBox="-21 -15 42 35" aria-hidden="true"><use href="#bubble"/></svg></li>'
    # Without the script the row shows how a practice flood ends: four rang, six were held.
    done = ''.join(one.replace('<li>', '<li class="rang">') for _ in range(4)) + ''.join(one.replace('<li>', '<li class="held">') for _ in range(6))
    return f'<ol class="strip" aria-hidden="true">{done}</ol>'


# ------------------------------------------------------------------------------------ the front page

INDEX = head(
    'Anti SMS Bomb: keep your phone quiet during an OTP flood',
    'Not an SMS bomber: the app for the phone on the other end. Free and open source for Android. It notices an OTP flood, switches the noise off and clears the alerts until it passes.',
    '', '',
    f'''<script type="application/ld+json">
{{"@context":"https://schema.org","@type":"SoftwareApplication","name":"Anti SMS Bomb","operatingSystem":"Android 8.0 and later","applicationCategory":"UtilitiesApplication","offers":{{"@type":"Offer","price":"0","priceCurrency":"INR"}},"url":"{BASE}","downloadUrl":"https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb","license":"https://www.gnu.org/licenses/gpl-3.0.html"}}
</script>
''') + f'''<body>
{art('bubble')}
<div class="field field-holding stage">
  {bar('', [('alarm', 'otp-flood-what-to-do/', 'Being flooded now?'), ('roomy', REPO, 'GitHub')])}
  <div class="wrap scene">
    <div class="words">
      <h1><span>This is not an SMS bomber.</span> <span>It is for the other end.</span></h1>
      <p class="lede">Anti SMS Bomb is a free Android app. When dozens of login codes hit your phone at once, it switches the noise off and clears the alerts until the flood has passed.</p>
      <div class="actions">
        <a class="button" href="{play('hero')}">Get it on Google Play</a>
        <a class="button quiet" href="{REPO}">See the source</a>
      </div>
      <p class="small">Free, about 460 KB, no ads. It cannot go online, and it has never sent a text in its life.</p>
    </div>
    <div class="mascot">
{art('holding')}    </div>
  </div>
</div>

<main>
  <div class="wrap">
    <div class="now">
      <p><strong>Is it happening to you right now?</strong> Start with what matters in the next ten minutes.</p>
      <a class="button" href="otp-flood-what-to-do/">What to do right now</a>
    </div>
  </div>

  <section class="wrap gap practice" data-practice>
    <div class="intro">
      <h2>Go on, bomb this phone</h2>
      <p class="lede">It is the only one this site will let you. In a real flood, someone types your number into an "SMS bomber" and a long list of real companies each text you a login code. Blocking does nothing, because every sender is genuine. Press the button to watch ten of them arrive, and what the app does about it.</p>
      <button class="button" type="button" data-start hidden>Start practice flood</button>
    </div>
    <div class="result">
      <div class="board">
        {strip()}
        <p class="tally" aria-live="polite">4 let through, 6 held</p>
        <p class="legend"><span>Rang as normal</span><span class="is-held">Held</span></p>
      </div>
      <p class="after">The fifth alert still rang: a flood only shows itself once that message has arrived. A real flood goes the same way at the app's Balanced setting.</p>
      <p class="fine">This is a picture of what the app does, drawn by this page. No message is sent to anyone. The app has the same practice flood built in.</p>
    </div>
    <div class="phone" aria-hidden="true">
      <div class="phone-top"><span class="clock">9:41</span><span class="sound">Sound on</span></div>
      <div class="status" hidden><img src="assets/icon-192.png" alt="" width="36" height="36"><div><strong>Holding an OTP flood</strong><span>1 OTP held so far. Calls still ring.</span></div></div>
      <ol class="shade"></ol>
      <p class="empty">No notifications. Press "Start practice flood".</p>
    </div>
  </section>

  <div class="wrap gap">
    <section class="field field-looking band flip hunt" data-hunt>
      <div class="words">
        <h2>Came here to bomb someone?</h2>
        <p class="lede">It happens. The name does have "SMS Bomb" in it. You are welcome to look for the send button.</p>
        <button class="button" type="button" data-look hidden>Find the send button</button>
        <div class="search" data-search hidden>
          <p class="looking">Looking for the send button</p>
          <div class="meter" role="img" aria-label="Still looking"><span></span></div>
        </div>
        <ol class="findings" aria-live="polite">
          <li>Home screen: not there.</li>
          <li>Settings: not there either.</li>
          <li>Behind the tail: only more tail.</li>
          <li>Asked the squirrel. It is finishing its tea.</li>
          <li>Looked everywhere a second time.</li>
        </ol>
        <div class="verdict" data-verdict aria-live="polite">
          <h3>There is no send button</h3>
          <p>Anti SMS Bomb cannot send anything. It does one job: keeping a phone quiet while someone floods it with OTPs.</p>
          <p>Flooding a person's phone is harassment. The people it happens to are who this app is for.</p>
          <p><a href="otp-flood-what-to-do/">Being flooded yourself? Start here.</a></p>
        </div>
      </div>
      <div class="mascot">
{art('looking')}      </div>
    </section>
  </div>

  <div class="wrap gap">
    <section class="field field-paused band">
      <div class="mascot">
{art('paused')}      </div>
      <div class="words pair">
        <div>
          <h2>What it does</h2>
          <ul class="marks">
            <li>Spots a flood: several one-time codes from several different senders in a short time.</li>
            <li>Switches notification sound and vibration off while the flood is arriving. Calls and alarms still ring.</li>
            <li>Clears the flood's alerts from your notification shade.</li>
            <li>Turns sound back on by itself when the flood stops, and shows you what it held.</li>
          </ul>
        </div>
        <div>
          <h2>What it cannot do</h2>
          <ul class="marks cannot">
            <li>Stop the messages being sent or delivered. They stay in your inbox.</li>
            <li>Silence the first few codes. A flood can only be recognised once several have arrived.</li>
            <li>Keep other apps audible: while sound is off, their notifications are silent too.</li>
            <li>Protect you from fraud. If a flood comes with a call asking for a code, that call is the scam.</li>
            <li>Send anything. There is no send button. We looked.</li>
          </ul>
        </div>
      </div>
    </section>
  </div>

  <div class="wrap gap">
    <section class="field field-asleep night band flip">
      <div class="words">
        <h2>It keeps to itself</h2>
        <p class="column" style="margin-top:1rem">An app that reads your notifications has to earn that. This is the whole list of permissions in the Google Play version, as it is written in the app:</p>
        <ul class="receipt">
          <li><code>POST_NOTIFICATIONS</code><span>to show its own status line</span></li>
          <li><code>WAKE_LOCK</code><span>to finish clearing alerts</span></li>
          <li><code class="missing">INTERNET</code><span>not there</span></li>
        </ul>
        <div class="proofs">
          <p><strong>It cannot go online.</strong> With no internet permission, nothing it sees can leave your phone. Check it on the app's Play Store page under "App permissions", or in <a href="{REPO}/blob/main/app/src/main/AndroidManifest.xml">the manifest itself</a>. Notification access is the one thing you switch on by hand, in Android's settings.</p>
          <p><strong>The code is public.</strong> Every line is on <a href="{REPO}">GitHub</a> under the GPL, with a plain record of <a href="{REPO}/blob/main/VERIFICATION.txt">what has and has not been tested</a>.</p>
          <p><strong>It keeps very little.</strong> The time of each code and, where Android shows it, the sender's name, for 30 days, on your phone. Never the message or the code. No ads, no account, no analytics.</p>
        </div>
      </div>
      <div class="mascot">
{art('asleep')}      </div>
    </section>
  </div>

  <section class="wrap gap">
    <h2>The app itself</h2>
    <div class="shots">
      <figure><img src="assets/screen-1-holding.webp" alt="Silences an OTP flood while it lasts. The app's main screen reads: Holding a flood, 12 OTPs from 9 senders held so far, notification sounds are off, calls and alarms still ring." width="540" height="960" loading="lazy"></figure>
      <figure><img src="assets/screen-2-held.webp" alt="Then shows you what it held. A flood's page lists 12 OTPs from 9 senders and who sent them, with the time each first arrived." width="540" height="960" loading="lazy"></figure>
      <figure><img src="assets/screen-3-quiet.webp" alt="Stays out of the way until it is needed. The main screen reads: All quiet, 32 OTPs in the last hour, nothing unusual." width="540" height="960" loading="lazy"></figure>
      <figure><img src="assets/screen-4-practice.webp" alt="Try it first with a harmless practice flood. The practice screen shows ten alerts: 4 let through, 6 held." width="540" height="960" loading="lazy"></figure>
    </div>
  </section>
</main>

''' + finale('', 'footer', 'Set it up on a quiet day', 'It takes one permission and about a minute. Then run the practice flood once in the app, so you know what it sounds like when it steps in.')


# ------------------------------------------------------------------------------------ help pages

def step(title, body):
    return f'''    <li>
      <label class="tick"><input type="checkbox" aria-label="Done: {title}"><span aria-hidden="true"></span></label>
      <h3>{title}</h3>
      <p>{body}</p>
    </li>
'''


def whatsapp(path, words):
    text = (words + ' ' + BASE + path).replace(' ', '%20').replace(':', '%3A').replace('/', '%2F').replace('?', '%3F')
    return f'<p class="pass"><a class="button quiet" href="https://wa.me/?text={text}">Send this page to someone on WhatsApp</a></p>'


P1 = 'otp-flood-what-to-do/'
PAGE1 = head(
    'Hundreds of OTPs you did not ask for? What to do right now',
    'Your phone is being flooded with login codes from companies you never contacted. Six steps, in order: what to check, what never to do, and how to make the phone bearable.',
    P1, '../') + f'''<body class="page">
{bar('../', [('', '../report-sms-bombing-india/', 'Reporting it in India')])}
<main class="wrap">
<article class="article column">
  <h1>Hundreds of OTPs you did not ask for: what to do right now</h1>
  <p class="lede">Someone has put your number into an "SMS bomber". It makes dozens or hundreds of real companies text you a login code, all at once. A code that only arrives on your phone is no use to anyone else. The risk is a flood being used as cover for something else, so do these in order, and tick each one off.</p>
  <p class="checked">Last checked {CHECKED}. Written for India; the first three steps apply anywhere.</p>

  <ol class="steps">
{step('Do not share any code with anyone', 'Nobody genuine will phone or message you asking for an OTP "to stop the messages". If someone does, that call is the scam the flood was meant to set up.')}{step('Check your money, directly', 'Open your bank and UPI apps yourself, not through any link, and look for anything you did not do. A flood buries real alerts: India&#39;s telecom department warns that "critical messages like OTPs, calls, or alerts are missed or delayed".')}{step('Do not tap links in the messages', 'Do not reply to them either. Most of the texts are genuine codes from genuine companies, but you cannot tell at a glance which one is not.')}{step('If money has moved or an account has changed, report it now', 'In India, call <strong>1930</strong> or file a complaint at <a href="https://cybercrime.gov.in">cybercrime.gov.in</a>, and call your bank. Do it as soon as you notice. <a href="../report-sms-bombing-india/">More on reporting</a>.')}{step('Make the phone bearable', 'Blocking will not help: every sender is a different, real company. Silent mode or Do Not Disturb works, but it silences everything and you have to remember to turn it off. <a href="../">Anti SMS Bomb</a> does the same job by itself, only while the codes are flooding in, and clears their alerts.')}{step('Wait it out, and expect it may come back', 'A flood ends when the tool has worked through its list of companies. It can be started again, so keep the first two steps in mind for the next day or two.')}  </ol>

  {whatsapp(P1, 'Getting hundreds of OTPs you did not ask for? What to do right now:')}

  <h2>Why blocking and DND do not fix it</h2>
  <p>You are not being texted by one spammer. You are being texted once each by a long list of banks, shops, delivery apps and others whose "send me a code" button has been pressed with your number. Block one and the next ninety-nine still arrive. Do Not Disturb hides the noise but also hides the call from your bank or your family.</p>

  <h2>Be careful who you give your number to</h2>
  <p>The telecom department's advice is short: "Don't share your number on unknown websites." That includes websites that offer bombing tools and, on another page, offer to "protect" your number if you type it in.</p>

  <h2>If you install the app in the middle of a flood</h2>
  <p>It needs one permission, notification access, which you switch on in Android's settings. It then has to see a few more codes arrive before it can tell that a flood is under way, so the next handful will still ring. After that the phone goes quiet until the flood has passed. It cannot stop the messages being sent, and it does not delete them.</p>

  <div class="sources">
    <h2>Where this comes from</h2>
    <ul>
      <li>Department of Telecommunications, India: <a href="https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf">"Beware of SMS Bombarding"</a>, advisory dated 19 March 2026. Both quotations above are from it.</li>
      <li>Sanchar Saathi: <a href="https://sancharsaathi.gov.in/sfc/">Chakshu, Report Suspected Fraud Communication</a>.</li>
      <li>CyberMithra: <a href="https://cybermithra.in/2026/07/26/otp-bombing/">"OTP Bombing: The New Cyber Fraud"</a>, July 2026, on floods used as a distraction.</li>
    </ul>
  </div>
</article>
</main>
''' + finale('../', 'what-to-do', 'Quiet until it passes', 'Free, about 460 KB, no ads and no internet access. The app switches sound off while the codes are flooding in, clears their alerts, and switches sound back on afterwards.')

P2 = 'report-sms-bombing-india/'
PAGE2 = head(
    'How to report SMS bombing in India',
    'Two routes, depending on whether you lost anything: 1930 and cybercrime.gov.in if money moved, Sanchar Saathi for the messages themselves. What to have ready and what to expect.',
    P2, '../') + f'''<body class="page">
{bar('../', [('alarm', '../otp-flood-what-to-do/', 'Being flooded now?')])}
<main class="wrap">
<article class="article column">
  <h1>How to report SMS bombing in India</h1>
  <p class="lede">There are two routes, and which one you need depends on whether anything was taken. Neither will stop a flood that is in progress.</p>
  <p class="checked">Last checked {CHECKED} against the government pages linked at the end.</p>

  <div class="urgent">
    <h2>If money has moved, or an account has been taken over</h2>
    <p class="big">Call 1930, or file at cybercrime.gov.in</p>
    <p>Do it as soon as you notice, and call your bank as well so it can block the card or account. This is the route the telecom department gives for cases where fraud has already happened.</p>
  </div>

  <h2>To report the messages themselves</h2>
  <p>Use <a href="https://sancharsaathi.gov.in/sfc/">Chakshu on Sanchar Saathi</a>, the telecom department's page for reporting suspected fraud that reached you by call, SMS or WhatsApp. There is also a Sanchar Saathi app.</p>
  <p>Two things to know before you spend time on it. Chakshu is built for fraud messages, and an OTP flood is mostly genuine codes from genuine companies, so it may not fit neatly into the form. And the department says that "rather than acting on individual report" it uses what people send as crowd-sourced data. Report it so that it is counted, within 30 days of the messages; do not expect a reply.</p>

  <h2>What to have ready</h2>
  <ul>
    <li>The date, and the time the flood started and ended.</li>
    <li>Roughly how many messages arrived.</li>
    <li>A few of the sender names as your phone shows them, such as "VM-AMAZON".</li>
    <li>Screenshots of your inbox during the flood.</li>
    <li>If you got a call asking for a code: the number and the time.</li>
  </ul>
  <p>If you use <a href="../">Anti SMS Bomb</a>, the first three are on the flood's page in the app: when it happened, how many codes it held, and who sent them.</p>

  <h2>What reporting will not do</h2>
  <p>It will not stop the messages that are arriving now. For that, see <a href="../otp-flood-what-to-do/">what to do right now</a>.</p>

  <h2>Outside India</h2>
  <p>This page does not cover other countries. If money has moved, your bank's fraud line is the first call anywhere.</p>

  {whatsapp(P2, 'How to report SMS bombing in India:')}

  <div class="sources">
    <h2>Where this comes from</h2>
    <ul>
      <li>Department of Telecommunications, India: <a href="https://www.sancharsaathi.gov.in/SancharSaathiDocuments/KeepYourselfAwareDocuments/SMSBombarding.pdf">"Beware of SMS Bombarding"</a>, advisory dated 19 March 2026. It gives cybercrime.gov.in and 1930 as the route once fraud has occurred.</li>
      <li>Sanchar Saathi: <a href="https://sancharsaathi.gov.in/sfc/">Chakshu, Report Suspected Fraud Communication</a>, page last updated 16 December 2026. The quotation about individual reports and the 30-day limit are from this page.</li>
    </ul>
  </div>
</article>
</main>
''' + finale('../', 'report-india', 'For the flood itself', 'Anti SMS Bomb keeps your phone quiet while the codes are arriving and lists afterwards what it held. Free, no ads, no internet access.')

# ------------------------------------------------------------------------------------ nothing here

LOST = head('Nothing here: Anti SMS Bomb', 'This page does not exist.', '404.html', '/').replace(
    '<link rel="canonical" href="https://antismsbomb.xyz/404.html">\n', '<meta name="robots" content="noindex">\n') + f'''<body>
<div class="field field-looking lost">
  {bar('/', [('alarm', '/otp-flood-what-to-do/', 'Being flooded now?')])}
  <div class="wrap words">
    <h1>Nothing here</h1>
    <p class="lede" style="margin-top:1rem;font-size:1.27rem;max-width:30rem">The squirrel has looked. There is no page at this address, and no send button either.</p>
    <div class="actions">
      <a class="button" href="/">Go to the front page</a>
      <a class="button quiet" href="/otp-flood-what-to-do/">What to do in a flood</a>
    </div>
  </div>
  <div class="mascot">
{art('looking')}  </div>
</div>
<script src="/assets/site.js" defer></script>
</body>
</html>
'''


def main():
    css = (SRC / 'art' / 'tones.css').read_text() + '\n' + (SRC / 'site.css').read_text()
    (DOCS / 'assets' / 'site.css').write_text(css)
    (DOCS / 'assets' / 'site.js').write_text((SRC / 'site.js').read_text())
    pages = {'index.html': INDEX, P1 + 'index.html': PAGE1, P2 + 'index.html': PAGE2, '404.html': LOST}
    for path, html in pages.items():
        target = DOCS / path
        target.parent.mkdir(parents=True, exist_ok=True)
        assert '\u2014' not in html, f'{path}: no em dashes on the site'
        target.write_text(html)
        print(f'{path}: {len(html):,} bytes')
    (DOCS / 'sitemap.xml').write_text(
        '<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'
        + ''.join(f'  <url><loc>{BASE}{p}</loc><lastmod>2026-12-25</lastmod></url>\n' for p in ['', P1, P2]) + '</urlset>\n')
    (DOCS / 'robots.txt').write_text(f'User-agent: *\nAllow: /\n\nSitemap: {BASE}sitemap.xml\n')


if __name__ == '__main__':
    main()
