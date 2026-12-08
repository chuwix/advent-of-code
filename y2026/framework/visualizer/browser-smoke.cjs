const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
const { spawnSync } = require('node:child_process');

const [directory, chrome, profile] = process.argv.slice(2);
if (!directory || !chrome || !profile) throw new Error('Usage: node browser-smoke.cjs <export-directory> <chrome-binary> <temporary-profile>');
const script = fs.existsSync(path.join(directory, 'catalog.js')) ? 'dashboard-smoke.js' : 'browser-smoke.js';
fs.copyFileSync(path.join(__dirname, script), path.join(directory, 'browser-smoke.js'));
const html = fs.readFileSync(path.join(directory, 'index.html'), 'utf8')
  .replace('<script src="player.js">', '<script>window.requestAnimationFrame = callback => { window.replayFrame = callback; return 1; };</script><script src="player.js">')
  .replace('</body>', '<script src="browser-smoke.js"></script></body>');
fs.writeFileSync(path.join(directory, 'smoke.html'), html);
const result = spawnSync(chrome, ['--headless', `--user-data-dir=${profile}`, '--dump-dom', '--window-size=1400,900',
  `--screenshot=${path.resolve(directory, 'smoke.png')}`, pathToFileURL(path.resolve(directory, 'smoke.html')).href],
  { encoding: 'utf8', timeout: 30000 });
if (result.status !== 0 || !result.stdout.includes('data-smoke="passed"')) {
  throw new Error(`Browser smoke failed: ${result.error || result.stderr}\n${result.stdout}`);
}
console.log('Browser playback controls passed; screenshot: ' + path.join(directory, 'smoke.png'));
