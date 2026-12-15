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
import { ESTAGIO_LABEL, SEXO_LABEL } from "../../utils/utils.js";
import Desempenhos from "../desempenho/Desempenhos.jsx";
function InformacoesDependente() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [dependente, setDependente] = useState(null);
    const [carregando, setCarregando] = useState(true);
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro");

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
                exibirErro(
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

    function exibirErro(texto) {
        if (!texto) {
            setMensagem("");
            return;
        }
        setTipoMensagem("erro");
        setMensagem(texto);
    }

    async function handleGerarHistorico(e) {
        e.preventDefault();
        setMensagem("");

        if (chatDe && chatAte && chatDe > chatAte) {
            exibirErro("A data inicial do histórico não pode ser maior que a data final.");
            return;
        }

        setGerandoChat(true);
        try {
            const res = await api.get(`/chatbot/historico/${id}`, {
                params: {
                    dataInicio: chatDe || null,
                    dataFim: chatAte || null,
                },
            });
            setConversas(res.data || []);
        } catch (error) {
            exibirErro(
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
                    <Desempenhos dependenteId={id} onErro={exibirErro} dependente={dependente}/>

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