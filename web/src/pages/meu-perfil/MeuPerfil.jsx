import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useForm } from "react-hook-form";
import api from "../../api/api.js";
import EnderecoCard from "../../components/card/EnderecoCard.jsx";
import "./MeuPerfil.css";
import {formatarSrcFoto} from "../../utils/mascaras.js";

function MeuPerfil() {
    const fileInputRef = useRef(null);

    const [editando, setEditando] = useState(false);
    const [dadosOriginais, setDadosOriginais] = useState(null);

    const [fotoPreview, setFotoPreview] = useState("");
    const [fotoBase64, setFotoBase64] = useState(null);
    const [fotoRemovida, setFotoRemovida] = useState(false);
    const [erros, setErros] = useState({});
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [carregandoDados, setCarregandoDados] = useState(true);
    const [salvando, setSalvando] = useState(false);

    const [cidades, setCidades] = useState([]);

    const { register, handleSubmit, setValue, reset, watch } = useForm({
        defaultValues: {
            nome: "",
            sobrenome: "",
            email: "",
            telefone: "",
            especializacao: "",
            enderecoConsultorio: {
                logradouro: "",
                numero: "",
                complemento: "",
                bairro: "",
                cidade: "",
                estado: "",
                cep: "",
            },
        },
    });

    const estadoSelecionado = watch("enderecoConsultorio.estado");

    const carregarCidadesPorUf = useCallback(async (uf) => {
        if (!uf) {
            setCidades([]);
            return;
        }
        try {
            const res = await fetch(
                `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${uf}/municipios?orderBy=nome`
            );
            const data = await res.json();
            setCidades(data);
        } catch {
            setCidades([]);
        }
    }, []);

    const preencherFormulario = useCallback(
        async (medico) => {
            const uf = medico.enderecoConsultorio?.estado || "";
            if (uf) {
                await carregarCidadesPorUf(uf);
            }

            reset({
                nome: medico.nome || "",
                sobrenome: medico.sobrenome || "",
                email: medico.email || "",
                telefone: medico.telefone || "",
                especializacao: medico.especializacao || "",
                enderecoConsultorio: {
                    logradouro: medico.enderecoConsultorio?.logradouro || "",
                    numero: medico.enderecoConsultorio?.numero ?? "",
                    complemento: medico.enderecoConsultorio?.complemento || "",
                    bairro: medico.enderecoConsultorio?.bairro || "",
                    cidade: medico.enderecoConsultorio?.cidade || "",
                    estado: uf,
                    cep: medico.enderecoConsultorio?.cep || "",
                },
            });

            setFotoPreview(formatarSrcFoto(medico.foto));
            setFotoBase64(null);
            setFotoRemovida(false);
        },
        [carregarCidadesPorUf, reset]
    );

    useEffect(() => {
        async function buscarPerfil() {
            try {
                setCarregandoDados(true);
                const res = await api.get("/medicos/buscar/logado");
                setDadosOriginais(res.data);
                await preencherFormulario(res.data);
            } catch (error) {
                setTipoMensagem("erro");
                setMensagem(
                    error.response?.data?.message || "Erro ao carregar dados do perfil."
                );
            } finally {
                setCarregandoDados(false);
            }
        }
        buscarPerfil();
    }, [preencherFormulario]);

    useEffect(() => {
        if (!editando) return;
        carregarCidadesPorUf(estadoSelecionado);
    }, [estadoSelecionado, editando, carregarCidadesPorUf]);

    const setErroCampo = useCallback((campo, msg) => {
        setErros((prev) => ({ ...prev, [campo]: msg }));
    }, []);

    const limparErroCampo = useCallback((campo) => {
        setErros((prev) => {
            const copia = { ...prev };
            delete copia[campo];
            return copia;
        });
    }, []);

    const errosEndereco = useMemo(
        () => ({
            ...erros,
            __setErroCampo: setErroCampo,
            __limparErroCampo: limparErroCampo,
        }),
        [erros, setErroCampo, limparErroCampo]
    );

    function handleFileChange(e) {
        const file = e.target.files?.[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = () => {
            const result = reader.result;
            setFotoPreview(result);
            setFotoBase64(result);
            setFotoRemovida(false);
        };
        reader.readAsDataURL(file);
    }

    function handleRemoverFoto() {
        setFotoPreview("");
        setFotoBase64(null);
        setFotoRemovida(true);
        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }
    }

    async function handleCancelarEdicao() {
        setErros({});
        setMensagem("");
        setEditando(false);
        if (dadosOriginais) {
            await preencherFormulario(dadosOriginais);
        }
    }

    async function salvarPerfil(dados) {
        setMensagem("");
        setErros({});
        setSalvando(true);

        const fotoPayload = fotoRemovida
            ? ""
            : fotoBase64
                ? fotoBase64
                : dadosOriginais?.foto || "";

        const payload = {
            nome: dados.nome,
            sobrenome: dados.sobrenome,
            telefone: dados.telefone,
            especializacao: dados.especializacao,
            email: dadosOriginais.email,
            enderecoConsultorio: {
                ...dados.enderecoConsultorio,
                numero: dados.enderecoConsultorio.numero
                    ? Number(dados.enderecoConsultorio.numero)
                    : null,
            },
            foto: fotoPayload,
        };

        try {
            const response = await api.put("/medicos/editar/logado", payload);
            const atualizado = response?.data?.id
                ? response.data
                : {
                    ...dadosOriginais,
                    ...payload,
                };

            setDadosOriginais(atualizado);
            setFotoPreview(formatarSrcFoto(atualizado.foto));
            setFotoBase64(null);
            setFotoRemovida(false);
            setEditando(false);
            setTipoMensagem("sucesso");
            setMensagem("Perfil atualizado com sucesso!");
        } catch (error) {
            const data = error.response?.data;
            setTipoMensagem("erro");

            if (data?.errors) {
                setErros(data.errors);
                setMensagem(data.message || "Verifique os campos destacados.");
                return;
            }

            setMensagem(data?.message || "Erro ao atualizar perfil.");
        } finally {
            setSalvando(false);
        }
    }

    if (carregandoDados) {
        return (
            <div className="perfil-container">
                <div className="perfil-content">
                    <div className="perfil-loading-card">
                        Carregando informações do perfil...
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="perfil-container">
            <div className="perfil-content">
                <div className="perfil-wrapper">
                    {mensagem && (
                        <div
                            className={`perfil-alert ${
                                tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                            }`}
                        >
                            <span>{mensagem}</span>
                            <span
                                className="perfil-alert-close"
                                onClick={() => setMensagem("")}
                            >
                                ✕
                            </span>
                        </div>
                    )}

                    <div className="perfil-card">
                        <div className="perfil-topbar">
                            <div>
                                <h2 className="perfil-section-title">Meu perfil</h2>
                                <p className="perfil-section-subtitle">
                                    Visualize ou atualize seus dados pessoais e endereço de atendimento
                                </p>
                            </div>
                        </div>

                        <form className="perfil-form" onSubmit={handleSubmit(salvarPerfil)}>
                            <div className="perfil-left">
                                <div className={`perfil-foto-box ${fotoPreview ? "com-foto" : ""}`}>
                                    {fotoPreview && (
                                        <img
                                            src={fotoPreview}
                                            alt="Foto de perfil"
                                            className="perfil-foto-img"
                                        />
                                    )}
                                </div>

                                {editando && (
                                    <div className="perfil-upload">
                                        <button
                                            type="button"
                                            className="btn-perfil-secundario"
                                            onClick={() => fileInputRef.current?.click()}
                                        >
                                            {fotoPreview ? "Trocar foto" : "Enviar foto"}
                                        </button>

                                        {fotoPreview && (
                                            <button
                                                type="button"
                                                className="btn-perfil-remover-foto"
                                                onClick={handleRemoverFoto}
                                            >
                                                Remover foto
                                            </button>
                                        )}

                                        <input
                                            ref={fileInputRef}
                                            type="file"
                                            accept="image/png, image/jpeg"
                                            style={{ display: "none" }}
                                            onChange={handleFileChange}
                                        />
                                    </div>
                                )}
                            </div>

                            <div className="perfil-fields">
                                <div className="perfil-group-label first">Dados pessoais</div>
                                <div className="perfil-row">
                                    <div className="perfil-field">
                                        <input
                                            type="text"
                                            placeholder="Nome *"
                                            disabled={!editando}
                                            className={`perfil-input ${erros.nome ? "input-error" : ""}`}
                                            {...register("nome")}
                                        />
                                        {erros.nome && (
                                            <small className="perfil-field-error">{erros.nome}</small>
                                        )}
                                    </div>

                                    <div className="perfil-field">
                                        <input
                                            type="text"
                                            placeholder="Sobrenome *"
                                            disabled={!editando}
                                            className={`perfil-input ${erros.sobrenome ? "input-error" : ""}`}
                                            {...register("sobrenome")}
                                        />
                                        {erros.sobrenome && (
                                            <small className="perfil-field-error">
                                                {erros.sobrenome}
                                            </small>
                                        )}
                                    </div>
                                </div>

                                <div className="perfil-field">
                                    <input
                                        type="email"
                                        placeholder="Email *"
                                        disabled
                                        className="perfil-input"
                                        {...register("email")}
                                    />
                                </div>

                                <div className="perfil-group-label">Contato e atuação</div>
                                <div className="perfil-row">
                                    <div className="perfil-field">
                                        <input
                                            type="text"
                                            placeholder="Telefone *"
                                            disabled={!editando}
                                            className={`perfil-input ${erros.telefone ? "input-error" : ""}`}
                                            {...register("telefone")}
                                        />
                                        {erros.telefone && (
                                            <small className="perfil-field-error">
                                                {erros.telefone}
                                            </small>
                                        )}
                                    </div>

                                    <div className="perfil-field">
                                        <input
                                            type="text"
                                            placeholder="Especialização *"
                                            disabled={!editando}
                                            className={`perfil-input ${
                                                erros.especializacao ? "input-error" : ""
                                            }`}
                                            {...register("especializacao")}
                                        />
                                        {erros.especializacao && (
                                            <small className="perfil-field-error">
                                                {erros.especializacao}
                                            </small>
                                        )}
                                    </div>
                                </div>

                                <EnderecoCard
                                    register={register}
                                    setValue={setValue}
                                    watch={watch}
                                    erros={errosEndereco}
                                    disabled={!editando}
                                    cidadesExternas={cidades}
                                    onCidadesChange={setCidades}
                                    layout="perfil"
                                />

                                <div className="perfil-actions">
                                    {!editando ? (
                                        <button
                                            type="button"
                                            className="btn-perfil-primario"
                                            onClick={() => {
                                                setMensagem("");
                                                setEditando(true);
                                            }}
                                        >
                                            Editar
                                        </button>
                                    ) : (
                                        <>
                                            <button
                                                type="button"
                                                className="btn-perfil-secundario"
                                                disabled={salvando}
                                                onClick={handleCancelarEdicao}
                                            >
                                                Cancelar
                                            </button>
                                            <button
                                                type="submit"
                                                className="btn-perfil-primario"
                                                disabled={salvando}
                                            >
                                                {salvando ? "Salvando..." : "Salvar"}
                                            </button>
                                        </>
                                    )}
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default MeuPerfil;