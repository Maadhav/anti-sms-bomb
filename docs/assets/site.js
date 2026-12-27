(function () {
'use strict';
function track(name, props) {
try { if (typeof window.asbTrack === 'function') window.asbTrack(name, props || {}); } catch (e) {  }
}
var here = window.location.pathname;
document.addEventListener('click', function (event) {
var link = event.target && event.target.closest ? event.target.closest('a[href]') : null;
if (!link) return;
var to = link.getAttribute('href') || '';
if (link.hasAttribute('data-protect')) {
track('protect_form_opened', { list: link.getAttribute('data-protect'), page: here, from_app: /[?&]utm_source=app(&|$)/.test(window.location.search) });
} else if (to.indexOf('play.google.com/store/apps/details?id=io.codedecoders.antismsbomb') >= 0) {
var placed = /utm_medium(?:%3D|=)([a-z0-9-]+)/i.exec(to);
track('play_click', { placement: placed ? placed[1] : 'unknown', page: here });
} else if (to.indexOf('https://github.com/Maadhav/anti-sms-bomb') === 0) {
track('source_click', { target: to.replace('https://github.com/Maadhav/anti-sms-bomb', '') || '/', page: here });
} else if (to.indexOf('https://wa.me/') === 0) {
track('whatsapp_share', { page: here });
} else if (to.charAt(0) === '/' && to !== '/' && to !== here) {
track('help_click', { to: to, page: here, place: link.closest('header') ? 'bar' : link.closest('footer') ? 'footer' : 'body' });
}
});
document.addEventListener('change', function (event) {
var box = event.target;
if (!box || !box.matches || !box.matches('.steps .tick input')) return;
var steps = Array.prototype.slice.call(document.querySelectorAll('.steps .tick input'));
track('step_ticked', { step: steps.indexOf(box) + 1, ticked: box.checked, page: here });
});
document.addEventListener('toggle', function (event) {
var item = event.target;
if (!item || !item.matches || !item.matches('.questions details') || !item.open) return;
var asked = item.querySelector('summary');
track('faq_opened', { question: asked ? asked.textContent.trim().slice(0, 120) : '', page: here });
}, true);
var pictures = document.querySelectorAll('.art');
if ('IntersectionObserver' in window) {
var watcher = new IntersectionObserver(function (entries) {
entries.forEach(function (entry) { entry.target.classList.toggle('is-resting', !entry.isIntersecting); });
}, { rootMargin: '120px' });
pictures.forEach(function (picture) { watcher.observe(picture); });
}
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
track('send_button_search_started', { again: look.textContent === 'Look again' });
look.disabled = true;
search.hidden = false;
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
track('send_button_search_finished', {});
if (!still) verdict.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
}, LENGTH));
});
})();
var stage = document.querySelector('[data-practice]');
if (!stage) return;
var TOTAL = 10;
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
track('practice_finished', { let_through: rang, held: held });
}
button.addEventListener('click', function () {
track('practice_started', { again: button.textContent === 'Run it again' });
reset();
button.disabled = true;
var box = phone.getBoundingClientRect();
if (box.top < 0 || box.bottom > window.innerHeight) phone.scrollIntoView({ block: 'center', behavior: calm ? 'auto' : 'smooth' });
tally.textContent = 'Sent 0 of ' + TOTAL;
var gap = calm ? 500 : 780;
for (var i = 1; i <= TOTAL; i++) (function (n) { later(250 + (n - 1) * gap, function () { arrive(n); }); })(i);
later(250 + TOTAL * gap + 1700, finish);
});
})();
