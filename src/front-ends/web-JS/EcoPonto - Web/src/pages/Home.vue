
<script setup>
import { ref, computed } from 'vue'

import Sidebar from '../components/Sidebar.vue'
import Topbar from '../components/Topbar.vue'
import StatCard from '../components/StatCard.vue'
import ChartEvolution from '../components/ChartEvolution.vue'
import ChartStatus from '../components/ChartStatus.vue'
import MapPage from '../components/MapPage.vue'
import ListPage from '../components/ListPage.vue'
import TeamsPage from '../components/TeamsPage.vue'

import '../App.css'

const paginaAtiva = ref('Dashboard')
const periodo = ref('Últimos 7 dias')
const pesquisa = ref('')
const menuAberto = ref(false)

const denuncias = [
  {
    id: 'DEN-001',
    local: 'Centro — Rua Principal',
    categoria: 'Descarte irregular',
    data: '06/11/2026',
    status: 'Nova',
  },
  {
    id: 'DEN-002',
    local: 'Bairro São José',
    categoria: 'Acúmulo de lixo',
    data: '05/11/2026',
    status: 'Em análise',
  },
  {
    id: 'DEN-003',
    local: 'Praça da Matriz',
    categoria: 'Entulho',
    data: '05/11/2026',
    status: 'Resolvida',
  },
  {
    id: 'DEN-004',
    local: 'Rua das Flores',
    categoria: 'Descarte irregular',
    data: '04/11/2026',
    status: 'Em análise',
  },
]

const atividades = [
  {
    icon: '✓',
    titulo: 'Denúncia resolvida',
    descricao: 'DEN-003 foi marcada como resolvida.',
    tempo: 'Há 15 minutos',
  },
  {
    icon: '+',
    titulo: 'Nova denúncia recebida',
    descricao: 'Uma nova ocorrência foi registrada.',
    tempo: 'Há 42 minutos',
  },
  {
    icon: '↻',
    titulo: 'Denúncia em análise',
    descricao: 'DEN-002 está sendo analisada.',
    tempo: 'Há 1 hora',
  },
]

const denunciasFiltradas = computed(() => {
  const termo = pesquisa.value.toLowerCase()

  return denuncias.filter((item) =>
    `${item.id} ${item.local} ${item.categoria} ${item.status}`
      .toLowerCase()
      .includes(termo)
  )
})

function classeStatus(status) {
  return `status-${status.toLowerCase().replaceAll(' ', '-')}`
}
</script>

<template>
  <div class="eco-dashboard">
    <Sidebar
      :pagina-ativa="paginaAtiva"
      :menu-aberto="menuAberto"
      @update:pagina-ativa="paginaAtiva = $event"
      @update:menu-aberto="menuAberto = $event"
    />

    <main class="eco-main">
      <Topbar
        :pagina-ativa="paginaAtiva"
        :pesquisa="pesquisa"
        :menu-aberto="menuAberto"
        @update:pesquisa="pesquisa = $event"
        @update:menu-aberto="menuAberto = $event"
      />

      <MapPage v-if="paginaAtiva === 'Mapa de denúncias'" />

      <ListPage v-else-if="paginaAtiva === 'Lista de denúncias'" />

      <TeamsPage v-else-if="paginaAtiva === 'Gestão de equipes'" />

      <div v-else class="eco-content">
        <section class="eco-welcome">
          <div>
            <span class="eco-eyebrow">VISÃO GERAL</span>

            <h1>
              {{ paginaAtiva === 'Dashboard'
                ? 'Central de Denúncias'
                : paginaAtiva }}
            </h1>

            <p>
              Acompanhe e gerencie as ocorrências ambientais da sua cidade.
            </p>
          </div>

          <select
            v-model="periodo"
            class="eco-period-select"
            aria-label="Selecionar período"
          >
            <option>Últimos 7 dias</option>
            <option>Últimos 30 dias</option>
            <option>Últimos 90 dias</option>
          </select>
        </section>

        <section class="eco-kpi-grid">
          <StatCard
            titulo="Novas denúncias"
            valor="128"
            icone="+"
            cor="green"
            variacao="↑ 12,5%"
            descricao="em relação ao período anterior"
          />

          <StatCard
            titulo="Em análise"
            valor="36"
            icone="◷"
            cor="orange"
            variacao="Aguardando"
            descricao="providências da equipe"
            tipo-variacao="neutral"
          />

          <StatCard
            titulo="Denúncias resolvidas"
            valor="92"
            icone="✓"
            cor="blue"
            variacao="↑ 8,2%"
            descricao="em relação ao período anterior"
          />

          <StatCard
            titulo="Tempo médio de resolução"
            valor="2,4"
            unidade="dias"
            icone="◷"
            cor="purple"
            variacao="↓ 15%"
            descricao="redução no tempo médio"
          />
        </section>

        <section class="eco-charts-grid">
          <ChartEvolution />
          <ChartStatus />
        </section>

        <section class="eco-bottom-grid">
          <article class="eco-panel eco-recent">
            <div class="eco-panel-heading">
              <div>
                <h2>Denúncias recentes</h2>
                <p>Acompanhe as últimas ocorrências registradas.</p>
              </div>

              <button
                class="eco-text-button"
                @click="paginaAtiva = 'Lista de denúncias'"
              >
                Ver todas <span class="eco-icon">↗</span>
              </button>
            </div>

            <div class="eco-table-wrapper">
              <table class="eco-table">
                <thead>
                  <tr>
                    <th>IDENTIFICAÇÃO</th>
                    <th>LOCAL</th>
                    <th>CATEGORIA</th>
                    <th>DATA</th>
                    <th>STATUS</th>
                  </tr>
                </thead>

                <tbody>
                  <tr
                    v-for="item in denunciasFiltradas"
                    :key="item.id"
                  >
                    <td>
                      <strong class="eco-id">{{ item.id }}</strong>
                    </td>

                    <td>{{ item.local }}</td>
                    <td>{{ item.categoria }}</td>
                    <td>{{ item.data }}</td>

                    <td>
                      <span
                        class="eco-status"
                        :class="classeStatus(item.status)"
                      >
                        {{ item.status }}
                      </span>
                    </td>
                  </tr>

                  <tr v-if="denunciasFiltradas.length === 0">
                    <td colspan="5" class="eco-empty">
                      Nenhuma denúncia encontrada.
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </article>

          <article class="eco-panel eco-activity">
            <div class="eco-panel-heading">
              <div>
                <h2>Atividades recentes</h2>
                <p>Últimas atualizações do sistema.</p>
              </div>
            </div>

            <div class="eco-activity-list">
              <div
                v-for="(atividade, index) in atividades"
                :key="index"
                class="eco-activity-item"
              >
                <div class="eco-activity-icon">
                  {{ atividade.icon }}
                </div>

                <div>
                  <strong>{{ atividade.titulo }}</strong>
                  <p>{{ atividade.descricao }}</p>
                  <span>{{ atividade.tempo }}</span>
                </div>
              </div>
            </div>
          </article>
        </section>

        <footer class="eco-footer">
          <span>
            © 2026 EcoPonto — Sistema de Gestão Ambiental
          </span>

          <span>
            Juntos por uma cidade mais limpa <b>♥</b>
          </span>
        </footer>
      </div>
    </main>
  </div>
</template>
