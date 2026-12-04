const fs = require('node:fs');
const [input, output] = process.argv.slice(2);
const xml = fs.readFileSync(input, 'utf8');
function counters(text) {
  return Object.fromEntries([...text.matchAll(/<counter type="([^"]+)" missed="(\d+)" covered="(\d+)"\s*\/>/g)]
    .map(([, type, missed, covered]) => {
      const total = Number(missed) + Number(covered);
      return [type, { missed: +missed, covered: +covered, total,
        percent: total ? +(100 * covered / total).toFixed(2) : null }];
    }));
}
const classes = [...xml.matchAll(/<class name="([^"]+)"[^>]*>([\s\S]*?)<\/class>/g)]
  .map(([, name, body]) => ({ name, ...counters(body.replace(/<method\b[\s\S]*?<\/method>/g, '')) }));
const total = counters(xml.slice(xml.lastIndexOf('</package>') + '</package>'.length));
fs.writeFileSync(output, JSON.stringify({ total, classes }, null, 2) + '\n');
