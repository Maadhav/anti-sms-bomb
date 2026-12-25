/* Counts visits and clicks without cookies and without identifying anyone. What it records is
   described at /privacy/. Written by tools/site/build.py from tools/site/analytics.json. */
!function(t,e){var o,n,p,r;e.__SV||(window.posthog=e,e._i=[],e.init=function(i,s,a){function g(t,e){var o=e.split(".");2==o.length&&(t=t[o[0]],e=o[1]),t[e]=function(){t.push([e].concat(Array.prototype.slice.call(arguments,0)))}}(p=t.createElement("script")).type="text/javascript",p.crossOrigin="anonymous",p.async=!0,p.src=s.api_host.replace(".i.posthog.com","-assets.i.posthog.com")+"/static/array.js",(r=t.getElementsByTagName("script")[0]).parentNode.insertBefore(p,r);var u=e;for(void 0!==a?u=e[a]=[]:a="posthog",u.people=u.people||[],u.toString=function(t){var e="posthog";return"posthog"!==a&&(e+="."+a),t||(e+=" (stub)"),e},u.people.toString=function(){return u.toString(1)+".people (stub)"},o="init capture register register_once unregister opt_in_capturing opt_out_capturing has_opted_out_capturing identify reset get_distinct_id set_config debug".split(" "),n=0;n<o.length;n++)g(u,o[n]);e._i.push([i,s,a])},e.__SV=1)}(document,window.posthog||[]);
(function () {
  'use strict';
  var waiting = [], ready = false;
  window.asbTrack = function (name, props) {
    if (ready) { try { window.posthog.capture(name, props || {}); } catch (e) { /* counting never breaks the page */ } }
    else if (waiting.length < 40) waiting.push([name, props]);
  };
  function start() {
    try {
      window.posthog.init("phc_AqZswSCfZerYek9LZVh4jnucxpCExNvFDfS7wKbr9zpX", {"api_host": "https://eu.i.posthog.com", "cookieless_mode": "always", "autocapture": true, "capture_pageview": true, "capture_pageleave": true, "disable_session_recording": true, "disable_surveys": true, "respect_dnt": true, "person_profiles": "identified_only", "ui_host": "https://eu.posthog.com"});
      ready = true;
      waiting.splice(0).forEach(function (entry) { window.asbTrack(entry[0], entry[1]); });
    } catch (e) { /* counting never breaks the page */ }
  }
  function whenIdle() { (window.requestIdleCallback || function (run) { return window.setTimeout(run, 1500); })(start, { timeout: 4000 }); }
  if (document.readyState === 'complete') whenIdle(); else window.addEventListener('load', whenIdle);
})();
