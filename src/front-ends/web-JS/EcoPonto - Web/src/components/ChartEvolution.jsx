
function ChartEvolution({ dados = [] }) {
  const maximo = Math.max(4, ...dados.map((d) => d.total));
  const escala = [1, 0.75, 0.5, 0.25, 0].map((f) => Math.round(maximo * f));

  return (
    <article className="eco-panel eco-evolution">
      <div className="eco-panel-heading">
        <div>
          <h2>Visão geral das denúncias</h2>
          <p>Denúncias recebidas nos últimos 7 dias.</p>
        </div>

        <span className="eco-chart-legend">
          <i /> Denúncias recebidas
        </span>
      </div>

      <div className="eco-bar-chart">
        <div className="eco-y-labels">
          {escala.map((valor, i) => (
            <span key={i}>{valor}</span>
          ))}
        </div>

        <div className="eco-chart-area">
          <div className="eco-chart-lines">
            {[1, 2, 3, 4, 5].map((line) => (
              <span key={line} />
            ))}
          </div>

          <div className="eco-bars">
            {dados.map(({ rotulo, total }, i) => (
              <div className="eco-bar-column" key={i}>
                <div className="eco-bar-track">
                  <div
                    className="eco-bar"
                    style={{ height: `${(total / maximo) * 100}%` }}
                    title={`${total} denúncia(s)`}
                  />
                </div>
                <span>{rotulo}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </article>
  );
}

export default ChartEvolution;
