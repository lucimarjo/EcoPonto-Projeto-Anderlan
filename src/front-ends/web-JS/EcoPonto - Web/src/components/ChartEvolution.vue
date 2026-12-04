
<script setup>
const dados = [
  { dia: 'Seg', valor: 42 },
  { dia: 'Ter', valor: 65 },
  { dia: 'Qua', valor: 52 },
  { dia: 'Qui', valor: 83 },
  { dia: 'Sex', valor: 62 },
  { dia: 'Sáb', valor: 95 },
  { dia: 'Dom', valor: 72 },
]

const linhas = [1, 2, 3, 4, 5]
</script>

<template>
  <section class="eco-panel eco-evolution">
    <div class="eco-panel-heading">
      <div>
        <h3>Evolução das denúncias</h3>
        <p>Acompanhamento durante a semana</p>
      </div>

      <div class="eco-chart-legend">
        <span class="eco-legend-dot"></span>
        <span>Denúncias</span>
      </div>
    </div>

    <div class="eco-bar-chart">
      <div class="eco-y-labels">
        <span v-for="linha in linhas" :key="linha">
          {{ linha * 20 }}
        </span>
      </div>

      <div class="eco-chart-area">
        <div class="eco-chart-grid">
          <span v-for="linha in linhas" :key="linha"></span>
        </div>

        <div class="eco-bars">
          <div
            v-for="item in dados"
            :key="item.dia"
            class="eco-bar-column"
          >
            <div
              class="eco-bar"
              :style="{ height: `${item.valor}%` }"
              :title="`${item.valor} denúncias`"
            ></div>

            <span class="eco-bar-label">{{ item.dia }}</span>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>
