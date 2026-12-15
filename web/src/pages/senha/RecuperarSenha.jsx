import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link } from "react-router-dom";
import api from "../../api/api.js";
import "./RecuperarSenha.css";

function RecuperarSenha() {
    const [erros, setErros] = useState({});
    const [mensagem, setMensagem] = useState("");
    const [tipoMensagem, setTipoMensagem] = useState("erro"); // 'erro' | 'sucesso'
    const [enviando, setEnviando] = useState(false);

    const { register, handleSubmit, reset } = useForm({
        defaultValues: {
            email: "",
        },
    });

    async function onSubmit(dados) {
        setMensagem("");
        setErros({});

        const emailLimpo = dados.email?.trim();
        setEnviando(true);

        try {
            await api.post("/public/recuperar-senha/medico", {
                email: emailLimpo,
            });

            reset();
            setTipoMensagem("sucesso");
            setMensagem(
                "Uma mensagem foi enviada para o seu e-mail com as instruções para redefinir sua senha."
            );
        } catch (error) {
            const data = error.response?.data;
            setTipoMensagem("erro");

            if (data?.errors) {
                setErros(data.errors);
                setMensagem(data.message || "Verifique o e-mail informado.");
                return;
            }

            setMensagem(
                data?.message || "Não foi possível enviar o e-mail de recuperação."
            );
        } finally {
            setEnviando(false);
        }
    }

    return (
        <div className="esquecer-container">
            <div className="esquecer-wrapper">
                {mensagem && (
                    <div
                        className={`esquecer-alert ${
                            tipoMensagem === "sucesso" ? "alert-success" : "alert-error"
                        }`}
                    >
                        <span>{mensagem}</span>
                        <span
                            className="esquecer-alert-close"
                            onClick={() => setMensagem("")}
                        >
                            ✕
                        </span>
                    </div>
                )}

                <div className="esquecer-card">
                    <div className="esquecer-header">
                        <img
                            src="/logotipo.png"
                            alt="Logo Brain Help"
                            className="esquecer-logo"
                            onError={(e) => {
                                e.currentTarget.style.display = "none";
                            }}
                        />
                        <h1 className="esquecer-titulo">Esqueceu sua senha?</h1>
                        <p className="esquecer-subtitulo">
                            Digite seu e-mail e uma mensagem será enviada para você redefinir sua senha
                        </p>
                    </div>

                    <form className="esquecer-form" onSubmit={handleSubmit(onSubmit)} noValidate>
                        <div className="esquecer-field">
                            <label className="esquecer-label" htmlFor="email-recuperacao">
                                E-mail *
                            </label>
                            <input
                                id="email-recuperacao"
                                type="email"
                                maxLength={255}
                                placeholder="Digite seu e-mail cadastrado"
                                className={`esquecer-input ${erros.email ? "input-error" : ""}`}
                                {...register("email")}
                            />
                            {erros.email && (
                                <small className="esquecer-field-error">{erros.email}</small>
                            )}
                        </div>

                        <button
                            type="submit"
                            className="btn-esquecer-primario"
                            disabled={enviando}
                        >
                            {enviando ? "Enviando..." : "Enviar"}
                        </button>
                    </form>

                    <div className="esquecer-footer">
                        <Link to="/" className="esquecer-voltar-link">
                            ← Voltar à página de login
                        </Link>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default RecuperarSenha;