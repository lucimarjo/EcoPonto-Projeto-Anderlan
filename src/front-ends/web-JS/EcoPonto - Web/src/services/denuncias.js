import { request } from "./api";

// ---- Conversão entre o formato da API e o formato usado pelas telas ----

const STATUS_API_PARA_TELA = {
  PENDENTE: "Nova",
  EM_ANALISE: "Em análise",
  RESOLVIDA: "Resolvida",
};

const STATUS_TELA_PARA_API = Object.fromEntries(
  Object.entries(STATUS_API_PARA_TELA).map(([api, tela]) => [tela, api])
);

const PRIORIDADE_API_PARA_TELA = {
  BAIXA: "Baixa",
  MEDIA: "Média",
  ALTA: "Alta",
};

const PRIORIDADE_TELA_PARA_API = Object.fromEntries(
  Object.entries(PRIORIDADE_API_PARA_TELA).map(([api, tela]) => [tela, api])
);

export const SEM_EQUIPE = "Não atribuído";

function formatarData(iso) {
  return new Date(iso).toLocaleDateString("pt-BR");
}

export function adaptarDenuncia(dto) {
  const criadaEm = new Date(dto.dataCriacao);

  return {
    apiId: dto.id,
    // código de exibição, ex.: DEN-2026-007
    id: `DEN-${criadaEm.getFullYear()}-${String(dto.id).padStart(3, "0")}`,
    local: dto.endereco,
    categoria: dto.categoria || "Não informada",
    prioridade: PRIORIDADE_API_PARA_TELA[dto.prioridade] || "Média",
    status: STATUS_API_PARA_TELA[dto.status] || dto.status,
    responsavel: dto.equipeResponsavel || SEM_EQUIPE,
    descricao: dto.descricao,
    data: formatarData(dto.dataCriacao),
    dataCriacao: dto.dataCriacao,
    latitude: dto.latitude,
    longitude: dto.longitude,
    autor: dto.nomeUsuario,
  };
}

// ---- Chamadas à API ----

export async function listarDenuncias() {
  const lista = await request("/api/denuncias");
  return lista
    .map(adaptarDenuncia)
    .sort((a, b) => new Date(b.dataCriacao) - new Date(a.dataCriacao));
}

export async function criarDenuncia({ local, categoria, prioridade, descricao }) {
  const criada = await request("/api/denuncias", {
    method: "POST",
    body: {
      descricao,
      endereco: local,
      categoria,
      prioridade: PRIORIDADE_TELA_PARA_API[prioridade],
    },
  });
  return adaptarDenuncia(criada);
}

export async function atualizarStatus(apiId, statusTela) {
  const atualizada = await request(`/api/denuncias/${apiId}/status`, {
    method: "PATCH",
    body: { status: STATUS_TELA_PARA_API[statusTela] },
  });
  return adaptarDenuncia(atualizada);
}

export async function atribuirEquipe(apiId, equipe) {
  const atualizada = await request(`/api/denuncias/${apiId}/equipe`, {
    method: "PATCH",
    body: { equipe: equipe === SEM_EQUIPE ? null : equipe },
  });
  return adaptarDenuncia(atualizada);
}
