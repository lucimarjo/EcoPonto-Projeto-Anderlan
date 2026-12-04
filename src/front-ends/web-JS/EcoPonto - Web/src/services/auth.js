import { request, setToken } from "./api";

export async function entrar(email, senha) {
  const { token } = await request("/api/auth/login", {
    method: "POST",
    body: { email, senha },
  });

  setToken(token);

  try {
    return await request("/api/usuarios/me");
  } catch (erro) {
    setToken(null);
    throw erro;
  }
}

export function sair() {
  setToken(null);
}

export function carregarUsuarioAtual() {
  return request("/api/usuarios/me");
}
