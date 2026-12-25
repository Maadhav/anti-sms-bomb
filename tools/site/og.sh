#!/bin/sh
# Draws the picture that link previews show (1200 x 630) from the same squirrel scene as the front
# page, and saves it as tools/site/static/assets/og.png. Run it when the headline or the scene
# changes, then rebuild. Needs Google Chrome and ImageMagick; uses a throwaway Chrome profile.
set -e
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
python3 - "$ROOT" "$WORK" <<'PY'
import pathlib, sys
root, work = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
site = root / 'tools' / 'site'
fonts = (site / 'static' / 'assets').as_uri()
art = (site / 'art' / 'holding.svg').read_text()
(work / 'og.html').write_text(f'''<!doctype html><meta charset="utf-8">
<style>
@font-face {{ font-family: "Baloo 2"; src: url("{fonts}/baloo2.woff2") format("woff2"); font-weight: 600 800; }}
@font-face {{ font-family: "Mukta"; src: url("{fonts}/mukta-semibold.woff2") format("woff2"); font-weight: 600; }}
html, body {{ margin: 0; width: 1200px; height: 630px; overflow: hidden; }}
body {{ background: #0f5a5c; color: #fff; position: relative; --hill: #0b4a4d; font-family: "Baloo 2"; }}
.words {{ position: absolute; left: 72px; top: 56px; width: 600px; z-index: 2; }}
.name {{ font: 700 34px/1 "Baloo 2"; display: flex; align-items: center; gap: 16px; }}
.name img {{ width: 56px; height: 56px; border-radius: 15px; }}
h1 {{ margin: 44px 0 0; font: 800 80px/0.98 "Baloo 2"; letter-spacing: -1.5px; }}
h1 span {{ display: block; }}
h1 span + span {{ margin-top: 12px; }}
.site {{ position: absolute; left: 72px; bottom: 30px; font: 600 30px/1 "Mukta"; color: #d9eeea; z-index: 2; }}
.site b {{ font: 700 32px/1 "Baloo 2"; color: #fff; margin-left: 10px; }}
.art {{ position: absolute; right: -10px; bottom: 0; width: 620px; overflow: visible; }}
.art .drop {{ transform: translate(var(--x), var(--rest)) rotate(var(--r)) scale(var(--s)); opacity: var(--o); }}
/* Nothing bright behind the words. */
.art .rain-far .drop {{ opacity: calc(var(--o) * 0.8); }}
</style>
<div class="words">
  <div class="name"><img src="{fonts}/icon-192.png" alt="">Anti SMS Bomb</div>
  <h1><span>This is not an<br>SMS bomber.</span><span>It is for the<br>other end.</span></h1>
</div>
<div class="site">A free Android app for OTP floods. <b>antismsbomb.xyz</b></div>
{art}''')
PY
"$CHROME" --headless=new --user-data-dir="$WORK/profile" --hide-scrollbars --force-device-scale-factor=1 \
    --window-size=1200,630 --virtual-time-budget=3000 --screenshot="$WORK/og-full.png" "file://$WORK/og.html" >/dev/null 2>&1
magick "$WORK/og-full.png" -strip -colors 160 -define png:compression-level=9 "PNG8:$ROOT/tools/site/static/assets/og.png"
ls -la "$ROOT/tools/site/static/assets/og.png" | awk '{print $5 " bytes  " $9}'
