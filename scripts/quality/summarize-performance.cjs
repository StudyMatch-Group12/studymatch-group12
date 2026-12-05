const fs = require('node:fs');
const path = require('node:path');
const directory = process.argv[2];
const summary = {};
for (const name of ['baseline', 'concurrent']) {
  const rows = fs.readFileSync(path.join(directory, name + '.jtl'), 'utf8').trim().split(/\r?\n/);
  const header = rows.shift().split(',');
  const column = key => header.indexOf(key);
  const records = rows.map(row => [...row.matchAll(/(?:^|,)("(?:[^"]|"")*"|[^,]*)/g)]
    .map(match => match[1].replace(/^"|"$/g, '').replace(/""/g, '"')));
  if (!records.length) throw new Error('Empty JMeter results');
  const times = records.map(row => Number(row[column('elapsed')])).sort((a, b) => a - b);
  const start = Math.min(...records.map(row => Number(row[column('timeStamp')])));
  const end = Math.max(...records.map(row => Number(row[column('timeStamp')]) + Number(row[column('elapsed')])));
  const errors = records.filter(row => row[column('success')] !== 'true').length;
  const percentile = p => times[Math.max(0, Math.ceil(p * times.length) - 1)];
  summary[name] = { samples: records.length, users: name === 'baseline' ? 1 : 20,
    rampSeconds: name === 'baseline' ? 1 : 5, scheduledSeconds: 30, thinkTimeMs: 100,
    meanMs: +(times.reduce((a, b) => a + b, 0) / times.length).toFixed(3),
    medianMs: percentile(.5), p95Ms: percentile(.95),
    throughputPerSecond: +(records.length * 1000 / (end - start)).toFixed(3),
    errors, errorPercent: +(errors * 100 / records.length).toFixed(3), observationSeconds: +((end - start) / 1000).toFixed(3) };
}
fs.writeFileSync(path.join(directory, 'summary.json'), JSON.stringify(summary, null, 2) + '\n');
if (Object.values(summary).some(run => run.errors)) process.exitCode = 1;
