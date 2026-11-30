import { useState } from "react";
import { useForm } from "react-hook-form";
import api from "../../api/api.js";
import "./AlterarSenha.css";

function AlterarSenha() {
    const [erros, setErros] = useState({});
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [salvando, setSalvando] = useState(false);

    const [mostrarSenhaAtual, setMostrarSenhaAtual] = useState(false);
    const [mostrarNovaSenha, setMostrarNovaSenha] = useState(false);
    const [mostrarConfirmarSenha, setMostrarConfirmarSenha] = useState(false);

    const { register, handleSubmit, reset } = useForm({
        defaultValues: {
            senhaAtual: "",
            novaSenha: "",
            confirmarSenha: "",
        },
    });

    function setErroCampo(campo, msg) {
        setErros((prev) => ({ ...prev, [campo]: msg }));
    }

    async function onSubmit(dados) {
        setMensagem("");
        setErros({});

        if (dados.novaSenha && dados.confirmarSenha && dados.novaSenha !== dados.confirmarSenha) {
            setTipoMensagem("erro");
            setErroCampo("confirmarSenha", "As senhas não coincidem");
            setMensagem("As senhas não coincidem.");
            return;
        }

        setSalvando(true);

        try {
            await api.put("/medicos/editar/senha", {
                senhaAtual: dados.senhaAtual,
                novaSenha: dados.novaSenha,
                confirmarSenha: dados.confirmarSenha,
            });

            reset();
            setMostrarSenhaAtual(false);
            setMostrarNovaSenha(false);
            setMostrarConfirmarSenha(false);
            setTipoMensagem("sucesso");
            setMensagem("Senha alterada com sucesso!");
        } catch (error) {
            const data = error.response?.data;
            setTipoMensagem("erro");

            if (data?.errors) {
                setErros(data.errors);
                setMensagem(data.message || "Verifique os campos destacados.");
                return;
            }

            setMensagem(data?.message || "Erro ao alterar a senha.");
        } finally {
            setSalvando(false);
        }
    }

    return (
        <div className="senha-container">
            <div className="senha-content">
                <div className="senha-wrapper">
                    {mensagem && (
                        <div
                            className={`senha-alert ${
                                tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                            }`}
                        >
                            <span>{mensagem}</span>
                            <span
                                className="senha-alert-close"
                                onClick={() => setMensagem("")}
                            >
                                ✕
                            </span>
                        </div>
                    )}

                    <div className="senha-card">
                        <div className="senha-topbar">
                            <h2 className="senha-section-title">Redefina a sua senha</h2>
                            <p className="senha-section-subtitle">
                                Informe sua senha atual e defina uma nova senha para sua conta
                            </p>
                        </div>

                        <form className="senha-form" onSubmit={handleSubmit(onSubmit)}>
                            <div className="senha-field">
                                <label className="senha-label">Senha atual *</label>
                                <div className={`senha-input-box ${erros.senhaAtual ? "input-error" : ""}`}>
                                    <input
                                        type={mostrarSenhaAtual ? "text" : "password"}
                                        maxLength={255}
                                        placeholder="Digite sua senha atual"
                                        className="senha-input"
                                        {...register("senhaAtual")}
                                    />
                                    <button
                                        type="button"
                                        className="senha-eye-btn"
                                        onClick={() => setMostrarSenhaAtual((prev) => !prev)}
                                        tabIndex={-1}
                                        aria-label="Mostrar ou ocultar senha atual"
                                    >
                                        <img
                                            src={mostrarSenhaAtual ? "/eye2.svg" : "/eye.svg"}
                                            alt=""
                                            width={20}
                                        />
                                    </button>
                                </div>
                                {erros.senhaAtual && (
                                    <small className="senha-field-error">{erros.senhaAtual}</small>
                                )}
                            </div>

                            <div className="senha-field">
                                <label className="senha-label">Nova senha *</label>
                                <div className={`senha-input-box ${erros.novaSenha ? "input-error" : ""}`}>
                                    <input
                                        type={mostrarNovaSenha ? "text" : "password"}
                                        maxLength={255}
                                        placeholder="Digite a nova senha"
                                        className="senha-input"
                                        {...register("novaSenha")}
                                    />
                                    <button
                                        type="button"
                                        className="senha-eye-btn"
                                        onClick={() => setMostrarNovaSenha((prev) => !prev)}
                                        tabIndex={-1}
                                        aria-label="Mostrar ou ocultar nova senha"
                                    >
                                        <img
                                            src={mostrarNovaSenha ? "/eye2.svg" : "/eye.svg"}
                                            alt=""
                                            width={20}
                                        />
                                    </button>
                                </div>
                                {erros.novaSenha && (
                                    <small className="senha-field-error">{erros.novaSenha}</small>
                                )}
                            </div>

                            <div className="senha-field">
                                <label className="senha-label">Confirmar nova senha *</label>
                                <div
                                    className={`senha-input-box ${
                                        erros.confirmarSenha ? "input-error" : ""
                                    }`}
                                >
                                    <input
                                        type={mostrarConfirmarSenha ? "text" : "password"}
                                        maxLength={255}
                                        placeholder="Confirme a nova senha"
                                        className="senha-input"
                                        {...register("confirmarSenha")}
                                    />
                                    <button
                                        type="button"
                                        className="senha-eye-btn"
                                        onClick={() => setMostrarConfirmarSenha((prev) => !prev)}
                                        tabIndex={-1}
                                        aria-label="Mostrar ou ocultar confirmação de senha"
                                    >
                                        <img
                                            src={mostrarConfirmarSenha ? "/eye2.svg" : "/eye.svg"}
                                            alt=""
                                            width={20}
                                        />
                                    </button>
                                </div>
                                {erros.confirmarSenha && (
                                    <small className="senha-field-error">
                                        {erros.confirmarSenha}
                                    </small>
                                )}
                            </div>

                            <div className="senha-actions">
                                <button
                                    type="submit"
                                    className="btn-senha-primario"
                                    disabled={salvando}
                                >
                                    {salvando ? "Alterando..." : "Alterar senha"}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default AlterarSenha;