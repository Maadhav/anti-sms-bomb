# Anti SMS Bomb: product direction

Written for version 1.0.0, December 2026. This replaces the notes from the 0.x prototypes.

## The problem

An "SMS bomber" takes a phone number and calls the public "send OTP" endpoint of hundreds of
services. The victim gets genuine one-time codes from dozens of real brands at once: public
reports describe 100 or more in a minute, floods of 5 to 40 minutes, and waves that return through
the day. Because the messages are real and from registered senders, spam filters and DND do not
stop them. The harm is noise, an unusable phone, and a real message buried in the pile.

A phone app cannot stop the messages being sent. What it can do is notice the flood quickly,
keep the phone quiet while it lasts, keep the shade clean, and say afterwards what happened.

## Three ways to build it, and the one chosen

| | Beside the SMS app (chosen) | Be the default SMS app | Notification listener counting every alert (0.1 to 0.3) |
|---|---|---|---|
| Silences a flood | Yes, from the message after the one that tips the rule; with SMS access usually from the tipping message itself | Yes, from the tipping message | No: dismissed each alert after it had already rung |
| Keeps the inbox clean | No | Yes | No |
| Covers WhatsApp | Yes | No | Yes |
| Keeps RCS, MMS, backup, search | Yes | No: all must be rebuilt or lost | Yes |
| Risk if it has a bug | A flood is not silenced | Texts are lost | Chats are dismissed |
| Tells OTPs from chat | Yes | Yes | No |

The default-SMS-app route is the stronger tool on two points only: the flood never reaches the
inbox, and silence starts one message earlier. It costs the user their messaging app, does nothing
for WhatsApp, and makes every text on the phone depend on this app. The 0.4.0 prototype showed the
risk: while it held the SMS role it would have discarded every incoming text, because a missing
permission made it believe it was not the default app. Version 1.0.0 therefore runs beside the
SMS app, and the 0.4.0 inbox, composer and quarantine were removed.

A full SMS-app mode remains possible as a later, separate piece of work. The rule engine and
classifier are shared and know nothing about where messages come from, so it would be a third
input, not a rewrite. It should only ship as a complete messaging app.

## How 1.0.0 works

- **Rule.** A flood is several OTPs from several different senders in a short window. Sender
  variety is the signal: two or three sign-ins in a row never reach four senders.

  | Level | OTPs | Senders | Window | Or this many from anyone |
  |---|---|---|---|---|
  | Early | 3 | 3 | 5 min | 5 |
  | Balanced (default) | 5 | 4 | 2 min | 8 |
  | Heavy floods only | 8 | 6 | 1 min | 12 |

  A flood stays open until 5 minutes pass without an OTP. For 24 hours after one that ran its
  course the app uses Early. Stopping a flood by hand does not arm that.

- **Two inputs, one count.** Alerts from the SMS app and WhatsApp are the primary input. Incoming
  texts are optional. When texts are read they decide what counts, and each alert follows the
  verdict of its own text; they are matched by the message's timestamp, which the alert carries.

- **Hidden content.** Android 15 and later hide the content of alerts the system thinks are
  sensitive. In testing that was most messages containing a number, not just OTPs. So a hidden
  alert that no text confirmed is weak evidence: readable OTPs alone are judged by the chosen
  rule, and all alerts together by a stricter one (Balanced: 8 from 6 conversations in 2 minutes). With SMS access the app reads the text itself
  and the normal rule applies. The app never works around the hiding.

- **Actions.** Sound and vibration are switched off through the notification listener for as long
  as flood OTPs keep arriving, and for 45 seconds after the last. Held alerts are cleared 6 seconds
  after they are posted, because Android records faster dismissals by listeners as a warning sign.
  Google Messages posts every unread conversation's alert again whenever a new text arrives, so
  the app remembers which alerts it has handled and clears a flood's alerts again if they return.

- **Record.** Sender and time of each OTP, 30 days, on the phone only. No message text.

## Known limits

- The first few OTPs of a flood ring. With alerts only, so does the one that tips the rule.
- While sound is off, every app's notifications are silent, including a genuine bank alert.
  Calls and alarms are not affected.
- Held alerts can still slide in at the top of the screen for a few seconds, and a paired watch
  may still buzz.
- With Google Messages the shade is only clean once the flood slows: it re-posts unread alerts on
  every new text, and each must be visible for 5 seconds before it can be cleared again.
- The inbox still fills up. (Google Messages can delete OTPs after 24 hours: Messages settings,
  message organisation.)
- On unseen wording the classifier caught 85 to 88 percent of OTPs in three blind tests, with
  about 2 percent false alarms in the last. That is ample for spotting a flood, which needs five
  hits among dozens, but single messages will be misjudged now and then.
- Without SMS access on Android 15+, a burst of 8 or more number-bearing messages from 6 or more
  conversations in 2 minutes is treated as a flood whatever the messages say.
- Not verified: real WhatsApp OTP alerts (only synthetic alerts on that code path), SMS apps other
  than Google Messages, Android 16 and 17 devices, and sound on a physical speaker.

## Decisions made since

1. **Distribution.** Google Play carries the build without SMS reading (live since 14 December
   2026). The full build, with optional SMS reading, is published on GitHub. In India Play
   Protect blocks sideloading of apps that declare a notification listener or SMS permissions,
   so Play stays the practical route there.
2. **Application ID and signing.** The ID is `io.codedecoders.antismsbomb`, permanent on Play.
   Play App Signing holds the release key; the upload key is kept outside the repository.
3. **Source.** Published under GPL-3.0-or-later.
4. **Languages.** English only for now. All interface text is in `res/values/strings.xml`.
5. **Protect lists (1.0.2, 27 December 2026).** The owner's decision, after it was the most asked
   for thing when the app was shown on Reddit. Bombing websites' "protect my number" forms cannot
   be filled in automatically (several sit behind a CAPTCHA) and the app has no internet
   permission, so the app explains the trade, asks for an "I understand", and opens the website's
   page of forms in the person's browser as a custom tab. The list of forms is kept on the website
   only. The app never asks for, stores or sends a phone number.

## Decisions still open

1. **SMS reading on Play.** Asking Google for the SMS-permission exception ("spam detection and
   blocking") so the Play build can read texts where Android hides alert content.
2. **Full SMS-app mode.** Whether to build it as a second phase. Not as a partial inbox.
