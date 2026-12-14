#!/usr/bin/env python3
"""End-to-end checks on a connected phone or emulator, using only synthetic events.

Needs the debug build installed (python3 build-local.py --debug) and notification access granted.
Nothing is sent to anyone: alerts are posted locally with "cmd notification post" and texts are
simulated through the debug receiver. Run:  python3 tools/e2e.py [scenario ...]
With more than one device attached, set ANDROID_SERIAL.

Android 15+ may hide the content of the test alerts from the app, exactly as it does for real ones.
Most scenarios are about what the app does with alerts it can read, so for the run the script lets
the app see them (an app-op only adb can set) and puts that back afterwards. Hidden content is
tested deliberately, with alerts that carry Android's placeholder text. On an emulator two more
scenarios inject real SMS, with Android's real hiding left on.

Pass --audible to also prove silence from Android's own alert log. That needs the notification
volume above zero, so the script raises it to the lowest step for the run and restores it after.
"""
import os, re, shlex, subprocess, sys, time

ADB = os.path.expanduser('~/.cache/quietguard-build/android-sdk/platform-tools/adb')
PKG = 'io.codedecoders.antismsbomb'   # the app's ID
CODE = 'dev.quietguard'              # the Java package its classes live in
PLACEHOLDER = 'Sensitive notification content hidden'
results = []


def adb(*args, check=True):
    done = subprocess.run([ADB, *args], capture_output=True, text=True, errors='replace')
    if check and done.returncode != 0:
        raise RuntimeError(f'adb {args}: {done.stderr.strip()}')
    return done.stdout


def sh(command):
    return adb('shell', command, check=False)


def send(action, **extras):
    parts = ['am', 'broadcast', '-n', f'{PKG}/{CODE}.DebugReceiver', '-a', f'{CODE}.debug.{action}']
    for key, value in extras.items():
        if isinstance(value, bool): raise ValueError('use strings')
        flag = '--ei' if isinstance(value, int) and key != 'ms' else '--el' if key == 'ms' else '--es'
        parts += [flag, key, str(value)]
    sh(' '.join(shlex.quote(p) for p in parts))


_asked = 0


def state():
    """Asks the app to print its state and reads the answer from the log, leaving the log intact."""
    global _asked
    _asked += 1
    token = f'q{os.getpid()}x{_asked}'
    send('STATE', token=token)
    for _ in range(25):
        time.sleep(0.15)
        for line in reversed(adb('logcat', '-d', '-s', 'AsbState:I').splitlines()):
            if f'token={token}' in line:
                text = line.split('AsbState: ', 1)[1]
                return dict(pair.split('=', 1) for pair in text.split())
    raise RuntimeError('the app did not answer; is the debug build installed?')


def post(tag, sender, text, title=None):
    """Posts one alert as adb's shell. With title set, posts a plain alert instead of a conversation."""
    if title is None:
        command = ['cmd', 'notification', 'post', '-S', 'messaging', '--conversation', sender,
                   '--message', f'{sender}:{text}', tag, 'x']
    else:
        command = ['cmd', 'notification', 'post', '-t', title, tag, text]
    sh(' '.join(shlex.quote(p) for p in command))


def text_message(sender, body):
    send('SMS', sender=sender, body=body)


def shade():
    """Tags of the test alerts currently in the notification shade."""
    return sorted(set(re.findall(r'com\.android\.shell\|2020\|([^|]+)\|2000', sh('cmd notification list'))))


def clear_shade():
    send('CLEAR_SHELL')
    time.sleep(0.4)


_seeing_hidden = None


def see_hidden_content(allowed):
    """Lets the app read alerts Android would hide (True), or restores Android's default (False).

    Android decides this when it connects the listener, so the app's process is restarted to make
    the change take effect. That also wipes the in-memory test settings; reset() puts them back.
    """
    global _seeing_hidden
    if _seeing_hidden == allowed:
        return
    _seeing_hidden = allowed
    sh(f'appops set {PKG} RECEIVE_SENSITIVE_NOTIFICATIONS ' + ('allow' if allowed else 'default'))
    restart_app()


def restart_app():
    sh(f'run-as {PKG} sh -c "kill -9 $(pidof {PKG})"')
    time.sleep(0.5)
    wait_for_listener()


def on_emulator():
    """True when the device these commands reach is an emulator."""
    return sh('getprop ro.kernel.qemu').strip() == '1' or sh('getprop ro.boot.qemu').strip() == '1'


def wait_for_listener(seconds=90):
    """Android reconnects the listener some time after the app's process is killed; wait for it."""
    deadline = time.time() + seconds
    while time.time() < deadline:
        try:
            if state().get('listener') == 'true':
                return
        except RuntimeError:
            pass
        time.sleep(1)
    raise RuntimeError('the notification listener did not reconnect')


def real_text(sender, body):
    """Injects a real SMS through the emulator's modem. The SMS app receives it like any other."""
    adb('emu', 'sms', 'send', sender, body, check=False)


def messages_alerts():
    """Conversation ids of the real SMS-app alerts in the shade."""
    return re.findall(r'incoming_message:(\d+)\|', sh('cmd notification list'))


def audible_real_since_mark():
    return audible(adb('logcat', '-b', 'events', '-d'), r'0\|[^|]*messaging\|\d+\|[^|]*incoming_message:(\d+)\|\d+')


def hints():
    found = re.search(r'mListenerHints: (\d+)', sh('dumpsys notification'))
    return int(found.group(1)) if found else -1


def audible(log, key_pattern):
    """Alerts Android logged as having made a sound or vibration.

    Android 15 logs an alert only when it buzzed or beeped. Android 16 logs every alert, with the
    buzz and beep fields at 0 for the silent ones, so the fields are what is read here."""
    made_noise = []
    for found in re.finditer(r'notification_alert: \[' + key_pattern + r'[^,\]]*,(\d+),(\d+)', log):
        if found.group(2) == '1' or found.group(3) == '1':
            made_noise.append(found.group(1))
    return made_noise


def audible_since_mark():
    """Tags of the test alerts that made a sound or vibration since the event log was cleared."""
    return audible(adb('logcat', '-b', 'events', '-d'), r'0\|com\.android\.shell\|2020\|([^|]+)\|2000')


def check(name, condition, detail=''):
    results.append((name, bool(condition), detail))
    print(('  ok   ' if condition else '  FAIL ') + name + (f'   [{detail}]' if detail and not condition else ''))


def reset(mode='counted', sms='off', quiet=12000, level=1):
    send('RESET'); send('SHELL', mode=mode); send('SMSMODE', mode=sms); send('QUIET', ms=quiet); send('LEVEL', level=level)
    clear_shade()
    adb('logcat', '-b', 'events', '-c')
    time.sleep(0.5)


SENDERS = ['VM-SWIGGY', 'JD-ZOMATO-S', 'AX-AMAZON', 'VK-FLPKRT-S', 'JM-MEESHO', 'BP-PAYTMB-T', 'AD-UBERIN', 'VM-OLACAB',
           'JK-MYNTRA-S', 'TM-BIGBSK']


def otp(i):
    return f'Your OTP for login is {482900 + i}. Do not share it with anyone.'


# ---------------------------------------------------------------- scenarios

def flood_from_alerts(audible=False):
    """Ten OTP alerts from ten senders, about a second apart, seen only as notifications."""
    reset()
    for i in range(8):
        post(f'f{i}', SENDERS[i], otp(i)); time.sleep(1)
    s = state()
    check('flood detected on the 5th OTP', s['holding'] == 'true' and s['held'] == '4', str(s))
    check('four senders held', s['senders'] == '4', s['senders'])
    check('Android was asked to silence notifications', hints() == 2, str(hints()))
    check('all eight alerts still shown before the clearing delay', len(shade()) >= 5, str(shade()))
    for i in (8, 9):
        post(f'f{i}', SENDERS[i], otp(i)); time.sleep(0.5)
    time.sleep(8)
    left = shade()
    check('held alerts cleared from the shade', left == ['f0', 'f1', 'f2', 'f3'], str(left))
    if audible:
        rang = audible_since_mark()
        check('only alerts before the flood made a sound', set(rang) <= {'f0', 'f1', 'f2', 'f3', 'f4'} and len(rang) >= 4, str(rang))
    ops = sh(f'appops get {PKG} RAPID_CLEAR_NOTIFICATIONS_BY_LISTENER')
    recent = re.search(r'time=\+(?:(\d+)m)?(\d+)s', ops)
    age = (int(recent.group(1) or 0) * 60 + int(recent.group(2))) if recent else 10 ** 6
    check('no dismissal was fast enough for Android to flag', age > 30 or 'h' in ops.split('time=')[-1][:8], ops.strip()[:90])
    time.sleep(13)
    s = state()
    check('flood ends after the quiet period', s['holding'] == 'false', str(s))
    check('silencing lifted', hints() == 0, str(hints()))
    check('flood recorded with 6 OTPs from 6 senders', s['lastFlood'] == '6/6/closed', s['lastFlood'])
    check('on alert afterwards (earliest rule), as it held at least the chosen threshold', s['level'] == '0', s['level'])


def not_a_flood():
    """Three sign-ins in a row, one with a resend: four OTPs from three senders."""
    reset()
    for i, sender in enumerate([SENDERS[0], SENDERS[1], SENDERS[1], SENDERS[2]]):
        post(f'n{i}', sender, otp(i)); time.sleep(0.7)
    s = state()
    check('three sign-ins do not start a flood', s['holding'] == 'false' and s['recorded'] == '4', str(s))
    time.sleep(7)
    check('their alerts are left alone', len(shade()) == 4, str(shade()))


def ordinary_messages():
    """A busy chat: ten ordinary messages from ten people."""
    reset()
    for i in range(10):
        post(f'c{i}', f'Friend {i}', f'are we still on for {i + 1} pm? call me on 98765 4321{i}'); time.sleep(0.3)
    s = state()
    check('ordinary messages are not counted', s['holding'] == 'false' and s['recorded'] == '0', str(s))
    time.sleep(7)
    check('none of them is touched', len(shade()) == 10, str(shade()))


def message_during_flood():
    """A personal message arriving mid-flood stays in the shade."""
    reset()
    for i in range(6):
        post(f'm{i}', SENDERS[i], otp(i)); time.sleep(0.6)
    post('friend', 'Asha', 'reached home, call when free')
    time.sleep(8)
    left = shade()
    check('personal message survives the flood', 'friend' in left, str(left))
    check('flood alerts around it are cleared', 'm5' not in left and 'm4' not in left, str(left))


def repost_not_counted():
    """An app re-posting the same alert must not inflate the count."""
    reset()
    for round_ in range(3):
        for i in range(3):
            post(f'r{i}', SENDERS[i], otp(i), title=SENDERS[i]); time.sleep(0.25)
    s = state()
    check('nine posts of three messages count as three', s['recorded'] == '3' and s['holding'] == 'false', str(s))


def paired_text_and_alert():
    """With SMS reading on, each message is seen twice (text and alert) and must count once."""
    reset(mode='smsapp', sms='on')
    for i in range(4):
        if i % 2 == 0:
            text_message(SENDERS[i], otp(i)); time.sleep(0.3); post(f'p{i}', SENDERS[i], otp(i))
        else:
            post(f'p{i}', SENDERS[i], otp(i)); time.sleep(0.3); text_message(SENDERS[i], otp(i))
        time.sleep(0.8)
    s = state()
    check('four messages seen twice each count as four', s['recorded'] == '4' and s['holding'] == 'false', str(s))
    text_message(SENDERS[4], otp(4)); time.sleep(0.3); post('p4', SENDERS[4], otp(4)); time.sleep(0.5)
    s = state()
    check('the fifth starts the flood', s['holding'] == 'true' and s['held'] == '1', str(s))
    time.sleep(7.5)
    left = shade()
    check('its alert is cleared, earlier ones stay', 'p4' not in left and 'p0' in left, str(left))


def hidden_alerts_named_by_text():
    """Android hides OTP alert content; with SMS reading the record still gets sender names."""
    reset(mode='smsapp', sms='on')
    for i in range(6):
        post(f'h{i}', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(0.3)
        text_message(SENDERS[i], otp(i)); time.sleep(0.6)
    s = state()
    check('hidden alerts count as OTPs from separate senders', s['holding'] == 'true' and s['held'] == '2', str(s))
    check('each message counted once', s['recorded'] == '6', s['recorded'])


def hidden_alerts_without_sms():
    """Alerts only, content hidden by Android: weaker evidence, so a higher bar (8 from 6 senders)."""
    reset(mode='smsapp', sms='off')
    for i in range(7):
        post(f'x{i}', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(0.5)
    s = state()
    check('seven hidden alerts are not yet a flood', s['holding'] == 'false' and s['recorded'] == '7', str(s))
    check('the app knows it is working approximately', s['approximate'] == 'true', s['approximate'])
    for i in range(7, 10):
        post(f'x{i}', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(0.5)
    s = state()
    check('the eighth starts the flood', s['holding'] == 'true' and s['held'] == '3', str(s))
    time.sleep(7.5)
    left = shade()
    check('hidden flood alerts cleared, earlier ones stay', 'x9' not in left and 'x8' not in left and 'x0' in left, str(left))


def ordinary_texts_with_hidden_alerts():
    """Android hides alerts for ordinary texts too. With texts being read, the app knows better."""
    reset(mode='smsapp', sms='on')
    # A test alert is stamped when it is posted, so it has to come before its text here, as a real
    # message's stamp does. The real-SMS scenarios cover alerts that turn up after their text.
    for i in range(10):
        body = f'Your order {40718200 + i} has been shipped and will arrive by 15 Dec.'
        post(f'o{i}', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(0.2); text_message(SENDERS[i], body)
        time.sleep(0.4)
    time.sleep(6.5)
    s = state()
    check('ten hidden alerts for ordinary texts count as nothing', s['recorded'] == '0' and s['holding'] == 'false', str(s))
    check('and are left alone', len(shade()) == 10, str(shade()))


def hidden_alert_then_late_text():
    """Android can deliver a text seconds after its alert. The message must still count once."""
    reset(mode='smsapp', sms='on')
    post('l0', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(4)
    text_message(SENDERS[0], otp(0)); time.sleep(2.5)
    s = state()
    check('alert and its late text count once', s['recorded'] == '1' and s['waiting'] == '0', str(s))


def hidden_alerts_whose_texts_never_come():
    """Newer Android withholds some OTP texts. Their alerts are then counted on their own."""
    reset(mode='smsapp', sms='on')
    for i in range(10):
        post(f'u{i}', 'Messages', PLACEHOLDER, title='Messages'); time.sleep(0.8)
    time.sleep(7)
    s = state()
    check('all ten are eventually counted', s['recorded'] == '10' and s['waiting'] == '0', str(s))
    check('and amount to a flood under the stricter rule', s['holding'] == 'true', str(s))


def texts_only():
    """SMS reading on but alerts never arrive (for example, the SMS app's notifications are off)."""
    reset(mode='smsapp', sms='on')
    for i in range(6):
        text_message(SENDERS[i], otp(i)); time.sleep(0.4)
    s = state()
    check('flood caught from texts alone', s['holding'] == 'true' and s['held'] == '2', str(s))


def trusted_sender():
    """A sender the person trusts is never held, even mid-flood."""
    reset(mode='smsapp', sms='on')
    send('TRUST', sender='AX-MYBANK')
    for i in range(6):
        text_message(SENDERS[i], otp(i)); time.sleep(0.2); post(f't{i}', SENDERS[i], otp(i)); time.sleep(0.5)
    text_message('AX-MYBANK', 'Your OTP for net banking login is 771204.'); time.sleep(0.2)
    post('bank', 'AX-MYBANK', 'Your OTP for net banking login is 771204.')
    time.sleep(8)
    left = shade()
    s = state()
    check('trusted OTP alert stays in the shade', 'bank' in left, str(left))
    check('flood alert next to it is cleared', 't5' not in left, str(left))
    check('trusted OTP not counted as held', s['held'] == '2', s['held'])
    send('TRUST', sender='AX-MYBANK', mode='off')


def waves():
    """A second wave inside the on-guard period is held from its first message."""
    reset(quiet=20000)
    for i in range(6):
        post(f'w{i}', SENDERS[i], otp(i)); time.sleep(0.4)
    time.sleep(6)
    post('late', SENDERS[7], otp(7)); time.sleep(0.5)
    s = state()
    check('late OTP joins the same flood', s['holding'] == 'true' and s['held'] == '3', str(s))


def stray_hidden_alerts_do_not_prolong():
    """After a real flood, chat messages Android hides must not keep the flood or the silence going."""
    reset(mode='counted', sms='off', quiet=14000)
    for i in range(6):
        post(f'y{i}', SENDERS[i], otp(i)); time.sleep(0.4)
    check('flood under way', state()['holding'] == 'true')
    for i in range(3):
        time.sleep(4)
        post(f'chat{i}', 'Chat', PLACEHOLDER, title='Chat')
    time.sleep(4)
    s = state()
    left = shade()
    check('flood ended on time despite hidden alerts every few seconds', s['holding'] == 'false', str(s))
    check('those alerts were not held', s['lastFlood'].startswith('2/') and 'chat0' in left and 'chat2' in left, f"{s['lastFlood']} {left}")


def stopping_does_not_arm():
    """Stopping a flood by hand is "this was a mistake": the app must not become jumpier for a day."""
    reset()
    for i in range(6):
        post(f'z{i}', SENDERS[i], otp(i)); time.sleep(0.4)
    send('PAUSE'); time.sleep(0.5)
    s = state()
    check('stop ends the flood and pauses', s['holding'] == 'false' and s['paused'] == 'true', str(s))
    check('sensitivity is unchanged afterwards', s['level'] == '1', s['level'])
    check('silencing lifted at once', hints() == 0, str(hints()))


def reconnect_keeps_access():
    """The Reconnect button switches the listener off and on. Access must survive and it must come back."""
    reset()
    send('RECONNECT')
    listener = 'false'
    for _ in range(20):
        time.sleep(0.5)
        try:
            listener = state()['listener']
        except RuntimeError:
            continue
        if listener == 'true':
            break
    granted = f'{PKG}/{CODE}.GuardService' in sh('settings get secure enabled_notification_listeners')
    check('notification access is still granted', granted)
    check('the listener is connected again', listener == 'true', listener)
    reset()
    for i in range(6):
        post(f'k{i}', SENDERS[i], otp(i)); time.sleep(0.4)
    s = state()
    check('and floods are still caught afterwards', s['holding'] == 'true', str(s))


def early_level():
    """Early: three OTPs from three senders is enough."""
    reset(level=0)
    for i in range(3):
        post(f'e{i}', SENDERS[i], otp(i)); time.sleep(0.5)
    s = state()
    check('Early steps in at the third sender', s['holding'] == 'true' and s['held'] == '1', str(s))


def heavy_level():
    """Heavy floods only: seven OTPs from seven senders is still let through."""
    reset(level=2)
    for i in range(7):
        post(f'v{i}', SENDERS[i], otp(i)); time.sleep(0.3)
    s = state()
    check('Heavy ignores seven', s['holding'] == 'false', str(s))
    post('v7', SENDERS[7], otp(7)); time.sleep(0.5)
    s = state()
    check('Heavy steps in at the eighth', s['holding'] == 'true', str(s))


def wait_until(condition, seconds):
    """Polls the app's state until the condition holds or time runs out. Returns the last state."""
    deadline = time.time() + seconds
    while True:
        s = state()
        if condition(s) or time.time() > deadline:
            return s
        time.sleep(1)


def new_sms_alerts_seen():
    """How many SMS-app alerts the app met for the first time since the log was cleared, from its test log."""
    lines = [l for l in adb('logcat', '-d', '-s', 'AsbGuard:D').splitlines() if 'AsbGuard' in l]
    fresh = set()
    for i, line in enumerate(lines):
        found = re.search(r'alert sms (\S+) (?:hidden|otp)', line)
        following = lines[i + 1] if i + 1 < len(lines) else ''
        if found and 'seen before' not in following and 'old news' not in following:
            fresh.add(found.group(1))
    return len(fresh)


def need_clean_sms_app(most):
    """Google Messages posts every unread conversation's alert again on each new text, and Android
    sheds an app's alerts above about five a second and fifty in all. Real-SMS runs leave unread
    conversations behind, so after one run new alerts start going missing and the test means nothing."""
    rows = sh('content query --uri content://sms/inbox --projection thread_id --where "read=0"')
    unread = len(set(re.findall(r'thread_id=(\d+)', rows)))
    if unread > most:
        raise RuntimeError(f'the emulator SMS app has {unread} unread conversations from earlier runs; '
                           'run tools/emulator.sh fresh and try again')


def fresh_senders(count):
    """Sender numbers not used by any earlier run, so each makes a new conversation in the SMS app."""
    base = int(time.time()) % 90000 + 10000
    return [f'5{base}{i:02d}' for i in range(count)]


def real_sms_flood():
    """Emulator only. Twelve real texts, texts being read, Android hiding the alerts as it really does."""
    need_clean_sms_app(3)
    see_hidden_content(False)
    sh(f'pm grant {PKG} android.permission.RECEIVE_SMS')
    reset(mode='off', sms='auto', quiet=25000)
    before = set(messages_alerts())
    for i, sender in enumerate(fresh_senders(12)):
        real_text(sender, otp(i)); time.sleep(1)
    s = wait_until(lambda s: int(s['recorded']) >= 12, 75)   # a slow emulator can take a minute to deliver them all
    time.sleep(3)
    s = state()
    check('each real text is counted once', s['recorded'] == '12', s['recorded'])
    check('flood starts on the 5th, eight are held', s['holding'] == 'true' and s['held'] == '8', str(s))
    rang = audible_real_since_mark()
    check('Android logged a sound for at most the first five', 1 <= len(rang) <= 5, str(rang))
    wait_until(lambda s: s['pendingClears'] == '0', 30)
    time.sleep(2)
    left = [m for m in messages_alerts() if m not in before]
    check('eight alerts cleared, the first four remain', len(left) == 4, str(left))
    s = wait_until(lambda s: s['holding'] == 'false', 40)
    check('flood closes by itself with the right record', s['holding'] == 'false' and s['lastFlood'] == '8/8/closed', str(s))
    check('silencing lifted', hints() == 0, str(hints()))
    # Google Messages brings every unread conversation's alert back when any new text arrives.
    real_text(fresh_senders(1)[0], 'lunch at one tomorrow?')
    time.sleep(12)
    s = state()
    left = [m for m in messages_alerts() if m not in before]
    check('alerts the SMS app re-posts afterwards are not counted again', s['recorded'] == '12' and s['holding'] == 'false', str(s))
    check('and the flood alerts it brought back are cleared again', len(left) == 5, str(left))


def real_sms_flood_alerts_only():
    """Emulator only. The same flood without SMS access: only hidden alerts, so the stricter rule."""
    need_clean_sms_app(16)
    see_hidden_content(False)
    sh(f'pm revoke {PKG} android.permission.RECEIVE_SMS')   # Android kills the app when a permission is taken away
    time.sleep(2)
    sh(f'am start -n {PKG}/{CODE}.MainActivity')
    wait_for_listener()
    reset(mode='off', sms='auto', quiet=25000)
    adb('logcat', '-c')
    for i, sender in enumerate(fresh_senders(16)):
        real_text(sender, f'{731000 + i} is your verification code for Example App.'); time.sleep(1)
    s = wait_until(lambda s: int(s['recorded']) >= 16, 45)
    # Google Messages does not post an alert for every conversation when texts arrive this fast
    # (8 to 10 of 12 in practice), and without SMS access the app can only count what was posted.
    posted = new_sms_alerts_seen()
    check('the SMS app posted enough alerts to judge (8 or more of 16 texts)', posted >= 8, str(posted))
    check('every hidden alert it posted is counted once', int(s['recorded']) == posted and s['approximate'] == 'true',
          f"posted {posted}, {s}")
    # Which alert tips it depends on how many Android chose to hide: readable OTPs count toward the
    # ordinary rule (5 from 4), everything together toward the stricter one (8 from 6).
    check('the flood is caught', s['holding'] == 'true' and 1 <= int(s['held']) <= posted - 4, str(s))
    check('Android was asked to silence notifications', hints() == 2, str(hints()))
    sh(f'pm grant {PKG} android.permission.RECEIVE_SMS')


EMULATOR_SCENARIOS = [real_sms_flood, real_sms_flood_alerts_only]

SCENARIOS = [flood_from_alerts, not_a_flood, ordinary_messages, message_during_flood, repost_not_counted,
             paired_text_and_alert, hidden_alerts_named_by_text, hidden_alerts_without_sms,
             ordinary_texts_with_hidden_alerts, hidden_alert_then_late_text, hidden_alerts_whose_texts_never_come,
             texts_only, trusted_sender, waves, stray_hidden_alerts_do_not_prolong, stopping_does_not_arm,
             reconnect_keeps_access,
             early_level, heavy_level]


def main():
    wanted = [a for a in sys.argv[1:] if not a.startswith('--')]
    audible = '--audible' in sys.argv
    if 'device' not in adb('devices'):
        sys.exit('no device connected')
    volume_before = None
    if audible:
        found = re.search(r'volume is (\d+)', sh('cmd media_session volume --stream 5 --get'))
        volume_before = int(found.group(1)) if found else None
        if volume_before == 0:
            sh('cmd media_session volume --stream 5 --set 1')
    scenarios = SCENARIOS + (EMULATOR_SCENARIOS if on_emulator() else [])
    try:
        for scenario in scenarios:
            if wanted and scenario.__name__ not in wanted:
                continue
            if scenario not in EMULATOR_SCENARIOS:
                see_hidden_content(True)
            print(f'\n{scenario.__name__}: {scenario.__doc__.strip()}')
            if scenario is flood_from_alerts:
                scenario(audible)
            else:
                scenario()
    finally:
        if volume_before == 0:
            sh('cmd media_session volume --stream 5 --set 0')
        see_hidden_content(False)
        send('RESET'); send('SHELL', mode='counted'); clear_shade()
        send('SHELL', mode='off'); send('SMSMODE', mode='auto'); send('QUIET', ms=0); send('LEVEL', level=1)
    failed = [r for r in results if not r[1]]
    print(f'\n{len(results) - len(failed)} of {len(results)} checks passed')
    sys.exit(1 if failed else 0)


if __name__ == '__main__':
    main()
