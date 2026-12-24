/*
 * Runs inside the RUKH TV page (rukh.mmix.biz/screen) and returns what the page's score lanes show,
 * so the headset can draw the same scores in a native panel. Read-only; the page does the scoring.
 */
(function () {
  var lanes = document.getElementById('lanes');
  if (!lanes) return null;
  function text(root, selector) {
    var e = root.querySelector(selector);
    return e ? e.textContent.trim() : '';
  }
  function share(root, selector) {
    var e = root.querySelector(selector);
    var m = e && /scaleX\(([0-9.]+)/.exec(e.style.transform);
    return m ? Math.max(0, Math.min(1, Number(m[1]) || 0)) : 0;
  }
  return {
    phase: (window.rukh && window.rukh.phase) || 'lobby',
    time: text(document, '#timeLeft'),
    move: text(document, '#moveNext'),
    lanes: Array.prototype.map.call(lanes.children, function (lane) {
      var rename = lane.querySelector('input.rename');
      return {
        id: Number(lane.dataset.id),
        name: rename ? rename.value : text(lane, '.name'),
        color: lane.style.getPropertyValue('--tc').trim(),
        points: text(lane, '.pts'),
        judge: text(lane, '.judge'),
        tier: text(lane, '.tier'),
        onBeat: share(lane, '.meter.rhythm i'),
        match: share(lane, '.meter.sim i'),
        empty: lane.classList.contains('empty'),
        out: lane.classList.contains('out'),
        lead: lane.classList.contains('lead')
      };
    })
  };
})()
