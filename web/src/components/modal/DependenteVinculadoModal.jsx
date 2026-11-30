import { useNavigate } from "react-router-dom";
import {calcularIdade, formatarData, formatarTelefone} from "../../utils/mascaras.js";
import {DESEMPENHO_LABEL, ESTAGIO_LABEL} from "../../utils/utils.js";
import "./DependenteVinculadoModal.css";

function DependenteVinculadoModal({
                                    dependente,
                                    onClose,
                                    onDesvincular,
                                    processandoVinculo,
                                }) {
    const navigate = useNavigate();

    if (!dependente) return null;

    return (
        <div className="dependente-modal-overlay" onClick={onClose}>
            <div
                className="dependente-modal-card"
                onClick={(e) => e.stopPropagation()}
            >
                <div className="dependente-modal-header">
                    <h3>Detalhes do dependente</h3>
                    <button
                        type="button"
                        className="dependente-modal-close"
                        onClick={onClose}
                    >
                        ✕
                    </button>
                </div>

                <div className="dependente-modal-body">
                    <div className="dependente-modal-perfil">
                        <img
                            src={
                                dependente.foto
                                    ? dependente.foto.startsWith("http") ||
                                    dependente.foto.startsWith("data:")
                                        ? dependente.foto
                                        : `data:image/jpeg;base64,${dependente.foto}`
                                    : "/user-blue.png"
                            }
                            alt={dependente.nome}
                            className="dependente-modal-avatar"
                        />
                        <div>
                            <h4>
                                {dependente.nome} {dependente.sobrenome}
                            </h4>
                            <p>{dependente.email}</p>
                        </div>
                    </div>

                    <div className="dependente-modal-grid">
                        <div>
                            <span className="modal-label">Data de nascimento</span>
                            <p>
                                {formatarData(dependente.dataNascimento)}
                            </p>
                        </div>
                        <div>
                            <span className="modal-label">Idade</span>
                            <p>
                                {calcularIdade(dependente.dataNascimento)}
                            </p>
                        </div>
                        <div>
                            <span className="modal-label">Telefone</span>
                            <p>{formatarTelefone(dependente.telefone)}</p>
                        </div>
                        <div>
                            <span className="modal-label">Estágio</span>
                            <p>
                                {ESTAGIO_LABEL[dependente.estagioAlzheimer] || "-"}
                            </p>
                        </div>
                        <div>
                            <span className="modal-label">Desempenho Atual</span>
                            <p>
                                {DESEMPENHO_LABEL[dependente.desempenhoAtual] ||
                                    "Não avaliado"}
                            </p>
                        </div>
                        <div>
                            <span className="modal-label">Data de Diagnóstico</span>
                            <p>
                                {dependente.dataDiagnostico
                                    ? new Date(
                                        dependente.dataDiagnostico + "T00:00:00"
                                    ).toLocaleDateString("pt-BR")
                                    : "-"}
                            </p>
                        </div>
                    </div>
                </div>

                <div className="dependente-modal-footer">
                    <button
                        type="button"
                        className="btn-acao btn-acao-perigo"
                        disabled={processandoVinculo === dependente.id}
                        onClick={() => onDesvincular(dependente)}
                    >
                        {processandoVinculo === dependente.id
                            ? "Removendo..."
                            : "Desvincular"}
                    </button>

                    <button
                        type="button"
                        className="btn-acao btn-acao-primario"
                        onClick={() => {
                            const emailDependente = dependente.email;
                            onClose();
                            navigate(
                                `/home/dependente/${encodeURIComponent(
                                    emailDependente
                                )}`
                            );
                        }}
                    >
                        Ver Histórico Completo
                    </button>
                </div>
            </div>
        </div>
    );
}

export default DependenteVinculadoModal;