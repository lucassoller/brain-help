import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import api from "../../api/api.js";
import "./InformacoesDependente.css";
import {
    calcularIdade,
    formatarData,
    formatarEndereco,
    formatarSrcFoto,
    formatarTelefone,
} from "../../utils/mascaras.js";
import {DESEMPENHO_LABEL, ESTAGIO_LABEL, SEXO_LABEL} from "../../utils/utils.js";

function InformacoesDependente() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [dependente, setDependente] = useState(null);
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro");

    const [relatorioDe, setRelatorioDe] = useState("");
    const [relatorioAte, setRelatorioAte] = useState("");
    const [gerandoRelatorio, setGerandoRelatorio] = useState(false);
    const [atividades, setAtividades] = useState(null);

    const [chatDe, setChatDe] = useState("");
    const [chatAte, setChatAte] = useState("");
    const [gerandoChat, setGerandoChat] = useState(false);
    const [conversas, setConversas] = useState(null);

    useEffect(() => {
        async function carregarDependente() {
            try {
                setCarregando(true);
                const res = await api.get(`/dependentes/buscar/vinculado/${id}`);
                setDependente(res.data);
            } catch (error) {
                setTipoMensagem("erro");
                setMensagem(
                    error.response?.data?.message ||
                    "Erro ao carregar informações do dependente."
                );
            } finally {
                setCarregando(false);
            }
        }

        if (id) {
            carregarDependente();
        }
    }, [id]);

    async function handleGerarRelatorio(e) {
        e.preventDefault();
        setMensagem("");

        if (!relatorioDe || !relatorioAte) {
            setTipoMensagem("erro");
            setMensagem("Selecione as datas inicial e final para gerar o relatório.");
            return;
        }

        if (relatorioDe > relatorioAte) {
            setTipoMensagem("erro");
            setMensagem("A data inicial do relatório não pode ser maior que a data final.");
            return;
        }

        setGerandoRelatorio(true);
        try {
            const res = await api.get(`/desempenhos/buscar/dependente/${id}`, {
                params: { dataInicio: relatorioDe, dataFim: relatorioAte },
            });
            setAtividades(res.data || []);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message ||
                "Erro ao gerar o relatório de atividades."
            );
        } finally {
            setGerandoRelatorio(false);
        }
    }

    async function handleGerarHistorico(e) {
        e.preventDefault();
        setMensagem("");

        if (!chatDe || !chatAte) {
            setTipoMensagem("erro");
            setMensagem("Selecione as datas inicial e final para gerar o histórico.");
            return;
        }

        if (chatDe > chatAte) {
            setTipoMensagem("erro");
            setMensagem("A data inicial do histórico não pode ser maior que a data final.");
            return;
        }

        setGerandoChat(true);
        try {
            const res = await api.get(`/chatbot/historico/${id}`, {
                params: { dataInicio: chatDe, dataFim: chatAte },
            });
            setConversas(res.data || []);
        } catch (error) {
            setTipoMensagem("erro");
            setMensagem(
                error.response?.data?.message ||
                "Erro ao buscar o histórico de conversas."
            );
        } finally {
            setGerandoChat(false);
        }
    }

    if (carregando) {
        return (
            <div className="dep-info-container">
                <div className="dep-info-wrapper">
                    <div className="dep-info-loading">
                        Carregando informações do dependente...
                    </div>
                </div>
            </div>
        );
    }

    const fotoSrc = formatarSrcFoto(dependente?.foto);
    const nomeCompleto = dependente
        ? `${dependente.nome || ""} ${dependente.sobrenome || ""}`.trim()
        : "";

    return (
        <div className="dep-info-container">
            <div className="dep-info-wrapper">
                {mensagem && (
                    <div
                        className={`dep-info-alert ${
                            tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                        }`}
                    >
                        <span>{mensagem}</span>
                        <span
                            className="dep-info-alert-close"
                            onClick={() => setMensagem("")}
                        >
                            ✕
                        </span>
                    </div>
                )}

                <div className="dep-info-card">
                    <div className="dep-info-topbar">
                        <div>
                            <h2 className="dep-info-title">Informações do dependente</h2>
                            <p className="dep-info-subtitle">
                                Dados cadastrais, clínicos e acompanhamento do dependente
                            </p>
                        </div>

                        <button
                            type="button"
                            className="btn-dep-voltar"
                            onClick={() => navigate("/home/meus-dependentes")}
                        >
                            ← Voltar
                        </button>
                    </div>

                    <div className="dep-info-body">
                        <div className="dep-info-left">
                            <div className={`dep-info-foto-box ${fotoSrc ? "com-foto" : ""}`}>
                                {fotoSrc && (
                                    <img
                                        src={fotoSrc}
                                        alt={`Foto de ${nomeCompleto}`}
                                        className="dep-info-foto-img"
                                    />
                                )}
                            </div>
                        </div>

                        <div className="dep-info-fields">
                            <div className="dep-info-row">
                                <div className="dep-info-field">
                                    <label className="dep-info-label">Nome</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={nomeCompleto || "Não informado"}
                                        className="dep-info-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Email</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={dependente?.email || "Não informado"}
                                        className="dep-info-input"
                                    />
                                </div>
                            </div>

                            <div className="dep-info-row">
                                <div className="dep-info-field">
                                    <label className="dep-info-label">Telefone</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            formatarTelefone(dependente?.telefone) ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Sexo</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            SEXO_LABEL?.[dependente?.sexo] ||
                                            dependente?.sexo ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>
                            </div>

                            <div className="dep-info-row">
                                <div className="dep-info-field">
                                    <label className="dep-info-label">Data de nascimento</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            formatarData(dependente?.dataNascimento) ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Idade</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            calcularIdade(dependente?.dataNascimento) ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>
                            </div>

                            <div className="dep-info-field">
                                <label className="dep-info-label">Endereço</label>
                                <input
                                    type="text"
                                    disabled
                                    value={formatarEndereco(dependente?.endereco)}
                                    className="dep-info-input"
                                />
                            </div>

                            <div className="dep-info-row">
                                <div className="dep-info-field">
                                    <label className="dep-info-label">Estágio da doença</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            ESTAGIO_LABEL[dependente?.estagioAlzheimer] ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Data do diagnóstico</label>
                                    <input
                                        type="text"
                                        disabled
                                        value={
                                            formatarData(dependente?.dataDiagnostico) ||
                                            "Não informado"
                                        }
                                        className="dep-info-input"
                                    />
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="dep-info-grid">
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
                                        value={relatorioDe}
                                        onChange={(e) => setRelatorioDe(e.target.value)}
                                        className="dep-info-date-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Até</label>
                                    <input
                                        type="date"
                                        value={relatorioAte}
                                        onChange={(e) => setRelatorioAte(e.target.value)}
                                        className="dep-info-date-input"
                                    />
                                </div>
                            </div>

                            <div className="dep-info-subcard-actions">
                                <button
                                    type="submit"
                                    className="btn-dep-primario"
                                    disabled={gerandoRelatorio}
                                >
                                    {gerandoRelatorio ? "Gerando..." : "Gerar relatório"}
                                </button>
                            </div>
                        </form>

                        {atividades !== null && (
                            <div className="dep-info-resultado-box">
                                {atividades.length === 0 ? (
                                    <p className="dep-info-vazio">
                                        Nenhuma atividade registrada nesse período.
                                    </p>
                                ) : (
                                    <ul className="dep-info-lista">
                                        {atividades.map((item, index) => (
                                            <li key={item.id || index} className="dep-info-item">
                                                <strong>{item.atividade}</strong>
                                                <span>
                                                    Desempenho: {DESEMPENHO_LABEL[item.avaliacaoDesempenho] || item.avaliacaoDesempenho}
                                                </span>
                                                <span>Pontuação: {item.pontuacao}</span>
                                                <span>{formatarData(item.dataRealizacao)}</span>
                                            </li>
                                        ))}
                                    </ul>
                                )}
                            </div>
                        )}
                    </div>

                    <div className="dep-info-subcard">
                        <h3 className="dep-info-subcard-title">
                            Histórico de conversas com o chatbot
                        </h3>
                        <p className="dep-info-subcard-desc">
                            Acompanhe as interações e registros de memória do paciente
                        </p>

                        <form className="dep-info-filter-form" onSubmit={handleGerarHistorico}>
                            <div className="dep-info-date-row">
                                <div className="dep-info-field">
                                    <label className="dep-info-label">Data (de)</label>
                                    <input
                                        type="date"
                                        value={chatDe}
                                        onChange={(e) => setChatDe(e.target.value)}
                                        className="dep-info-date-input"
                                    />
                                </div>

                                <div className="dep-info-field">
                                    <label className="dep-info-label">Até</label>
                                    <input
                                        type="date"
                                        value={chatAte}
                                        onChange={(e) => setChatAte(e.target.value)}
                                        className="dep-info-date-input"
                                    />
                                </div>
                            </div>

                            <div className="dep-info-subcard-actions">
                                <button
                                    type="submit"
                                    className="btn-dep-primario"
                                    disabled={gerandoChat}
                                >
                                    {gerandoChat ? "Gerando..." : "Gerar histórico"}
                                </button>
                            </div>
                        </form>

                        {conversas !== null && (
                            <div className="dep-info-resultado-box">
                                {conversas.length === 0 ? (
                                    <p className="dep-info-vazio">
                                        Nenhuma conversa encontrada nesse período.
                                    </p>
                                ) : (
                                    <ul className="dep-info-lista">
                                        {conversas.map((msg, index) => (
                                            <li key={msg.id || index} className="dep-info-item">
                                                <span>{msg.conteudo || msg.mensagem || msg.texto}</span>
                                                <small>{formatarData(msg.data)}</small>
                                            </li>
                                        ))}
                                    </ul>
                                )}
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default InformacoesDependente;