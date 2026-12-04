
import { useMemo, useState } from "react";

import { useDenuncias } from "../hooks/useDenuncias";

import Sidebar from "../components/Sidebar";
import Topbar from "../components/Topbar";
import StatCard from "../components/StatCard";
import ChartEvolution from "../components/ChartEvolution";
import ChartStatus from "../components/ChartStatus";
import MapPage from "../components/MapPage";
import ListPage from "../components/ListPage";
import TeamsPage from "../components/TeamsPage";

import "../App.css";

const DIAS_PERIODO = {
  "Últimos 7 dias": 7,
  "Últimos 30 dias": 30,
  "Últimos 90 dias": 90,
};

const DIA_MS = 86400000;

function variacao(atual, anterior) {
  if (anterior === 0) return atual === 0 ? "—" : "novo";
  const pct = ((atual - anterior) / anterior) * 100;
  return `${pct >= 0 ? "↑" : "↓"} ${Math.abs(pct).toFixed(1).replace(".", ",")}%`;
}

function tempoRelativo(iso) {
  const min = Math.max(0, Math.round((Date.now() - new Date(iso)) / 60000));
  if (min < 1) return "Agora mesmo";
  if (min < 60) return `Há ${min} minuto${min > 1 ? "s" : ""}`;
  const h = Math.round(min / 60);
  if (h < 24) return `Há ${h} hora${h > 1 ? "s" : ""}`;
  const d = Math.round(h / 24);
  return `Há ${d} dia${d > 1 ? "s" : ""}`;
}

function Icon({ name }) {
  const icons = {
    arrow: "↗",
  };

  return (
    <span className="eco-icon" aria-hidden="true">
      {icons[name] || "•"}
    </span>
  );
}

function Home({ usuario, onSair }) {
  const [paginaAtiva, setPaginaAtiva] = useState("Dashboard");
  const [periodo, setPeriodo] = useState("Últimos 7 dias");
  const [pesquisa, setPesquisa] = useState("");
  const [menuAberto, setMenuAberto] = useState(false);

  const {
    denuncias,
    carregando,
    erro,
    recarregar,
    criar,
    alterarStatus,
    alterarEquipe,
  } = useDenuncias();

  const resumo = useMemo(() => {
    const dias = DIAS_PERIODO[periodo];
    const agora = Date.now();
    const noPeriodo = denuncias.filter(
      (d) => agora - new Date(d.dataCriacao) <= dias * DIA_MS
    );
    const anterior = denuncias.filter((d) => {
      const idade = agora - new Date(d.dataCriacao);
      return idade > dias * DIA_MS && idade <= 2 * dias * DIA_MS;
    });
    const conta = (lista, status) =>
      lista.filter((d) => d.status === status).length;

    // últimos 7 dias para o gráfico de barras
    const semana = Array.from({ length: 7 }, (_, i) => {
      const dia = new Date();
      dia.setHours(0, 0, 0, 0);
      dia.setDate(dia.getDate() - (6 - i));
      const fim = dia.getTime() + DIA_MS;
      return {
        rotulo: dia
          .toLocaleDateString("pt-BR", { weekday: "short" })
          .replace(".", ""),
        total: denuncias.filter((d) => {
          const t = new Date(d.dataCriacao).getTime();
          return t >= dia.getTime() && t < fim;
        }).length,
      };
    });

    return {
      total: noPeriodo.length,
      totalVariacao: variacao(noPeriodo.length, anterior.length),
      novas: conta(noPeriodo, "Nova"),
      emAnalise: conta(noPeriodo, "Em análise"),
      resolvidas: conta(noPeriodo, "Resolvida"),
      resolvidasVariacao: variacao(
        conta(noPeriodo, "Resolvida"),
        conta(anterior, "Resolvida")
      ),
      taxa: noPeriodo.length
        ? Math.round((conta(noPeriodo, "Resolvida") / noPeriodo.length) * 100)
        : 0,
      semana,
    };
  }, [denuncias, periodo]);

  const atividades = denuncias.slice(0, 3).map((d) => ({
    icon: d.status === "Resolvida" ? "✓" : d.status === "Em análise" ? "↻" : "＋",
    titulo: d.status === "Nova" ? "Nova denúncia recebida" : `Denúncia ${d.status.toLowerCase()}`,
    descricao: `${d.id} — ${d.local}`,
    tempo: tempoRelativo(d.dataCriacao),
  }));

  const denunciasFiltradas = denuncias.slice(0, 20).filter((item) =>
    `${item.id} ${item.local} ${item.categoria} ${item.status}`
      .toLowerCase()
      .includes(pesquisa.toLowerCase())
  );

  return (
    <div className="eco-dashboard">
      <Sidebar
        paginaAtiva={paginaAtiva}
        setPaginaAtiva={setPaginaAtiva}
        menuAberto={menuAberto}
        setMenuAberto={setMenuAberto}
        usuario={usuario}
        onSair={onSair}
      />

      <main className="eco-main">
        <Topbar
          paginaAtiva={paginaAtiva}
          pesquisa={pesquisa}
          setPesquisa={setPesquisa}
          menuAberto={menuAberto}
          setMenuAberto={setMenuAberto}
          usuario={usuario}
        />

        {erro && (
          <div className="eco-api-error" role="alert">
            {erro}{" "}
            <button onClick={recarregar}>Tentar novamente</button>
          </div>
        )}

        {paginaAtiva === "Mapa de denúncias" ? (
          <MapPage denuncias={denuncias} />
        ) : paginaAtiva === "Lista de denúncias" ? (
          <ListPage
            denuncias={denuncias}
            carregando={carregando}
            onCriar={criar}
            onAlterarStatus={alterarStatus}
            onAlterarEquipe={alterarEquipe}
          />
        ) : paginaAtiva === "Gestão de equipes" ? (
          <TeamsPage />
        ) : (
          <div className="eco-content">
            <section className="eco-welcome">
              <div>
                <span className="eco-eyebrow">VISÃO GERAL</span>

                <h1>
                  {paginaAtiva === "Dashboard"
                    ? "Central de Denúncias"
                    : paginaAtiva}
                </h1>

                <p>
                  Acompanhe e gerencie as ocorrências ambientais da sua cidade.
                </p>
              </div>

              <select
                className="eco-period-select"
                value={periodo}
                onChange={(event) => setPeriodo(event.target.value)}
                aria-label="Selecionar período"
              >
                <option>Últimos 7 dias</option>
                <option>Últimos 30 dias</option>
                <option>Últimos 90 dias</option>
              </select>
            </section>

            {/* INDICADORES */}
            <section className="eco-kpi-grid">
              <StatCard
                titulo="Denúncias no período"
                valor={String(resumo.total)}
                icone="＋"
                cor="green"
                variacao={resumo.totalVariacao}
                descricao="em relação ao período anterior"
              />

              <StatCard
                titulo="Em análise"
                valor={String(resumo.emAnalise)}
                icone="◷"
                cor="orange"
                variacao="Aguardando"
                descricao="providências da equipe"
                tipoVariacao="neutral"
              />

              <StatCard
                titulo="Denúncias resolvidas"
                valor={String(resumo.resolvidas)}
                icone="✓"
                cor="blue"
                variacao={resumo.resolvidasVariacao}
                descricao="em relação ao período anterior"
              />

              <StatCard
                titulo="Taxa de resolução"
                valor={String(resumo.taxa)}
                unidade="%"
                icone="◷"
                cor="purple"
                variacao={`${resumo.novas} nova(s)`}
                descricao="ainda sem atendimento"
                tipoVariacao="neutral"
              />
            </section>

            {/* GRÁFICOS */}
            <section className="eco-charts-grid">
              <ChartEvolution dados={resumo.semana} />
              <ChartStatus novas={resumo.novas} emAnalise={resumo.emAnalise} resolvidas={resumo.resolvidas} />
            </section>

            {/* DENÚNCIAS E ATIVIDADES */}
            <section className="eco-bottom-grid">
              <article className="eco-panel eco-recent">
                <div className="eco-panel-heading">
                  <div>
                    <h2>Denúncias recentes</h2>
                    <p>Acompanhe as últimas ocorrências registradas.</p>
                  </div>

                  <button
                    className="eco-text-button"
                    onClick={() => setPaginaAtiva("Lista de denúncias")}
                  >
                    Ver todas <Icon name="arrow" />
                  </button>
                </div>

                <div className="eco-table-wrapper">
                  <table className="eco-table">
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
                      {denunciasFiltradas.map((item) => (
                        <tr key={item.id}>
                          <td>
                            <strong className="eco-id">{item.id}</strong>
                          </td>

                          <td>{item.local}</td>
                          <td>{item.categoria}</td>
                          <td>{item.data}</td>

                          <td>
                            <span
                              className={`eco-status status-${item.status
                                .toLowerCase()
                                .replace(" ", "-")}`}
                            >
                              {item.status}
                            </span>
                          </td>
                        </tr>
                      ))}

                      {denunciasFiltradas.length === 0 && (
                        <tr>
                          <td colSpan="5" className="eco-empty">
                            {carregando ? "Carregando..." : "Nenhuma denúncia encontrada."}
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </article>

              <article className="eco-panel eco-activity">
                <div className="eco-panel-heading">
                  <div>
                    <h2>Atividades recentes</h2>
                    <p>Últimas atualizações do sistema.</p>
                  </div>
                </div>

                <div className="eco-activity-list">
                  {atividades.map((atividade, index) => (
                    <div className="eco-activity-item" key={index}>
                      <div className="eco-activity-icon">
                        {atividade.icon}
                      </div>

                      <div>
                        <strong>{atividade.titulo}</strong>
                        <p>{atividade.descricao}</p>
                        <span>{atividade.tempo}</span>
                      </div>
                    </div>
                  ))}
                </div>
              </article>
            </section>

            <footer className="eco-footer">
              <span>
                © 2026 EcoPonto — Sistema de Gestão Ambiental
              </span>

              <span>
                Juntos por uma cidade mais limpa <b>♥</b>
              </span>
            </footer>
          </div>
        )}
      </main>
    </div>
  );
}

export default Home;
