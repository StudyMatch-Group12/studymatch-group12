// Valida o percurso nota -> perfil -> grupos numa instalação limpa. Ver docs/phase3/16-dados-iniciais.md.
const base = process.env.STUDYMATCH_BASE_URL ?? 'http://127.0.0.1:8080';
const utilizador = process.env.GROUP_ADMIN_USERNAME ?? 'docente';
const palavraPasse = process.env.GROUP_ADMIN_PASSWORD;
if (!palavraPasse) throw new Error('Defina GROUP_ADMIN_PASSWORD (a palavra-passe cujo hash está em GROUP_ADMIN_PASSWORD_HASH).');
const auth = 'Basic ' + Buffer.from(`${utilizador}:${palavraPasse}`).toString('base64');
const json = { 'Content-Type': 'application/json' };
let falhas = 0;
const linha = (ok, texto) => { if (!ok) falhas++; console.log(`${ok ? 'PASS' : 'FAIL'}  ${texto}`); };
const chamar = async (metodo, caminho, corpo, extra = {}) => {
  const r = await fetch(base + caminho, { method: metodo, headers: { ...json, ...extra }, body: corpo ? JSON.stringify(corpo) : undefined });
  const texto = await r.text();
  let dados; try { dados = JSON.parse(texto); } catch { dados = texto; }
  return { status: r.status, dados };
};

const unidades = (await chamar('GET', '/api/course-units')).dados;
const uc = Object.fromEntries(unidades.map(u => [u.code, u.id]));
linha(unidades.length === 11, `GET /api/course-units devolve ${unidades.length} UCs (esperado 11)`);

const sufixo = Date.now();
const alunos = {};
for (const [chave, nome] of [['A', 'Aluno A'], ['B', 'Aluno B'], ['C', 'Aluno C'], ['D', 'Aluno D']]) {
  const numero = `V${sufixo}${chave}`;
  const r = await chamar('POST', '/api/estudantes', { nome, email: `validacao-${sufixo}-${chave}@upt.pt`, password: crypto.randomUUID(), numeroEstudante: numero, curso: 'EI' });
  alunos[chave] = { id: r.dados.id, numero };
  linha(r.status === 201, `Criar ${nome}: HTTP ${r.status}`);
}

const nota = async (chave, codigo, valor) => {
  const r = await chamar('POST', `/api/estudantes/${alunos[chave].id}/enrollments`, { courseUnitId: uc[codigo], academicYear: '2025/2026', grade: valor });
  linha(r.status === 201, `Nota ${valor} em ${codigo} para o aluno ${chave}: HTTP ${r.status}`);
};
const perfil = async (chave) => (await chamar('GET', `/api/competencias/estudantes/${alunos[chave].numero}`)).dados;
const esperar = (lista, nome, nivel, origem, etiqueta) => {
  const c = lista.find(x => x.nome === nome);
  linha(c && c.nivel === nivel && c.origem === origem, `${etiqueta}: ${nome} = nível ${c?.nivel} (${c?.origem}); esperado ${nivel} (${origem})`);
};

// A: Programação = (18*90 + 16*100) / 190 = 16,95 -> nível 4
await nota('A', 'EI-FP', 18); await nota('A', 'EI-AED', 16);
esperar(await perfil('A'), 'Programação', 4, 'HISTORICO_ACADEMICO', 'Aluno A');
// B: nota 12 em EI-POO (Programação 90, Trabalho em equipa 30) -> nível 2 nas duas
await nota('B', 'EI-POO', 12);
const pb = await perfil('B');
esperar(pb, 'Programação', 2, 'HISTORICO_ACADEMICO', 'Aluno B'); esperar(pb, 'Trabalho em equipa', 2, 'HISTORICO_ACADEMICO', 'Aluno B');
// C: nota 15 em EI-ES (3 competências) -> nível 3 nas três
await nota('C', 'EI-ES', 15);
const pc = await perfil('C');
for (const n of ['Programação', 'Comunicação', 'Trabalho em equipa']) esperar(pc, n, 3, 'HISTORICO_ACADEMICO', 'Aluno C');
// D: autoavaliação 5 em Programação, depois nota 10 em EI-FP (nível 2): round((5 + 2) / 2) = 4, origem MISTO
const cs = await chamar('POST', `/api/estudantes/${alunos.D.id}/cold-start`, { interesses: 'dados', preferenciaPapel: 'programador', niveis: { 1: 5 } });
linha(cs.status < 300, `Cold start do aluno D: HTTP ${cs.status}`);
esperar(await perfil('D'), 'Programação', 5, 'AUTOAVALIACAO', 'Aluno D (antes da nota)');
await nota('D', 'EI-FP', 10);
esperar(await perfil('D'), 'Programação', 4, 'MISTO', 'Aluno D (depois da nota)');

// Geração de grupos com estes 4 alunos
const ids = Object.values(alunos).map(a => a.id);
const semCredenciais = await chamar('POST', '/api/grouping-contexts', { name: 'Validação', studentIds: ids });
linha(semCredenciais.status === 401, `Criar contexto sem credenciais: HTTP ${semCredenciais.status} (esperado 401)`);
const contexto = await chamar('POST', '/api/grouping-contexts', { name: 'Validação MySQL limpo', studentIds: ids }, { Authorization: auth });
linha(contexto.status === 201, `Criar contexto com credenciais: HTTP ${contexto.status}`);
const geracao = await chamar('POST', `/api/grouping-contexts/${contexto.dados.id}/generations`, undefined, { Authorization: auth });
linha(geracao.status === 201, `Gerar grupos: HTTP ${geracao.status}`);
const grupos = geracao.dados.groups ?? [];
linha(grupos.length === 1 && grupos[0].members.length === 4, `1 grupo com 4 membros (obtido: ${grupos.length} grupo(s), ${grupos[0]?.members.length} membros)`);
linha(typeof grupos[0]?.meanScore === 'number', `Indicadores presentes: média ${grupos[0]?.meanScore}, diferença ${grupos[0]?.scoreSpread}, complementares ${JSON.stringify(grupos[0]?.complementaryCompetencyIds)}`);
const lida = await chamar('GET', `/api/group-generations/${geracao.dados.id}`);
linha(lida.status === 200 && lida.dados.groups[0].members.length === 4, `Consultar a geração gravada: HTTP ${lida.status}`);

console.log(falhas === 0 ? '\nRESULTADO: todas as verificações passaram' : `\nRESULTADO: ${falhas} verificação(ões) falharam`);
process.exitCode = falhas === 0 ? 0 : 1;
