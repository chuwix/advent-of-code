window.Renderers = window.Renderers || {};
window.Renderers.grid = function (trace) {
  "use strict";
  const cells = trace.events[0].data.cells;
  const bounds = cells.flatMap((row, y) => row.map((_, x) => ({ x: x * 36, y: y * 36 })));
  function polygon(ctx, corners, color, scale) {
    ctx.strokeStyle = color; ctx.lineWidth = 2 / scale; ctx.beginPath();
    corners.forEach((p, i) => ctx[i ? "lineTo" : "moveTo"](p.x * 36, p.y * 36));
    ctx.closePath(); ctx.stroke();
  }
  return {
    bounds: () => bounds,
    headings: ["Candidate size", "Rotation step", "Accepted / checked"],
    legend: ["● Occupied", "● Candidate", "● Accepted", "● Missing corner"],
    details: state => [state.candidate?.size ?? "—", state.candidate?.rotation ?? "—", `${state.accepted.length} / ${state.checked}`],
    describe: event => {
      if (Array.isArray(event)) return `size ${event[0]}, rotation ${event[1]}: ${event[2] ? "accepted" : "rejected"}`;
      const d = event.data;
      if (event.type === "grid") return `${d.cells.length} rows recorded`;
      if (event.type === "complete") return `${d.total} accepted squares recorded by solver`;
      return `size ${d.size}, rotation ${d.rotation}: ${d.accepted ? "accepted" : "rejected"}`;
    },
    draw(ctx, state, scale, labels) {
      state.cells.forEach((row, y) => row.forEach((occupied, x) => {
        ctx.fillStyle = occupied ? "#6ee7c8" : "#344156";
        ctx.beginPath(); ctx.arc(x * 36, y * 36, occupied ? 5 : 2, 0, Math.PI * 2); ctx.fill();
        if (labels) {
          ctx.font = `${10 / scale}px system-ui`; ctx.fillStyle = "#91a5bf";
          ctx.fillText(`${x},${y}`, x * 36 + 7, y * 36 - 7);
        }
      }));
      for (const square of state.accepted) polygon(ctx, square.corners, "#d0a4ff", scale);
      if (state.candidate) {
        polygon(ctx, state.candidate.corners, "#f8bf67", scale);
        for (const p of state.candidate.corners) {
          ctx.strokeStyle = p.occupied ? "#f8bf67" : "#ff7d8a";
          ctx.strokeRect(p.x * 36 - 9, p.y * 36 - 9, 18, 18);
        }
      }
    },
  };
};
