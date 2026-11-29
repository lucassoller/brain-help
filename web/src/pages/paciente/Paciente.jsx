import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/api.js";
import "./Paciente.css";

const ESTAGIO_LABEL = {
    INICIAL: "Inicial",
    INTERMEDIARIO: "Intermediário",
    AVANCADO: "Avançado",
};

const DESEMPENHO_LABEL = {
    RUIM: "Ruim",
    REGULAR: "Regular",
    BOA: "Boa",
    EXCELENTE: "Excelente",
};

function formatarTelefone(telefone) {
    if (!telefone) return "-";
    const nums = telefone.replace(/\D/g, "");
    if (nums.length === 11) {
        return nums.replace(/(\d{2})(\d{5})(\d{4})/, "($1) $2-$3");
    }
    if (nums.length === 10) {
        return nums.replace(/(\d{2})(\d{4})(\d{4})/, "($1) $2-$3");
    }
    return telefone;
}

function Paciente({ tipoPaciente, nome }) {
    const navigate = useNavigate();

    const [pacientes, setPacientes] = useState([]);
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [carregando, setCarregando] = useState(false);
    const [pacienteSelecionado, setPacienteSelecionado] = useState(null);
    const [processandoVinculo, setProcessandoVinculo] = useState(null);

    const carregarPacientes = useCallback(async () => {
        setMensagem("");

        try {
            setCarregando(true);
            let response;

            if (tipoPaciente === "meus-pacientes") {
                if (!nome || !nome.trim()) {
                    response = await api.get("/medicos/dependentes/vinculados");
                } else {
                    response = await api.get("/medicos/dependentes/vinculados/buscar", {
                        params: { termo: nome.trim() },
                    });
                }
            } else if (tipoPaciente === "vincular-pacientes") {
                if (!nome || !nome.trim()) {
                    response = await api.get("/medicos/dependentes/disponiveis");
                } else {
                    response = await api.get("/medicos/dependentes/disponiveis/buscar", {
                        params: { termo: nome.trim() },
                    });
                }
            }

            setPacientes(response?.data || []);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao carregar pacientes."
            );
        } finally {
            setCarregando(false);
        }
    }, [tipoPaciente, nome]);

    useEffect(() => {
        void carregarPacientes();
    }, [carregarPacientes]);

    async function handleVincular(paciente) {
        try {
            setProcessandoVinculo(paciente.id);
            await api.post(`/medicos/vincular-paciente/${paciente.id}`);

            setTipoMensagem("sucesso");
            setMensagem(
                `${paciente.nome} ${paciente.sobrenome} vinculado(a) com sucesso!`
            );
            setPacientes((prev) => prev.filter((p) => p.id !== paciente.id));
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao vincular paciente."
            );
        } finally {
            setProcessandoVinculo(null);
        }
    }

    async function handleDesvincular(paciente) {
        try {
            setProcessandoVinculo(paciente.id);
            await api.delete(`/medicos/desvincular-paciente/${paciente.id}`);

            setTipoMensagem("sucesso");
            setMensagem(
                `Vínculo com ${paciente.nome} ${paciente.sobrenome} removido.`
            );
            setPacientes((prev) => prev.filter((p) => p.id !== paciente.id));
            setPacienteSelecionado(null);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message || "Erro ao desvincular paciente."
            );
        } finally {
            setProcessandoVinculo(null);
        }
    }

    if (carregando) {
        return (
            <div className="paciente-loading-card">
                Carregando pacientes...
            </div>
        );
    }

    return (
        <div className="pacientes-wrapper">
            {mensagem && (
                <div
                    className={`paciente-alert ${
                        tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                    }`}
                >
                    <span>{mensagem}</span>
                    <span
                        className="paciente-alert-close"
                        onClick={() => setMensagem("")}
                    >
                        ✕
                    </span>
                </div>
            )}

            <div className="paciente-table-card">
                <div className="paciente-table-topbar">
                    <div>
                        <h2 className="paciente-section-title">
                            {tipoPaciente === "meus-pacientes"
                                ? "Pacientes Acompanhados"
                                : "Buscar Novos Pacientes"}
                        </h2>
                        <p className="paciente-section-subtitle">
                            {tipoPaciente === "meus-pacientes"
                                ? "Clique em um paciente para visualizar o histórico ou detalhes"
                                : "Digite o nome do dependente na barra acima e pressione Enter para vincular"}
                        </p>
                    </div>

                    <span className="paciente-count-badge">
                        {pacientes.length}{" "}
                        {pacientes.length === 1 ? "paciente" : "pacientes"}
                    </span>
                </div>

                {pacientes.length > 0 ? (
                    <div className="paciente-table-responsive">
                        <table className="pacientes-table">
                            <thead>
                            <tr>
                                <th>Paciente</th>
                                <th>Telefone</th>
                                <th>Estágio</th>
                                {tipoPaciente === "meus-pacientes" && (
                                    <th>Desempenho</th>
                                )}
                                <th className="th-acoes">Ações</th>
                            </tr>
                            </thead>
                            <tbody>
                            {pacientes.map((paciente) => (
                                <tr key={paciente.id || paciente.email}>
                                    <td>
                                        <div className="paciente-info-cell">
                                            <img
                                                src={
                                                    paciente.foto
                                                        ? paciente.foto.startsWith("http") ||
                                                        paciente.foto.startsWith("data:")
                                                            ? paciente.foto
                                                            : `data:image/jpeg;base64,${paciente.foto}`
                                                        : "/user-blue.png"
                                                }
                                                alt={paciente.nome}
                                                className="paciente-avatar"
                                            />
                                            <div>
                                                <div className="paciente-nome">
                                                    {paciente.nome} {paciente.sobrenome}
                                                </div>
                                                <div className="paciente-email">
                                                    {paciente.email}
                                                </div>
                                            </div>
                                        </div>
                                    </td>

                                    <td className="paciente-telefone">
                                        {formatarTelefone(paciente.telefone)}
                                    </td>

                                    <td>
                                            <span
                                                className={`estagio-badge estagio-${(
                                                    paciente.estagioAlzheimer || ""
                                                ).toLowerCase()}`}
                                            >
                                                {ESTAGIO_LABEL[paciente.estagioAlzheimer] ||
                                                    paciente.estagioAlzheimer ||
                                                    "-"}
                                            </span>
                                    </td>

                                    {tipoPaciente === "meus-pacientes" && (
                                        <td>
                                                <span
                                                    className={`desempenho-badge desempenho-${(
                                                        paciente.desempenhoAtual || ""
                                                    ).toLowerCase()}`}
                                                >
                                                    {DESEMPENHO_LABEL[paciente.desempenhoAtual] ||
                                                        "Não avaliado"}
                                                </span>
                                        </td>
                                    )}

                                    <td>
                                        <div className="acoes-container-paciente">
                                            {tipoPaciente === "meus-pacientes" ? (
                                                <>
                                                    <button
                                                        type="button"
                                                        className="btn-acao btn-acao-primario"
                                                        onClick={() =>
                                                            navigate(
                                                                `/home/paciente/${encodeURIComponent(
                                                                    paciente.email
                                                                )}`
                                                            )
                                                        }
                                                    >
                                                        Histórico
                                                    </button>
                                                    <button
                                                        type="button"
                                                        className="btn-acao"
                                                        onClick={() =>
                                                            setPacienteSelecionado(paciente)
                                                        }
                                                    >
                                                        Detalhes
                                                    </button>
                                                </>
                                            ) : (
                                                <button
                                                    type="button"
                                                    className="btn-acao btn-acao-vincular"
                                                    disabled={
                                                        processandoVinculo === paciente.id
                                                    }
                                                    onClick={() =>
                                                        handleVincular(paciente)
                                                    }
                                                >
                                                    {processandoVinculo === paciente.id
                                                        ? "Vinculando..."
                                                        : "+ Vincular"}
                                                </button>
                                            )}
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                ) : (
                    <div className="paciente-empty-state">
                        {tipoPaciente === "vincular-pacientes" && !nome?.trim()
                            ? "Digite o nome de um paciente na barra de busca acima e pressione Enter para localizar."
                            : "Nenhum paciente encontrado."}
                    </div>
                )}
            </div>

            {/* Modal de Detalhes do Paciente */}
            {pacienteSelecionado && (
                <div
                    className="paciente-modal-overlay"
                    onClick={() => setPacienteSelecionado(null)}
                >
                    <div
                        className="paciente-modal-card"
                        onClick={(e) => e.stopPropagation()}
                    >
                        <div className="paciente-modal-header">
                            <h3>Detalhes do Paciente</h3>
                            <button
                                type="button"
                                className="paciente-modal-close"
                                onClick={() => setPacienteSelecionado(null)}
                            >
                                ✕
                            </button>
                        </div>

                        <div className="paciente-modal-body">
                            <div className="paciente-modal-perfil">
                                <img
                                    src={
                                        pacienteSelecionado.foto
                                            ? pacienteSelecionado.foto.startsWith("http") ||
                                            pacienteSelecionado.foto.startsWith("data:")
                                                ? pacienteSelecionado.foto
                                                : `data:image/jpeg;base64,${pacienteSelecionado.foto}`
                                            : "/user-blue.png"
                                    }
                                    alt={pacienteSelecionado.nome}
                                    className="paciente-modal-avatar"
                                />
                                <div>
                                    <h4>
                                        {pacienteSelecionado.nome}{" "}
                                        {pacienteSelecionado.sobrenome}
                                    </h4>
                                    <p>{pacienteSelecionado.email}</p>
                                </div>
                            </div>

                            <div className="paciente-modal-grid">
                                <div>
                                    <span className="modal-label">Telefone</span>
                                    <p>{formatarTelefone(pacienteSelecionado.telefone)}</p>
                                </div>
                                <div>
                                    <span className="modal-label">Estágio</span>
                                    <p>
                                        {ESTAGIO_LABEL[
                                            pacienteSelecionado.estagioAlzheimer
                                            ] || "-"}
                                    </p>
                                </div>
                                <div>
                                    <span className="modal-label">Desempenho Atual</span>
                                    <p>
                                        {DESEMPENHO_LABEL[
                                            pacienteSelecionado.desempenhoAtual
                                            ] || "Não avaliado"}
                                    </p>
                                </div>
                                <div>
                                    <span className="modal-label">Data de Diagnóstico</span>
                                    <p>
                                        {pacienteSelecionado.dataDiagnostico
                                            ? new Date(
                                                pacienteSelecionado.dataDiagnostico +
                                                "T00:00:00"
                                            ).toLocaleDateString("pt-BR")
                                            : "-"}
                                    </p>
                                </div>
                            </div>
                        </div>

                        <div className="paciente-modal-footer">
                            <button
                                type="button"
                                className="btn-acao btn-acao-perigo"
                                disabled={
                                    processandoVinculo === pacienteSelecionado.id
                                }
                                onClick={() => handleDesvincular(pacienteSelecionado)}
                            >
                                {processandoVinculo === pacienteSelecionado.id
                                    ? "Removendo..."
                                    : "Desvincular"}
                            </button>

                            <button
                                type="button"
                                className="btn-acao btn-acao-primario"
                                onClick={() => {
                                    const emailPaciente = pacienteSelecionado.email;
                                    setPacienteSelecionado(null);
                                    navigate(
                                        `/home/paciente/${encodeURIComponent(
                                            emailPaciente
                                        )}`
                                    );
                                }}
                            >
                                Ver Histórico Completo
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Paciente;