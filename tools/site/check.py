#!/usr/bin/env python3
"""Reads the built site in docs/ and reports what a search engine or a screen reader would trip on:
broken links between pages, headings out of order, pictures with no description, structured data
that does not parse, and titles or descriptions that are missing, repeated or the wrong length.
Run it after tools/site/build.sh. It exits with an error if anything is wrong."""
import json
import pathlib
import re
import sys

DOCS = pathlib.Path(__file__).resolve().parents[2] / 'docs'
problems, titles, descriptions = [], {}, {}
pages = sorted(DOCS.rglob('*.html'))
for file in pages:
    name = str(file.relative_to(DOCS))
    text = file.read_text()
    body = re.sub(r'<(script|style)\b.*?</\1>', '', text, flags=re.S)

    def bad(message):
        problems.append(f'{name}: {message}')

    title = re.search(r'<title>(.*?)</title>', text, flags=re.S)
    desc = re.search(r'<meta name="description" content="(.*?)">', text, flags=re.S)
    indexed = 'content="noindex"' not in text
    if not title or not title.group(1).strip():
        bad('no title')
    elif indexed:
        titles.setdefault(title.group(1), []).append(name)
        if len(title.group(1)) > 70:
            bad(f'title is {len(title.group(1))} characters; search results cut it at about 60')
    if not desc:
        bad('no description')
    elif indexed:
        descriptions.setdefault(desc.group(1), []).append(name)
        if not 70 <= len(desc.group(1)) <= 200:
            bad(f'description is {len(desc.group(1))} characters')
    if indexed and '<link rel="canonical"' not in text:
        bad('no canonical link')
    if not re.search(r'<html lang="[a-zA-Z-]+">', text):
        bad('no language on <html>')

    levels = [int(n) for n in re.findall(r'<h([1-6])[ >]', body)]
    if levels.count(1) != 1:
        bad(f'{levels.count(1)} h1 headings')
    for before, after in zip(levels, levels[1:]):
        if after > before + 1:
            bad(f'heading jumps from h{before} to h{after}')
            break
    for landmark in ('<main', '<nav', '<footer'):
        if landmark not in body and name != '404.html':
            bad(f'no {landmark}> landmark')
    if '<main' not in body:
        bad('no <main> landmark')
    for image in re.findall(r'<img\b[^>]*>', body):
        if ' alt=' not in image:
            bad('an image has no alt text')
        if ' width=' not in image or ' height=' not in image:
            bad('an image has no width and height, so the page jumps as it loads')
    for words in re.findall(r'<a\b[^>]*>(.*?)</a>', body, flags=re.S):
        said = re.sub(r'<[^>]+>', '', words).strip().lower()
        if said in ('here', 'click here', 'link', 'this', 'more', 'read more'):
            bad(f'a link says only "{said}"')

    for block in re.findall(r'<script type="application/ld\+json">(.*?)</script>', text, flags=re.S):
        try:
            data = json.loads(block)
            if '@type' not in data or '@context' not in data:
                bad('structured data without @type or @context')
        except ValueError as error:
            bad(f'structured data does not parse: {error}')

    for target in re.findall(r'(?:href|src)="(/[^"#?]*)', text):
        if target.startswith('//'):
            continue
        path = DOCS / target.lstrip('/')
        if target.endswith('/'):
            path = path / 'index.html'
        if not path.exists():
            bad(f'points at {target}, which does not exist')

for kind, seen in (('title', titles), ('description', descriptions)):
    for value, files in seen.items():
        if len(files) > 1:
            problems.append(f'same {kind} on {", ".join(files)}')

sitemap = (DOCS / 'sitemap.xml').read_text()
for file in pages:
    name = str(file.relative_to(DOCS))
    if name == '404.html':
        continue
    url = 'https://antismsbomb.xyz/' + name.replace('index.html', '')
    if f'<loc>{url}</loc>' not in sitemap:
        problems.append(f'{name}: not in sitemap.xml')

print(f'{len(pages)} pages checked')
for problem in problems:
    print('  ' + problem)
sys.exit(1 if problems else 0)
