/* Anti SMS Bomb: the website's only script. It rests the squirrel's motion while a picture is off
   the screen, runs the search for the send button, and runs the practice flood. Nothing is sent
   anywhere. */
(function () {
  'use strict';

  // ------------------------------------------------------------ rest what cannot be seen
  var pictures = document.querySelectorAll('.art');
  if ('IntersectionObserver' in window) {
    var watcher = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) { entry.target.classList.toggle('is-resting', !entry.isIntersecting); });
    }, { rootMargin: '120px' });
    pictures.forEach(function (picture) { watcher.observe(picture); });
  }

  // ------------------------------------------------------------ looking for the send button
  // The app's own joke for someone who came hoping to send a flood: a slow search that finds
  // nothing, in the app's own words. Without this script the page simply shows how it ends.
  (function () {
    var hunt = document.querySelector('[data-hunt]');
    if (!hunt) return;
    var look = hunt.querySelector('[data-look]');
    var search = hunt.querySelector('[data-search]');
    var verdict = hunt.querySelector('[data-verdict]');
    var findings = hunt.querySelectorAll('.findings li');
    var still = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var LENGTH = 14000, FOUND_AT = [1600, 4000, 6600, 9400, 12000];
    var waits = [];

    function hide() {
      waits.forEach(window.clearTimeout);
      waits = [];
      hunt.classList.remove('is-looking');
      search.hidden = true;
      verdict.hidden = true;
      verdict.classList.remove('is-new');
      findings.forEach(function (item) { item.hidden = true; item.classList.remove('is-new'); });
    }

    hide();
    look.hidden = false;
    hunt.style.setProperty('--hunt', LENGTH / 1000 + 's');

    look.addEventListener('click', function () {
      hide();
      look.disabled = true;
      search.hidden = false;
      // Next frame, so the bar starts from empty each time.
      window.requestAnimationFrame(function () { window.requestAnimationFrame(function () { hunt.classList.add('is-looking'); }); });
      findings.forEach(function (item, i) {
        waits.push(window.setTimeout(function () { item.hidden = false; item.classList.add('is-new'); }, FOUND_AT[i]));
      });
      waits.push(window.setTimeout(function () {
        hunt.classList.remove('is-looking');
        search.hidden = true;
        verdict.hidden = false;
        verdict.classList.add('is-new');
        look.textContent = 'Look again';
        look.disabled = false;
        if (!still) verdict.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
      }, LENGTH));
    });
  })();

  // ------------------------------------------------------------ the practice flood
  var stage = document.querySelector('[data-practice]');
  if (!stage) return;

  var TOTAL = 10;
  // As in the app at its Balanced setting: the fifth alert is the one that tips the rule. It still
  // rings, because a flood can only be recognised once that message has arrived.
  var TIPS_AT = 5;
  var SENDERS = ['Practice Bank', 'Practice Shop', 'Practice Cabs', 'Practice Food', 'Practice Pay',
    'Practice Travel', 'Practice Mart', 'Practice Mobile', 'Practice Tickets', 'Practice Rewards'];
  var TINTS = ['#f6e2b8', '#cdebe6', '#f8d7dc', '#d4e6f3', '#cde8c3'];
  var calm = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  var phone = stage.querySelector('.phone');
  var shade = stage.querySelector('.shade');
  var empty = stage.querySelector('.empty');
  var status = stage.querySelector('.status');
  var statusText = status.querySelector('span');
  var statusTitle = status.querySelector('strong');
  var sound = stage.querySelector('.sound');
  var clock = stage.querySelector('.clock');
  var button = stage.querySelector('[data-start]');
  var tally = stage.querySelector('.tally');
  var after = stage.querySelector('.after');
  var bubbles = stage.querySelectorAll('.strip li');
  var timers = [];

  button.hidden = false;
  tally.textContent = 'Ready when you are';
  bubbles.forEach(function (b) { b.className = ''; });
  after.hidden = true;
  if (clock) clock.textContent = new Date().toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }).replace(/\s?[AP]M/i, '');

  function later(ms, run) { timers.push(window.setTimeout(run, ms)); }

  function reset() {
    timers.forEach(window.clearTimeout);
    timers = [];
    shade.innerHTML = '';
    empty.hidden = false;
    status.hidden = true;
    phone.classList.remove('quieted', 'buzz');
    sound.textContent = 'Sound on';
    bubbles.forEach(function (b) { b.className = ''; });
    after.hidden = true;
  }

  function code(i) { return String(100000 + ((i * 739391 + 482913) % 900000)).replace(/(\d{3})(\d{3})/, '$1 $2'); }

  function ring() {
    if (calm) return;
    phone.classList.remove('buzz');
    void phone.offsetWidth;
    phone.classList.add('buzz');
    later(380, function () { phone.classList.remove('buzz'); });
  }

  function clear(note) {
    note.classList.add('away');
    later(380, function () { if (note.parentNode) note.parentNode.removeChild(note); });
  }

  function arrive(i) {
    var held = i >= TIPS_AT;
    empty.hidden = true;
    var note = document.createElement('li');
    note.className = 'note' + (held ? ' held' : '');
    note.innerHTML = '<span class="who" style="--tint:' + TINTS[i % TINTS.length] + '">P</span>'
      + '<span class="what"><strong>' + SENDERS[i - 1] + '</strong><span>Practice OTP ' + code(i) + '. Not a real code.</span></span>'
      + (held ? '<span class="tag">Held</span>' : '');
    shade.insertBefore(note, shade.firstChild);

    var mark = bubbles[i - 1];
    mark.className = (held ? 'held' : 'rang') + ' pop';
    tally.textContent = 'Sent ' + i + ' of ' + TOTAL;

    if (i <= TIPS_AT) ring();
    if (i === TIPS_AT) {
      // The app steps in: sound goes off, and its own silent line appears.
      later(420, function () {
        phone.classList.add('quieted');
        sound.textContent = 'Sound off';
        status.hidden = false;
        statusTitle.textContent = 'Holding an OTP flood';
        statusText.textContent = '1 OTP held so far. Calls still ring.';
      });
    }
    if (held) {
      var count = i - TIPS_AT + 1;
      later(i === TIPS_AT ? 440 : 0, function () { statusText.textContent = count + (count === 1 ? ' OTP' : ' OTPs') + ' held so far. Calls still ring.'; });
      // The app clears a held alert about six seconds after it arrives. Here that is shortened.
      later(1250, function () { clear(note); });
    }
  }

  function finish() {
    var held = TOTAL - TIPS_AT + 1, rang = TOTAL - held;
    phone.classList.remove('quieted');
    sound.textContent = 'Sound on';
    statusTitle.textContent = 'OTP flood over';
    statusText.textContent = held + ' OTPs held. Tap to review.';
    tally.textContent = rang + ' let through, ' + held + ' held';
    after.hidden = false;
    button.textContent = 'Run it again';
    button.disabled = false;
  }

  button.addEventListener('click', function () {
    reset();
    button.disabled = true;
    // On a narrow screen the phone is below the button: bring it into view before anything arrives.
    var box = phone.getBoundingClientRect();
    if (box.top < 0 || box.bottom > window.innerHeight) phone.scrollIntoView({ block: 'center', behavior: calm ? 'auto' : 'smooth' });
    tally.textContent = 'Sent 0 of ' + TOTAL;
    var gap = calm ? 500 : 780;
    for (var i = 1; i <= TOTAL; i++) (function (n) { later(250 + (n - 1) * gap, function () { arrive(n); }); })(i);
    later(250 + TOTAL * gap + 1700, finish);
  });
})();
