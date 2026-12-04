
<script setup>
import { computed, ref } from 'vue'

const equipes = [
  {
    id: 1,
    nome: 'Limpeza Urbana',
    especialidade: 'Zeladoria e vias públicas',
    status: 'Disponível',
    membros: 8,
    abertas: 12,
    resolucao: '92%',
    pessoas: [
      { iniciais: 'AR', nome: 'Ana Reis', funcao: 'Coordenação', cor: 'green' },
      { iniciais: 'JL', nome: 'João Lima', funcao: 'Agente de campo', cor: 'lime' },
      { iniciais: 'MS', nome: 'Marina Souza', funcao: 'Agente de campo', cor: 'yellow' },
    ],
    atividade: 'Vistoria concluída no Alto do Cruzeiro.',
    tempo: 'Há 42 minutos',
  },
  {
    id: 2,
    nome: 'Coleta Seletiva',
    especialidade: 'Recicláveis e triagem',
    status: 'Em campo',
    membros: 6,
    abertas: 9,
    resolucao: '88%',
    pessoas: [
      { iniciais: 'PC', nome: 'Paulo Costa', funcao: 'Coordenação', cor: 'green' },
      { iniciais: 'LC', nome: 'Luiza Carvalho', funcao: 'Agente de coleta', cor: 'lime' },
      { iniciais: 'RF', nome: 'Rafael Freitas', funcao: 'Agente de coleta', cor: 'yellow' },
    ],
    atividade: 'Coleta seletiva em andamento no Centro.',
    tempo: 'Há 18 minutos',
  },
  {
    id: 3,
    nome: 'Resíduos Especiais',
    especialidade: 'Materiais de descarte controlado',
    status: 'Disponível',
    membros: 5,
    abertas: 6,
    resolucao: '94%',
    pessoas: [
      { iniciais: 'CM', nome: 'Carlos Melo', funcao: 'Coordenação', cor: 'green' },
      { iniciais: 'BA', nome: 'Bianca Alves', funcao: 'Agente de campo', cor: 'lime' },
      { iniciais: 'TS', nome: 'Tiago Santos', funcao: 'Agente de campo', cor: 'yellow' },
    ],
    atividade: 'Equipe disponível para novas ocorrências.',
    tempo: 'Há 1 hora',
  },
  {
    id: 4,
    nome: 'Fiscalização Ambiental',
    especialidade: 'Vistorias e descarte irregular',
    status: 'Em campo',
    membros: 7,
    abertas: 14,
    resolucao: '89%',
    pessoas: [
      { iniciais: 'FA', nome: 'Fernanda Araújo', funcao: 'Coordenação', cor: 'green' },
      { iniciais: 'GM', nome: 'Gabriel Martins', funcao: 'Fiscal', cor: 'lime' },
      { iniciais: 'LP', nome: 'Laura Pereira', funcao: 'Fiscal', cor: 'yellow' },
    ],
    atividade: 'Vistoria de descarte irregular em andamento.',
    tempo: 'Há 2 horas',
  },
]

const pesquisa = ref('')
const disponibilidade = ref('Todas')
const equipeAtiva = ref(equipes[0])
const modalAberto = ref(false)
const avisoAtribuicao = ref(false)

const equipesFiltradas = computed(() => {
  return equipes.filter((equipe) => {
    const termo = pesquisa.value.toLowerCase()

    const combinaPesquisa =
      `${equipe.nome} ${equipe.especialidade}`
        .toLowerCase()
        .includes(termo)

    const combinaStatus =
      disponibilidade.value === 'Todas' ||
      equipe.status === disponibilidade.value

    return combinaPesquisa && combinaStatus
  })
})

function selecionarEquipe(equipe) {
  equipeAtiva.value = equipe
  avisoAtribuicao.value = false
}

function fecharModal() {
  modalAberto.value = false
}
</script>

<template>
  <div class="eco-content eco-teams-page">
    <section class="eco-teams-heading">
      <div>
        <h1>Gestão de equipes</h1>
        <p>
          Acompanhe disponibilidade, carga e desempenho das equipes.
        </p>
      </div>

      <button
        class="eco-team-primary"
        type="button"
        @click="modalAberto = true"
      >
        <span>＋</span> Nova equipe
      </button>
    </section>

    <section
      class="eco-teams-toolbar"
      aria-label="Pesquisa e filtros de equipes"
    >
      <label class="eco-team-search">
        <span>⌕</span>

        <input
          v-model="pesquisa"
          type="search"
          placeholder="Buscar equipe ou especialidade"
        />
      </label>

      <label class="eco-team-filter">
        <span class="eco-team-filter-label">
          Disponibilidade:
        </span>

        <select v-model="disponibilidade">
          <option value="Todas">Todas</option>
          <option value="Disponível">Disponíveis</option>
          <option value="Em campo">Em campo</option>
        </select>
      </label>
    </section>

    <section class="eco-teams-layout">
      <div class="eco-team-grid">
        <button
          v-for="equipe in equipesFiltradas"
          :key="equipe.id"
          type="button"
          class="eco-team-card"
          :class="{ selected: equipeAtiva.id === equipe.id }"
          :aria-pressed="equipeAtiva.id === equipe.id"
          @click="selecionarEquipe(equipe)"
        >
          <div class="eco-team-card-top">
            <div>
              <h2>{{ equipe.nome }}</h2>
              <p>{{ equipe.especialidade }}</p>
            </div>

            <span
              class="eco-team-status"
              :class="equipe.status === 'Disponível' ? 'available' : 'working'"
            >
              {{ equipe.status }}
            </span>
          </div>

          <div class="eco-team-metrics">
            <div>
              <strong>{{ equipe.membros }}</strong>
              <span>membros</span>
            </div>

            <div>
              <strong>{{ equipe.abertas }}</strong>
              <span>abertas</span>
            </div>

            <div>
              <strong>{{ equipe.resolucao }}</strong>
              <span>resolução</span>
            </div>
          </div>
        </button>

        <div
          v-if="equipesFiltradas.length === 0"
          class="eco-team-empty"
        >
          Nenhuma equipe encontrada com esses filtros.
        </div>
      </div>

      <aside class="eco-team-details">
        <div class="eco-team-detail-title">
          <h2>{{ equipeAtiva.nome }}</h2>
          <p>{{ equipeAtiva.especialidade }}</p>
        </div>

        <div class="eco-team-detail-section">
          <h3>MEMBROS</h3>

          <div class="eco-team-members">
            <div
              v-for="pessoa in equipeAtiva.pessoas"
              :key="pessoa.iniciais"
              class="eco-team-member"
            >
              <span
                class="eco-team-avatar"
                :class="pessoa.cor"
              >
                {{ pessoa.iniciais }}
              </span>

              <span>
                <strong>{{ pessoa.nome }}</strong>
                <small>{{ pessoa.funcao }}</small>
              </span>
            </div>
          </div>
        </div>

        <div class="eco-team-last-activity">
          <h3>ÚLTIMA ATIVIDADE</h3>
          <p>{{ equipeAtiva.atividade }}</p>
          <span>{{ equipeAtiva.tempo }}</span>
        </div>

        <button
          class="eco-team-assign"
          type="button"
          @click="avisoAtribuicao = true"
        >
          Atribuir denúncia
        </button>

        <p
          v-if="avisoAtribuicao"
          class="eco-team-feedback"
        >
          Demonstração visual: atribuição disponível na integração futura.
        </p>
      </aside>
    </section>

    <div
      v-if="modalAberto"
      class="eco-team-modal-backdrop"
      role="presentation"
      @mousedown.self="fecharModal"
    >
      <section
        class="eco-team-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="eco-team-modal-title"
      >
        <button
          class="eco-team-modal-close"
          type="button"
          aria-label="Fechar"
          @click="fecharModal"
        >
          ×
        </button>

        <span class="eco-eyebrow">
          GESTÃO DE EQUIPES
        </span>

        <h2 id="eco-team-modal-title">Nova equipe</h2>

        <p>
          Prévia visual do formulário de cadastro de equipe.
        </p>

        <label>
          Nome da equipe
          <input placeholder="Ex.: Limpeza Urbana" />
        </label>

        <label>
          Especialidade
          <input placeholder="Ex.: Zeladoria e vias públicas" />
        </label>

        <label>
          Disponibilidade
          <select default-value="Disponível">
            <option>Disponível</option>
            <option>Em campo</option>
          </select>
        </label>

        <div class="eco-team-modal-actions">
          <button
            class="eco-team-cancel"
            type="button"
            @click="fecharModal"
          >
            Cancelar
          </button>

          <button
            class="eco-team-primary"
            type="button"
            @click="fecharModal"
          >
            Concluir demonstração
          </button>
        </div>

        <small>
          Os dados não serão salvos. Esta é somente uma demonstração da interface.
        </small>
      </section>
    </div>
  </div>
</template>
