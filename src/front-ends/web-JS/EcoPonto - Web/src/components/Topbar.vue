<script setup>
defineProps({
  paginaAtiva: {
    type: String,
    default: 'Dashboard',
  },
  pesquisa: {
    type: String,
    default: '',
  },
  menuAberto: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits([
  'update:pesquisa',
  'update:menuAberto',
])
</script>

<template>
  <header class="eco-topbar">
    <button
      class="eco-mobile-menu"
      type="button"
      aria-label="Abrir menu"
      @click="emit('update:menuAberto', !menuAberto)"
    >
      <svg viewBox="0 0 24 24" width="22" height="22"
        fill="none" stroke="currentColor" stroke-width="2"
        stroke-linecap="round">
        <path d="M4 6h16M4 12h16M4 18h16" />
      </svg>
    </button>

    <div class="eco-breadcrumb">
      <span>EcoPonto</span>
      <span class="eco-breadcrumb-separator">/</span>
      <strong>{{ paginaAtiva }}</strong>
    </div>

    <div class="eco-topbar-actions">
      <label class="eco-search">
        <svg
          class="eco-search-icon"
          viewBox="0 0 24 24"
          width="18"
          height="18"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          aria-hidden="true"
        >
          <circle cx="11" cy="11" r="7" />
          <path d="m20 20-4-4" />
        </svg>

        <input
          type="search"
          placeholder="Buscar..."
          :value="pesquisa"
          @input="emit('update:pesquisa', $event.target.value)"
        />
      </label>

      <button
        class="eco-notification-button"
        type="button"
        aria-label="Notificações"
      >
        <svg viewBox="0 0 24 24" width="20" height="20"
          fill="none" stroke="currentColor" stroke-width="2"
          stroke-linecap="round" stroke-linejoin="round">
          <path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9" />
          <path d="M10 21h4" />
        </svg>
      </button>

      <div class="eco-profile">
        <div class="eco-avatar">AD</div>
        <div class="eco-profile-info">
          <strong>Administrador</strong>
          <span>Admin</span>
        </div>
      </div>
    </div>
  </header>
</template>
