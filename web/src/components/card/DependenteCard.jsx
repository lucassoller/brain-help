import { calcularIdade, formatarData, formatarTelefone } from "../../utils/mascaras.js";
import {DESEMPENHO_LABEL, ESTAGIO_LABEL, SEXO_LABEL} from "../../utils/utils.js";
import "./DependenteCard.css";

function DependenteCard({
                            dependente,
                            tipoDependente,
                            processandoVinculo,
                            onVincular,
                            onSolicitarDesvincular,
                            onVerHistorico,
                        }) {
    const fotoSrc = dependente.foto
        ? dependente.foto.startsWith("http") || dependente.foto.startsWith("data:")
            ? dependente.foto
            : `data:image/jpeg;base64,${dependente.foto}`
        : "/user-blue.png";

    return (
        <div className="dependente-card">
            <div className="dependente-card-header">
                <img
                    src={fotoSrc}
                    alt={dependente.nome}
                    className="dependente-card-avatar"
                />
                <div className="dependente-card-identidade">
                    <h3 className="dependente-card-nome">
                        {dependente.nome} {dependente.sobrenome}
                    </h3>
                    <span className="dependente-card-email">{dependente.email}</span>
                </div>
            </div>

            <div className="dependente-card-body">
                <div className="dependente-card-dados-grid">
                    <div className="dependente-card-info">
                        <span className="dependente-card-label">Telefone</span>
                        <span className="dependente-valor">
                            {formatarTelefone(dependente.telefone)}
                        </span>
                    </div>

                    <div className="dependente-card-info">
                        <span className="dependente-card-label">Sexo</span>
                        <span className="dependente-valor">
                            {SEXO_LABEL[dependente.sexo] }
                        </span>
                    </div>

                    <div className="dependente-card-info">
                        <span className="dependente-card-label">Nascimento</span>
                        <span className="dependente-valor">
                            {formatarData(dependente.dataNascimento)}
                        </span>
                    </div>

                    <div className="dependente-card-info">
                        <span className="dependente-card-label">Idade</span>
                        <span className="dependente-valor">
                            {calcularIdade(dependente.dataNascimento)}
                        </span>
                    </div>
                </div>

                <div className="dependente-card-badges">
                    <span
                        className={`estagio-badge estagio-${(
                            dependente.estagioAlzheimer || ""
                        ).toLowerCase()}`}
                    >
                        {ESTAGIO_LABEL[dependente.estagioAlzheimer] ||
                            dependente.estagioAlzheimer ||
                            "-"}
                    </span>

                    {tipoDependente === "meus-dependentes" && (
                        <span
                            className={`desempenho-badge desempenho-${(
                                dependente.desempenhoAtual || ""
                            ).toLowerCase()}`}
                        >
                            {DESEMPENHO_LABEL[dependente.desempenhoAtual] ||
                                "Não avaliado"}
                        </span>
                    )}
                </div>
            </div>

            <div className="dependente-card-footer">
                {tipoDependente === "meus-dependentes" ? (
                    <>
                        <button
                            type="button"
                            className="btn-acao btn-acao-primario"
                            onClick={() => onVerHistorico(dependente.id)}
                        >
                            Histórico
                        </button>
                        <button
                            type="button"
                            className="btn-acao btn-acao-perigo"
                            disabled={processandoVinculo === dependente.id}
                            onClick={() => onSolicitarDesvincular(dependente)}
                        >
                            Desvincular
                        </button>
                    </>
                ) : (
                    <button
                        type="button"
                        className="btn-acao btn-acao-vincular"
                        disabled={processandoVinculo === dependente.id}
                        onClick={() => onVincular(dependente)}
                    >
                        {processandoVinculo === dependente.id
                            ? "Vinculando..."
                            : "+ Vincular"}
                    </button>
                )}
            </div>
        </div>
    );
}

export default DependenteCard;