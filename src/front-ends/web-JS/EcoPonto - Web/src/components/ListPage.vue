<script setup>
import { computed, ref, watch } from 'vue'

const DENUNCIAS_INICIAIS = [
  { id: 'DEN-2026-001', local: 'Centro — Rua Principal', categoria: 'Descarte irregular', data: '06/11/2026', prioridade: 'Alta', status: 'Nova', responsavel: 'Equipe Centro', descricao: 'Resíduos descartados em área próxima à via principal.' },
  { id: 'DEN-2026-002', local: 'Bairro São José', categoria: 'Acúmulo de lixo', data: '05/11/2026', prioridade: 'Média', status: 'Em análise', responsavel: 'Equipe Norte', descricao: 'Moradores relatam atraso na rota de coleta seletiva e presença de materiais recicláveis acumulados na calçada.' },
  { id: 'DEN-2026-003', local: 'Praça da Matriz', categoria: 'Entulho', data: '05/11/2026', prioridade: 'Baixa', status: 'Resolvida', responsavel: 'Equipe Centro', descricao: 'Entulho recolhido pela equipe responsável.' },
  { id: 'DEN-2026-004', local: 'Rua das Flores', categoria: 'Descarte irregular', data: '04/11/2026', prioridade: 'Alta', status: 'Em análise', responsavel: 'Equipe Sul', descricao: 'Descarte de materiais em calçada pública.' },
  { id: 'DEN-2026-005', local: 'Bairro Vila Nova', categoria: 'Queimada', data: '03/11/2026', prioridade: 'Alta', status: 'Nova', responsavel: 'Não atribuído', descricao: 'Relato de queimada em terreno próximo às residências.' },
  { id: 'DEN-2026-006', local: 'Avenida Central', categoria: 'Poluição', data: '02/11/2026', prioridade: 'Média', status: 'Arquivada', responsavel: 'Equipe Centro', descricao: 'Ocorrência analisada e arquivada.' },
]

const EQUIPES = ['Equipe Centro', 'Equipe Norte', 'Equipe Sul', 'Equipe Leste', 'Equipe Oeste']
const denuncias = ref([...DENUNCIAS_INICIAIS])
const pesquisa = ref('')
const filtroStatus = ref('Todos')
const filtroPrioridade = ref('Todas')
const selecionada = ref(null)
const modalNova = ref(false)
const novaDenuncia = ref({ local: '', categoria: 'Descarte irregular', prioridade: 'Média', descricao: '' })

const denunciasFiltradas = computed(() => {
  const termo = pesquisa.value.toLowerCase()
  return denuncias.value.filter((item) => {
    const correspondePesquisa = `${item.id} ${item.local} ${item.categoria} ${item.responsavel}`.toLowerCase().includes(termo)
    const correspondeStatus = filtroStatus.value === 'Todos' || item.status === filtroStatus.value
    const correspondePrioridade = filtroPrioridade.value === 'Todas' || item.prioridade === filtroPrioridade.value
    return correspondePesquisa && correspondeStatus && correspondePrioridade
  })
})

function cadastrarDenuncia() {
  const nova = {
    id: `DEN-2026-${String(denuncias.value.length + 1).padStart(3, '0')}`,
    ...novaDenuncia.value,
    data: new Date().toLocaleDateString('pt-BR'),
    status: 'Nova',
    responsavel: 'Não atribuído',
  }
  denuncias.value.unshift(nova)
  novaDenuncia.value = { local: '', categoria: 'Descarte irregular', prioridade: 'Média', descricao: '' }
  modalNova.value = false
}

function atualizarDenuncia(id, alteracoes) {
  denuncias.value = denuncias.value.map((item) => item.id === id ? { ...item, ...alteracoes } : item)
  if (selecionada.value?.id === id) Object.assign(selecionada.value, alteracoes)
}

function normalizarClasse(valor) {
  return valor.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replaceAll(' ', '-')
}
function classeStatus(valor) {
  return normalizarClasse(valor)
}
function classePrioridade(valor) {
  return normalizarClasse(valor)
}

const statusCount = (valor) => denuncias.value.filter((item) => item.status === valor).length
const status = ref('')
const equipe = ref('')
const observacao = ref('')
const observacoes = ref([])
const historico = ref([])

watch(selecionada, (denuncia) => {
  if (!denuncia) return
  status.value = denuncia.status
  equipe.value = denuncia.responsavel
  observacao.value = ''
  observacoes.value = []
  historico.value = [
    { titulo: 'Denúncia recebida', descricao: 'Registro encaminhado pelos canais oficiais do EcoPonto.', data: '05 nov. 2026 · 09:42', concluido: true },
    { titulo: 'Triagem realizada', descricao: 'Categoria e prioridade confirmadas pela central.', data: '05 nov. 2026 · 10:06', concluido: true },
    { titulo: 'Em análise', descricao: 'Acompanhamento pela equipe responsável.', data: 'Em andamento', concluido: denuncia.status === 'Em análise' },
    { titulo: 'Resolução', descricao: 'Conclusão do atendimento da ocorrência.', data: 'Aguardando conclusão', concluido: denuncia.status === 'Resolvida' },
  ]
}, { immediate: true })

function abrirDetalhes(item) { selecionada.value = item }
function atualizarStatus(novoStatus) {
  status.value = novoStatus
  atualizarDenuncia(selecionada.value.id, { status: novoStatus, responsavel: equipe.value })
  historico.value.push({ titulo: `Status atualizado: ${novoStatus}`, descricao: 'Atualização realizada pelo administrador.', data: new Date().toLocaleString('pt-BR'), concluido: true })
}
function assumirDenuncia() {
  const novaEquipe = 'Equipe Centro'
  equipe.value = novaEquipe
  const novoStatus = status.value === 'Nova' ? 'Em análise' : status.value
  atualizarDenuncia(selecionada.value.id, { responsavel: novaEquipe, status: novoStatus })
  status.value = novoStatus
  historico.value.push({ titulo: 'Equipe assumiu a denúncia', descricao: `${novaEquipe} ficou responsável pelo atendimento.`, data: new Date().toLocaleString('pt-BR'), concluido: true })
}
function atribuirEquipe() {
  atualizarDenuncia(selecionada.value.id, { responsavel: equipe.value })
  historico.value.push({ titulo: 'Equipe responsável atualizada', descricao: `Ocorrência atribuída à ${equipe.value}.`, data: new Date().toLocaleString('pt-BR'), concluido: true })
}
function adicionarObservacao() {
  if (!observacao.value.trim()) return
  observacoes.value.push({ texto: observacao.value, data: new Date().toLocaleString('pt-BR') })
  observacao.value = ''
}
</script>

<template>
  <section v-if="selecionada" class="eco-detail-page">
    <button class="detail-back" type="button" @click="selecionada = null">← Voltar para lista de denúncias</button>

    <header class="detail-header">
      <div class="detail-title-area">
        <h1>{{ selecionada.id }}</h1>
        <div class="detail-tags">
          <span class="detail-tag" :class="classeStatus(selecionada.status)">{{ selecionada.status }}</span>
          <span class="detail-tag" :class="classePrioridade(selecionada.prioridade)">{{ selecionada.prioridade }} prioridade</span>
        </div>
        <p class="detail-subtitle">{{ selecionada.categoria }} · Recebida em {{ selecionada.data }}</p>
      </div>
      <div class="detail-actions">
        <button class="detail-button" type="button" @click="assumirDenuncia">Atribuir equipe</button>
        <button class="detail-button primary" type="button" @click="atualizarStatus(selecionada.status === 'Resolvida' ? 'Em análise' : 'Resolvida')">
          {{ selecionada.status === 'Resolvida' ? 'Reabrir denúncia' : 'Atualizar status' }}
        </button>
      </div>
    </header>

    <div class="detail-grid">
      <div class="detail-main-column">
        <article class="detail-card">
          <h2>Descrição da denúncia</h2>
          <p>{{ selecionada.descricao }}</p>
        </article>
        <article class="detail-card">
          <h2><span class="detail-icon">◷</span> Histórico de atualizações</h2>
          <div class="detail-timeline">
            <div v-for="(item, index) in historico" :key="index" class="detail-timeline-item">
              <div class="detail-timeline-marker" :class="{ active: item.concluido }" />
              <div class="detail-timeline-content">
                <strong>{{ item.titulo }}</strong><p>{{ item.descricao }}</p><small>{{ item.data }}</small>
              </div>
            </div>
          </div>
        </article>
        <article class="detail-card">
          <h2><span class="detail-icon">✎</span> Observações internas</h2>
          <p v-if="observacoes.length === 0">Ainda não há observações operacionais registradas.</p>
          <div v-for="(item, index) in observacoes" :key="index" class="detail-note">
            <strong>Administrador</strong><small>{{ item.data }}</small><p>{{ item.texto }}</p>
          </div>
          <form class="detail-note-form" @submit.prevent="adicionarObservacao">
            <input v-model="observacao" placeholder="Escreva uma observação..." />
            <button type="submit">Adicionar</button>
          </form>
        </article>
      </div>

      <aside class="detail-side-column">
        <article class="detail-card">
          <h2><span class="detail-icon">⌖</span> Localização</h2>
          <p class="detail-location">{{ selecionada.local }}</p>
          <p>Chã do Pilar · Pilar, AL</p>
          <div class="detail-map" />
          <p class="detail-footnote">Localização ilustrativa. Coordenadas reais ainda não cadastradas.</p>
        </article>
        <article class="detail-card">
          <h2><span class="detail-icon">♙</span> Equipe responsável</h2>
          <div class="detail-team-box"><strong>{{ equipe }}</strong><p>Equipe habilitada para atendimento desta ocorrência.</p></div>
          <label class="detail-label">Atribuir equipe</label>
          <select v-model="equipe" class="detail-team-select" @change="atribuirEquipe">
            <option>Não atribuído</option>
            <option v-for="item in EQUIPES" :key="item">{{ item }}</option>
          </select>
        </article>
        <article class="detail-card">
          <h2><span class="detail-icon">♧</span> Anexos</h2>
          <div class="detail-attachment"><div class="detail-file-icon">▧</div><div><strong>registro-local.jpg</strong><small>Anexo ilustrativo · 1,2 MB</small></div></div>
          <p class="detail-footnote">Nenhum arquivo real foi enviado para esta ocorrência.</p>
        </article>
        <article class="detail-card">
          <h2><span class="detail-icon">✓</span> Situação atual</h2>
          <p>Atualize a situação do atendimento:</p>
          <select class="detail-status-select" :value="selecionada.status" @change="atualizarStatus($event.target.value)">
            <option>Nova</option><option>Em análise</option><option>Resolvida</option><option>Arquivada</option>
          </select>
        </article>
      </aside>
    </div>
  </section>

  <section v-else class="eco-list-page">
    <div class="eco-list-heading">
      <div><h1>Lista de denúncias</h1><p>Consulte, filtre e acompanhe as ocorrências ambientais.</p></div>
      <button class="eco-list-primary" type="button" @click="modalNova = true">+ Nova denúncia</button>
    </div>

    <div class="eco-list-summary">
      <article><span>Total de denúncias</span><strong>{{ denuncias.length }}</strong></article>
      <article><span>Novas</span><strong>{{ statusCount('Nova') }}</strong></article>
      <article><span>Em análise</span><strong>{{ statusCount('Em análise') }}</strong></article>
      <article><span>Resolvidas</span><strong>{{ statusCount('Resolvida') }}</strong></article>
    </div>

    <div class="eco-list-filters">
      <input v-model="pesquisa" class="eco-list-search" placeholder="Buscar por código, local ou categoria..." />
      <select v-model="filtroStatus"><option>Todos</option><option>Nova</option><option>Em análise</option><option>Resolvida</option><option>Arquivada</option></select>
      <select v-model="filtroPrioridade"><option>Todas</option><option>Alta</option><option>Média</option><option>Baixa</option></select>
    </div>

    <div class="eco-list-table-card">
      <div class="eco-list-table-title"><h2>Ocorrências registradas</h2><span>{{ denunciasFiltradas.length }} resultado(s)</span></div>
      <div class="eco-list-table-wrap">
        <table class="eco-list-table">
          <colgroup><col style="width:16%" /><col style="width:17%" /><col style="width:15%" /><col style="width:10%" /><col style="width:12%" /><col style="width:14%" /><col style="width:16%" /></colgroup>
          <thead><tr><th>IDENTIFICAÇÃO</th><th>LOCAL</th><th>CATEGORIA</th><th>DATA</th><th>PRIORIDADE</th><th>STATUS</th><th>AÇÃO</th></tr></thead>
          <tbody>
            <tr v-for="item in denunciasFiltradas" :key="item.id">
              <td><span class="eco-list-id">{{ item.id }}</span></td><td>{{ item.local }}</td><td>{{ item.categoria }}</td><td>{{ item.data }}</td>
              <td><span class="eco-list-tag" :class="`eco-priority-${classePrioridade(item.prioridade)}`">{{ item.prioridade }}</span></td>
              <td><span class="eco-list-tag" :class="`eco-status-${classeStatus(item.status)}`">{{ item.status }}</span></td>
              <td><button class="eco-list-action" type="button" @click="abrirDetalhes(item)">Detalhes</button></td>
            </tr>
            <tr v-if="denunciasFiltradas.length === 0"><td colspan="7" class="eco-list-empty">Nenhuma denúncia encontrada com esses filtros.</td></tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="modalNova" class="eco-list-modal-bg" @click.self="modalNova = false">
      <form class="eco-list-modal" @submit.prevent="cadastrarDenuncia">
        <h2>Registrar nova denúncia</h2>
        <label>Local da ocorrência</label>
        <input v-model="novaDenuncia.local" required placeholder="Ex.: Centro — Rua Principal" />
        <label>Categoria</label>
        <select v-model="novaDenuncia.categoria"><option>Descarte irregular</option><option>Acúmulo de lixo</option><option>Entulho</option><option>Queimada</option><option>Poluição</option><option>Outro</option></select>
        <label>Prioridade</label>
        <select v-model="novaDenuncia.prioridade"><option>Alta</option><option>Média</option><option>Baixa</option></select>
        <label>Descrição</label>
        <textarea v-model="novaDenuncia.descricao" required placeholder="Descreva a ocorrência..." />
        <div class="eco-list-modal-actions">
          <button type="button" class="eco-list-secondary" @click="modalNova = false">Cancelar</button>
          <button type="submit" class="eco-list-primary">Cadastrar denúncia</button>
        </div>
      </form>
    </div>
  </section>
</template>



<style>
.eco-list-page { padding: 28px; color: #20352a; }
.eco-list-heading { display:flex; justify-content:space-between; align-items:center; gap:16px; margin-bottom:25px; flex-wrap:wrap; }
.eco-list-heading h1 { margin:0 0 7px; font-size:25px; color:#173d2b; }
.eco-list-heading p { margin:0; color:#78877d; font-size:14px; }
.eco-list-primary { border:0; border-radius:9px; padding:12px 18px; background:#16834b; color:white; font-weight:600; cursor:pointer; }
.eco-list-primary:hover { background:#11683b; }
.eco-list-summary { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:15px; margin-bottom:22px; }
.eco-list-summary article { background:white; border:1px solid #e8eee9; border-radius:12px; padding:18px; }
.eco-list-summary span { display:block; color:#78877d; font-size:13px; margin-bottom:10px; }
.eco-list-summary strong { font-size:25px; color:#183e2c; }
.eco-list-filters { display:flex; flex-wrap:wrap; gap:12px; padding:18px; background:white; border:1px solid #e8eee9; border-radius:12px; margin-bottom:18px; }
.eco-list-filters input,.eco-list-filters select { min-height:42px; border:1px solid #dfe7e1; border-radius:8px; padding:0 12px; background:#fff; color:#304438; font-size:13px; }
.eco-list-search { flex:1; min-width:200px; }
.eco-list-table-card { background:white; border:1px solid #e8eee9; border-radius:12px; overflow:hidden; }
.eco-list-table-title { padding:19px 20px; border-bottom:1px solid #edf1ed; display:flex; justify-content:space-between; align-items:center; gap:10px; }
.eco-list-table-title h2 { font-size:16px; margin:0; color:#214330; }
.eco-list-table-title span { font-size:12px; color:#829087; }
.eco-list-table-wrap { width:100%; overflow-x:auto; }
.eco-list-table { width:100%; min-width:0; table-layout:fixed; border-collapse:collapse; font-size:12px; }
.eco-list-table th { text-align:left; padding:14px 10px; background:#f7faf7; color:#718075; font-size:10px; letter-spacing:.25px; overflow-wrap:anywhere; }
.eco-list-table td { padding:14px 10px; border-top:1px solid #edf1ed; color:#526257; overflow-wrap:anywhere; word-break:normal; vertical-align:middle; }
.eco-list-table th:first-child,.eco-list-table td:first-child { width:16%; }
.eco-list-table th:nth-child(2),.eco-list-table td:nth-child(2) { width:17%; }
.eco-list-table th:nth-child(3),.eco-list-table td:nth-child(3) { width:15%; }
.eco-list-table th:nth-child(4),.eco-list-table td:nth-child(4) { width:10%; }
.eco-list-table th:nth-child(5),.eco-list-table td:nth-child(5) { width:12%; }
.eco-list-table th:nth-child(6),.eco-list-table td:nth-child(6) { width:14%; }
.eco-list-table th:last-child,.eco-list-table td:last-child { width:16%; text-align:center; }
.eco-list-id { color:#16834b; font-weight:700; overflow-wrap:anywhere; }
.eco-list-action { white-space:nowrap; padding:7px 9px; border:1px solid #dce8df; color:#16834b; background:white; border-radius:7px; cursor:pointer; font-weight:600; font-size:12px; }
.eco-list-table tbody tr:hover { background:#f9fcf9; }
.eco-list-tag { display:inline-block; padding:5px 9px; border-radius:20px; font-size:11px; font-weight:600; white-space:nowrap; }
.eco-priority-alta,.detail-tag.alta { background:#fff0ed; color:#c34d39; }
.eco-priority-media,.detail-tag.media { background:#fff6df; color:#a87816; }
.eco-priority-baixa,.detail-tag.baixa { background:#eaf4ff; color:#3973ae; }
.eco-status-nova,.detail-tag.nova { background:#edf4ff; color:#3973ae; }
.eco-status-em-analise,.detail-tag.em-analise { background:#fff6df; color:#a87816; }
.eco-status-resolvida,.detail-tag.resolvida { background:#e8f7ee; color:#24824c; }
.eco-status-arquivada,.detail-tag.arquivada { background:#f0f1f2; color:#69736d; }
.eco-list-empty { padding:35px !important; text-align:center; color:#849087 !important; }
.eco-list-modal-bg { position:fixed; inset:0; z-index:1000; background:rgba(15,35,23,.48); display:flex; align-items:center; justify-content:center; padding:18px; }
.eco-list-modal { width:100%; max-width:520px; max-height:90vh; overflow-y:auto; background:white; border-radius:14px; padding:24px; box-shadow:0 18px 55px rgba(0,0,0,.18); }
.eco-list-modal h2 { margin:0 0 20px; color:#183e2c; font-size:20px; }
.eco-list-modal label { display:block; margin:13px 0 6px; color:#526257; font-size:13px; font-weight:600; }
.eco-list-modal input,.eco-list-modal select,.eco-list-modal textarea { width:100%; box-sizing:border-box; border:1px solid #dfe7e1; border-radius:8px; padding:11px; font:inherit; color:#304438; background:white; }
.eco-list-modal textarea { min-height:90px; resize:vertical; }
.eco-list-modal-actions { display:flex; justify-content:flex-end; gap:10px; margin-top:22px; }
.eco-list-secondary { border:1px solid #dfe7e1; border-radius:8px; padding:10px 15px; background:white; cursor:pointer; color:#526257; }
.eco-detail-page { padding:25px 28px 40px; color:#20352a; max-width:1500px; margin:0 auto; }
.detail-back { border:0; background:transparent; color:#16834b; font-weight:600; cursor:pointer; padding:5px 0 18px; font-size:13px; }
.detail-header { display:flex; justify-content:space-between; align-items:center; gap:18px; flex-wrap:wrap; margin-bottom:22px; }
.detail-title-area h1 { font-size:23px; margin:0 0 10px; color:#173d2b; }
.detail-subtitle { font-size:12px; color:#839087; margin:10px 0 0; }
.detail-tags,.detail-actions { display:flex; gap:8px; flex-wrap:wrap; align-items:center; }
.detail-tag { padding:5px 10px; border-radius:20px; font-size:11px; font-weight:700; }
.detail-button { padding:10px 14px; border-radius:8px; border:1px solid #dce8df; background:white; color:#16834b; font-weight:600; cursor:pointer; font-size:12px; }
.detail-button.primary { background:#16834b; color:white; border-color:#16834b; }
.detail-button.primary:hover { background:#11683b; }
.detail-grid { display:grid; grid-template-columns:minmax(0,1.8fr) minmax(250px,.8fr); gap:14px; align-items:start; }
.detail-main-column,.detail-side-column { display:flex; flex-direction:column; gap:14px; min-width:0; }
.detail-card { background:white; border:1px solid #e7eee9; border-radius:12px; padding:19px; min-width:0; }
.detail-card h2 { margin:0 0 12px; color:#203b2b; font-size:16px; display:flex; align-items:center; gap:8px; }
.detail-card p { color:#77847a; font-size:12px; line-height:1.7; margin:0; }
.detail-icon { color:#16834b; font-size:15px; }
.detail-timeline { display:flex; flex-direction:column; margin-top:17px; }
.detail-timeline-item { display:flex; gap:13px; min-height:63px; position:relative; }
.detail-timeline-marker { width:9px; height:9px; border-radius:50%; background:#cbd7ce; border:2px solid #e6eee8; flex-shrink:0; margin-top:4px; z-index:1; }
.detail-timeline-marker.active { background:#16834b; border-color:#d5efdf; }
.detail-timeline-item:not(:last-child)::after { content:""; position:absolute; top:13px; left:5px; width:1px; height:calc(100% - 13px); background:#dce8df; }
.detail-timeline-content { padding-bottom:15px; }
.detail-timeline-content strong { display:block; color:#405346; font-size:12px; margin-bottom:4px; }
.detail-timeline-content p { font-size:11px; margin-bottom:4px; }
.detail-timeline-content small,.detail-note small { font-size:10px; color:#9aa69e; }
.detail-map { height:112px; border-radius:9px; margin-top:12px; overflow:hidden; position:relative; background-color:#edf9f1; background-image:linear-gradient(170deg,transparent 42%,#fff 43%,#fff 47%,transparent 48%),linear-gradient(20deg,transparent 52%,#fff 53%,#fff 57%,transparent 58%),linear-gradient(90deg,transparent 40%,#d9eddf 41%,#d9eddf 43%,transparent 44%); border:1px solid #e6f0e8; }
.detail-map::after { content:""; position:absolute; width:12px; height:12px; border-radius:50% 50% 50% 0; background:#e34f4f; border:2px solid white; transform:rotate(-45deg); top:45%; left:57%; box-shadow:0 2px 5px #0002; }
.detail-location { color:#405346 !important; font-weight:600; }
.detail-team-box { background:#f0faf3; border:1px solid #e3f1e7; border-radius:9px; padding:13px; margin-top:12px; }
.detail-team-box strong,.detail-attachment strong { display:block; color:#244532; font-size:12px; margin-bottom:5px; }
.detail-team-box p { font-size:11px; }
.detail-label { display:block; margin-top:13px; color:#16834b; font-size:11px; font-weight:700; }
.detail-team-select,.detail-status-select { width:100%; margin-top:12px; padding:10px; border:1px solid #dce8df; border-radius:8px; background:white; color:#405346; font-size:12px; }
.detail-attachment { display:flex; align-items:center; gap:10px; border:1px solid #edf1ed; border-radius:9px; padding:11px; margin-top:10px; background:#fff; }
.detail-file-icon { width:34px; height:34px; border-radius:8px; display:grid; place-items:center; color:#16834b; background:#eaf7ee; font-size:16px; }
.detail-attachment small { display:block; color:#9aa69e; font-size:10px; margin-top:4px; }
.detail-note-form { display:flex; gap:9px; margin-top:13px; }
.detail-note-form input { flex:1; min-width:0; padding:10px; border:1px solid #dce8df; border-radius:8px; outline-color:#16834b; font-size:12px; }
.detail-note-form button { border:0; background:#16834b; color:white; border-radius:8px; padding:9px 12px; font-weight:600; cursor:pointer; font-size:11px; }
.detail-note { border-top:1px solid #edf1ed; margin-top:12px; padding-top:12px; }
.detail-note strong { display:block; font-size:11px; color:#405346; margin-bottom:4px; }
.detail-note p { margin-top:5px; }
.detail-footnote { margin-top:10px !important; font-size:10px !important; }
@media (max-width:1100px) { .eco-list-table { font-size:11px; } .eco-list-table th,.eco-list-table td { padding:12px 7px; } .eco-list-tag { padding:5px 7px; font-size:10px; } .eco-list-action { padding:6px 7px; font-size:11px; } }
@media (max-width:900px) { .detail-grid { grid-template-columns:1fr; } .detail-side-column { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); } }
@media (max-width:850px) { .eco-list-summary { grid-template-columns:repeat(2,1fr); } .eco-list-page { padding:20px 14px; } }
@media (max-width:700px) { .eco-list-table-wrap { overflow-x:auto; } .eco-list-table { min-width:760px; table-layout:auto; } }
@media (max-width:560px) { .eco-detail-page { padding:18px 13px 30px; } .detail-side-column { display:flex; } .detail-header { align-items:flex-start; } .detail-title-area h1 { font-size:19px; } .detail-card { padding:15px; } }
@media (max-width:480px) { .eco-list-summary { grid-template-columns:1fr 1fr; gap:9px; } .eco-list-summary article { padding:13px; } .eco-list-summary strong { font-size:21px; } }
</style>
