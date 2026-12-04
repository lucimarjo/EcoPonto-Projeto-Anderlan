const API_URL = '/api'
const TOKEN_KEY = 'ecoponto_token'

export function obterToken() {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function salvarToken(token) {
  sessionStorage.setItem(TOKEN_KEY, token)
}

export function removerToken() {
  sessionStorage.removeItem(TOKEN_KEY)
}

async function requisicao(endpoint, options = {}) {
  const token = obterToken()

  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_URL}${endpoint}`, {
    ...options,
    headers,
  })

  const texto = await response.text()

  let dados = null

  if (texto) {
    try {
      dados = JSON.parse(texto)
    } catch {
      dados = texto
    }
  }

  if (!response.ok) {
    const mensagem =
      typeof dados === 'string'
        ? dados
        : dados?.message || dados?.mensagem || 'Não foi possível realizar a operação.'

    throw new Error(mensagem)
  }

  return dados
}

export const authService = {
  async login(email, senha) {
    const resposta = await requisicao('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, senha }),
    })

    if (!resposta?.token) {
      throw new Error('A API não retornou o token de autenticação.')
    }

    salvarToken(resposta.token)

    return resposta
  },

  cadastro(dados) {
    return requisicao('/auth/cadastro', {
      method: 'POST',
      body: JSON.stringify(dados),
    })
  },

  meuPerfil() {
    return requisicao('/usuarios/me')
  },

  logout() {
    removerToken()
  },
}
