// Monta o comentário do PR a partir do relatório JSON do Drogonsec.
const MARCADOR = '<!-- drogonsec-resumo -->';
const ORDEM = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'INFO'];
const ICONE = { CRITICAL: '🔴', HIGH: '🟠', MEDIUM: '🟡', LOW: '🔵', INFO: '⚪' };
const LIMITE = 60000; // o GitHub não aceita comentários com mais de 65536 caracteres
const MAX_LINHAS = 10;

const peso = (s) => (ORDEM.includes(s) ? ORDEM.indexOf(s) : ORDEM.length);
const caminho = (f) => (f || '').replace(/^\/scan\//, '');
const limpar = (t) =>
  String(t ?? '').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/\|/g, '\\|').replace(/\s+/g, ' ').trim();
const cortar = (t, n) => (t.length > n ? `${t.slice(0, n - 1)}…` : t);

function compararVersoes(a, b) {
  const x = a.split(/[^0-9]+/).map(Number);
  const y = b.split(/[^0-9]+/).map(Number);
  for (let i = 0; i < Math.max(x.length, y.length); i++) {
    const d = (x[i] || 0) - (y[i] || 0);
    if (d) return d;
  }
  return 0;
}

// Junta os avisos do mesmo pacote: uma linha por pacote, com a versão que corrige todos.
function agruparPacotes(sca) {
  const grupos = new Map();
  for (const f of sca) {
    const chave = `${f.manifest_file}|${f.package_name}|${f.package_version}`;
    const g = grupos.get(chave) || {
      nome: f.package_name,
      versao: f.package_version,
      ficheiro: caminho(f.manifest_file),
      severidade: f.severity,
      avisos: 0,
      correcoes: [],
      via: f.direct ? null : (f.dependency_path || [])[0],
    };
    g.avisos++;
    if (peso(f.severity) < peso(g.severidade)) g.severidade = f.severity;
    if (f.fixed_version) g.correcoes.push(f.fixed_version);
    grupos.set(chave, g);
  }
  return [...grupos.values()]
    .map((g) => ({ ...g, corrigir: g.correcoes.sort(compararVersoes).pop() || null }))
    .sort((a, b) => peso(a.severidade) - peso(b.severidade) || b.avisos - a.avisos || a.nome.localeCompare(b.nome));
}

function contarPorFicheiro(relatorio) {
  const ficheiros = new Map();
  const somar = (ficheiro, severidade) => {
    const c = ficheiros.get(ficheiro) || { CRITICAL: 0, HIGH: 0, MEDIUM: 0, LOW: 0 };
    if (severidade in c) c[severidade]++;
    ficheiros.set(ficheiro, c);
  };
  for (const f of relatorio.sca_findings || []) somar(caminho(f.manifest_file), f.severity);
  for (const f of relatorio.sast_findings || []) somar(caminho(f.file), f.severity);
  for (const f of relatorio.leak_findings || []) somar(caminho(f.file), f.severity);
  return [...ficheiros.entries()].sort(
    ([, a], [, b]) => b.CRITICAL - a.CRITICAL || b.HIGH - a.HIGH || b.MEDIUM - a.MEDIUM || b.LOW - a.LOW
  );
}

function montarComentario(relatorio, linkExecucao) {
  const s = relatorio.stats || {};
  const sca = relatorio.sca_findings || [];
  const sast = relatorio.sast_findings || [];
  const leaks = relatorio.leak_findings || [];
  const linhas = [MARCADOR, '## 🛡️ Scan de segurança (Drogonsec)', ''];

  if (!s.total_findings) {
    linhas.push('✅ **Nenhum aviso encontrado.**', '', `Relatório completo nos artefactos da [execução do scan](${linkExecucao}).`);
    return linhas.join('\n');
  }

  linhas.push(
    `🔴 **${s.critical || 0} Critical** · 🟠 **${s.high || 0} High** · 🟡 ${s.medium || 0} Medium · 🔵 ${s.low || 0} Low` +
      ` — ${s.total_findings} avisos em ${sca.length ? 'dependências' : ''}${sca.length && sast.length ? ' e ' : ''}${sast.length ? 'código' : ''}`,
    ''
  );

  if (leaks.length) {
    linhas.push('### 🔑 Segredos expostos', '', '| | Tipo | Onde |', '|---|---|---|');
    for (const f of leaks.slice(0, MAX_LINHAS)) {
      linhas.push(`| ${ICONE[f.severity] || ''} | ${limpar(f.type)} | \`${caminho(f.file)}:${f.line}\` |`);
    }
    linhas.push('');
  }

  const pacotes = agruparPacotes(sca);
  if (pacotes.length) {
    linhas.push('### 🔥 Resolver primeiro', '', '| | Pacote | Versão | Corrigir para | Avisos | Onde |', '|---|---|---|---|---|---|');
    for (const p of pacotes.slice(0, MAX_LINHAS)) {
      const onde = `\`${p.ficheiro}\`${p.via ? ` · via \`${limpar(p.via)}\`` : ''}`;
      linhas.push(`| ${ICONE[p.severidade] || ''} | \`${limpar(p.nome)}\` | ${limpar(p.versao)} | ${p.corrigir ? `**${limpar(p.corrigir)}**` : '—'} | ${p.avisos} | ${onde} |`);
    }
    if (pacotes.length > MAX_LINHAS) linhas.push('', `_…e mais ${pacotes.length - MAX_LINHAS} pacotes na lista completa._`);
    linhas.push('');
  }

  const ficheiros = contarPorFicheiro(relatorio);
  linhas.push('### 📁 Ficheiros afetados', '', '| Ficheiro | 🔴 | 🟠 | 🟡 | 🔵 |', '|---|---|---|---|---|');
  for (const [ficheiro, c] of ficheiros.slice(0, MAX_LINHAS)) {
    linhas.push(`| \`${ficheiro}\` | ${c.CRITICAL} | ${c.HIGH} | ${c.MEDIUM} | ${c.LOW} |`);
  }
  linhas.push('');

  if (sast.length) {
    const codigo = [...sast].sort((a, b) => peso(a.severity) - peso(b.severity));
    linhas.push('### 🧩 Código', '', '| | Onde | Problema | Como corrigir |', '|---|---|---|---|');
    for (const f of codigo.slice(0, MAX_LINHAS)) {
      linhas.push(`| ${ICONE[f.severity] || ''} | \`${caminho(f.file)}:${f.line}\` | ${limpar(f.title)} | ${cortar(limpar(f.remediation), 140)} |`);
    }
    if (codigo.length > MAX_LINHAS) linhas.push('', `_…e mais ${codigo.length - MAX_LINHAS} avisos de código na lista completa._`);
    linhas.push('');
  }

  const fim = ['', `Relatório completo (HTML e JSON) nos artefactos da [execução do scan](${linkExecucao}).`];
  const detalhe = ['<details><summary>📋 Ver todos os avisos de dependências</summary>', '', '| | Pacote | CVE | Corrigir para | Ficheiro |', '|---|---|---|---|---|'];
  const ordenados = [...sca].sort((a, b) => peso(a.severity) - peso(b.severity) || a.package_name.localeCompare(b.package_name));
  let base = linhas.join('\n').length + fim.join('\n').length + 200;
  for (const f of ordenados) {
    const cve = f.advisory_url ? `[${limpar(f.cve)}](${f.advisory_url})` : limpar(f.cve);
    const linha = `| ${ICONE[f.severity] || ''} | \`${limpar(f.package_name)}\` ${limpar(f.package_version)} | ${cve} | ${limpar(f.fixed_version) || '—'} | \`${caminho(f.manifest_file)}\` |`;
    base += linha.length + 1;
    if (base > LIMITE) {
      detalhe.push('', '_Lista cortada por ser demasiado grande. Vê o relatório completo._');
      break;
    }
    detalhe.push(linha);
  }
  detalhe.push('', '</details>');
  if (sca.length) linhas.push(...detalhe);
  linhas.push(...fim);
  return linhas.join('\n');
}

module.exports = { montarComentario, agruparPacotes, MARCADOR };
