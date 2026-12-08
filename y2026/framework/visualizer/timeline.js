(function (root) {
  "use strict";
  const copy = value => JSON.parse(JSON.stringify(value));
  function initial() {
    return { nodes: [], removed: [], degrees: {}, positions: [], anchors: [], part: 1,
      orientation: "", offset: [0, 0], highlight: [], winner: null, target: null, matched: false,
      cells: [], candidate: null, accepted: [], checked: 0, total: null };
  }
  function apply(state, event) {
    const d = copy(event.data);
    switch (event.type) {
      case "graph": Object.assign(state, initial(), d); break;
      case "grid": Object.assign(state, initial(), d); break;
      case "candidate":
        state.candidate = d; state.checked++;
        if (d.accepted) state.accepted.push(d);
        break;
      case "complete": state.total = d.total; state.candidate = null; break;
      case "removed":
        state.removed.push(...d.ids); state.highlight = d.ids;
        d.degrees.forEach(n => { state.degrees[n.id] = n.degree; }); break;
      case "winner": state.winner = d.id; state.highlight = [d.id]; break;
      case "row": state.positions = d.positions; state.highlight = d.positions.filter(p => p.y === d.row).map(p => p.id); break;
      case "orientation": state.positions = d.positions; state.orientation = d.name; state.offset = [0, 0]; state.highlight = []; break;
      case "alignment": state.offset = [d.x, d.y]; break;
      case "matched": state.matched = true; state.highlight = [d.target]; break;
      default: throw new Error(`Unknown trace event: ${event.type}`);
    }
    return state;
  }
  class Timeline {
    constructor(events, interval = 32) {
      if (!Number.isInteger(interval) || interval < 1) throw new Error("Invalid checkpoint interval");
      this.events = copy(events); this.interval = interval;
      this.checkpoints = new Map([[0, initial()]]);
      const state = initial();
      this.events.forEach((event, i) => {
        apply(state, event);
        if ((i + 1) % interval === 0) this.checkpoints.set(i + 1, copy(state));
      });
    }
    seek(index) {
      if (!Number.isInteger(index) || index < 0 || index > this.events.length) throw new Error("Invalid event index");
      const start = Math.floor(index / this.interval) * this.interval;
      const state = copy(this.checkpoints.get(start));
      for (let i = start; i < index; i++) apply(state, this.events[i]);
      return state;
    }
  }
  const api = { Timeline, initial, apply };
  if (typeof module !== "undefined") module.exports = api;
  else root.Replay = api;
})(globalThis);
