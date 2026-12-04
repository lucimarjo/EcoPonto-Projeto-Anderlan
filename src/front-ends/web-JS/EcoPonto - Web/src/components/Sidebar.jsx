
import logoEcoPonto from "../assets/logo-ecoponto.png";

const menuItems = [
  { nome: "Dashboard", icon: "▦" },
  { nome: "Mapa de denúncias", icon: "⌖" },
  { nome: "Lista de denúncias", icon: "☷" },
  { nome: "Gestão de equipes", icon: "♙" },
];

function Sidebar({ paginaAtiva, setPaginaAtiva, menuAberto, setMenuAberto, usuario, onSair }) {
  const iniciais = (usuario?.nome || "AD")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join("");

  return (
    <aside className={`eco-sidebar ${menuAberto ? "eco-sidebar-open" : ""}`}>
      <div className="eco-brand">
        <img src={logoEcoPonto} alt="Logo EcoPonto" />

        <div>
          <strong>EcoPonto</strong>
          <span>Central de gestão</span>
        </div>
      </div>

      <div className="eco-menu-label">MENU PRINCIPAL</div>

      <nav className="eco-navigation">
        {menuItems.map((item) => (
          <button
            key={item.nome}
            className={`eco-nav-item ${
              paginaAtiva === item.nome ? "active" : ""
            }`}
            onClick={() => {
              setPaginaAtiva(item.nome);
              setMenuAberto(false);
            }}
          >
            <span className="eco-icon">{item.icon}</span>
            <span>{item.nome}</span>

            {paginaAtiva === item.nome && (
              <span className="eco-nav-indicator" />
            )}
          </button>
        ))}
      </nav>

      <div className="eco-sidebar-bottom">
        <button
          className={`eco-nav-item ${
            paginaAtiva === "Configurações" ? "active" : ""
          }`}
          onClick={() => setPaginaAtiva("Configurações")}
        >
          <span className="eco-icon">⚙</span>
          <span>Configurações</span>
        </button>

        <div className="eco-sidebar-profile">
          <div className="eco-avatar">{iniciais}</div>

          <div className="eco-profile-info">
            <strong>{usuario?.nome || "Administrador"}</strong>
            <span>Gestor do sistema</span>
          </div>

          <button
            className="eco-profile-dots"
            onClick={onSair}
            title="Sair"
            aria-label="Sair"
            style={{ background: "none", border: 0, cursor: "pointer" }}
          >
            Sair
          </button>
        </div>
      </div>
    </aside>
  );
}

export default Sidebar;
