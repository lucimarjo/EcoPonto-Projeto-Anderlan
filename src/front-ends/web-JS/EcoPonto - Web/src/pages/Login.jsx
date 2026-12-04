import { useState } from "react";
import logoEcoPonto from "../assets/logo-ecoponto.png";
import "./Login.css";

function Login({ onEntrar }) {
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function enviar(event) {
    event.preventDefault();
    setErro("");
    setEnviando(true);

    try {
      await onEntrar(email.trim(), senha);
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className="eco-login">
      <form className="eco-login-card" onSubmit={enviar}>
        <img src={logoEcoPonto} alt="Logo EcoPonto" />
        <h1>EcoPonto</h1>
        <p>Central de gestão — acesso restrito à administração.</p>

        <label>
          E-mail
          <input
            type="email"
            required
            autoComplete="username"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
          />
        </label>

        <label>
          Senha
          <input
            type="password"
            required
            autoComplete="current-password"
            value={senha}
            onChange={(event) => setSenha(event.target.value)}
          />
        </label>

        {erro && <p className="eco-login-erro" role="alert">{erro}</p>}

        <button type="submit" disabled={enviando}>
          {enviando ? "Entrando..." : "Entrar"}
        </button>
      </form>
    </main>
  );
}

export default Login;
