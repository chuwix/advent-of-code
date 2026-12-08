/* Shared offline playback; renderers never run puzzle logic. */
(function () {
  "use strict";
  const $ = id => document.getElementById(id), trace = window.TRACE;
  if (!trace || trace.version !== 1) { $("status").textContent = "Missing or unsupported trace. Run the exporter first."; return; }
  const renderer = Renderers[trace.events[0]?.type](trace);
  document.body.dataset.renderer = trace.events[0].type;
  const timeline = new Replay.Timeline(trace.events);
  trace.events = timeline.events;
  const canvas = $("scene"), ctx = canvas.getContext("2d");
  let index = 0, state = timeline.seek(0), playing = false, last = null, elapsed = 0;
  let camera = { x: 0, y: 0, scale: 1 }, drag = null, needsFit = true;
  $("title").textContent = document.title = trace.title;
  $("seek").max = trace.events.length;
  renderer.headings.forEach((text, i) => { $("heading" + i).textContent = text; });
  renderer.legend.forEach((text, i) => { $("legend" + i).textContent = text; });
  if (window.REPLAY_NAV) {
    $("dashboard").hidden = false;
    $("dashboard").href = REPLAY_NAV.home;
  }
  function fit(visible = false) {
    const points = renderer.bounds(state, visible);
    if (!points.length) return;
    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
    for (const p of points) { minX = Math.min(minX, p.x); maxX = Math.max(maxX, p.x); minY = Math.min(minY, p.y); maxY = Math.max(maxY, p.y); }
    camera.scale = Math.min(canvas.clientWidth / (maxX - minX + 100), canvas.clientHeight / (maxY - minY + 100));
    camera.x = canvas.clientWidth / 2 - (minX + maxX) / 2 * camera.scale;
    camera.y = canvas.clientHeight / 2 - (minY + maxY) / 2 * camera.scale;
  }
  function draw() {
    const ratio = window.devicePixelRatio || 1;
    const width = Math.round(canvas.clientWidth * ratio), height = Math.round(canvas.clientHeight * ratio);
    if (canvas.width !== width || canvas.height !== height) { canvas.width = width; canvas.height = height; }
    if (needsFit) { fit(); needsFit = false; }
    ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
    ctx.clearRect(0, 0, canvas.clientWidth, canvas.clientHeight);
    ctx.setTransform(ratio * camera.scale, 0, 0, ratio * camera.scale, ratio * camera.x, ratio * camera.y);
    renderer.draw(ctx, state, camera.scale, $("labels").checked);
  }
  function show(next) {
    index = Math.max(0, Math.min(trace.events.length, next)); state = timeline.seek(index);
    $("seek").value = index; $("counter").textContent = `${index} / ${trace.events.length}`;
    const event = trace.events[index - 1];
    $("status").textContent = event ? `${Array.isArray(event) ? "candidate" : event.type}: ${renderer.describe(event)}` : "Ready. Press Play to replay the recording.";
    renderer.details(state).forEach((text, i) => { $("detail" + i).textContent = text; });
    $("back").disabled = index === 0; $("next").disabled = index === trace.events.length;
    draw();
  }
  function setPlaying(value) { playing = value; last = null; elapsed = 0; $("play").textContent = value ? "Pause" : "Play"; }
  function tick(now) {
    if (playing) {
      if (last !== null) elapsed += now - last;
      last = now;
      const step = 1000 / Number($("speed").value);
      while (elapsed >= step && index < trace.events.length) { elapsed -= step; show(index + 1); }
      if (index === trace.events.length) setPlaying(false);
    }
    requestAnimationFrame(tick);
  }
  $("play").onclick = () => { if (!playing && index === trace.events.length) show(0); setPlaying(!playing); };
  $("restart").onclick = () => { setPlaying(false); show(0); };
  $("back").onclick = () => { setPlaying(false); show(index - 1); };
  $("next").onclick = () => { setPlaying(false); show(index + 1); };
  $("seek").oninput = e => { setPlaying(false); show(Number(e.target.value)); };
  $("labels").onchange = draw;
  $("fit").onclick = () => { fit(true); draw(); };
  canvas.onpointerdown = e => { drag = { x: e.clientX, y: e.clientY }; canvas.setPointerCapture(e.pointerId); };
  canvas.onpointermove = e => {
    if (!drag) return;
    camera.x += e.clientX - drag.x; camera.y += e.clientY - drag.y;
    drag = { x: e.clientX, y: e.clientY }; draw();
  };
  canvas.onpointerup = canvas.onpointercancel = () => { drag = null; };
  canvas.addEventListener("wheel", e => {
    e.preventDefault();
    const rect = canvas.getBoundingClientRect(), x = e.clientX - rect.left, y = e.clientY - rect.top;
    const scale = Math.max(0.03, Math.min(20, camera.scale * Math.exp(-e.deltaY * 0.001)));
    camera.x = x - (x - camera.x) * scale / camera.scale;
    camera.y = y - (y - camera.y) * scale / camera.scale; camera.scale = scale; draw();
  }, { passive: false });
  window.addEventListener("resize", draw);
  show(trace.events.length ? 1 : 0); requestAnimationFrame(tick);
})();
