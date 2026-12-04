function ChartStatus({ novas = 0, emAnalise = 0, resolvidas = 0 }) {
  const total = novas + emAnalise + resolvidas;
  const pct = (n) => (total ? Math.round((n / total) * 100) : 0);

  const fimResolvidas = total ? (resolvidas / total) * 100 : 0;
  const fimAnalise = total ? fimResolvidas + (emAnalise / total) * 100 : 0;

  const fundo = total
    ? `conic-gradient(#288c55 0% ${fimResolvidas}%, #e6a14e ${fimResolvidas}% ${fimAnalise}%, #c9d4cd ${fimAnalise}% 100%)`
    : "#e8eeea";

  return (
    <article className="eco-panel eco-distribution">
      <div className="eco-panel-heading">
        <div>
          <h2>Denúncias por status</h2>
          <p>Distribuição das ocorrências.</p>
        </div>
      </div>

      <div className="eco-donut-area">
        <div className="eco-donut" style={{ background: fundo }}>
          <div className="eco-donut-center">
            <strong>{total}</strong>
            <span>Total</span>
          </div>
        </div>
      </div>

      <div className="eco-status-legend">
        <div>
          <i className="status-green" />
          <span>Resolvidas</span>
          <strong>{pct(resolvidas)}%</strong>
        </div>

        <div>
          <i className="status-orange" />
          <span>Em análise</span>
          <strong>{pct(emAnalise)}%</strong>
        </div>

        <div>
          <i className="status-gray" />
          <span>Novas</span>
          <strong>{pct(novas)}%</strong>
        </div>
      </div>
    </article>
  );
}

export default ChartStatus;
