const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');

test('live dashboard records only on click, supports refresh and recovers from errors', async () => {
  class Element {
    constructor(tag) { this.tag = tag; this.children = []; this.dataset = {}; this.value = ''; }
    append(...children) {
      this.children.push(...children);
      if (this.tag === 'select' && !this.value) this.value = children[0].value;
    }
    setAttribute(key, value) { this[key] = value; }
    removeAttribute(key) { delete this[key]; }
  }
  const elements = Object.fromEntries(['days', 'day-filter', 'input-kind', 'dashboard-hint'].map(id => [id, new Element('div')]));
  const document = { getElementById: id => elements[id], createElement: tag => new Element(tag) };
  const calls = [];
  let fail = false;
  const window = { CATALOG: { live: true, token: 'synthetic', kind: 'ALL', days: [{ day: 31, name: 'Synthetic', description: 'test',
    parts: [{ part: 1, inputs: [{ name: 'Example', href: 'day31-part1-example/index.html' }] }] }] }, location: {} };
  const fetch = async (url, options) => {
    calls.push({ url, options });
    return { ok: !fail, text: async () => 'Synthetic failure', json: async () => ({ href: 'recorded/index.html', cached: false }) };
  };
  vm.runInNewContext(fs.readFileSync(__dirname + '/dashboard.js', 'utf8'), { document, window, fetch });
  assert.equal(calls.length, 0);
  const group = elements.days.children[0].children[3].children[0];
  const link = group.children[1], refresh = group.children[2], status = group.children[3];
  await link.onclick({ preventDefault() {} });
  assert.equal(calls[0].url, '/api/run/day31-part1-example');
  assert.equal(calls[0].options.method, 'POST');
  assert.equal(calls[0].options.headers['X-Visualization-Token'], 'synthetic');
  assert.equal(window.location.href, 'recorded/index.html');
  await refresh.onclick();
  assert.equal(calls[1].url, '/api/run/day31-part1-example?refresh=true');
  fail = true;
  await refresh.onclick();
  assert.match(status.textContent, /Synthetic failure/);
  assert.equal(refresh.disabled, false);
});
