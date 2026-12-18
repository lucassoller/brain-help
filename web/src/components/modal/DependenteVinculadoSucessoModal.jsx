import { useEffect } from "react";
import "./DependenteVinculadoSucessoModal.css";

function DependenteVinculadoSucessoModal({
                                             dependente,
                                             onClose,
                                             onIrParaMeusDependentes,
                                         }) {
    useEffect(() => {
        if (!dependente) return;

        function handleKeyDown(e) {
            if (e.key === "Escape") {
                onClose();
            }
        }

        window.addEventListener("keydown", handleKeyDown);
        return () => window.removeEventListener("keydown", handleKeyDown);
    }, [dependente, onClose]);

    if (!dependente) return null;

    const nomeCompleto = `${dependente.nome || ""} ${dependente.sobrenome || ""}`.trim();

    return (
        <div className="vinculo-modal-backdrop" onClick={onClose}>
            <div
                className="vinculo-modal-box"
                role="dialog"
                aria-modal="true"
                aria-labelledby="vinculo-modal-titulo"
                onClick={(e) => e.stopPropagation()}
            >
                <div className="vinculo-modal-header">
                    <h3 id="vinculo-modal-titulo" className="vinculo-modal-title">
                        Dependente vinculado
                    </h3>
                    <button
                        type="button"
                        className="vinculo-modal-close"
                        onClick={onClose}
                        aria-label="Fechar modal"
                    >
                        ✕
                    </button>
                </div>

                <div className="vinculo-modal-body">
                    <p className="vinculo-modal-texto">
                        <strong>{nomeCompleto || "O dependente"}</strong> foi vinculado ao seu
                        acompanhamento com sucesso.
                    </p>
                </div>

                <div className="vinculo-modal-footer">
                    {onIrParaMeusDependentes && (
                        <button
                            type="button"
                            className="vinculo-modal-btn-secundario"
                            onClick={onIrParaMeusDependentes}
                        >
                            Ver meus dependentes
                        </button>
                    )}

                    <button
                        type="button"
                        className="vinculo-modal-btn-primario"
                        onClick={onClose}
                    >
                        Continuar
                    </button>
                </div>
            </div>
        </div>
    );
}

export default DependenteVinculadoSucessoModal;