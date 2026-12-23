'use strict';
const fs = require('node:fs');
const path = require('node:path');
const [file, passes] = process.argv.slice(2);
if (!file || !/^[1-5]$/.test(passes)) throw Error('Expected a plan and 1 to 5 passes');
const root = fs.realpathSync('.planning/phases');
const target = fs.realpathSync(file);
const rel = path.relative(root, target);
if (rel.startsWith('..') || path.isAbsolute(rel) || !target.endsWith('-PLAN.md'))
  throw Error('Expected a local phase plan');
const original = fs.readFileSync(target, 'utf8');
const header = /^---\r?\n([\s\S]*?)\r?\n---\r?\n/.exec(original);
if (!header) throw Error('Missing front matter');
const rows = header[1].split(/\r?\n/).filter(x => /^requirements:/.test(x));
if (rows.length !== 1 || !/^requirements: \[[A-Z0-9,-]+(?: [A-Z0-9,-]+)*\]$/.test(rows[0]))
  throw Error('Use the workshop inline requirement list');
const ids = rows[0].slice(15, -1).split(',').map(x => x.trim());
if (ids.some(id => !/^[A-Z]+-[0-9]+$/.test(id))) throw Error('Invalid requirement ID');
const mark = '<!-- north-review:v1 -->';
const note = mark + ' Check ages 299 and 300, then acceptance at the boundary.';
function refine(text) {
  if (!ids.includes('REM-01')) return text;
  const nl = text.includes('\r\n') ? '\r\n' : '\n';
  const section = /^<verification>\r?\n([\s\S]*?)^<\/verification>\r?$/m.exec(text);
  if (!section || text.split('</verification>').length !== 2 ||
      text.split('<verification>').length !== 2)
    throw Error('Expected one verification section');
  const hits = text.split('<!-- north-review:').length - 1;
  if (hits > 1 || (hits === 1 && !section[1].split(/\r?\n/).includes(note)))
    throw Error('Conflicting or misplaced review note');
  if (hits) return text;
  return text.replace('</verification>', note + nl + '</verification>');
}
let result = original;
for (let i = 0; i < Number(passes); i++) result = refine(result);
if (result !== original) fs.writeFileSync(target, result, 'utf8');
console.log(result === original ? 'UNCHANGED' : 'REFINED');
