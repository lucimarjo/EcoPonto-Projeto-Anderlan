
<script setup>
import { computed, ref } from 'vue'

const registros = [
  {
    id: 'DEN-2026-001',
    local: 'Centro',
    categoria: 'Descarte irregular',
    prioridade: 'Alta',
    status: 'Nova',
    data: '22 set. 2026',
    descricao: 'Resíduos descartados em área próxima à via principal.',
    x: 54,
    y: 32,
  },
  {
    id: 'DEN-2026-002',
    local: 'Chã do Pilar',
    categoria: 'Acúmulo de lixo',
    prioridade: 'Média',
    status: 'Em análise',
    data: '21 set. 2026',
    descricao: 'Acúmulo de resíduos em espaço público.',
    x: 29,
    y: 43,
  },
  {
    id: 'DEN-2026-004',
    local: 'Santa Luzia',
    categoria: 'Descarte irregular',
    prioridade: 'Baixa',
    status: 'Nova',
    data: '20 set. 2026',
    descricao: 'Descarte de materiais em terreno aberto.',
    x: 69,
    y: 66,
  },
  {
    id: 'DEN-2026-005',
    local: 'Alto do Cruzeiro',
    categoria: 'Entulho',
    prioridade: 'Média',
    status: 'Resolvida',
    data: '19 set. 2026',
    descricao: 'Descarte de entulho em área residencial.',
    x: 43,
    y: 79,
  },
]

const status = ref('Todos')
const categoria = ref('Todas')
const prioridade = ref('Todas')
const periodo = ref('Últimos 30 dias')
const selecionada = ref(registros[0])

const registrosFiltrados = computed(() =>
  registros.filter((item) =>
    (status.value === 'Todos' || item.status === status.value) &&
    (categoria.value === 'Todas' || item.categoria === categoria.value) &&
    (prioridade.value === 'Todas' || item.prioridade === prioridade.value)
  )
)

const registroSelecionado = computed(() =>
  registrosFiltrados.value.find(
    (item) => item.id === selecionada.value?.id
  )
)

function selecionarRegistro(item) {
  selecionada.value = item
}

function limparFiltros() {
  status.value = 'Todos'
  categoria.value = 'Todas'
  prioridade.value = 'Todas'
  periodo.value = 'Últimos 30 dias'
  selecionada.value = registros[0]
}

function verDetalhes() {
  const item = registroSelecionado.value
  if (!item) return

  window.alert(
    `${item.id}\n\n${item.descricao}\nLocal: ${item.local}\nStatus: ${item.status}`
  )
}
</script>

<template>
  <div class="eco-map-page">
    <section class="eco-map-heading">
      <div>
        <span class="eco-eyebrow">LOCALIZAÇÃO E MONITORAMENTO</span>
        <h1>Mapa de denúncias</h1>
        <p>
          Visualize a distribuição geográfica dos registros recentes em Pilar.
        </p>
      </div>
    </section>

    <section class="eco-map-filters">
      <label>
        Status
        <select v-model="status">
          <option>Todos</option>
          <option>Nova</option>
          <option>Em análise</option>
          <option>Resolvida</option>
        </select>
      </label>

      <label>
        Categoria
        <select v-model="categoria">
          <option>Todas</option>
          <option>Descarte irregular</option>
          <option>Acúmulo de lixo</option>
          <option>Entulho</option>
        </select>
      </label>

      <label>
        Prioridade
        <select v-model="prioridade">
          <option>Todas</option>
          <option>Alta</option>
          <option>Média</option>
          <option>Baixa</option>
        </select>
      </label>

      <label>
        Período
        <select v-model="periodo">
          <option>Últimos 7 dias</option>
          <option>Últimos 30 dias</option>
          <option>Últimos 90 dias</option>
          <option>Todos os períodos</option>
        </select>
      </label>

      <button class="eco-map-clear" type="button" @click="limparFiltros">
        Limpar filtros
      </button>
    </section>

    <section class="eco-map-layout">
      <article class="eco-map-panel">
        <div class="eco-map-topline">
          <div>
            <strong>Distribuição geográfica</strong>
            <span>{{ registrosFiltrados.length }} registros encontrados</span>
          </div>

          <span class="eco-map-location">⌖ Pilar — AL</span>
        </div>

        <div class="eco-map-canvas">
          <div class="eco-map-road road-one"></div>
          <div class="eco-map-road road-two"></div>
          <div class="eco-map-road road-three"></div>
          <div class="eco-map-road road-four"></div>
          <div class="eco-map-road road-five"></div>
          <div class="eco-map-road road-six"></div>

          <div class="eco-map-area area-one"></div>
          <div class="eco-map-area area-two"></div>
          <div class="eco-map-area area-three"></div>

          <span class="eco-map-neighborhood neighborhood-one">
            CHÃ DO PILAR
          </span>

          <span class="eco-map-neighborhood neighborhood-two">
            CENTRO
          </span>

          <span class="eco-map-neighborhood neighborhood-three">
            SANTA LUZIA
          </span>

          <span class="eco-map-neighborhood neighborhood-four">
            ALTO DO CRUZEIRO
          </span>

          <button
            v-for="item in registrosFiltrados"
            :key="item.id"
            type="button"
            class="eco-map-marker"
            :class="[
              `marker-${item.prioridade.toLowerCase()}`,
              { 'marker-selected': selecionada?.id === item.id }
            ]"
            :style="{ left: `${item.x}%`, top: `${item.y}%` }"
            :title="item.id"
            :aria-label="`Selecionar ${item.id}`"
            @click="selecionarRegistro(item)"
          >
            <span>●</span>
          </button>

          <div
            v-if="registroSelecionado"
            class="eco-map-popup-reference"
          >
            <div class="eco-map-popup-top">
              <strong>{{ registroSelecionado.id }}</strong>

              <span
                class="eco-map-badge"
                :class="`badge-${registroSelecionado.status.toLowerCase().replace(' ', '-')}`"
              >
                {{ registroSelecionado.status }}
              </span>
            </div>

            <p>{{ registroSelecionado.categoria }}</p>

            <span class="eco-map-popup-description">
              {{ registroSelecionado.descricao }}
            </span>

            <div class="eco-map-popup-info">
              <span>Bairro</span>
              <strong>{{ registroSelecionado.local }}</strong>

              <span>Prioridade</span>
              <strong>{{ registroSelecionado.prioridade }}</strong>

              <span>Data</span>
              <strong>{{ registroSelecionado.data }}</strong>
            </div>

            <button type="button" @click="verDetalhes">
              Ver detalhes
            </button>
          </div>

          <div class="eco-map-legend">
            <span><i class="legend-high"></i> Alta</span>
            <span><i class="legend-medium"></i> Atenção</span>
            <span><i class="legend-low"></i> Resolvida</span>
          </div>
        </div>
      </article>

      <aside class="eco-map-recent">
        <div class="eco-map-recent-heading">
          <h2>Registros recentes</h2>
          <p>Clique em um registro para abrir os detalhes.</p>
        </div>

        <div class="eco-map-record-list">
          <button
            v-for="item in registrosFiltrados"
            :key="item.id"
            type="button"
            class="eco-map-record"
            :class="{ 'record-active': selecionada?.id === item.id }"
            @click="selecionarRegistro(item)"
          >
            <strong>{{ item.id }}</strong>

            <span>{{ item.local }} · {{ item.prioridade }}</span>

            <small>{{ item.status }}</small>
          </button>

          <p
            v-if="registrosFiltrados.length === 0"
            class="eco-map-empty"
          >
            Nenhum registro encontrado.
          </p>
        </div>
      </aside>
    </section>
  </div>
</template>
