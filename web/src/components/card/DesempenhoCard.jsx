import {formatarDataHora, formatarTempo} from "../../utils/mascaras.js";
import { DESEMPENHO_LABEL } from "../../utils/utils.js";
import "./DesempenhoCard.css";

function DesempenhoCard({
                            atividade,
                            pontuacao,
                            tempoSegundos,
                            dataRealizacao,
                            avaliacaoDesempenho,
                        }) {
    return (
        <div className="desempenho-card">
            <div className="desempenho-card-header">
                <strong className="desempenho-card-titulo">{atividade}</strong>
                <span className={`desempenho-badge badge-${(avaliacaoDesempenho || "").toLowerCase()}`}>
                    {DESEMPENHO_LABEL[avaliacaoDesempenho] || avaliacaoDesempenho}
                </span>
            </div>

            <div className="desempenho-card-detalhes">
                <span>
                    <strong>Pontuação:</strong> {pontuacao} pts
                </span>
                <span>
                    <strong>Tempo:</strong> {formatarTempo(tempoSegundos)}
                </span>
                <span>
                    <strong>Data:</strong> {formatarDataHora(dataRealizacao)}
                </span>
            </div>
        </div>
    );
}

export default DesempenhoCard;