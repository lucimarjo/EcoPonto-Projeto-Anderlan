
<script setup>
defineProps({
  titulo: {
    type: String,
    default: '',
  },
  valor: {
    type: [String, Number],
    default: '',
  },
  unidade: {
    type: String,
    default: '',
  },
  icone: {
    type: String,
    default: '',
  },
  cor: {
    type: String,
    default: '',
  },
  variacao: {
    type: String,
    default: '',
  },
  descricao: {
    type: String,
    default: '',
  },
  tipoVariacao: {
    type: String,
    default: 'positive',
  },
})
</script>

<template>
  <article class="eco-kpi-card">
    <div class="eco-kpi-top">
      <span>{{ titulo }}</span>

      <div class="eco-kpi-icon" :class="cor">
        <span class="eco-icon">{{ icone }}</span>
      </div>
    </div>

    <div class="eco-kpi-value">
      <strong>{{ valor }}</strong>
      <span v-if="unidade">{{ unidade }}</span>
    </div>

    <div class="eco-kpi-footer">
      <span :class="`eco-${tipoVariacao}`">
        {{ variacao }}
      </span>
      <span>{{ descricao }}</span>
    </div>
  </article>
</template>
