import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useForm } from "react-hook-form";
import { useAuth } from "../../context/AuthContext.jsx";
import api from "../../api/api.js";
import "./Cadastro.css";

function Cadastro() {
    const navigate = useNavigate();
    const { login: realizarLogin } = useAuth();
    const fileInputRef = useRef(null);

    const [fotoPreview, setFotoPreview] = useState("");
    const [fotoBase64, setFotoBase64] = useState(null);
    const [erros, setErros] = useState({});
    const [mensagem, setMensagem] = useState("");
    const [carregando, setCarregando] = useState(false);
    const [mostrarSenha, setMostrarSenha] = useState(false);
    const [mostrarConfirmarSenha, setMostrarConfirmarSenha] = useState(false);

    const [estados, setEstados] = useState([]);
    const [cidades, setCidades] = useState([]);
    const [buscandoCep, setBuscandoCep] = useState(false);

    const { register, handleSubmit, setValue, watch } = useForm({
        defaultValues: {
            nome: "",
            sobrenome: "",
            email: "",
            senha: "",
            confirmarSenha: "",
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

    useEffect(() => {
        async function carregarEstados() {
            try {
                const res = await fetch(
                    "https://servicodados.ibge.gov.br/api/v1/localidades/estados?orderBy=nome"
                );
                const data = await res.json();
                setEstados(data);
            } catch {

            }
        }
        carregarEstados();
    }, []);

    useEffect(() => {
        if (!estadoSelecionado) {
            setCidades([]);
            return;
        }

        async function carregarCidades() {
            try {
                const res = await fetch(
                    `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${estadoSelecionado}/municipios?orderBy=nome`
                );
                const data = await res.json();
                setCidades(data);
            } catch {
                setCidades([]);
            }
        }
        carregarCidades();
    }, [estadoSelecionado]);

    function handleFileChange(e) {
        const file = e.target.files?.[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = () => {
            const result = reader.result;
            setFotoPreview(result);
            setFotoBase64(result);
        };
        reader.readAsDataURL(file);
    }

    function handleRemoverFoto() {
        setFotoPreview("");
        setFotoBase64(null);
        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }
    }

    function setErroCampo(campo, msg) {
        setErros((prev) => ({ ...prev, [campo]: msg }));
    }

    async function handleCepChange(e) {
        const apenasNumeros = e.target.value.replace(/\D/g, "").slice(0, 8);
        const cepFormatado =
            apenasNumeros.length > 5
                ? `${apenasNumeros.slice(0, 5)}-${apenasNumeros.slice(5)}`
                : apenasNumeros;

        setValue("enderecoConsultorio.cep", cepFormatado);

        if (apenasNumeros.length !== 8) return;

        setBuscandoCep(true);
        try {
            const res = await fetch(`https://viacep.com.br/ws/${apenasNumeros}/json/`);
            const data = await res.json();

            if (data.erro) {
                setErroCampo("enderecoConsultorio.cep", "CEP não encontrado");
                return;
            }

            setErros((prev) => {
                const copia = { ...prev };
                delete copia["enderecoConsultorio.cep"];
                return copia;
            });

            setValue("enderecoConsultorio.logradouro", data.logradouro || "");
            setValue("enderecoConsultorio.bairro", data.bairro || "");
            setValue("enderecoConsultorio.estado", data.uf || "");

            if (data.uf) {
                const resCidades = await fetch(
                    `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${data.uf}/municipios?orderBy=nome`
                );
                const listaCidades = await resCidades.json();
                setCidades(listaCidades);
                setValue("enderecoConsultorio.cidade", data.localidade || "");
            }
        } catch {
            setErroCampo("enderecoConsultorio.cep", "Erro ao consultar CEP");
        } finally {
            setBuscandoCep(false);
        }
    }

    async function cadastrar(dados) {
        setMensagem("");
        setErros({});

        if (dados.senha !== dados.confirmarSenha) {
            setErroCampo("confirmarSenha", "As senhas não coincidem");
            setMensagem("As senhas não coincidem.");
            return;
        }

        setCarregando(true);

        const payload = {
            ...dados,
            enderecoConsultorio: {
                ...dados.enderecoConsultorio,
                numero: dados.enderecoConsultorio.numero
                    ? Number(dados.enderecoConsultorio.numero)
                    : null,
            },
            foto: fotoBase64,
        };

        try {
            await api.post("/public/cadastrar/medico", payload);

            const loginResponse = await api.post("/public/login/medico", {
                email: dados.email,
                senha: dados.senha,
            });

            realizarLogin(loginResponse.data, loginResponse.data.token);
            navigate("/home/meus-dependentes");
        } catch (error) {
            const data = error.response?.data;

            if (data?.errors) {
                setErros(data.errors);
                setMensagem(data.message || "Verifique os campos destacados.");
                return;
            }

            setMensagem(data?.message || "Erro ao realizar cadastro.");
        } finally {
            setCarregando(false);
        }
    }

    return (
        <div className="info-container">
            <div className="info-navbar">
                <div className="info-logo" onClick={() => navigate("/")}></div>
                <div className="info-center">
                    <div className="info-titulo">Informações pessoais</div>
                </div>
                <div></div>
            </div>

            <div className="info-content">
                {mensagem && (
                    <div className="alert-card">
                        <span>{mensagem}</span>
                        <span className="close-alert" onClick={() => setMensagem("")}>
                            ✕
                        </span>
                    </div>
                )}

                <form className="info-form" onSubmit={handleSubmit(cadastrar)}>
                    <div className="info-left">
                        <div className={`info-foto ${fotoPreview ? "com-foto" : ""}`}>
                            {fotoPreview && (
                                <img
                                    src={fotoPreview}
                                    id="info-imagem"
                                    alt="Foto de perfil"
                                />
                            )}
                        </div>

                        <div className="info-upload">
                            <button
                                type="button"
                                className="btn-upload"
                                onClick={() => fileInputRef.current?.click()}
                            >
                                {fotoPreview ? "Trocar foto" : "Enviar foto"}
                            </button>

                            {fotoPreview && (
                                <button
                                    type="button"
                                    className="btn-remover-foto"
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
                    </div>

                    <div className="info-form-fields">
                        <div className="info-label first-label">Dados pessoais</div>
                        <div className="info-combo">
                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Nome *"
                                    className={`info-input ${erros.nome ? "input-error" : ""}`}
                                    {...register("nome")}
                                />
                                {erros.nome && <small className="field-error">{erros.nome}</small>}
                            </div>

                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Sobrenome *"
                                    className={`info-input ${erros.sobrenome ? "input-error" : ""}`}
                                    {...register("sobrenome")}
                                />
                                {erros.sobrenome && (
                                    <small className="field-error">{erros.sobrenome}</small>
                                )}
                            </div>
                        </div>

                        <div className="field-wrapper">
                            <input
                                type="email"
                                placeholder="Email *"
                                className={`info-complete info-input ${erros.email ? "input-error" : ""}`}
                                {...register("email")}
                            />
                            {erros.email && <small className="field-error">{erros.email}</small>}
                        </div>

                        <div className="info-combo">
                            <div className="field-wrapper">
                                <div className={`info-form-senha ${erros.senha ? "input-error" : ""}`}>
                                    <input
                                        type={mostrarSenha ? "text" : "password"}
                                        maxLength={72}
                                        className="info-senha info-input"
                                        placeholder="Senha *"
                                        {...register("senha")}
                                    />
                                    <span
                                        className="info-eye"
                                        onClick={() => setMostrarSenha(!mostrarSenha)}
                                    >
                                        <img
                                            src={mostrarSenha ? "/eye2.svg" : "/eye.svg"}
                                            alt="mostrar senha"
                                            width={20}
                                        />
                                    </span>
                                </div>
                                {erros.senha && <small className="field-error">{erros.senha}</small>}
                            </div>

                            <div className="field-wrapper">
                                <div className={`info-form-senha ${erros.confirmarSenha ? "input-error" : ""}`}>
                                    <input
                                        type={mostrarConfirmarSenha ? "text" : "password"}
                                        maxLength={72}
                                        className="info-senha info-input"
                                        placeholder="Confirmar senha *"
                                        {...register("confirmarSenha")}
                                    />
                                    <span
                                        className="info-eye"
                                        onClick={() =>
                                            setMostrarConfirmarSenha(!mostrarConfirmarSenha)
                                        }
                                    >
                                        <img
                                            src={mostrarConfirmarSenha ? "/eye2.svg" : "/eye.svg"}
                                            alt="mostrar confirmar senha"
                                            width={20}
                                        />
                                    </span>
                                </div>
                                {erros.confirmarSenha && (
                                    <small className="field-error">{erros.confirmarSenha}</small>
                                )}
                            </div>
                        </div>

                        <div className="info-label">Contato e atuação</div>
                        <div className="info-combo">
                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Telefone *"
                                    className={`info-input ${erros.telefone ? "input-error" : ""}`}
                                    {...register("telefone")}
                                />
                                {erros.telefone && (
                                    <small className="field-error">{erros.telefone}</small>
                                )}
                            </div>

                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Especialização *"
                                    className={`info-input ${erros.especializacao ? "input-error" : ""}`}
                                    {...register("especializacao")}
                                />
                                {erros.especializacao && (
                                    <small className="field-error">{erros.especializacao}</small>
                                )}
                            </div>
                        </div>

                        <div className="info-label">Local de trabalho</div>
                        <div className="info-combo">
                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    inputMode="numeric"
                                    maxLength={9}
                                    placeholder={buscandoCep ? "Buscando CEP..." : "CEP"}
                                    className={`info-input ${
                                        erros["enderecoConsultorio.cep"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.cep", {
                                        onChange: handleCepChange,
                                    })}
                                />
                                {erros["enderecoConsultorio.cep"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.cep"]}
                                    </small>
                                )}
                            </div>

                            <div className="field-wrapper">
                                <select
                                    className={`info-input info-select ${
                                        erros["enderecoConsultorio.estado"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.estado", {
                                        onChange: () => {
                                            setValue("enderecoConsultorio.cidade", "");
                                        },
                                    })}
                                >
                                    <option value="">Estado *</option>
                                    {estados.map((uf) => (
                                        <option key={uf.id} value={uf.sigla}>
                                            {uf.nome} ({uf.sigla})
                                        </option>
                                    ))}
                                </select>
                                {erros["enderecoConsultorio.estado"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.estado"]}
                                    </small>
                                )}
                            </div>
                        </div>

                        <div className="info-combo">
                            <div className="field-wrapper">
                                <select
                                    disabled={!estadoSelecionado}
                                    className={`info-input info-select ${
                                        erros["enderecoConsultorio.cidade"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.cidade")}
                                >
                                    <option value="">
                                        {estadoSelecionado ? "Cidade *" : "Selecione o estado primeiro"}
                                    </option>
                                    {cidades.map((cidade) => (
                                        <option key={cidade.id} value={cidade.nome}>
                                            {cidade.nome}
                                        </option>
                                    ))}
                                </select>
                                {erros["enderecoConsultorio.cidade"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.cidade"]}
                                    </small>
                                )}
                            </div>

                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Bairro *"
                                    className={`info-input ${
                                        erros["enderecoConsultorio.bairro"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.bairro")}
                                />
                                {erros["enderecoConsultorio.bairro"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.bairro"]}
                                    </small>
                                )}
                            </div>
                        </div>

                        <div className="info-combo">
                            <div className="field-wrapper logradouro-wrap">
                                <input
                                    type="text"
                                    placeholder="Logradouro *"
                                    className={`info-logradouro info-input ${
                                        erros["enderecoConsultorio.logradouro"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.logradouro")}
                                />
                                {erros["enderecoConsultorio.logradouro"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.logradouro"]}
                                    </small>
                                )}
                            </div>

                            <div className="field-wrapper numero-wrap">
                                <input
                                    type="number"
                                    min={1}
                                    placeholder="Número *"
                                    className={`info-numero info-input ${
                                        erros["enderecoConsultorio.numero"] ? "input-error" : ""
                                    }`}
                                    onKeyDown={(e) => {
                                        if (["-", "+", "e", "E", ".", ","].includes(e.key)) {
                                            e.preventDefault();
                                        }
                                    }}
                                    {...register("enderecoConsultorio.numero", {
                                        onChange: (e) => {
                                            e.target.value = e.target.value
                                                .replace(/\D/g, "")
                                                .slice(0, 6);
                                        },
                                    })}
                                />
                                {erros["enderecoConsultorio.numero"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.numero"]}
                                    </small>
                                )}
                            </div>
                        </div>

                        <div className="info-combo">
                            <div className="field-wrapper">
                                <input
                                    type="text"
                                    placeholder="Complemento"
                                    className={`info-input ${
                                        erros["enderecoConsultorio.complemento"] ? "input-error" : ""
                                    }`}
                                    {...register("enderecoConsultorio.complemento")}
                                />
                                {erros["enderecoConsultorio.complemento"] && (
                                    <small className="field-error">
                                        {erros["enderecoConsultorio.complemento"]}
                                    </small>
                                )}
                            </div>
                        </div>

                        <div className="info-form-footer">
                            <div className="info-footer">
                                <div>Já possui uma conta?</div>
                                <div className="info-login" onClick={() => navigate("/login")}>
                                    Faça o login
                                </div>
                            </div>

                            <button
                                type="submit"
                                className="info-button"
                                disabled={carregando}
                            >
                                {carregando ? "Salvando..." : "Salvar"}
                            </button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default Cadastro;