(function (root) {
  "use strict";
  const copy = value => JSON.parse(JSON.stringify(value));
  function expandRuns(events) {
    if (!events.some(e => e.type === "candidate-run")) return events;
    const segments = [];
    let length = 0;
    for (const event of events) {
      const count = event.type === "candidate-run" ? event.data[2].length : 1;
      segments.push({ start: length, end: length + count, event }); length += count;
    }
    function at(index) {
      let low = 0, high = segments.length - 1;
      while (low <= high) {
        const mid = (low + high) >>> 1, segment = segments[mid];
        if (index < segment.start) high = mid - 1;
        else if (index >= segment.end) low = mid + 1;
        else {
          if (segment.event.type !== "candidate-run") return segment.event;
          const [first, delta, masks] = segment.event.data, offset = index - segment.start;
          const values = first.map((n, i) => n + delta[i] * offset), mask = masks.charCodeAt(offset) - 65;
          const candidate = [values[0], values[1], Boolean(mask & 16)];
          for (let i = 0; i < 4; i++) candidate.push(values[2 + i * 2], values[3 + i * 2], Boolean(mask & (1 << i)));
          return candidate;
        }
      }
    }
    return new Proxy({ length, segments }, { get: (target, key) => /^\d+$/.test(String(key)) ? at(Number(key)) : target[key] });
  }
  function initial() {
    return { nodes: [], removed: [], degrees: {}, positions: [], anchors: [], part: 1,
      orientation: "", offset: [0, 0], highlight: [], winner: null, target: null, matched: false,
      cells: [], candidate: null, accepted: [], checked: 0, total: null,
      rules: [], stack: [], resolved: {}, blocked: [], unresolved: [], currentRule: null, outcome: null,
      assertions: 0, expression: "", smtPhase: "Ready", checkResult: null, modelValues: [] };
  }
  function apply(state, event) {
    if (Array.isArray(event)) {
      const corners = [];
      for (let i = 3; i < event.length; i += 3) corners.push({ x: event[i], y: event[i + 1], occupied: event[i + 2] });
      event = { type: "candidate", data: { size: event[0], rotation: event[1], accepted: event[2], corners } };
    }
    const d = copy(event.data);
    switch (event.type) {
      case "smt-problem": Object.assign(state, initial(), { target: d.target }); break;
      case "smt-rule": state.currentRule = d.id; state.expression = ""; state.smtPhase = "Building constraints"; break;
      case "smt-assert": state.assertions++; state.expression = d.expression; break;
      case "smt-check-start": state.smtPhase = "Checking satisfiability"; state.currentRule = null; break;
      case "smt-check-end": state.smtPhase = "Check complete"; state.checkResult = d; break;
      case "smt-values": state.smtPhase = "Model values returned (not a uniqueness proof)"; state.modelValues = d.values; break;
      case "dependencies": Object.assign(state, initial(), d); break;
      case "evaluation-enter": state.stack.push(d.label); state.currentRule = null; break;
      case "evaluation-rule": state.currentRule = d.rule; break;
      case "evaluation-cache":
        if (d.position === null) state.blocked.push(d.label);
        else state.resolved[d.label] = d.position;
        state.stack.pop(); state.currentRule = null; break;
      case "evaluation-result":
        if (d.position === null) state.unresolved.push(d.label);
        else state.resolved[d.label] = d.position;
        state.stack.pop(); state.currentRule = null; break;
      case "evaluation-outcome": state.outcome = d; break;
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
      events = expandRuns(events);
      this.grid = events[0]?.type === "grid";
      this.events = this.grid ? events : copy(events); this.interval = interval;
      if (this.grid) {
        // Grid/candidate values never change. Index accepted frames once instead of
        // copying the entire grid and growing accepted history into every checkpoint.
        this.acceptedIndices = [];
        if (events.segments) {
          for (const segment of events.segments) {
            if (segment.event.type !== "candidate-run") continue;
            const masks = segment.event.data[2];
            for (let i = 0; i < masks.length; i++) if ((masks.charCodeAt(i) - 65) & 16) this.acceptedIndices.push(segment.start + i);
          }
        } else events.forEach((event, i) => {
            if (Array.isArray(event) ? event[2] : event.type === "candidate" && event.data.accepted) this.acceptedIndices.push(i);
          });
        return;
      }
      this.checkpoints = new Map([[0, initial()]]);
      const state = initial();
      this.events.forEach((event, i) => {
        apply(state, event);
        if ((i + 1) % interval === 0) this.checkpoints.set(i + 1, copy(state));
      });
    }
    seek(index) {
      if (!Number.isInteger(index) || index < 0 || index > this.events.length) throw new Error("Invalid event index");
      if (this.grid) {
        const state = initial();
        if (index === 0) return state;
        apply(state, this.events[0]);
        for (const i of this.acceptedIndices) {
          if (i >= index) break;
          apply(state, this.events[i]);
        }
        if (index > 1) {
          const accepted = state.accepted;
          state.accepted = [];
          apply(state, this.events[index - 1]);
          state.accepted = accepted;
          state.checked = index - 1 - (this.events[index - 1].type === "complete" ? 1 : 0);
        }
        return state;
      }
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
