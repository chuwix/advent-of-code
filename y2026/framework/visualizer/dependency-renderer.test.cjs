const { test } = require('node:test');
const assert = require('node:assert/strict');
const renderer = require('./dependency-renderer.js');
const { Timeline, initial, apply } = require('./timeline.js');

const rule = { base: 'SYNTH_A', kind: 'Between', dependencies: ['SYNTH_B', 'SYNTH_C'] };
const events = [
  { type: 'dependencies', data: { target: 'SYNTH_B', rules: [rule] } },
  { type: 'evaluation-enter', data: { label: 'SYNTH_A' } },
  { type: 'evaluation-rule', data: { label: 'SYNTH_A', rule } },
  { type: 'evaluation-enter', data: { label: 'SYNTH_B' } },
  { type: 'evaluation-cache', data: { label: 'SYNTH_B', position: null } },
  { type: 'evaluation-result', data: { label: 'SYNTH_A', position: null } },
  { type: 'evaluation-enter', data: { label: 'SYNTH_C' } },
  { type: 'evaluation-result', data: { label: 'SYNTH_C', position: [0, 0] } },
  { type: 'evaluation-enter', data: { label: 'SYNTH_C' } },
  { type: 'evaluation-cache', data: { label: 'SYNTH_C', position: [0, 0] } },
  { type: 'evaluation-outcome', data: { success: false, message: 'Synthetic blocked evaluation' } },
];

test('dependency seeking reproduces active paths, cycles, results and terminal failure', () => {
  const timeline = new Timeline(events, 2);
  for (const end of [11, 0, 3, 10, 2, 5, 8, 1, 9, 4, 6, 7]) {
    const expected = initial(); events.slice(0, end).forEach(e => apply(expected, e));
    assert.deepEqual(timeline.seek(end), expected);
  }
  assert.deepEqual(timeline.seek(5).stack, ['SYNTH_A']);
  assert.deepEqual(timeline.seek(10).stack, []);
  assert.deepEqual(timeline.seek(11).resolved.SYNTH_C, [0, 0]);
  const altered = timeline.seek(4); altered.rules[0].dependencies.length = 0; altered.stack.push('mutated');
  assert.equal(timeline.seek(4).rules[0].dependencies.length, 2);
  assert.equal(timeline.seek(4).stack.length, 2);
});

test('focus shows all Between participants without inventing reverse directions', () => {
  const view = renderer({ events });
  const info = view.focus('SYNTH_B', true);
  assert.match(info, /SYNTH_A needs BOTH SYNTH_B and SYNTH_C/);
  assert.doesNotMatch(info, /SYNTH_B needs/);
  assert.equal(view.bounds().length, 3);
  assert.equal(view.pick(0, 0), 'SYNTH_B');
  assert.equal(view.pick(9999, 9999), null);
  assert.match(view.focus('UNKNOWN', true), /No recorded label/);
  assert.equal(view.bounds().length, 0);
  view.focus('UNKNOWN', false);
  assert.equal(view.bounds().length, 3);
  const state = new Timeline(events).seek(events.length);
  const canvas = new Proxy({}, { get: (_, key) => (...args) => {
    if (['moveTo', 'lineTo', 'arc', 'fillText'].includes(key)) {
      args.slice(key === 'fillText' ? 1 : 0).forEach(value => assert.ok(Number.isFinite(value)));
    }
  }, set: () => true });
  view.draw(canvas, state, 1, true);
  assert.match(view.details(state)[2], /FAILED DIAGNOSTIC/);
});
