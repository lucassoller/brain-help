import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/api.js";
import "./Dependentes.css";
import DependenteVinculadoModal from "../../components/modal/DependenteVinculadoModal.jsx";
import DependenteCard from "../../components/card/DependenteCard.jsx";

function Dependentes({ tipoDependente, nome }) {
    const navigate = useNavigate();

    const [dependentes, setDependentes] = useState([]);
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [carregando, setCarregando] = useState(false);
    const [dependenteParaDesvincular, setDependenteParaDesvincular] = useState(null);
    const [processandoVinculo, setProcessandoVinculo] = useState(null);

    const carregarDependentes = useCallback(async () => {
        setMensagem("");

        try {
            setCarregando(true);
            let response;

            if (tipoDependente === "meus-dependentes") {
                if (!nome || !nome.trim()) {
                    response = await api.get("/dependentes/buscar/vinculados/todos");
                } else {
                    response = await api.get("/dependentes/buscar/vinculados", {
                        params: { termo: nome.trim() },
                    });
                }
            } else if (tipoDependente === "vincular-dependentes") {
                if (!nome || !nome.trim()) {
                    response = await api.get("/dependentes/buscar/disponiveis/todos");
                } else {
                    response = await api.get("/dependentes/buscar/disponiveis", {
                        params: { termo: nome.trim() },
                    });
                }
            }

            setDependentes(response?.data || []);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao carregar dependentes."
            );
        } finally {
            setCarregando(false);
        }
    }, [tipoDependente, nome]);

    useEffect(() => {
        void carregarDependentes();
    }, [carregarDependentes]);

    async function handleVincular(dependente) {
        try {
            setProcessandoVinculo(dependente.id);
            await api.patch(`/medicos/vincular/${dependente.id}`);

            setTipoMensagem("sucesso");
            setMensagem(
                `${dependente.nome} ${dependente.sobrenome} vinculado(a) com sucesso!`
            );
            setDependentes((prev) => prev.filter((p) => p.id !== dependente.id));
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
            setDependentes((prev) => prev.filter((p) => p.id !== dependente.id));
            setDependenteParaDesvincular(null);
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
                        {dependentes.length}{" "}
                        {dependentes.length === 1 ? "dependente" : "dependentes"}
                    </span>
                </div>

                {dependentes.length > 0 ? (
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
        </div>
    );
}

export default Dependentes;