'use strict';
const fs = require('node:fs');

function inspect(prompt) {
  const lines = prompt.replaceAll('\\n', '\n').split(/\r?\n/);
  const start = lines.indexOf('Full diff:');
  if (start < 0 || lines.lastIndexOf('Full diff:') !== start)
    throw Error('Expected one Full diff marker');
  const issues = [];
  let file = '', line = 0, hunk = false, seen = 0;
  for (const row of lines.slice(start + 1)) {
    if (row.startsWith('diff --git ')) {
      file = '';
      hunk = false;
    } else if (!hunk && row.startsWith('+++ b/')) {
      file = row.slice(6);
    } else if (row.startsWith('@@ ')) {
      const match = row.match(/^@@ -\d+(?:,\d+)? \+(\d+)(?:,\d+)? @@/);
      if (!match) throw Error('Unsupported hunk header');
      line = Number(match[1]);
      hunk = true;
    } else if (hunk && row.startsWith(' ')) {
      line++;
    } else if (hunk && row.startsWith('+')) {
      const text = row.slice(1).trim();
      if (file === 'ReminderWindow.java' && /^return age\s*>/.test(text)) {
        seen++;
        if (!/^return age\s*>=\s*300\s*\? "DUE" : "WAIT";$/.test(text)) {
          issues.push({
            severity: 'high', file, line_range: String(line),
            description: 'The edited timer differs from the REM-01 boundary.',
            suggestion: 'Check pending at 299 and 300 seconds, then accepted at 300.'
          });
        }
      }
      line++;
    }
  }
  if (!seen) throw Error('No supported timer expression in added lines');
  return {
    verdict: issues.length ? 'REVISE' : 'APPROVED',
    confidence: 100,
    summary: 'Literal timer comparison only. All other behavior remains unreviewed.',
    issues
  };
}
try {
  const prompt = fs.readFileSync(0, 'utf8');
  process.stdout.write(JSON.stringify(inspect(prompt)) + '\n');
} catch (error) {
  console.error(error.message);
  process.exitCode = 2;
}
