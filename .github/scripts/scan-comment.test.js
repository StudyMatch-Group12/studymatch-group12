// Correr com: node .github/scripts/scan-comment.test.js
const assert = require('node:assert');
const { montarComentario, agruparPacotes, MARCADOR } = require('./scan-comment');

const aviso = (severity, fixed_version, extra = {}) => ({
  package_name: 'node-forge',
  package_version: '1.4.0',
  fixed_version,
  manifest_file: '/scan/frontend/package-lock.json',
  severity,
  cve: 'CVE-1',
  direct: false,
  dependency_path: ['react-scripts', 'webpack-dev-server'],
  ...extra,
});

// Vários avisos do mesmo pacote dão uma linha, com a pior gravidade e a versão que corrige todos.
const [grupo] = agruparPacotes([aviso('HIGH', '1.3.2'), aviso('CRITICAL', '1.4.1'), aviso('MEDIUM', '1.4.0')]);
assert.strictEqual(grupo.avisos, 3);
assert.strictEqual(grupo.severidade, 'CRITICAL');
assert.strictEqual(grupo.corrigir, '1.4.1');
assert.strictEqual(grupo.ficheiro, 'frontend/package-lock.json');
assert.strictEqual(grupo.via, 'react-scripts');

// Versões comparadas por número, não por texto (8.4.31 < 8.5.23 < 8.10.0).
assert.strictEqual(agruparPacotes([aviso('HIGH', '8.10.0'), aviso('HIGH', '8.4.31'), aviso('HIGH', '8.5.23')])[0].corrigir, '8.10.0');

// Sem avisos: mensagem curta, com o marcador para atualizar sempre o mesmo comentário.
const vazio = montarComentario({ stats: { total_findings: 0 } }, 'https://x');
assert.ok(vazio.startsWith(MARCADOR));
assert.ok(vazio.includes('Nenhum aviso'));

// Texto com | não parte a tabela de markdown; o código mostra ficheiro, linha e correção.
const c = montarComentario({
  stats: { total_findings: 2, critical: 1, low: 1 },
  sca_findings: [aviso('CRITICAL', '1.4.1', { package_name: 'a|b' })],
  sast_findings: [{ severity: 'LOW', file: '/scan/src/App.js', line: 7, title: 'Promise', remediation: 'Usar .catch()' }],
}, 'https://x');
assert.ok(c.includes('a\\|b'));
assert.ok(c.includes('`src/App.js:7`'));
assert.ok(c.includes('Usar .catch()'));

// HTML nas descrições aparece como texto e não é apagado pelo GitHub.
const html = montarComentario({
  stats: { total_findings: 1, low: 1 },
  sast_findings: [{ severity: 'LOW', file: '/scan/a.html', line: 1, title: 'CSP', remediation: 'Usar <meta>' }],
}, 'https://x');
assert.ok(html.includes('Usar &lt;meta&gt;'));

console.log('scan-comment: todos os testes passaram');
