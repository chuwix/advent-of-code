const { test } = require('node:test');
const assert = require('node:assert/strict');
const { Timeline, initial, apply } = require('./timeline.js');

const events = [
  { type: 'graph', data: { part: 1, nodes: [{ id: 10, neighbours: [20] }, { id: 20, neighbours: [10] }] } },
  { type: 'removed', data: { ids: [10], degrees: [{ id: 20, degree: 0 }] } },
  { type: 'winner', data: { id: 20 } },
  { type: 'graph', data: { part: 2, nodes: [], anchors: [{ id: 10, x: 4, y: 5 }], target: 20 } },
  { type: 'row', data: { positions: [{ id: 10, x: 0, y: 0 }], row: 0 } },
  { type: 'orientation', data: { positions: [{ id: 10, x: 1, y: 0 }], name: 'SYNTHETIC' } },
  { type: 'alignment', data: { x: 3, y: 5 } },
  { type: 'matched', data: { target: 20, x: 4, y: 5 } },
];
test('arbitrary seeking equals sequential replay at every boundary', () => {
  const timeline = new Timeline(events, 2);
  for (const end of [8, 0, 5, 1, 7, 4, 2, 6, 3, 8]) {
    const expected = initial();
    events.slice(0, end).forEach(e => apply(expected, e));
    assert.deepEqual(timeline.seek(end), expected);
  }
});
test('returned state and caller events cannot corrupt checkpoints', () => {
  const input = JSON.parse(JSON.stringify(events));
  const timeline = new Timeline(input, 2);
  input[0].data.nodes.length = 0;
  const frame = timeline.seek(2);
  frame.nodes.length = 0; frame.removed.push(99);
  timeline.seek(1).nodes.length = 0;
  timeline.seek(5).positions.length = 0;
  assert.equal(timeline.seek(2).nodes.length, 2);
  assert.equal(timeline.seek(1).nodes.length, 2);
  assert.equal(timeline.seek(5).positions.length, 1);
  assert.deepEqual(timeline.seek(2).removed, [10]);
});
test('invalid indices and checkpoint intervals are rejected', () => {
  const timeline = new Timeline(events);
  for (const index of [-1, 9, 1.5, NaN]) assert.throws(() => timeline.seek(index));
  assert.throws(() => new Timeline(events, 0));
});

test('grid replay preserves recorded corners and outcomes across checkpoints', () => {
  const corners = [{ x: 2, y: 3, occupied: true }, { x: 6, y: 4, occupied: false }];
  const gridEvents = [
    { type: 'grid', data: { part: 2, cells: [[true, false]] } },
    ...Array.from({ length: 70 }, (_, i) => ({ type: 'candidate', data: { size: 9, rotation: i, corners, accepted: i % 3 === 0 } })),
    { type: 'complete', data: { total: 24 } },
  ];
  const timeline = new Timeline(gridEvents);
  for (let end = gridEvents.length; end >= 0; end--) {
    const expected = initial(); gridEvents.slice(0, end).forEach(e => apply(expected, e));
    assert.deepEqual(timeline.seek(end), expected);
  }
  const frame = timeline.seek(33);
  frame.cells[0][0] = false; frame.accepted[0].corners[0].x = 999;
  assert.equal(timeline.seek(33).cells[0][0], true);
  assert.equal(timeline.seek(33).accepted[0].corners[0].x, 2);
  assert.equal(timeline.seek(72).total, 24);
  assert.equal(timeline.seek(72).candidate, null);
});
