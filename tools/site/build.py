#!/usr/bin/env python3
"""Builds the website into docs/. Run tools/site/build.sh.

What goes in:
  tools/site/pages/*.py   one content page each (the format is described at load_pages below)
  this file               the front page, the help index, the not-found page and everything shared
  tools/site/site.css     all styling; tools/site/art/tones.css (from SiteArt.java) is put in front
  tools/site/site.js      the site's own script
  tools/site/art/*.svg    the squirrel's scenes, drawn from Mascot.java by SiteArt.java
  tools/site/static/      files copied as they are (fonts, icons, screenshots, the social image)
  tools/site/analytics.json   optional; when present, visits and clicks are counted (see analytics())

The pages are plain HTML with no framework. Rules for what they may say are in CLAUDE.md."""
import datetime
import html
import importlib.util
import json
import pathlib
import re
import shutil
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
SRC = ROOT / 'tools' / 'site'
DOCS = ROOT / 'docs'
BASE = 'https://antismsbomb.xyz/'
REPO = 'https://github.com/Maadhav/anti-sms-bomb'
PLAY = 'https://play.google.com/store/apps/details?id=io.codedecoders.antismsbomb'
SITE = 'Anti SMS Bomb'
# The person named in the repository's licence line. This is a personal project, not a company's.
AUTHOR = {'@type': 'Person', 'name': 'Maadhav Sharma', 'url': 'https://github.com/Maadhav'}
# When the front page, the help index's own words or the shared parts last changed.
FRONT_MODIFIED = '2026-12-25'
# Proves to search engines that take IndexNow pings that the pings come from this site.
INDEXNOW_KEY = 'd678f6f5d60a3d174920470842da9eba'
OG = {'file': 'assets/og.png', 'width': 1200, 'height': 630,
      'alt': 'Anti SMS Bomb: a squirrel sheltering under its tail while message bubbles fall around it'}

KINDS = {
    'help': ('If it is happening to you', 'More help'),
    'guide': ('Understanding it', 'More to read'),
    'developers': ('If you build sign-up forms', 'Also for builders'),
}
REQUIRED = ['path', 'title', 'description', 'h1', 'lede', 'kind', 'nav', 'summary', 'body', 'sources', 'checked']
# The front page links every content page; these come first, in this order (what people look for most).
FRONT_FIRST = ['otp-flood-what-to-do/', 'sms-bomber-protection/', 'sms-bomber-protect-list/', 'otp-not-requested/', 'silence-otp-flood-android/',
               'what-is-sms-bombing/', 'otp-flood-or-fraud/', 'report-sms-bombing-india/', 'jio-airtel-vi-otp-flood/',
               'sms-bombing-iphone/', 'call-bombing/', 'how-it-works/', 'sms-bomber/']

ANALYTICS = None
if (SRC / 'analytics.json').exists():
    ANALYTICS = json.loads((SRC / 'analytics.json').read_text())


def art(name):
    return (SRC / 'art' / f'{name}.svg').read_text()


def play(medium):
    return PLAY + '&amp;referrer=utm_source%3Dsite%26utm_medium%3D' + medium


def app_version():
    found = re.search(r"versionName '([^']+)'", (ROOT / 'app' / 'build.gradle').read_text())
    return found.group(1) if found else ''


def plain(text):
    """Text with its tags taken out, for places that take no HTML."""
    return html.unescape(re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', '', text))).strip()


def iso(checked):
    """'25 December 2026' as 2026-12-25."""
    return datetime.datetime.strptime(checked, '%d %B %Y').date().isoformat()


def styles():
    css = (SRC / 'art' / 'tones.css').read_text() + '\n' + (SRC / 'site.css').read_text()
    return css


def minified(css, front):
    """The stylesheet goes inside every page, so that a first visit needs one request fewer.
    Pages other than the front page leave out the part marked as the front page's own."""
    if not front:
        css = re.sub(r'/\* front-page-only:start.*?front-page-only:end \*/', '', css, flags=re.S)
    css = re.sub(r'/\*.*?\*/', '', css, flags=re.S)
    css = re.sub(r'\s*\n\s*', ' ', css)
    css = re.sub(r'\s{2,}', ' ', css)
    css = re.sub(r'\s*([{};])\s*', r'\1', css)
    return css.replace('url("', 'url("/assets/').strip()


CSS_FRONT = minified(styles(), True)
CSS_REST = minified(styles(), False)


def smaller(script):
    """The script without its comments and indentation. Nothing cleverer: it has to stay readable in a debugger."""
    script = re.sub(r'/\*.*?\*/', '', script, flags=re.S)
    lines = [line.strip() for line in script.split('\n')]
    return '\n'.join(line for line in lines if line and not line.startswith('//')) + '\n'


# ------------------------------------------------------------------------------------ shared parts

def ld(data):
    return '<script type="application/ld+json">' + json.dumps(data, ensure_ascii=False, separators=(',', ':')) + '</script>\n'


def head(*, title, desc, path, lang='en', kind='website', modified=None, data=(), index=True, front=False):
    url = BASE + path
    robots = 'index, follow, max-image-preview:large, max-snippet:-1' if index else 'noindex'
    canonical = f'<link rel="canonical" href="{url}">\n' if index else ''
    article = ''
    if kind == 'article' and modified:
        article = (f'<meta property="article:modified_time" content="{modified}T00:00:00+05:30">\n'
                   f'<meta property="article:author" content="{AUTHOR["name"]}">\n')
    return f'''<!doctype html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<meta name="description" content="{desc}">
<meta name="robots" content="{robots}">
{canonical}<meta property="og:type" content="{kind}">
<meta property="og:site_name" content="{SITE}">
<meta property="og:locale" content="{lang.replace('-', '_')}">
<meta property="og:title" content="{title}">
<meta property="og:description" content="{desc}">
<meta property="og:url" content="{url}">
<meta property="og:image" content="{BASE}{OG['file']}">
<meta property="og:image:width" content="{OG['width']}">
<meta property="og:image:height" content="{OG['height']}">
<meta property="og:image:alt" content="{OG['alt']}">
{article}<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="{title}">
<meta name="twitter:description" content="{desc}">
<meta name="twitter:image" content="{BASE}{OG['file']}">
<meta name="twitter:image:alt" content="{OG['alt']}">
<meta name="theme-color" content="#0f5a5c">
<meta name="application-name" content="{SITE}">
<meta name="apple-mobile-web-app-title" content="{SITE}">
<link rel="icon" href="/favicon.ico" sizes="48x48">
<link rel="icon" href="/assets/icon-192.png" type="image/png" sizes="192x192">
<link rel="apple-touch-icon" href="/apple-touch-icon.png">
<link rel="manifest" href="/manifest.webmanifest">
<link rel="preload" href="/assets/baloo2.woff2" as="font" type="font/woff2" crossorigin>
<link rel="preload" href="/assets/mukta-regular.woff2" as="font" type="font/woff2" crossorigin>
<style>{CSS_FRONT if front else CSS_REST}</style>
{''.join(ld(d) for d in data)}</head>
'''


def bar(links):
    items = ''.join(f'<a class="{cls}" href="{href}">{text}</a>' for cls, href, text in links)
    return f'''<header class="wrap bar">
    <a class="name" href="/"><img src="/assets/icon-192.png" alt="" width="34" height="34">{SITE}</a>
    <nav aria-label="Main">{items}</nav>
  </header>'''


def scripts():
    counting = '<script src="/assets/count.js" defer></script>\n' if ANALYTICS else ''
    return counting + '<script src="/assets/site.js" defer></script>\n'


def footer(pages):
    has_privacy = any(p['path'] == 'privacy/' for p in pages)
    if ANALYTICS:
        counting = 'This site sets no cookies. It counts visits and clicks without identifying anyone'
        counting += ': <a href="/privacy/">what it records</a>.' if has_privacy else '.'
    else:
        counting = 'This site sets no cookies and loads nothing from other websites.'
    return f'''<footer class="foot">
    <div class="wrap">
      <ul>
        <li><a href="/otp-flood-what-to-do/">In a flood right now</a></li>
        <li><a href="/report-sms-bombing-india/">Reporting it in India</a></li>
        <li><a href="/help/">All help and guides</a></li>
        <li><a href="https://codedecoders.io/anti-sms-bomb/privacy">Privacy policy</a></li>
        <li><a href="{REPO}">Source code</a></li>
        <li><a href="{REPO}/issues/new/choose">Report a problem</a></li>
      </ul>
      <p>{SITE} is free, open-source software under the GPL, version 3 or later. The name and the squirrel are reserved. {counting} No phones were bombed in the making of this app: the tests use pretend floods. Made in India.</p>
    </div>
  </footer>'''


def finale(pages, medium, heading, body):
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
  {footer(pages)}
</div>
{scripts()}</body>
</html>
'''


def strip():
    one = '<li><svg viewBox="-21 -15 42 35" aria-hidden="true"><use href="#bubble"/></svg></li>'
    # Without the script the row shows how a practice flood ends: four rang, six were held.
    done = ''.join(one.replace('<li>', '<li class="rang">') for _ in range(4)) + ''.join(one.replace('<li>', '<li class="held">') for _ in range(6))
    return f'<ol class="strip" aria-hidden="true">{done}</ol>'


def crumbs(trail):
    """trail is [(name, path or None)]; the last entry is the page itself."""
    parts = []
    for name, path in trail[:-1]:
        parts.append(f'<li><a href="/{path}">{name}</a></li>')
    parts.append(f'<li aria-current="page">{trail[-1][0]}</li>')
    return '<nav class="crumbs" aria-label="Breadcrumb"><ol>' + ''.join(parts) + '</ol></nav>'


def crumbs_data(trail):
    return {'@context': 'https://schema.org', '@type': 'BreadcrumbList', 'itemListElement': [
        {'@type': 'ListItem', 'position': i + 1, 'name': plain(name), 'item': BASE + (path or '')}
        for i, (name, path) in enumerate(trail)]}


# ------------------------------------------------------------------------------------ content pages

def load_pages(skip_invalid):
    """Every module in tools/site/pages/ defines PAGE, a dict:

      path         URL path with a trailing slash, e.g. 'what-is-sms-bombing/'
      title        the <title>
      description  the meta description
      h1, lede     the heading and the opening paragraph (lede may hold inline HTML)
      kind         'help', 'guide' or 'developers'
      nav          a short name, for lists and the breadcrumb
      summary      one sentence, for the help index
      body         HTML: h2, h3, p, ul, ol, strong, a, and the classes steps, urgent, big.
                   An <ol class="steps"> gets its tick boxes here. Links to other pages start
                   with '/'. [[PLAY:medium]] becomes the tagged Play link, [[REPO]] the GitHub
                   address, [[WHATSAPP]] the share button (otherwise it follows the body).
      sources      a list of (label, url, note), or ready-made HTML strings
      checked      the date the facts were last checked, as '25 December 2026'
    Optional: faq [(question, answer in plain text)], region ('IN'), checked_line (with {checked}),
    share (the words sent with the WhatsApp link), medium (for the Play link), howto (True to also
    describe the steps to search engines), bar (links for the top bar), finale ((heading, text)),
    published (first publication date, as checked).

    A page that breaks a rule stops the build, unless --skip-invalid is given."""
    pages, seen = [], {}
    for file in sorted((SRC / 'pages').glob('*.py')):
        try:
            spec = importlib.util.spec_from_file_location('page_' + re.sub(r'\W', '_', file.stem), file)
            module = importlib.util.module_from_spec(spec)
            spec.loader.exec_module(module)
            page = dict(module.PAGE)
            for key in REQUIRED:
                if key not in page or page[key] in ('', None):
                    raise ValueError(f'missing "{key}"')
            if page['kind'] not in KINDS:
                raise ValueError(f'kind must be one of {", ".join(KINDS)}')
            if page['path'].startswith('/') or not page['path'].endswith('/'):
                raise ValueError('path must look like "some-page/"')
            if page['path'] in seen:
                raise ValueError(f'path already used by {seen[page["path"]]}')
            if page['path'] in ('help/', 'assets/'):
                raise ValueError('that path is taken by the site itself')
            if '\u2014' in json.dumps(page, ensure_ascii=False, default=str):
                raise ValueError('contains an em dash; the site uses none')
            iso(page['checked'])
            for entry in page.get('faq', []):
                if len(entry) != 2:
                    raise ValueError('each faq entry is (question, answer)')
            page['file'] = file.name
            seen[page['path']] = file.name
            pages.append(page)
        except Exception as problem:  # noqa: BLE001 - any fault in a page file is reported the same way
            message = f'tools/site/pages/{file.name}: {problem}'
            if not skip_invalid:
                sys.exit('STOPPED: ' + message)
            print('SKIPPED: ' + message, file=sys.stderr)
    return pages


def tokens(text, page):
    text = re.sub(r'\[\[PLAY:([a-z0-9-]+)\]\]', lambda m: play(m.group(1)), text)
    return text.replace('[[REPO]]', REPO)


def with_ticks(body):
    """Gives each step of an <ol class="steps"> the box that ticks it off and carries its number."""
    def steps(block):
        def one(item):
            title = plain(item.group(2)).replace('"', '&quot;')
            return (f'{item.group(1)}<label class="tick"><input type="checkbox" aria-label="Done: {title}">'
                    f'<span aria-hidden="true"></span></label>\n      <h3>{item.group(2)}</h3>')
        return re.sub(r'(<li>\s*)<h3>(.*?)</h3>', one, block.group(0), flags=re.S)
    ticked = re.sub(r'<ol class="steps">.*?</ol>', steps, body, flags=re.S)
    first = ticked.find('<ol class="steps">')
    if first >= 0 and '<h2' not in ticked[:first]:
        # So that the headings run h1, h2, h3 for someone moving through them with a screen reader.
        ticked = ticked[:first] + '<h2 class="sr">The steps</h2>\n  ' + ticked[first:]
    return ticked


def step_list(body):
    block = re.search(r'<ol class="steps">.*?</ol>', body, flags=re.S)
    if not block:
        return []
    return [(plain(t), plain(p)) for t, p in re.findall(r'<h3>(.*?)</h3>\s*<p>(.*?)</p>', block.group(0), flags=re.S)]


def whatsapp(page):
    words = page.get('share') or (plain(page['h1']) + ':')
    text = (words + ' ' + BASE + page['path']).replace('%', '%25').replace(' ', '%20').replace(':', '%3A').replace('/', '%2F').replace('?', '%3F').replace('&', '%26').replace('#', '%23')
    return f'<p class="pass"><a class="button quiet" href="https://wa.me/?text={text}">Send this page to someone on WhatsApp</a></p>'


def source_item(entry):
    if isinstance(entry, str):
        return f'<li>{entry}</li>'
    label, url, note = entry
    if ': ' in label:
        who, what = label.split(': ', 1)
        linked = f'{who}: <a href="{url}">{what}</a>'
    else:
        linked = f'<a href="{url}">{label}</a>'
    note = note.strip()
    if note and note[-1] not in '.?!':
        note += '.'
    return f'<li>{linked}. {note}</li>' if note else f'<li>{linked}.</li>'


def related(page, pages):
    same = [p for p in pages if p['kind'] == page['kind'] and p['path'] != page['path']]
    others = [p for p in pages if p['kind'] != page['kind'] and p['path'] != 'privacy/']
    picks = (same + others)[:4]
    if not picks:
        return ''
    items = ''.join(f'<li><a href="/{p["path"]}">{p["nav"]}</a><span>{p["summary"]}</span></li>' for p in picks)
    heading = KINDS[page['kind']][1] if same else 'More to read'
    return f'''<aside class="related">
    <h2>{heading}</h2>
    <ul>{items}</ul>
    <p><a href="/help/">All help and guides</a></p>
  </aside>'''


def content_page(page, pages):
    lang = 'en-IN' if page.get('region') == 'IN' else 'en'
    modified = iso(page['checked'])
    published = iso(page.get('published', page['checked']))
    url = BASE + page['path']
    trail = [(SITE, ''), ('Help', 'help/'), (page['nav'], page['path'])]
    body = with_ticks(tokens(page['body'], page))
    share = whatsapp(page)
    if '[[WHATSAPP]]' in body:
        body, share = body.replace('[[WHATSAPP]]', share), ''
    lede = tokens(page['lede'], page)

    data = [{
        '@context': 'https://schema.org', '@type': 'Article',
        'headline': plain(page['h1'])[:110], 'description': page['description'],
        'datePublished': published, 'dateModified': modified, 'inLanguage': lang,
        'author': AUTHOR, 'publisher': AUTHOR, 'image': BASE + OG['file'],
        'mainEntityOfPage': {'@type': 'WebPage', '@id': url},
        'isPartOf': {'@type': 'WebSite', 'name': SITE, 'url': BASE},
    }, crumbs_data(trail)]
    faq = [(tokens(q, page), tokens(a, page)) for q, a in (page.get('faq') or [])]
    questions = ''
    if faq:
        data.append({'@context': 'https://schema.org', '@type': 'FAQPage', 'mainEntity': [
            {'@type': 'Question', 'name': plain(q), 'acceptedAnswer': {'@type': 'Answer', 'text': plain(a)}} for q, a in faq]})
        questions = '<section class="questions">\n    <h2>Questions</h2>\n' + ''.join(
            f'    <details><summary>{q}</summary><p>{a}</p></details>\n' for q, a in faq) + '  </section>'
    if page.get('howto'):
        found = step_list(page['body'])
        if found:
            data.append({'@context': 'https://schema.org', '@type': 'HowTo', 'name': plain(page['h1']),
                         'description': page['description'], 'inLanguage': lang,
                         'step': [{'@type': 'HowToStep', 'position': i + 1, 'name': name, 'text': text,
                                   'url': url} for i, (name, text) in enumerate(found)]})

    checked_line = page.get('checked_line', 'Last checked {checked}.').format(checked=page['checked'])
    links = page.get('bar') or [('alarm', '/otp-flood-what-to-do/', 'Being flooded now?')]
    links = list(links) + [('roomy', '/help/', 'Help')]
    heading, words = page.get('finale') or (
        'Quiet until it passes',
        'Free, about 460 KB, no ads and no internet access. The app switches sound off while the codes are flooding in, clears their alerts, and switches sound back on afterwards.')
    medium = page.get('medium') or page['path'].strip('/')
    cited = [tokens(s, page) if isinstance(s, str) else tuple(tokens(part, page) for part in s) for s in page['sources']]
    sources = '\n'.join('      ' + source_item(s) for s in cited)

    return head(title=page['title'], desc=page['description'], path=page['path'], lang=lang,
                kind='article', modified=modified, data=data) + f'''<body class="page">
{bar(links)}
<main class="wrap">
<article class="article column">
  {crumbs(trail)}
  <h1>{page['h1']}</h1>
  <p class="lede">{lede}</p>
  <p class="checked">{checked_line}</p>
{body}
  {questions}
  {share}
  {related(page, pages)}
  <div class="sources">
    <h2>Where this comes from</h2>
    <ul>
{sources}
    </ul>
  </div>
</article>
</main>
''' + finale(pages, medium, heading, words)


# ------------------------------------------------------------------------------------ the front page

def front_page(pages):
    desc = 'Getting SMS bombed? A free, open-source Android app that notices an OTP flood, switches the noise off and clears the alerts until it passes. Not an SMS bomber.'
    data = [{
        '@context': 'https://schema.org', '@type': 'WebSite', 'name': SITE, 'url': BASE,
        'description': desc, 'inLanguage': 'en', 'author': AUTHOR, 'publisher': AUTHOR,
    }, {
        '@context': 'https://schema.org', '@type': 'SoftwareApplication', 'name': SITE,
        'description': 'An Android app that notices a flood of one-time codes (SMS bombing), switches notification sound off while it lasts and clears the alerts. It cannot send anything and has no internet permission.',
        'operatingSystem': 'Android 8.0 and later', 'applicationCategory': 'UtilitiesApplication',
        'softwareVersion': app_version(), 'isAccessibleForFree': True,
        'offers': {'@type': 'Offer', 'price': '0', 'priceCurrency': 'INR'},
        'url': BASE, 'downloadUrl': PLAY, 'installUrl': PLAY, 'author': AUTHOR,
        'license': 'https://www.gnu.org/licenses/gpl-3.0.html', 'codeRepository': REPO,
        'image': BASE + OG['file'],
        'screenshot': [BASE + f'assets/screen-{n}.webp' for n in ('1-holding', '2-held', '3-quiet', '4-practice')],
    }]
    return head(title='Anti SMS Bomb: keep your phone quiet during an OTP flood', desc=desc, path='', data=data, front=True) + f'''<body>
{art('bubble')}
<div class="field field-holding stage">
  {bar([('alarm', '/otp-flood-what-to-do/', 'Being flooded now?'), ('roomy', '/help/', 'Help'), ('roomy', REPO, 'GitHub')])}
  <div class="wrap scene">
    <div class="words">
      <h1><span>Getting SMS bombed?</span> <span>Make your phone quiet again.</span></h1>
      <p class="lede">Anti SMS Bomb is a free Android app. When dozens of login codes hit your phone at once, it switches the noise off and clears the alerts until the flood has passed.</p>
      <div class="actions">
        <a class="button" href="{play('hero')}">Get it on Google Play</a>
        <a class="button quiet" href="{REPO}">See the source</a>
      </div>
      <p class="small">Free, about 460 KB, no ads. It cannot go online, and it has never sent a text in its life.</p>
    </div>
    <div class="mascot">
{HERO}    </div>
  </div>
</div>

<main>
  <div class="wrap">
    <div class="now">
      <p><strong>Is it happening to you right now?</strong> Start with what matters in the next ten minutes.</p>
      <a class="button" href="/otp-flood-what-to-do/">What to do right now</a>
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
      <div class="status" hidden><img src="/assets/icon-192.png" alt="" width="36" height="36"><div><strong>Holding an OTP flood</strong><span>1 OTP held so far. Calls still ring.</span></div></div>
      <ol class="shade"></ol>
      <p class="empty">No notifications. Press "Start practice flood".</p>
    </div>
  </section>

  <div class="wrap gap">
    <section class="field field-looking band flip hunt" id="send-button" data-hunt>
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
          <p><a href="/otp-flood-what-to-do/">Being flooded yourself? Start here.</a></p>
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
    <div class="shots" tabindex="0" role="group" aria-label="Screens of the app">
      <figure><img src="/assets/screen-1-holding.webp" alt="Silences an OTP flood while it lasts. The app's main screen reads: Holding a flood, 12 OTPs from 9 senders held so far, notification sounds are off, calls and alarms still ring." width="540" height="960" loading="lazy"></figure>
      <figure><img src="/assets/screen-2-held.webp" alt="Then shows you what it held. A flood's page lists 12 OTPs from 9 senders and who sent them, with the time each first arrived." width="540" height="960" loading="lazy"></figure>
      <figure><img src="/assets/screen-3-quiet.webp" alt="Stays out of the way until it is needed. The main screen reads: All quiet, 32 OTPs in the last hour, nothing unusual." width="540" height="960" loading="lazy"></figure>
      <figure><img src="/assets/screen-4-practice.webp" alt="Try it first with a harmless practice flood. The practice screen shows ten alerts: 4 let through, 6 held." width="540" height="960" loading="lazy"></figure>
    </div>
  </section>
{front_reading(pages)}</main>

''' + finale(pages, 'footer', 'Set it up on a quiet day', 'It takes one permission and about a minute. Then run the practice flood once in the app, so you know what it sounds like when it steps in.')


def front_reading(pages):
    """A short way from the front page into every content page, for people and for search engines."""
    order = list(KINDS)
    listed = sorted((p for p in pages if p['path'] != 'privacy/'),
                    key=lambda p: (FRONT_FIRST.index(p['path']) if p['path'] in FRONT_FIRST else len(FRONT_FIRST), order.index(p['kind'])))
    if len(listed) < 3:
        return ''
    items = ''.join(f'<li><a href="/{p["path"]}">{p["nav"]}</a><span>{p["summary"]}</span></li>' for p in listed)
    return f'''
  <section class="wrap gap reading">
    <h2>If you want to know more</h2>
    <ul>{items}</ul>
    <p><a href="/help/">All help and guides</a></p>
  </section>
'''


# ------------------------------------------------------------------------------------ the help index

def help_index(pages):
    desc = 'Every help page and guide about SMS bombing and OTP floods on this site: what to do during one, how to report it in India, how the attacks work and what the app does.'
    trail = [(SITE, ''), ('Help', 'help/')]
    groups, listed = '', []
    for kind, (heading, _) in KINDS.items():
        chosen = [p for p in pages if p['kind'] == kind and p['path'] != 'privacy/']
        if not chosen:
            continue
        listed += chosen
        items = ''.join(f'<li><a href="/{p["path"]}">{p["nav"]}</a><span>{p["summary"]}</span></li>' for p in chosen)
        groups += f'  <h2>{heading}</h2>\n  <ul class="index">{items}</ul>\n'
    data = [{
        '@context': 'https://schema.org', '@type': 'CollectionPage', 'name': 'Help and guides',
        'description': desc, 'url': BASE + 'help/', 'inLanguage': 'en',
        'isPartOf': {'@type': 'WebSite', 'name': SITE, 'url': BASE},
        'mainEntity': {'@type': 'ItemList', 'itemListElement': [
            {'@type': 'ListItem', 'position': i + 1, 'name': plain(p['nav']), 'url': BASE + p['path']} for i, p in enumerate(listed)]},
    }, crumbs_data(trail)]
    return head(title='Help with SMS bombing and OTP floods: Anti SMS Bomb', desc=desc, path='help/', data=data) + f'''<body class="page">
{bar([('alarm', '/otp-flood-what-to-do/', 'Being flooded now?')])}
<main class="wrap">
<article class="article column">
  {crumbs(trail)}
  <h1>Help and guides</h1>
  <p class="lede">If your phone is being flooded with one-time codes right now, start with <a href="/otp-flood-what-to-do/">what to do right now</a>. Everything else is here for when it is quiet.</p>
{groups}</article>
</main>
''' + finale(pages, 'help-index', 'Quiet until it passes', 'Free, about 460 KB, no ads and no internet access. The app switches sound off while the codes are flooding in, clears their alerts, and switches sound back on afterwards.')


# ------------------------------------------------------------------------------------ nothing here

def lost_page():
    return head(title='Nothing here: Anti SMS Bomb', desc='This page does not exist.', path='404.html', index=False) + f'''<body>
<div class="field field-looking lost">
  {bar([('alarm', '/otp-flood-what-to-do/', 'Being flooded now?')])}
  <main class="wrap words">
    <h1>Nothing here</h1>
    <p class="lede" style="margin-top:1rem;font-size:1.27rem;max-width:30rem">The squirrel has looked. There is no page at this address, and no send button either.</p>
    <div class="actions">
      <a class="button" href="/">Go to the front page</a>
      <a class="button quiet" href="/otp-flood-what-to-do/">What to do in a flood</a>
    </div>
  </main>
  <div class="mascot">
{art('looking')}  </div>
</div>
{scripts()}</body>
</html>
'''


# ------------------------------------------------------------------------------------ counting visits

def analytics():
    """The loader for PostHog, set to count without cookies or any storage in the browser.

    It starts only once the page has finished loading, so it costs the first paint nothing. Until
    then, and if it never loads, site.js's track() calls are held in a short list or dropped.

    The page view is sent by hand, once, instead of by the library's own capture_pageview. The
    library's own goes out alone at the first instant, to its old address (/e/), before its
    settings arrive and move everything else to /i/v0/e/. On 25 Dec 2026 page views sent that way
    were answered "Ok" but never showed up in the project, while batched events did. So the page
    view here waits for the settings and leaves with the batch."""
    key, host = ANALYTICS['key'], ANALYTICS['host'].rstrip('/')
    options = {
        'api_host': host,
        'cookieless_mode': 'always',
        'autocapture': True,
        'capture_pageview': False,
        'capture_pageleave': True,
        'disable_session_recording': True,
        'disable_surveys': True,
        'respect_dnt': True,
        'person_profiles': 'identified_only',
    }
    if ANALYTICS.get('ui_host'):
        options['ui_host'] = ANALYTICS['ui_host'].rstrip('/')
    stub = ('!function(t,e){var o,n,p,r;e.__SV||(window.posthog=e,e._i=[],e.init=function(i,s,a){function g(t,e){var o=e.split(".");'
            '2==o.length&&(t=t[o[0]],e=o[1]),t[e]=function(){t.push([e].concat(Array.prototype.slice.call(arguments,0)))}}'
            '(p=t.createElement("script")).type="text/javascript",p.crossOrigin="anonymous",p.async=!0,'
            'p.src=s.api_host.replace(".i.posthog.com","-assets.i.posthog.com")+"/static/array.js",'
            '(r=t.getElementsByTagName("script")[0]).parentNode.insertBefore(p,r);var u=e;for(void 0!==a?u=e[a]=[]:a="posthog",'
            'u.people=u.people||[],u.toString=function(t){var e="posthog";return"posthog"!==a&&(e+="."+a),t||(e+=" (stub)"),e},'
            'u.people.toString=function(){return u.toString(1)+".people (stub)"},'
            'o="init capture register register_once unregister opt_in_capturing opt_out_capturing has_opted_out_capturing '
            'identify reset get_distinct_id set_config debug".split(" "),n=0;n<o.length;n++)g(u,o[n]);e._i.push([i,s,a])},e.__SV=1)}'
            '(document,window.posthog||[]);')
    return f'''/* Counts visits and clicks without cookies and without identifying anyone. What it records is
   described at /privacy/. Written by tools/site/build.py from tools/site/analytics.json. */
{stub}
(function () {{
  'use strict';
  var waiting = [], ready = false;
  window.asbTrack = function (name, props) {{
    if (ready) {{ try {{ window.posthog.capture(name, props || {{}}); }} catch (e) {{ /* counting never breaks the page */ }} }}
    else if (waiting.length < 40) waiting.push([name, props]);
  }};
  function start() {{
    try {{
      var options = {json.dumps(options)};
      options.loaded = function (counter) {{
        if (ready) return;
        ready = true;
        // The library's first request goes to its old address until its settings have arrived,
        // a moment after it loads. The page view waits for that (four seconds at most), so that
        // it leaves in the same batch, to the same address, as every other event.
        var looks = 0;
        (function view() {{
          var settled = counter.analyticsDefaultEndpoint && counter.analyticsDefaultEndpoint !== '/e/';
          if (!settled && looks++ < 20) {{ window.setTimeout(view, 200); return; }}
          try {{ counter.capture('$pageview', {{ title: document.title }}); }} catch (e) {{ /* counting never breaks the page */ }}
        }})();
        waiting.splice(0).forEach(function (entry) {{ window.asbTrack(entry[0], entry[1]); }});
      }};
      window.posthog.init({json.dumps(key)}, options);
    }} catch (e) {{ /* counting never breaks the page */ }}
  }}
  function whenIdle() {{ (window.requestIdleCallback || function (run) {{ return window.setTimeout(run, 1500); }})(start, {{ timeout: 4000 }}); }}
  if (document.readyState === 'complete') whenIdle(); else window.addEventListener('load', whenIdle);
}})();
'''


# ------------------------------------------------------------------------------------ writing it out

def manifest():
    return json.dumps({
        'name': 'Anti SMS Bomb', 'short_name': 'Anti SMS Bomb',
        'description': 'Keeps your phone quiet during an OTP flood. This is its website; the app is on Google Play.',
        'start_url': '/', 'scope': '/', 'display': 'browser', 'lang': 'en',
        'theme_color': '#0f5a5c', 'background_color': '#fdfaf8',
        'icons': [
            {'src': '/assets/icon-192.png', 'sizes': '192x192', 'type': 'image/png', 'purpose': 'any'},
            {'src': '/assets/icon-512.png', 'sizes': '512x512', 'type': 'image/png', 'purpose': 'any'},
        ],
    }, indent=2) + '\n'


def check(path, page_html):
    assert '\u2014' not in page_html, f'{path}: no em dashes on the site'
    assert len(re.findall(r'<h1[ >]', page_html)) == 1, f'{path}: a page has exactly one h1'
    assert '[[' not in page_html, f'{path}: an unknown [[token]] was left in'


def main():
    skip_invalid = '--skip-invalid' in sys.argv
    pages = load_pages(skip_invalid)
    global HERO
    HERO = art('holding')

    # Everything in docs/ is written here, so a page that no longer exists does not linger.
    keep = {'CNAME', '.nojekyll'}
    for entry in DOCS.iterdir():
        if entry.name in keep:
            continue
        shutil.rmtree(entry) if entry.is_dir() else entry.unlink()
    shutil.copytree(SRC / 'static', DOCS, dirs_exist_ok=True)

    (DOCS / 'assets' / 'site.css').write_text(styles())
    (DOCS / 'assets' / 'site.js').write_text(smaller((SRC / 'site.js').read_text()))
    if ANALYTICS:
        (DOCS / 'assets' / 'count.js').write_text(analytics())
    (DOCS / 'manifest.webmanifest').write_text(manifest())
    (DOCS / (INDEXNOW_KEY + '.txt')).write_text(INDEXNOW_KEY)

    out = {'index.html': front_page(pages), 'help/index.html': help_index(pages), '404.html': lost_page()}
    for page in pages:
        out[page['path'] + 'index.html'] = content_page(page, pages)
    for path, page_html in out.items():
        check(path, page_html)
        target = DOCS / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(page_html)
        print(f'{path}: {len(page_html):,} bytes')

    newest = max([FRONT_MODIFIED] + [iso(p['checked']) for p in pages])
    listed = [('', FRONT_MODIFIED), ('help/', newest)] + [(p['path'], iso(p['checked'])) for p in pages]
    (DOCS / 'sitemap.xml').write_text(
        '<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'
        + ''.join(f'  <url><loc>{BASE}{path}</loc><lastmod>{when}</lastmod></url>\n' for path, when in listed) + '</urlset>\n')
    (DOCS / 'robots.txt').write_text(f'User-agent: *\nAllow: /\n\nSitemap: {BASE}sitemap.xml\n')
    print(f'{len(out)} pages, {len(listed)} in the sitemap, counting {"on" if ANALYTICS else "off"}')


HERO = ''

if __name__ == '__main__':
    main()
