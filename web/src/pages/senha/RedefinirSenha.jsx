import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import api from "../../api/api.js";
import "./RedefinirSenha.css";

function RedefinirSenha() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const token = searchParams.get("token");

    const [erros, setErros] = useState({});
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [enviando, setEnviando] = useState(false);
    const [redefinida, setRedefinida] = useState(false);

    const [mostrarNovaSenha, setMostrarNovaSenha] = useState(false);
    const [mostrarConfirmarSenha, setMostrarConfirmarSenha] = useState(false);

    const { register, handleSubmit, reset } = useForm({
        defaultValues: {
            novaSenha: "",
            confirmarSenha: "",
        },
    });

    async function onSubmit(dados) {
        setMensagem("");
        setErros({});

        if (!token) {
            setTipoMensagem("erro");
            setMensagem("Link inválido ou expirado. Solicite uma nova redefinição de senha.");
            return;
        }

        const novosErros = {};
        if (!dados.novaSenha?.trim()) {
            novosErros.novaSenha = "A nova senha é obrigatória";
        } else if (dados.novaSenha.length < 6) {
            novosErros.novaSenha = "A senha deve ter no mínimo 6 caracteres";
        }

        if (!dados.confirmarSenha?.trim()) {
            novosErros.confirmarSenha = "A confirmação de senha é obrigatória";
        } else if (dados.novaSenha !== dados.confirmarSenha) {
            novosErros.confirmarSenha = "As senhas não coincidem";
        }

        if (Object.keys(novosErros).length > 0) {
            setErros(novosErros);
            setTipoMensagem("erro");
            setMensagem("Verifique os campos destacados abaixo.");
            return;
        }

        setEnviando(true);

        try {
            await api.post("/public/redefinir-senha", {
                token,
                novaSenha: dados.novaSenha,
                confirmarSenha: dados.confirmarSenha,
            });

            reset();
            setRedefinida(true);
            setTipoMensagem("sucesso");
            setMensagem("Senha redefinida com sucesso! Redirecionando para o login...");

            setTimeout(() => {
                navigate("/");
            }, 2500);
        } catch (error) {
            const data = error.response?.data;
            setTipoMensagem("erro");

            if (data?.errors) {
                setErros(data.errors);
                setMensagem(data.message || "Não foi possível redefinir a senha.");
                return;
            }

            setMensagem(
                data?.message || "Link inválido ou expirado. Solicite uma nova redefinição."
            );
        } finally {
            setEnviando(false);
        }
    }

    return (
        <div className="redefinir-container">
            <div className="redefinir-wrapper">
                {mensagem && (
                    <div
                        className={`redefinir-alert ${
                            tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                        }`}
                    >
                        <span>{mensagem}</span>
                        <span
                            className="redefinir-alert-close"
                            onClick={() => setMensagem("")}
                        >
                            ✕
                        </span>
                    </div>
                )}

                <div className="redefinir-card">
                    <div className="redefinir-header">
                        <img
                            src="/logotipo.png"
                            alt="Logo Brain Help"
                            className="redefinir-logo"
                            onError={(e) => {
                                e.currentTarget.style.display = "none";
                            }}
                        />
                        <h1 className="redefinir-titulo">Redefinir senha</h1>
                        <p className="redefinir-subtitulo">
                            Crie uma nova senha segura para acessar sua conta no Brain Help
                        </p>
                    </div>

                    {!token ? (
                        <div className="redefinir-invalido">
                            <p className="redefinir-invalido-texto">
                                Este link de redefinição está incompleto ou expirado.
                            </p>
                            <Link to="/esquecer-senha" className="btn-redefinir-primario btn-link">
                                Solicitar novo link
                            </Link>
                        </div>
                    ) : (
                        <form className="redefinir-form" onSubmit={handleSubmit(onSubmit)} noValidate>
                            <div className="redefinir-field">
                                <label className="redefinir-label" htmlFor="nova-senha">
                                    Nova senha *
                                </label>
                                <div
                                    className={`redefinir-input-box ${
                                        erros.novaSenha ? "input-error" : ""
                                    }`}
                                >
                                    <input
                                        id="nova-senha"
                                        type={mostrarNovaSenha ? "text" : "password"}
                                        maxLength={255}
                                        placeholder="Digite sua nova senha"
                                        className="redefinir-input"
                                        disabled={redefinida}
                                        {...register("novaSenha")}
                                    />
                                    <button
                                        type="button"
                                        className="redefinir-eye-btn"
                                        onClick={() => setMostrarNovaSenha((prev) => !prev)}
                                        tabIndex={-1}
                                        aria-label="Mostrar ou ocultar nova senha"
                                    >
                                        <img
                                            src={mostrarNovaSenha ? "/eye2.svg" : "/eye.svg"}
                                            alt=""
                                            width={20}
                                            height={20}
                                        />
                                    </button>
                                </div>
                                {erros.novaSenha && (
                                    <small className="redefinir-field-error">
                                        {erros.novaSenha}
                                    </small>
                                )}
                            </div>

                            <div className="redefinir-field">
                                <label className="redefinir-label" htmlFor="confirmar-nova-senha">
                                    Confirmar nova senha *
                                </label>
                                <div
                                    className={`redefinir-input-box ${
                                        erros.confirmarSenha ? "input-error" : ""
                                    }`}
                                >
                                    <input
                                        id="confirmar-nova-senha"
                                        type={mostrarConfirmarSenha ? "text" : "password"}
                                        maxLength={255}
                                        placeholder="Confirme sua nova senha"
                                        className="redefinir-input"
                                        disabled={redefinida}
                                        {...register("confirmarSenha")}
                                    />
                                    <button
                                        type="button"
                                        className="redefinir-eye-btn"
                                        onClick={() => setMostrarConfirmarSenha((prev) => !prev)}
                                        tabIndex={-1}
                                        aria-label="Mostrar ou ocultar confirmação de senha"
                                    >
                                        <img
                                            src={
                                                mostrarConfirmarSenha
                                                    ? "/eye2.svg" : "/eye.svg"
                                            }
                                            alt=""
                                            width={20}
                                            height={20}
                                        />
                                    </button>
                                </div>
                                {erros.confirmarSenha && (
                                    <small className="redefinir-field-error">
                                        {erros.confirmarSenha}
                                    </small>
                                )}
                            </div>

                            <button
                                type="submit"
                                className="btn-redefinir-primario"
                                disabled={enviando || redefinida}
                            >
                                {enviando ? "Salvando..." : "Salvar nova senha"}
                            </button>
                        </form>
                    )}

                    <div className="redefinir-footer">
                        <Link to="/" className="redefinir-voltar-link">
                            ← Voltar à página de login
                        </Link>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default RedefinirSenha;