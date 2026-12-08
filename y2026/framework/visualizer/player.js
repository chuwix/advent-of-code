/* Offline renderer: all puzzle decisions come from trace.js. */
(function () {
  "use strict";
  const $ = id => document.getElementById(id);
  const trace = window.TRACE;
  if (!trace || trace.version !== 1) { $("status").textContent = "Missing or unsupported trace. Run the exporter first."; return; }
  const timeline = new Replay.Timeline(trace.events);
  const canvas = $("scene"), ctx = canvas.getContext("2d");
  let index = 0, state = timeline.seek(0), playing = false, last = null, elapsed = 0;
  let camera = { x: 0, y: 0, scale: 1 }, drag = null, needsFit = true;
  $("title").textContent = trace.title;
  $("seek").max = trace.events.length;
  // Layout is computed once for the initial graph, never during playback or seeking.
  const graph = trace.events.find(e => e.type === "graph")?.data.nodes || [];
  const layout = new Map(graph.map((n, i) => [n.id, {
    x: Math.cos(i * 2.399963) * Math.sqrt(i + 1) * 24,
    y: Math.sin(i * 2.399963) * Math.sqrt(i + 1) * 24,
  }]));
  const edges = graph.flatMap(n => n.neighbours.filter(id => n.id < id).map(id => [n.id, id]));
  for (let iteration = 0; iteration < 120; iteration++) {
    const buckets = new Map();
    for (const [id, p] of layout) {
      const key = `${Math.floor(p.x / 40)},${Math.floor(p.y / 40)}`;
      if (!buckets.has(key)) buckets.set(key, []);
      buckets.get(key).push(id);
    }
    for (const [id, p] of layout) {
      const bx = Math.floor(p.x / 40), by = Math.floor(p.y / 40);
      for (let dx = -1; dx <= 1; dx++) for (let dy = -1; dy <= 1; dy++) {
        for (const other of buckets.get(`${bx + dx},${by + dy}`) || []) {
          if (other === id) continue;
          const q = layout.get(other), x = p.x - q.x, y = p.y - q.y, d = x * x + y * y + 1;
          p.x += x * 4 / d; p.y += y * 4 / d;
        }
      }
    }
    for (const [a, b] of edges) {
      const p = layout.get(a), q = layout.get(b);
      if (!p || !q) continue;
      const dx = q.x - p.x, dy = q.y - p.y, d = Math.hypot(dx, dy) || 1;
      const force = (d - 30) * 0.035;
      p.x += dx / d * force; p.y += dy / d * force;
      q.x -= dx / d * force; q.y -= dy / d * force;
    }
  }
  function positions() {
    const points = new Map(layout);
    for (const p of state.positions) points.set(p.id, { x: (p.x + state.offset[0]) * 36, y: (p.y + state.offset[1]) * 36 });
    return points;
  }
  // Fit bounds cover every recorded orientation/alignment, so playback never jumps the camera.
  const bounds = [...layout.values()];
  if (graph.length && trace.events.some(e => e.type === "row")) {
    let offset = [0, 0], current = [];
    for (const event of trace.events) {
      if (event.type === "row" || event.type === "orientation") {
        current = event.data.positions;
        if (event.type === "orientation") offset = [0, 0];
      }
      if (event.type === "alignment") offset = [event.data.x, event.data.y];
      for (const p of current) bounds.push({ x: (p.x + offset[0]) * 36, y: (p.y + offset[1]) * 36 });
    }
  }
  for (const a of trace.events.find(e => e.type === "graph")?.data.anchors || []) bounds.push({ x: a.x * 36, y: a.y * 36 });
  function fit(visible = false) {
    const fitPoints = visible ? [...positions().values(), ...state.anchors.map(a => ({ x: a.x * 36, y: a.y * 36 }))] : bounds;
    if (!fitPoints.length) return;
    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
    for (const p of fitPoints) { minX = Math.min(minX, p.x); maxX = Math.max(maxX, p.x); minY = Math.min(minY, p.y); maxY = Math.max(maxY, p.y); }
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
    const points = positions(), removed = new Set(state.removed), highlight = new Set(state.highlight);
    const anchorIds = new Set(state.anchors.map(a => a.id));
    const placed = new Set(state.positions.map(p => p.id));
    ctx.lineWidth = 1 / camera.scale;
    for (const [a, b] of state.nodes.length ? edges : []) {
      const p = points.get(a), q = points.get(b);
      if (!p || !q) continue;
      ctx.strokeStyle = removed.has(a) || removed.has(b) ? "#202c3d" : "#3b536b";
      ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.lineTo(q.x, q.y); ctx.stroke();
    }
    for (const a of state.anchors) {
      const x = a.x * 36, y = a.y * 36, size = 11 / camera.scale;
      ctx.strokeStyle = "#f8bf67"; ctx.strokeRect(x - size, y - size, size * 2, size * 2);
    }
    for (const n of state.nodes) {
      const p = points.get(n.id);
      if (!p) continue;
      const special = n.id === state.winner || n.id === state.target;
      ctx.globalAlpha = state.part === 2 && state.positions.length && !placed.has(n.id) ? 0.2 : 1;
      ctx.fillStyle = special ? "#d0a4ff" : removed.has(n.id) ? "#344156" : anchorIds.has(n.id) ? "#f8bf67" : "#6ee7c8";
      ctx.beginPath(); ctx.arc(p.x, p.y, (highlight.has(n.id) ? 6 : 3.5) / Math.sqrt(camera.scale), 0, Math.PI * 2); ctx.fill();
      if (highlight.has(n.id)) { ctx.strokeStyle = "#ffffff"; ctx.stroke(); }
      if ($("labels").checked && (camera.scale > 0.45 || special || anchorIds.has(n.id))) {
        ctx.font = `${11 / camera.scale}px system-ui`; ctx.fillStyle = "#dce6f5";
        const degree = state.degrees[n.id] ?? n.neighbours.length;
        ctx.fillText(`${n.id}${state.part === 1 ? ` · ${degree}` : ""}`, p.x + 9 / camera.scale, p.y - 7 / camera.scale);
      }
    }
    ctx.globalAlpha = 1;
  }
  function show(next) {
    index = Math.max(0, Math.min(trace.events.length, next)); state = timeline.seek(index);
    $("seek").value = index; $("counter").textContent = `${index} / ${trace.events.length}`;
    const event = trace.events[index - 1];
    $("status").textContent = event ? `${event.type}: ${describe(event)}` : "Ready. Press Play to replay the recording.";
    $("orientation").textContent = state.orientation || "Not yet selected";
    $("offset").textContent = state.offset.join(", ");
    $("remaining").textContent = state.nodes.length - state.removed.length;
    $("back").disabled = index === 0; $("next").disabled = index === trace.events.length;
    draw();
  }
  function describe(e) {
    switch (e.type) {
      case "graph": return `${e.data.nodes.length} nodes recorded`;
      case "removed": return `${e.data.ids.length} nodes removed in this batch`;
      case "winner": return `remaining node ${e.data.id}`;
      case "row": return `assembled row ${e.data.row + 1}`;
      case "orientation": return e.data.name;
      case "alignment": return `try translation (${e.data.x}, ${e.data.y})`;
      case "matched": return `target ${e.data.target} at (${e.data.x}, ${e.data.y})`;
      default: return "";
    }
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
