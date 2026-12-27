# Anti SMS Bomb: handoff

Android app (framework-only Java, no AndroidX, no Gradle needed) that detects OTP floods ("SMS
bombing") and silences and clears them while running beside the phone's own SMS app and WhatsApp.
Version 1.0 is a full rebuild of the 0.x prototypes. Read `README.md` for what it does and
`PRODUCT-DIRECTION.md` for why it is built this way; `VERIFICATION.txt` records what was tested.

## Hard rules

- Never test with real bombing tools, never call any service's OTP endpoint, never send messages
  to other people. Use `tools/e2e.py` (synthetic alerts and texts) or the emulator's `adb emu sms send`.
- The app must never delete, block or store message text. No internet permission, no analytics.
  The only data that reaches the developer is a report of one flood's numbers that a person chooses
  to send from their own email app (`Report.java`). Never add message text, codes, sender names or
  phone numbers to it, and never collect anything about a person without showing it to them first.
- Do not read around Android's hiding of OTP alert content (for example via `tickerText`). A
  hidden alert is treated as hidden.
- The app's ID is `io.codedecoders.antismsbomb` (chosen by the owner on 2026-12-14 for Google
  Play; permanent once uploaded). The Java package stays `dev.quietguard`, so components are
  addressed as `io.codedecoders.antismsbomb/dev.quietguard.GuardService`. Do not rename either:
  the ID is the app's identity on Play, and the listener's class name is what a user's
  notification-access grant is tied to.
- The repository is public. Never commit account IDs, device addresses, signing material or the
  maintainer's private notes (`store/PUBLISHING.md`, `store/submission/`, `marketing/` are ignored
  by git for that reason).
- The default-SMS-app mode of 0.4.0 was removed on purpose (it would have dropped every incoming
  text). Do not bring it back as a partial inbox; see PRODUCT-DIRECTION.md.

## Build and test

```sh
tools/test.sh                      # 50 JUnit tests on the pure core, plain javac
tools/lint.sh                      # Android lint without Gradle (0 errors expected)
python3 build-local.py             # tests + artifacts/Anti-SMS-Bomb-v<version>.apk
python3 build-local.py --debug     # debuggable, with adb test hooks (app/src/debug)
python3 build-local.py --play      # no SMS permission or receiver at all
ANDROID_SERIAL=<device> python3 tools/e2e.py [--audible] [scenario ...]
tools/dev.sh build|shot FILE|texts|send ACTION [extras]|state
```

- Toolchain lives in `~/.cache/quietguard-build` (JDK 17, SDK 35 build-tools, platform-tools,
  emulator, an Android 15 Google APIs image, JUnit jars, debug keystore).
- Version, SDK levels and the app ID are read from `app/build.gradle`. Target and compile SDK are
  36 (Play's requirement for new apps since 2026-08-31).
- Gradle works too and is what store releases use (needs `JAVA_HOME` and `ANDROID_HOME` pointing
  into the toolchain folder): `./gradlew :app:bundlePlayRelease` for Play (no SMS reading; wording
  overrides in `app/src/play/res`), `:app:assembleFullRelease` for the full app. Release builds
  are signed with the upload key named in `~/.config/anti-sms-bomb/signing.properties`.
  The listing text, privacy policy and data-safety answers are in `store/`; store graphics and
  the copies F-Droid reads are in `fastlane/metadata/`. The maintainer's release notes
  (`store/PUBLISHING.md`) are kept out of the repository.
- Emulator: `tools/emulator.sh fresh` wipes and boots AVD `asb36` (Android 16), installs the debug
  build and grants what the tests need. If the system image and the emulator are not on disk, get
  them with:
  `sdkmanager "emulator" "system-images;android-36;google_apis;arm64-v8a"` then
  `avdmanager create avd -n asb36 -k "system-images;android-36;google_apis;arm64-v8a" -d pixel_6`
  and set `disk.dataPartition.size=2G` in the AVD's config.ini. Emulator images hide OTP alert
  content the way real Pixels do, so that is where the hidden-content path and real SMS are tested.
  Do not run builds or other heavy jobs while a suite runs: the scenarios are timing-sensitive.
  With two devices attached set `ANDROID_SERIAL`.
- The e2e script grants the app the adb-only app-op `RECEIVE_SENSITIVE_NOTIFICATIONS` for most
  scenarios and restores the default afterwards. The op only takes effect when the listener
  rebinds, so the script restarts the app's process.

## How it works (where to look)

- `core/BurstEngine`: the rule. `core/OtpClassifier`: is this text an OTP (regex tiers; three
  labelled corpora in `app/src/test/resources`). `core/Sender`: DLT header to name and key.
- `Guard`: the orchestrator, main thread only. Inputs: `GuardService` (alerts) and `SmsReceiver`
  (texts, optional permission). Read its class comment first.
- Things learned on real devices that the code depends on:
  - Google Messages re-posts the alert of every unread conversation whenever a new text arrives,
    including alerts this app cleared. Alerts are therefore identified by key + message time,
    remembered in the `known_alert` table, and a flood's alerts are cleared again when they return.
  - Its alerts can arrive seconds late and out of order, so a text is matched to its alert by the
    message time the alert carries (`Notification.when`), never by arrival order.
  - Android's sensitive-content hiding covers most messages with a number in them, and it
    re-posts an alert when it hides it. Hidden alerts not confirmed by a text are weak evidence:
    `BurstEngine` judges readable OTPs by `Settings.rule` and everything together by the stricter
    `Settings.blindRule`.
  - A listener cannot cancel a snoozed notification, so snoozing held alerts is not an option:
    they would all come back, with sound, when the snooze ran out.
  - After the app's process is killed Android can take from one second to over a minute to
    reconnect the listener (the delay grows with repeated kills). Alerts posted in that gap are
    treated as old when it reconnects.
  - Android shows at most 50 notifications per app and sheds updates above about 5 a second.
    Past that the SMS app's new alerts are dropped by the system and the listener never sees them;
    texts (with SMS access) still arrive. The emulator hits this after a few real-SMS test runs
    because unread conversations pile up: restart it with `-wipe-data` (the e2e script says so).
  - `requestListenerHints(HINT_HOST_DISABLE_NOTIFICATION_EFFECTS)` does mute other apps'
    notification sound and is dropped by Android if the process dies.
  - Clearing an alert under 5 seconds after its post notes the app-op
    `RAPID_CLEAR_NOTIFICATIONS_BY_LISTENER`; hence `CLEAR_DELAY_MS`.
- UI: one activity, screens rebuilt from code (`*Screen`, `Ui`, `TapeView`, `MascotView`). An
  earlier design (indigo and marigold, condensed type, rows and hairlines) was rejected as too
  plain; the direction is "friendly and illustrated": an Indian palm squirrel mascot with one pose per
  state (`Mascot.java` holds the geometry; `tools/icongen/IconGen.java` regenerates the icon
  drawables from it), a pista green / teal / plum palette, Baloo 2 headings and Mukta text (both
  OFL, bundled), rounded panels and pill buttons. Settings has an Appearance switch (System,
  Light, Dark). A first install opens on `WelcomeScreen`, one question about what the person wants
  the app for; "I want to send a flood" leads to `DetourScreen`, a deliberately slow minute that ends
  by saying the app cannot send anything (timing in `core/Detour`). People who update, or who have
  already granted notification access, are never asked. A finished flood's screen offers a rating
  (Play build) or a GitHub star (full build), sharing, and the emailed report. `ProtectScreen`
  (from Home and from a finished flood) explains bombing websites' "protect my number" lists, asks
  for an "I understand", and opens the website's page of those forms in the browser as a custom
  tab (`MainActivity.openProtectLists`); the app holds no list of such sites and never asks for a
  phone number. All text is in
  `res/values/strings.xml`; the Play build's wording overrides are in
  `app/src/play/res/values/strings.xml` and must be kept in step when those strings change.

## The website

https://antismsbomb.xyz/ is the app's site, served by GitHub Pages from `docs/` (`docs/CNAME`): a
front page, help pages for people in the middle of a flood, and guides. `docs/` is generated output
and is committed; do not edit it by hand (the build empties and rewrites it). Rebuild it with
`tools/site/build.sh`, then run `python3 tools/site/check.py`:

- `tools/site/pages/<name>.py`: one content page each, as a `PAGE` dict (`path`, `title`,
  `description`, `h1`, `lede`, `kind` of `help`, `guide` or `developers`, `nav`, `summary`, `body`,
  `sources`, `checked`, and optionally `faq`, `region`). The format is described in full at
  `load_pages` in `build.py`. A page that breaks a rule stops the build; `--skip-invalid` leaves it out.
- `tools/site/build.py`: the front page, the help index (`/help/`), the not-found page, and
  everything shared: head tags, structured data (WebSite, SoftwareApplication, Article,
  BreadcrumbList, FAQPage, HowTo), breadcrumbs, related pages, footer, sitemap, manifest.
- `tools/site/SiteArt.java` draws the squirrel's scenes from `Mascot.java` (through reflection, so
  the app's code is not touched) into `tools/site/art/`, split into the parts that move.
- `tools/site/site.css` is the stylesheet, including all the motion (transforms and opacity only,
  none of it for someone who asked for less motion). It is put inside every page; the part marked
  `front-page-only` is left out of the others.
- `tools/site/site.js` is the site's own script: it rests a picture's motion while it is off
  screen, runs the practice flood and the search for the send button, and reports presses.
- `tools/site/static/` holds files copied as they are (fonts, icons, screenshots). `tools/site/og.sh`
  redraws the link-preview picture (`assets/og.png`) when the headline or the scene changes.
- `tools/site/check.py` reads the built site for broken links, headings out of order, missing alt
  text, structured data that does not parse, and bad or repeated titles and descriptions.
- `tools/site/indexnow.sh` tells Bing and the other IndexNow search engines that pages changed;
  run it after a change is live. Google reads `sitemap.xml` (submitted in Search Console).

Counting visits: `tools/site/analytics.json` (a public, write-only PostHog project key) makes the
build write `assets/count.js`, which loads PostHog after the page has finished loading, in its
cookieless mode: no cookies, no browser storage, session recording and surveys off, Do Not Track
respected. `site.js` sends named events (`play_click`, `source_click`, `help_click`,
`practice_started`, `practice_finished`, `send_button_search_started`,
`send_button_search_finished`, `step_ticked`, `whatsapp_share`, `faq_opened`,
`protect_form_opened`). Without that file
the site loads nothing from other websites. Whatever the site says about itself in the footer and
on `/privacy/` must match what `count.js` really does. This is the website only: the app itself
still has no internet permission and no analytics.

Rules for help pages: every factual claim has a source linked at the foot of the page and
quotations are word for word; each page carries a "last checked" date; never promise that the app
stops, blocks or prevents a flood; safety advice (never share a code, check the bank, 1930 and
cybercrime.gov.in in India) comes before the app. No em dashes in site copy (the build refuses
them). The site has no framework.

`/sms-bomber-protect-list/` is the one page that links to websites offering bombing tools, at the
owner's decision of 2026-12-27: only to their "protect my number" forms, never to a tool, with
`rel="nofollow noopener noreferrer"`. The app's Protect lists screen opens this page in the
person's browser, so the list can change without an app release and the app stays offline. Forms
are read, never submitted to, and no bombing tool is run to test a list.

## Reference devices

- Nothing Phone (1), Android 15, Google Messages as the SMS app. It has no notification assistant,
  so alerts arrive readable there.
- Emulator images (Android 15 and 16, Google APIs) hide OTP alert content and take real SMS.

## Open items

See "Decisions still open" in PRODUCT-DIRECTION.md. Unverified areas are listed in
VERIFICATION.txt.
