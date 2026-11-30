import { useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import { useAuth } from "../../context/AuthContext.jsx";
import Dependentes from "../dependente/Dependentes.jsx";

import "./Home.css";

function Home() {
    const navigate = useNavigate();
    const location = useLocation();
    const { email } = useParams();
    const { logout } = useAuth();

    const [buscaInput, setBuscaInput] = useState("");
    const [termoPesquisa, setTermoPesquisa] = useState("");
    const [menuEsquerdoAberto, setMenuEsquerdoAberto] = useState(false);
    const [menuDireitoAberto, setMenuDireitoAberto] = useState(false);

    const segmentos = location.pathname.split("/").filter(Boolean);
    const rotaAtual = segmentos[segmentos.length - 1] || "meus-dependentes";

    function navegarPara(caminho) {
        setMenuEsquerdoAberto(false);
        setMenuDireitoAberto(false);
        setBuscaInput("");
        setTermoPesquisa("");
        navigate(caminho);
    }

    function executarBusca() {
        setTermoPesquisa(buscaInput.trim());
    }

    function limparBusca() {
        setBuscaInput("");
        setTermoPesquisa("");
    }

    function handleKeyDown(e) {
        if (e.key === "Enter") {
            e.preventDefault();
            executarBusca();
        }
    }

    function handleLogout() {
        setMenuDireitoAberto(false);
        logout();
        navigate("/");
    }

    function renderTitulo() {
        switch (rotaAtual) {
            case "meus-dependentes":
                return "Dependentes vinculados";
            case "vincular-dependentes":
                return "Vincular dependentes";
            case "meu-perfil":
                return "Meu perfil";
            case "alterar-senha":
                return "Alterar senha";
            default:
                return "Informações do dependente";
        }
    }

    function renderConteudo() {
        if (rotaAtual === "meus-dependentes" || rotaAtual === "vincular-dependentes") {
            return (
                <div className="home-content">
                    <div className="home-users">
                        <div className="home-search">
                            <input
                                type="text"
                                className="home-form"
                                placeholder="Buscar dependentes por nome..."
                                name="nome"
                                value={buscaInput}
                                onChange={(e) => setBuscaInput(e.target.value)}
                                onKeyDown={handleKeyDown}
                            />
                            {buscaInput && (
                                <button
                                    type="button"
                                    className="home-clear-search"
                                    onClick={limparBusca}
                                    title="Limpar busca"
                                >
                                    ✕
                                </button>
                            )}
                            <button
                                type="button"
                                className="home-search-btn"
                                onClick={executarBusca}
                                title="Pesquisar"
                                aria-label="Pesquisar"
                            >
                                <div className="home-search-icon" />
                            </button>
                        </div>

                        <div className="home-dependentes">
                            <Dependentes tipoDependente={rotaAtual} nome={termoPesquisa} />
                        </div>
                    </div>
                </div>
            );
        }

        if (rotaAtual === "meu-perfil") {
            return (
                <div className="home-subpage">

                </div>
            );
        }

        if (rotaAtual === "alterar-senha") {
            return (
                <div className="home-subpage">

                </div>
            );
        }

        return (
            <div className="home-subpage">

            </div>
        );
    }

    return (
        <div className="home-container">
            <header className="home-navbar">
                <button
                    type="button"
                    className="home-icon-btn"
                    onClick={() => setMenuEsquerdoAberto(true)}
                    aria-label="Abrir menu principal"
                >
                    <div className="home-menu" />
                </button>

                <div
                    className="home-center"
                    onClick={() => navegarPara("/home/meus-dependentes")}
                >
                    <div className="home-logo" />
                    <div className="home-titulo">
                        Brain Help <span className="home-titulo-sep">|</span>{" "}
                        <span className="home-titulo-sub">{renderTitulo()}</span>
                    </div>
                </div>

                <button
                    type="button"
                    className="home-icon-btn"
                    onClick={() => setMenuDireitoAberto(true)}
                    aria-label="Abrir menu do perfil"
                >
                    <div className="home-perfil" />
                </button>
            </header>

            {renderConteudo()}

            {(menuEsquerdoAberto || menuDireitoAberto) && (
                <div
                    className="sidenav-backdrop"
                    onClick={() => {
                        setMenuEsquerdoAberto(false);
                        setMenuDireitoAberto(false);
                    }}
                />
            )}

            <aside className={`sidenav ${menuEsquerdoAberto ? "open" : ""}`}>
                <div className="sidenav-header">
                    <span className="sidenav-title">Navegação</span>
                    <button
                        type="button"
                        className="closebtn"
                        onClick={() => setMenuEsquerdoAberto(false)}
                    >
                        ✕
                    </button>
                </div>

                <nav className="sidenav-links">
                    <div
                        className={`nav-item ${rotaAtual === "meus-dependentes" ? "active" : ""}`}
                        onClick={() => navegarPara("/home/meus-dependentes")}
                    >
                        Página inicial
                    </div>
                    <div
                        className={`nav-item ${rotaAtual === "vincular-dependentes" ? "active" : ""}`}
                        onClick={() => navegarPara("/home/vincular-dependentes")}
                    >
                        Vincular dependentes
                    </div>
                </nav>
            </aside>

            <aside className={`sidenav2 ${menuDireitoAberto ? "open" : ""}`}>
                <div className="sidenav-header">
                    <button
                        type="button"
                        className="closebtn"
                        onClick={() => setMenuDireitoAberto(false)}
                    >
                        ✕
                    </button>
                    <span className="sidenav-title">Minha Conta</span>
                </div>

                <nav className="sidenav-links">
                    <div
                        className={`nav-item ${rotaAtual === "meu-perfil" ? "active" : ""}`}
                        onClick={() => navegarPara("/home/meu-perfil")}
                    >
                        Meu Perfil
                    </div>

                    <div
                        className={`nav-item ${rotaAtual === "alterar-senha" ? "active" : ""}`}
                        onClick={() => navegarPara("/home/alterar-senha")}
                    >
                        Alterar Senha
                    </div>

                    <div className="nav-item nav-logout" onClick={handleLogout}>
                        Logout
                    </div>
                </nav>
            </aside>
        </div>
    );
}

export default Home;