import { useState } from "react";
import api from "../../api/api.js";
import { baixarRelatorioAtividadesCsv } from "../../utils/relatorioAtividades.js";
import DesempenhoCard from "../../components/card/DesempenhoCard.jsx";
import "../../components/card/DesempenhoCard.css";

function Desempenhos({ dependenteId, dependente, onErro }) {
    const [dataInicio, setDataInicio] = useState("");
    const [dataFim, setDataFim] = useState("");
    const [gerando, setGerando] = useState(false);
    const [desempenhos, setDesempenhos] = useState(null);

    async function handleGerarRelatorio(e) {
        e.preventDefault();
        if (onErro) onErro("");

        if (dataInicio && dataFim && dataInicio > dataFim) {
            if (onErro) {
                onErro("A data inicial do relatório não pode ser maior que a data final.");
            }
            return;
        }

        setGerando(true);
        try {
            const res = await api.get(`/desempenhos/buscar/dependente/${dependenteId}`, {
                params: {
                    dataInicio: dataInicio || null,
                    dataFim: dataFim || null,
                },
            });
            setDesempenhos(res.data || []);
        } catch (error) {
            if (onErro) {
                onErro(
                    error.response?.data?.message ||
                    "Erro ao gerar o relatório de atividades."
                );
            }
        } finally {
            setGerando(false);
        }
    }

    function handleBaixar() {
        if (desempenhos === null) {
            return;
        }

        baixarRelatorioAtividadesCsv({
            dependente,
            desempenhos,
            dataInicio,
            dataFim,
        });
    }

    return (
        <div className="dep-info-subcard">
            <h3 className="dep-info-subcard-title">
                Relatório de atividades realizadas
            </h3>
            <p className="dep-info-subcard-desc">
                Consulte o desempenho cognitivo do paciente por período
            </p>

            <form className="dep-info-filter-form" onSubmit={handleGerarRelatorio}>
                <div className="dep-info-date-row">
                    <div className="dep-info-field">
                        <label className="dep-info-label">Data (de)</label>
                        <input
                            type="date"
                            value={dataInicio}
                            onChange={(e) => setDataInicio(e.target.value)}
                            className="dep-info-date-input"
                        />
                    </div>

                    <div className="dep-info-field">
                        <label className="dep-info-label">Até</label>
                        <input
                            type="date"
                            value={dataFim}
                            onChange={(e) => setDataFim(e.target.value)}
                            className="dep-info-date-input"
                        />
                    </div>
                </div>

                <div className="dep-info-subcard-actions">
                    <button
                        type="submit"
                        className="btn-dep-primario"
                        disabled={gerando}
                    >
                        {gerando ? "Gerando..." : "Gerar relatório"}
                    </button>

                    {desempenhos !== null && (
                        <button
                            type="button"
                            className="btn-dep-secundario"
                            onClick={handleBaixar}
                        >
                            Baixar relatório
                        </button>
                    )}
                </div>
            </form>

            {desempenhos !== null && (
                <div className="dep-info-resultado-box">
                    {desempenhos.length === 0 ? (
                        <p className="dep-info-vazio">
                            Nenhuma atividade registrada nesse período.
                        </p>
                    ) : (
                        <div className="desempenho-lista">
                            {desempenhos.map((item, index) => (
                                <DesempenhoCard
                                    key={item.id || index}
                                    atividade={item.atividade}
                                    pontuacao={item.pontuacao}
                                    tempoSegundos={item.tempoSegundos}
                                    dataRealizacao={item.dataRealizacao}
                                    avaliacaoDesempenho={item.avaliacaoDesempenho}
                                />
                            ))}
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}

export default Desempenhos;