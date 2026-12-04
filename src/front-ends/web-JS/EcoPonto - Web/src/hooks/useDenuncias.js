import { useCallback, useEffect, useState } from "react";
import * as api from "../services/denuncias";

// Carrega as denúncias da API uma vez e mantém a lista local sincronizada
// depois de cada alteração. Compartilhado por Dashboard, Lista e Mapa.
export function useDenuncias() {
  const [denuncias, setDenuncias] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");

  const recarregar = useCallback(async () => {
    setCarregando(true);
    setErro("");
    try {
      setDenuncias(await api.listarDenuncias());
    } catch (e) {
      setErro(e.message);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    recarregar();
  }, [recarregar]);

  const substituir = (atualizada) =>
    setDenuncias((lista) =>
      lista.map((d) => (d.apiId === atualizada.apiId ? atualizada : d))
    );

  // As funções abaixo propagam o erro para quem chamou mostrar a mensagem.
  async function criar(dados) {
    const nova = await api.criarDenuncia(dados);
    setDenuncias((lista) => [nova, ...lista]);
    return nova;
  }

  async function alterarStatus(denuncia, status) {
    const atualizada = await api.atualizarStatus(denuncia.apiId, status);
    substituir(atualizada);
    return atualizada;
  }

  async function alterarEquipe(denuncia, equipe) {
    const atualizada = await api.atribuirEquipe(denuncia.apiId, equipe);
    substituir(atualizada);
    return atualizada;
  }

  return {
    denuncias,
    carregando,
    erro,
    recarregar,
    criar,
    alterarStatus,
    alterarEquipe,
  };
}
