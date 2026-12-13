const { test } = require('node:test');
const assert = require('node:assert/strict');
const renderer = require('./smt-renderer.js');
const { Timeline, initial, apply } = require('./timeline.js');
const events = [
  { type: 'smt-problem', data: { target: 'A', domain: 'REAL', rules: [{ id: 0, labels: ['A', 'B', 'C'], description: 'Synthetic relation' }] } },
  { type: 'smt-rule', data: { id: 0 } },
  { type: 'smt-assert', data: { expression: '(= A_x B_x)' } },
  { type: 'smt-assert', data: { expression: '(= A_y C_y)' } },
  { type: 'smt-check-start', data: {} },
  { type: 'smt-check-end', data: { status: 'sat', elapsedNanos: '1200000' } },
  { type: 'smt-values', data: { values: [{ symbol: 'A_x', value: '1/2' }] } },
];
test('SMT seek state matches sequential replay without copying a growing assertion history', () => {
  const timeline = new Timeline(events, 2);
  for (const index of [7, 0, 3, 1, 6, 2, 5, 4]) {
    const state = initial(); events.slice(0, index).forEach(e => apply(state, e));
    assert.deepEqual(timeline.seek(index), state);
  }
  const state = timeline.seek(7); state.modelValues[0].value = 'mutated';
  assert.equal(timeline.seek(7).modelValues[0].value, '1/2');
});
test('SMT inspection reveals equations only after assertion, never claims uniqueness or evaluation direction', () => {
  const view = renderer({ events }), timeline = new Timeline(events);
  assert.equal(view.bounds().length, 3);
  assert.equal(view.pick(0, 0), 'A');
  assert.doesNotMatch(view.inspect(timeline.seek(2)), /\(= A_x/);
  assert.match(view.inspect(timeline.seek(3)), /\(= A_x/);
  assert.doesNotMatch(view.inspect(timeline.seek(3)), /\(= A_y/);
  assert.match(view.details(timeline.seek(7))[2], /A_x = 1\/2/);
  assert.match(view.details(timeline.seek(7))[2], /not a uniqueness proof/);
  view.focus('UNKNOWN', true); assert.equal(view.bounds().length, 0);
  assert.match(view.inspect(timeline.seek(7)), /No recorded label/);
  view.focus('A', false);
  const context = new Proxy({}, { get: () => (...args) => {
    args.filter(a => typeof a === 'number').forEach(n => assert.ok(Number.isFinite(n)));
  }, set: () => true });
  view.draw(context, timeline.seek(7), 1, true);
});
