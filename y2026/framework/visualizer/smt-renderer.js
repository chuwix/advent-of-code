(function (root) {
  "use strict";
  function smt(trace) {
    const problem = trace.events[0].data, rules = problem.rules;
    const labels = [...new Set([problem.target, ...rules.flatMap(r => r.labels)])];
    const equations = new Map();
    let ruleId = null, assertion = 0;
    for (const event of trace.events) {
      if (event.type === "smt-rule") { ruleId = event.data.id; equations.set(ruleId, []); }
      if (event.type === "smt-assert") equations.get(ruleId)?.push({ number: ++assertion, expression: event.data.expression });
    }
    let selected = problem.target, focused = true;
    function incident() { return rules.filter(r => !focused || r.labels.includes(selected)); }
    function layout() {
      const visible = new Set(focused ? [selected] : labels);
      incident().forEach(r => r.labels.forEach(label => visible.add(label)));
      return new Map([...visible].filter(label => labels.includes(label)).map((label, i, all) => [label,
        focused && label === selected ? { x: 0, y: 0 } :
          { x: Math.cos(i * Math.PI * 2 / all.length) * 260, y: Math.sin(i * Math.PI * 2 / all.length) * 200 }]));
    }
    function inspect(state) {
      if (!labels.includes(selected)) return `No recorded label '${selected}'.`;
      return "Constraint relationships, not evaluation directions. Layout is not puzzle coordinates.\n" +
        incident().map(r => r.description + "\n" + (equations.get(r.id) || []).filter(e => e.number <= state.assertions)
          .map(e => "  " + e.expression).join("\n")).join("\n");
    }
    return {
      target: problem.target,
      focus(label, enabled) { selected = label; focused = enabled; return inspect({ assertions: 0 }); },
      inspect,
      bounds: () => [...layout().values()],
      pick(x, y) { return [...layout()].find(([, p]) => Math.hypot(x - p.x, y - p.y) < 24)?.[0] || null; },
      draw(ctx, state, scale, showLabels) {
        const points = layout();
        for (const r of incident()) {
          const participants = [...new Set(r.labels)], positions = participants.map(label => points.get(label));
          if (!positions.length || positions.some(p => !p)) continue;
          const center = positions.reduce((p, q) => ({ x: p.x + q.x / positions.length, y: p.y + q.y / positions.length }), { x: 0, y: 0 });
          const asserted = (equations.get(r.id) || []).some(e => e.number <= state.assertions);
          ctx.strokeStyle = r.id === state.currentRule ? "#f8bf67" : asserted ? "#6ee7c8" : "#526b86";
          ctx.lineWidth = (r.id === state.currentRule ? 3 : 1) / scale;
          for (const p of positions) { ctx.beginPath(); ctx.moveTo(center.x, center.y); ctx.lineTo(p.x, p.y); ctx.stroke(); }
        }
        for (const [label, p] of points) {
          const values = state.modelValues.filter(v => v.symbol === label + "_x" || v.symbol === label + "_y");
          ctx.fillStyle = values.length ? "#6ee7c8" : label === selected ? "#f8bf67" : "#9bb4cf";
          ctx.beginPath(); ctx.arc(p.x, p.y, 8, 0, Math.PI * 2); ctx.fill();
          if (showLabels) { ctx.font = `${12 / scale}px system-ui`; ctx.fillText(label, p.x + 12, p.y - 8 / scale); }
        }
      },
      describe(event) {
        const d = event.data;
        switch (event.type) {
          case "smt-problem": return `${rules.length} instructions; ${problem.domain} domain; target ${problem.target}`;
          case "smt-rule": return rules.find(r => r.id === d.id).description;
          case "smt-assert": return d.expression;
          case "smt-check-start": return "Existing checkSat call started; internal search is not recorded";
          case "smt-check-end": return `${d.status} in ${(Number(d.elapsedNanos) / 1e6).toFixed(3)} ms`;
          case "smt-values": return d.values.map(v => `${v.symbol} = ${v.value}`).join(", ");
          default: return "";
        }
      },
      headings: ["Recorded phase", "Current assertion", "Check / model values"],
      details: state => [`${state.smtPhase} · ${state.assertions} assertions`, state.expression || "No assertion selected",
        [state.checkResult ? `${state.checkResult.status} · ${(Number(state.checkResult.elapsedNanos) / 1e6).toFixed(3)} ms` : "Not checked",
          ...state.modelValues.map(v => `${v.symbol} = ${v.value}`), "Model values are not a uniqueness proof."].join("\n")],
      legend: ["Constraint relationships (no arrows)", "● Selected / current", "● Asserted / model value", "Solver boundary, not internal search"],
    };
  }
  if (typeof module !== "undefined") module.exports = smt;
  else { root.Renderers = root.Renderers || {}; root.Renderers["smt-problem"] = smt; }
})(globalThis);
