import "./DependenteVinculadoModal.css";

function DependenteVinculadoModal({
                                      dependente,
                                      onClose,
                                      onConfirmarDesvincular,
                                      processandoVinculo,
                                  }) {
    if (!dependente) return null;

    const carregando = processandoVinculo === dependente.id;

    return (
        <div
            className="dependente-modal-overlay"
            onClick={() => !carregando && onClose()}
        >
            <div
                className="dependente-modal-card"
                onClick={(e) => e.stopPropagation()}
            >
                <div className="dependente-modal-header">
                    <h3>Confirmar desvínculo</h3>
                    <button
                        type="button"
                        className="dependente-modal-close"
                        disabled={carregando}
                        onClick={onClose}
                    >
                        ✕
                    </button>
                </div>

                <div className="dependente-modal-body">
                    <p style={{ margin: "0 0 10px", color: "#334155", lineHeight: 1.5 }}>
                        Tem certeza que deseja desvincular o(a) dependente{" "}
                        <strong>
                            {dependente.nome} {dependente.sobrenome}
                        </strong>
                        ?
                    </p>
                    <p style={{ margin: 0, fontSize: "0.88rem", color: "#64748b", lineHeight: 1.45 }}>
                        Você deixará de visualizar o acompanhamento clínico e os
                        relatórios deste paciente, podendo vinculá-lo novamente no
                        futuro.
                    </p>
                </div>

                <div className="dependente-modal-footer">
                    <button
                        type="button"
                        className="btn-acao btn-acao-primario"
                        disabled={carregando}
                        onClick={onClose}
                    >
                        Cancelar
                    </button>

                    <button
                        type="button"
                        className="btn-acao btn-acao-perigo"
                        disabled={carregando}
                        onClick={() => onConfirmarDesvincular(dependente)}
                    >
                        {carregando ? "Desvinculando..." : "Sim, desvincular"}
                    </button>
                </div>
            </div>
        </div>
    );
}

export default DependenteVinculadoModal;