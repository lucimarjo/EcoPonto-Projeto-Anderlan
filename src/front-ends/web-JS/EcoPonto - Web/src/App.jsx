import { useCallback, useEffect, useState } from "react";

import Home from "./pages/Home";
import Login from "./pages/Login";
import { getToken, onSessaoExpirada } from "./services/api";
import { carregarUsuarioAtual, entrar, sair } from "./services/auth";

import "./App.css";

function App() {
  const [usuario, setUsuario] = useState(null);
  // true enquanto confirmamos na API o token que já estava salvo
  const [verificando, setVerificando] = useState(() => Boolean(getToken()));

  const encerrarSessao = useCallback(() => {
    sair();
    setUsuario(null);
  }, []);

  useEffect(() => {
    onSessaoExpirada(encerrarSessao);
  }, [encerrarSessao]);

  useEffect(() => {
    if (!getToken()) return;

    carregarUsuarioAtual()
      .then(setUsuario)
      .catch(() => sair())
      .finally(() => setVerificando(false));
  }, []);

  async function aoEntrar(email, senha) {
    const dados = await entrar(email, senha);

    if (dados.perfil !== "ADMIN") {
      sair();
      throw new Error("Este painel é exclusivo para administradores.");
    }

    setUsuario(dados);
  }

  if (verificando) return null;

  if (!usuario || usuario.perfil !== "ADMIN") {
    return <Login onEntrar={aoEntrar} />;
  }

  return <Home usuario={usuario} onSair={encerrarSessao} />;
}

export default App;
