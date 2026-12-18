import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/api.js";
import "./Dependentes.css";
import DependenteVinculadoModal from "../../components/modal/DependenteVinculadoModal.jsx";
import DependenteVinculadoSucessoModal from "../../components/modal/DependenteVinculadoSucessoModal.jsx";
import DependenteCard from "../../components/card/DependenteCard.jsx";
import BotaoPagina from "../../components/BotaoPagina.jsx";

const TAMANHO_PAGINA = 12;

function Dependentes({ tipoDependente, nome }) {
    const navigate = useNavigate();

    const [dependentes, setDependentes] = useState([]);
    const [paginaAtual, setPaginaAtual] = useState(0);
    const [totalPaginas, setTotalPaginas] = useState(0);
    const [totalElementos, setTotalElementos] = useState(0);

    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [carregando, setCarregando] = useState(false);
    const [dependenteParaDesvincular, setDependenteParaDesvincular] = useState(null);
    const [dependenteVinculadoSucesso, setDependenteVinculadoSucesso] = useState(null);
    const [processandoVinculo, setProcessandoVinculo] = useState(null);

    useEffect(() => {
        setPaginaAtual(0);
    }, [tipoDependente, nome]);

    const carregarDependentes = useCallback(async (silencioso = false) => {
        if (!silencioso) {
            setMensagem("");
        }

        try {
            if (!silencioso) {
                setCarregando(true);
            }
            let response;
            const termoLimpo = nome?.trim() || "";
            const baseParams = {
                page: paginaAtual,
                size: TAMANHO_PAGINA,
            };

            if (tipoDependente === "meus-dependentes") {
                if (!termoLimpo) {
                    response = await api.get("/dependentes/buscar/vinculados/todos", {
                        params: baseParams,
                    });
                } else {
                    response = await api.get("/dependentes/buscar/vinculados", {
                        params: {
                            ...baseParams,
                            termo: termoLimpo,
                        },
                    });
                }
            } else if (tipoDependente === "vincular-dependentes") {
                if (!termoLimpo) {
                    response = await api.get("/dependentes/buscar/disponiveis/todos", {
                        params: baseParams,
                    });
                } else {
                    response = await api.get("/dependentes/buscar/disponiveis", {
                        params: {
                            ...baseParams,
                            termo: termoLimpo,
                        },
                    });
                }
            }

            const data = response?.data;
            if (Array.isArray(data)) {
                setDependentes(data);
                setTotalPaginas(data.length > 0 ? 1 : 0);
                setTotalElementos(data.length);
            } else {
                const conteudo = data?.content || [];
                const pageMeta = data?.page || data;
                const totalPages = pageMeta?.totalPages ?? 0;
                const totalElements = pageMeta?.totalElements ?? conteudo.length;

                if (conteudo.length === 0 && paginaAtual > 0 && totalPages > 0) {
                    setPaginaAtual(Math.max(0, totalPages - 1));
                    return;
                }

                setDependentes(conteudo);
                setTotalPaginas(totalPages);
                setTotalElementos(totalElements);
            }
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao carregar dependentes."
            );
        } finally {
            if (!silencioso) {
                setCarregando(false);
            }
        }
    }, [tipoDependente, nome, paginaAtual]);

    useEffect(() => {
        void carregarDependentes(false);
    }, [carregarDependentes]);

    async function handleVincular(dependente) {
        try {
            setMensagem("");
            setProcessandoVinculo(dependente.id);
            await api.patch(`/medicos/vincular/${dependente.id}`);

            setDependenteVinculadoSucesso(dependente);
            await carregarDependentes(true);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao vincular dependente."
            );
        } finally {
            setProcessandoVinculo(null);
        }
    }

    async function handleDesvincular(dependente) {
        try {
            setProcessandoVinculo(dependente.id);
            await api.patch(`/medicos/desvincular/${dependente.id}`);

            setTipoMensagem("sucesso");
            setMensagem(
                `Vínculo com ${dependente.nome} ${dependente.sobrenome} removido.`
            );
            setDependenteParaDesvincular(null);
            await carregarDependentes(true);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao desvincular dependente."
            );
        } finally {
            setProcessandoVinculo(null);
        }
    }

    if (carregando) {
        return (
            <div className="dependente-loading-card">
                Carregando dependentes...
            </div>
        );
    }

    return (
        <div className="dependentes-wrapper">
            {mensagem && (
                <div
                    className={`dependente-alert ${
                        tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                    }`}
                >
                    <span>{mensagem}</span>
                    <span
                        className="dependente-alert-close"
                        onClick={() => setMensagem("")}
                    >
                        ✕
                    </span>
                </div>
            )}

            <div className="dependente-table-card">
                <div className="dependente-table-topbar">
                    <div>
                        <h2 className="dependente-section-title">
                            {tipoDependente === "meus-dependentes"
                                ? "Dependentes acompanhados"
                                : "Buscar novos dependentes"}
                        </h2>
                        <p className="dependente-section-subtitle">
                            {tipoDependente === "meus-dependentes"
                                ? "Visualize o histórico clínico ou gerencie o vínculo dos dependentes"
                                : "Digite o nome do dependente na barra acima para vincular"}
                        </p>
                    </div>

                    <span className="dependente-count-badge">
                        {totalElementos}{" "}
                        {totalElementos === 1 ? "dependente" : "dependentes"}
                    </span>
                </div>

                {dependentes.length > 0 ? (
                    <>
                        <div className="dependentes-cards-grid">
                            {dependentes.map((dependente) => (
                                <DependenteCard
                                    key={dependente.id || dependente.email}
                                    dependente={dependente}
                                    tipoDependente={tipoDependente}
                                    processandoVinculo={processandoVinculo}
                                    onVincular={handleVincular}
                                    onSolicitarDesvincular={setDependenteParaDesvincular}
                                    onVerHistorico={(id) =>
                                        navigate(
                                            `/home/dependente/${encodeURIComponent(
                                                id
                                            )}`
                                        )
                                    }
                                />
                            ))}
                        </div>

                        <BotaoPagina
                            paginaAtual={paginaAtual}
                            totalPaginas={totalPaginas}
                            onMudarPagina={setPaginaAtual}
                        />
                    </>
                ) : (
                    <div className="dependente-empty-state">
                        {tipoDependente === "vincular-dependentes" && !nome?.trim()
                            ? "Digite o nome de um dependente na barra de busca acima e pressione Enter para localizar."
                            : "Nenhum dependente encontrado."}
                    </div>
                )}
            </div>

            {dependenteParaDesvincular && (
                <DependenteVinculadoModal
                    dependente={dependenteParaDesvincular}
                    onClose={() => setDependenteParaDesvincular(null)}
                    onConfirmarDesvincular={handleDesvincular}
                    processandoVinculo={processandoVinculo}
                />
            )}

            {dependenteVinculadoSucesso && (
                <DependenteVinculadoSucessoModal
                    dependente={dependenteVinculadoSucesso}
                    onClose={() => setDependenteVinculadoSucesso(null)}
                    onIrParaMeusDependentes={() => {
                        setDependenteVinculadoSucesso(null);
                        navigate("/home/meus-dependentes");
                    }}
                />
            )}
        </div>
    );
}

export default Dependentes;