/* Relationships and evaluation directions come only from recorded rules. No puzzle evaluation. */
(function (root) {
  "use strict";
  function dependencies(trace) {
    const data = trace.events[0].data, rules = data.rules;
    const labels = [...new Set([data.target, ...rules.flatMap(r => [r.base, ...r.dependencies])])];
    const adjacent = new Map(labels.map(label => [label, new Set()]));
    for (const r of rules) for (const dep of r.dependencies) {
      adjacent.get(r.base).add(dep); adjacent.get(dep).add(r.base);
    }
    // Stable topological presentation, not inferred puzzle coordinates or solvability.
    const levels = new Map([[data.target, 0]]), queue = [data.target];
    for (let i = 0; i < queue.length; i++) for (const next of adjacent.get(queue[i])) {
      if (!levels.has(next)) { levels.set(next, levels.get(queue[i]) + 1); queue.push(next); }
    }
    const columns = new Map(), points = new Map();
    for (const label of labels) {
      const level = levels.get(label) ?? -1, row = columns.get(level) || 0;
      columns.set(level, row + 1); points.set(label, { x: level * 180, y: row * 65 });
    }
    let selected = data.target, focused = true;
    function visible() {
      if (!focused) return new Set(labels);
      const set = new Set([selected]);
      // Include every participant in an incident Between, even without a reverse evaluator.
      for (const r of rules) if ([r.base, ...r.dependencies].includes(selected)) {
        set.add(r.base); r.dependencies.forEach(label => set.add(label));
      }
      return set;
    }
    function layout() {
      if (!focused) return points;
      const shown = [...visible()].filter(label => points.has(label));
      return new Map(shown.map((label, i) => [label, label === selected ? { x: 0, y: 0 } :
        { x: 220 * Math.cos(i * 2 * Math.PI / shown.length), y: 150 * Math.sin(i * 2 * Math.PI / shown.length) }]));
    }
    function ruleText(r) {
      if (!r) return "No candidate selected";
      return r.kind === "Position" ? `${r.base} = (${r.position.join(", ")})` :
        r.kind === "Offset" ? `${r.base} needs ${r.dependencies[0]}; offset (${r.offset.join(", ")})` :
          `${r.base} needs BOTH ${r.dependencies.join(" and ")} (Between)`;
    }
    function arrow(ctx, p, q, scale) {
      const angle = Math.atan2(q.y - p.y, q.x - p.x), tip = { x: q.x - Math.cos(angle) * 13, y: q.y - Math.sin(angle) * 13 };
      ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.lineTo(tip.x, tip.y); ctx.stroke();
      ctx.beginPath(); ctx.moveTo(tip.x, tip.y);
      ctx.lineTo(tip.x - Math.cos(angle - 0.4) * 10 / scale, tip.y - Math.sin(angle - 0.4) * 10 / scale);
      ctx.lineTo(tip.x - Math.cos(angle + 0.4) * 10 / scale, tip.y - Math.sin(angle + 0.4) * 10 / scale);
      ctx.closePath(); ctx.fill();
    }
    return {
      target: data.target,
      pick(x, y) {
        let nearest = null, distance = 24;
        for (const [label, p] of layout()) {
          const d = Math.hypot(x - p.x, y - p.y);
          if (d < distance) { distance = d; nearest = label; }
        }
        return nearest;
      },
      focus(label, enabled) {
        selected = label; focused = enabled;
        if (!points.has(label)) return `No recorded label '${label}'.`;
        const incident = rules.filter(r => [r.base, ...r.dependencies].includes(label));
        return `Arrows mean “needs”, not coordinate direction. Between's two branches are jointly required. ${incident.length} incident rules:\n` +
          incident.map(ruleText).join("\n");
      },
      bounds: () => [...layout().values()],
      draw(ctx, state, scale, showLabels) {
        const shown = visible(), positions = layout(), active = new Set(state.stack), blocked = new Set(state.blocked), unresolved = new Set(state.unresolved);
        for (const r of state.rules) {
          if (![r.base, ...r.dependencies].every(label => shown.has(label))) continue;
          const highlighted = JSON.stringify(r) === JSON.stringify(state.currentRule);
          ctx.strokeStyle = ctx.fillStyle = highlighted ? "#ffffff" : r.kind === "Between" ? "#d0a4ff" : "#526b86";
          ctx.lineWidth = (highlighted ? 3 : 1) / scale;
          r.dependencies.forEach(dep => arrow(ctx, positions.get(r.base), positions.get(dep), scale));
          if (r.kind === "Between") {
            const p = positions.get(r.base); ctx.font = `${11 / scale}px system-ui`;
            ctx.fillText("BOTH", p.x + 12, p.y + 22 / scale);
          }
        }
        for (const label of shown) {
          const p = positions.get(label); if (!p) continue;
          ctx.fillStyle = active.has(label) ? "#f8bf67" : state.resolved[label] ? "#6ee7c8" :
            blocked.has(label) || unresolved.has(label) ? "#ff7b86" : "#526b86";
          ctx.beginPath(); ctx.arc(p.x, p.y, 8, 0, Math.PI * 2); ctx.fill();
          if (label === selected || label === data.target) {
            ctx.strokeStyle = "#ffffff"; ctx.lineWidth = 2 / scale; ctx.stroke();
          }
          if (showLabels) {
            ctx.font = `${12 / scale}px system-ui`; ctx.fillStyle = "#dce6f5";
            ctx.fillText(label + (state.resolved[label] ? ` (${state.resolved[label].join(", ")})` : ""), p.x + 13, p.y - 8 / scale);
          }
        }
      },
      describe: event => {
        const d = event.data;
        switch (event.type) {
          case "dependencies": return `${rules.length} existing rules; target ${data.target}`;
          case "evaluation-enter": return `request ${d.label}`;
          case "evaluation-rule": return ruleText(d.rule);
          case "evaluation-cache": return `${d.label}: ${d.position === null ? "in-progress cache entry; branch blocked" : "cached coordinates"}`;
          case "evaluation-result": return `${d.label}: ${d.position === null ? "no candidate resolved" : d.position.join(", ")}`;
          case "evaluation-outcome": return `${d.success ? "SUCCESS" : "FAILED DIAGNOSTIC — no answer"}: ${d.message}`;
          default: return "";
        }
      },
      headings: ["Active evaluation path", "Current rule", "Outcome / progress"],
      details: state => [state.stack.join(" → ") || "—", ruleText(state.currentRule), state.outcome ?
        `${state.outcome.success ? "SUCCESS" : "FAILED DIAGNOSTIC — no answer"}: ${state.outcome.message}` :
        `${Object.keys(state.resolved).length} resolved · ${state.blocked.length} blocked attempts · ${state.unresolved.length} unsuccessful evaluations`],
      legend: ["● Resolved", "● Evaluating", "Between: BOTH dependencies", "● Blocked / unresolved"],
    };
  }
  if (typeof module !== "undefined") module.exports = dependencies;
  else { root.Renderers = root.Renderers || {}; root.Renderers.dependencies = dependencies; }
})(globalThis);
