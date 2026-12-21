import { beforeEach, describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import App from "../App.jsx";

vi.mock("../pages/tela-inicial/TelaInicial.jsx", () => ({
    default: () => <div>TelaInicialMock</div>,
}));

vi.mock("../pages/login/Login.jsx", () => ({
    default: () => <div>LoginMock</div>,
}));

vi.mock("../pages/cadastro/Cadastro.jsx", () => ({
    default: () => <div>CadastroMock</div>,
}));

vi.mock("../pages/home/Home.jsx", () => ({
    default: () => <div>HomeMock</div>,
}));

vi.mock("../pages/senha/RecuperarSenha.jsx", () => ({
    default: () => <div>RecuperarSenhaMock</div>,
}));

vi.mock("../pages/senha/RedefinirSenha.jsx", () => ({
    default: () => <div>RedefinirSenhaMock</div>,
}));

describe("App", () => {
    beforeEach(() => {
        window.history.pushState({}, "", "/");
    });

    const rotas = [
        ["/", "TelaInicialMock"],
        ["/login", "LoginMock"],
        ["/cadastro", "CadastroMock"],
        ["/home/meus-dependentes", "HomeMock"],
        ["/home/vincular-dependentes", "HomeMock"],
        ["/home/meu-perfil", "HomeMock"],
        ["/home/alterar-senha", "HomeMock"],
        ["/home/dependente/42", "HomeMock"],
        ["/recuperar-senha", "RecuperarSenhaMock"],
        ["/redefinir-senha", "RedefinirSenhaMock"],
    ];

    it.each(rotas)("renderiza %s para a rota %s", (rota, esperado) => {
        window.history.pushState({}, "", rota);

        render(<App />);

        expect(screen.getByText(esperado)).toBeInTheDocument();
    });
});