
<script setup>
const status = [
  { nome: 'Resolvidas', percentual: 72, classe: 'status-green' },
  { nome: 'Em análise', percentual: 20, classe: 'status-orange' },
  { nome: 'Novas', percentual: 8, classe: 'status-gray' },
]
</script>

<template>
  <section class="eco-panel eco-distribution">
    <div class="eco-panel-heading">
      <div>
        <h3>Distribuição por status</h3>
        <p>Situação atual das denúncias</p>
      </div>
    </div>

    <div class="eco-donut-area">
      <div class="eco-donut">
        <div class="eco-donut-center">
          <strong>128</strong>
          <span>Denúncias</span>
        </div>
      </div>

      <div class="eco-status-legend">
        <div
          v-for="item in status"
          :key="item.nome"
          class="eco-status-item"
        >
          <span class="eco-status-dot" :class="item.classe"></span>

          <span>{{ item.nome }}</span>

          <strong>{{ item.percentual }}%</strong>
        </div>
      </div>
    </div>
  </section>
</template>
