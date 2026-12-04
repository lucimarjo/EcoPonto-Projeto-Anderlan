
<script setup>
import logoEcoPonto from '../assets/logo-ecoponto.png'

defineProps({
  paginaAtiva: {
    type: String,
    default: 'Dashboard',
  },
  menuAberto: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits([
  'update:paginaAtiva',
  'update:menuAberto',
])

const menuItems = [
  { nome: 'Dashboard', icon: 'dashboard' },
  { nome: 'Mapa de denúncias', icon: 'map' },
  { nome: 'Lista de denúncias', icon: 'list' },
  { nome: 'Gestão de equipes', icon: 'users' },
]

function selecionarPagina(nome) {
  emit('update:paginaAtiva', nome)
  emit('update:menuAberto', false)
}
</script>

<template>
  <aside
    class="eco-sidebar"
    :class="{ 'eco-sidebar-open': menuAberto }"
  >
    <div class="eco-brand">
      <img :src="logoEcoPonto" alt="Logo EcoPonto" />

      <div>
        <strong>EcoPonto</strong>
        <span>Central de gestão</span>
      </div>
    </div>

    <div class="eco-menu-label">
      MENU PRINCIPAL
    </div>

    <nav class="eco-navigation">
      <button
        v-for="item in menuItems"
        :key="item.nome"
        type="button"
        class="eco-nav-item"
        :class="{ active: paginaAtiva === item.nome }"
        @click="selecionarPagina(item.nome)"
      >
        <span class="eco-icon">
          <svg
            v-if="item.icon === 'map'"
            width="21"
            height="21"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.8"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <path d="m3 6 6-3 6 3 6-3v15l-6 3-6-3-6 3V6Z" />
            <path d="M9 3v15" />
            <path d="M15 6v15" />
            <path d="m12 8 2 2-2 2-2-2 2-2Z" />
          </svg>

          <svg
            v-else-if="item.icon === 'users'"
            width="21"
            height="21"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.8"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <circle cx="9" cy="8" r="3" />
            <path d="M3.5 20v-1.5A5.5 5.5 0 0 1 9 13a5.5 5.5 0 0 1 5.5 5.5V20" />
            <path d="M16 5.3a3 3 0 0 1 0 5.8" />
            <path d="M17 13.2a5 5 0 0 1 3.5 4.8V20" />
          </svg>

          <svg
            v-else-if="item.icon === 'list'"
            width="21"
            height="21"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.8"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <path d="M9 6h12M9 12h12M9 18h12" />
            <circle cx="4" cy="6" r=".8" fill="currentColor" />
            <circle cx="4" cy="12" r=".8" fill="currentColor" />
            <circle cx="4" cy="18" r=".8" fill="currentColor" />
          </svg>

          <svg
            v-else
            width="21"
            height="21"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.8"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <rect x="3" y="3" width="7" height="7" rx="1" />
            <rect x="14" y="3" width="7" height="7" rx="1" />
            <rect x="3" y="14" width="7" height="7" rx="1" />
            <rect x="14" y="14" width="7" height="7" rx="1" />
          </svg>
        </span>

        <span>{{ item.nome }}</span>

        <span
          v-if="paginaAtiva === item.nome"
          class="eco-nav-indicator"
        />
      </button>
    </nav>

    <div class="eco-sidebar-bottom">
      <button
        type="button"
        class="eco-nav-item"
        aria-label="Suporte Operacional"
      >
        <span class="eco-icon">
          <svg
            width="21"
            height="21"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.8"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <circle cx="12" cy="12" r="9" />
            <path d="M9.5 9a2.5 2.5 0 1 1 4.2 1.8c-1.1 1-1.7 1.2-1.7 2.7" />
            <path d="M12 17h.01" />
          </svg>
        </span>

        <span>Suporte Operacional</span>
      </button>
    </div>
  </aside>
</template>
