#!/bin/sh
# Tells the search engines that take IndexNow (Bing, Yandex, Seznam, Naver and others) that the
# site's pages have changed. Run it after a change is live. Google does not use IndexNow; it reads
# the sitemap. The key is published at https://antismsbomb.xyz/<key>.txt by build.py.
set -e
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
HOST=antismsbomb.xyz
KEY=$(sed -n "s/^INDEXNOW_KEY = '\(.*\)'/\1/p" "$ROOT/tools/site/build.py")
URLS=$(sed -n 's|.*<loc>\(.*\)</loc>.*|"\1"|p' "$ROOT/docs/sitemap.xml" | paste -sd, -)
BODY="{\"host\":\"$HOST\",\"key\":\"$KEY\",\"keyLocation\":\"https://$HOST/$KEY.txt\",\"urlList\":[$URLS]}"
echo "$BODY"
curl -sS -m 30 -o /dev/null -w "IndexNow answered %{http_code}\n" -X POST "https://api.indexnow.org/indexnow" \
    -H "Content-Type: application/json; charset=utf-8" --data "$BODY"
