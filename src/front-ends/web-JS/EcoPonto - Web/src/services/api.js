const API_URL = (
  import.meta.env.VITE_API_URL || "http://localhost:8080"
).replace(/\/$/, "");

const TOKEN_KEY = "ecoponto.token";

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setToken(token) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {
    // armazenamento indisponível: a sessão vale só até recarregar a página
  }
}

// Chamado quando a API devolve 401 com um token salvo (sessão expirada).
let aoExpirarSessao = null;
export function onSessaoExpirada(callback) {
  aoExpirarSessao = callback;
}

function extrairMensagem(corpo, status) {
  if (corpo?.erros) return Object.values(corpo.erros).join(" ");
  if (corpo?.erro) return corpo.erro;
  if (status === 403) return "Você não tem permissão para esta ação.";
  if (status === 401) return "Sessão expirada. Entre novamente.";
  return "Não foi possível concluir a operação.";
}

export async function request(caminho, { method = "GET", body } = {}) {
  const headers = {};
  const token = getToken();

  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;

  let resposta;
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(
      "Não foi possível conectar à API. Verifique se o servidor está no ar.",
      0
    );
  }

  if (resposta.status === 204) return null;

  let corpo = null;
  try {
    corpo = await resposta.json();
  } catch {
    // resposta sem corpo JSON
  }

  if (!resposta.ok) {
    if (resposta.status === 401 && token && aoExpirarSessao) {
      aoExpirarSessao();
    }
    throw new ApiError(extrairMensagem(corpo, resposta.status), resposta.status);
  }

  return corpo;
}
