import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import Home from "../../pages/home/Home";
import { useAuth } from "../../context/AuthContext.jsx";

const mockNavigate = vi.fn();
const mockLogout = vi.fn();

vi.mock("react-router-dom", async () => {
    const actual = await vi.importActual("react-router-dom");
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

vi.mock("../../context/AuthContext.jsx", () => ({
    useAuth: vi.fn(),
}));

vi.mock("../../pages/dependente/Dependentes.jsx", () => ({
    default: ({ tipoDependente, nome }) => (
        <div data-testid="dependentes-mock">
            {tipoDependente}|{nome}
        </div>
    ),
}));

vi.mock("../../pages/meu-perfil/MeuPerfil.jsx", () => ({
    default: () => <div data-testid="meu-perfil-mock">MeuPerfil</div>,
}));

vi.mock("../../pages/alterar-senha/AlterarSenha.jsx", () => ({
    default: () => <div data-testid="alterar-senha-mock">AlterarSenha</div>,
}));

vi.mock("../../pages/dependente/InformacoesDependente.jsx", () => ({
    default: () => (
        <div data-testid="informacoes-dependente-mock">InformacoesDependente</div>
    ),
}));

function renderHome(initialEntry = "/home/meus-dependentes") {
    return render(
        <MemoryRouter initialEntries={[initialEntry]}>
            <Routes>
                <Route path="*" element={<Home />} />
            </Routes>
        </MemoryRouter>
    );
}

describe("Home", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        useAuth.mockReturnValue({ logout: mockLogout });
    });

    it("renderiza Dependentes na rota meus-dependentes e executa busca por Enter e botao", () => {
        renderHome("/home/meus-dependentes");

        expect(screen.getByText("Dependentes vinculados")).toBeInTheDocument();
        expect(screen.getByTestId("dependentes-mock")).toHaveTextContent(
            "meus-dependentes|"
        );

        const input = screen.getByPlaceholderText("Buscar dependentes por nome...");
        fireEvent.change(input, { target: { value: "  Maria  " } });
        fireEvent.keyDown(input, { key: "Enter" });

        expect(screen.getByTestId("dependentes-mock")).toHaveTextContent(
            "meus-dependentes|Maria"
        );

        fireEvent.change(input, { target: { value: "João" } });
        fireEvent.click(screen.getByRole("button", { name: "Pesquisar" }));

        expect(screen.getByTestId("dependentes-mock")).toHaveTextContent(
            "meus-dependentes|João"
        );

        fireEvent.click(screen.getByTitle("Limpar busca"));
        expect(input).toHaveValue("");
        expect(screen.getByTestId("dependentes-mock")).toHaveTextContent(
            "meus-dependentes|"
        );
    });

    it("renderiza subtelas conforme a rota atual", () => {
        const { container, unmount } = renderHome("/home/vincular-dependentes");
        expect(container.querySelector(".home-titulo-sub")).toHaveTextContent(
            "Vincular dependentes"
        );
        expect(container.querySelector(".nav-item.active")).toHaveTextContent(
            "Vincular dependentes"
        );
        expect(screen.getByTestId("dependentes-mock")).toHaveTextContent(
            "vincular-dependentes|"
        );
        unmount();

        const r2 = renderHome("/home/meu-perfil");
        expect(screen.getByText("Meu perfil")).toBeInTheDocument();
        expect(r2.getByTestId("meu-perfil-mock")).toBeInTheDocument();
        r2.unmount();

        const r3 = renderHome("/home/alterar-senha");
        expect(screen.getByText("Alterar senha")).toBeInTheDocument();
        expect(r3.getByTestId("alterar-senha-mock")).toBeInTheDocument();
        r3.unmount();

        renderHome("/home/dependentes/10");
        expect(screen.getByText("Informações do dependente")).toBeInTheDocument();
        expect(screen.getByTestId("informacoes-dependente-mock")).toBeInTheDocument();
    });

    it("abre e fecha menus laterais via backdrop e navega resetando busca", () => {
        const { container } = renderHome("/home/meus-dependentes");

        const input = screen.getByPlaceholderText("Buscar dependentes por nome...");
        fireEvent.change(input, { target: { value: "Ana" } });
        fireEvent.click(screen.getByRole("button", { name: "Pesquisar" }));

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu principal" }));
        expect(container.querySelector(".sidenav.open")).toBeInTheDocument();
        expect(container.querySelector(".sidenav-backdrop")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".sidenav-backdrop"));
        expect(container.querySelector(".sidenav.open")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu principal" }));
        fireEvent.click(screen.getByText("Vincular dependentes"));

        expect(mockNavigate).toHaveBeenCalledWith("/home/vincular-dependentes");
        expect(input).toHaveValue("");
    });

    it("executa logout pelo menu direito e navega para /", () => {
        const { container } = renderHome("/home/meus-dependentes");

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu do perfil" }));
        expect(container.querySelector(".sidenav2.open")).toBeInTheDocument();

        fireEvent.click(screen.getByText("Logout"));

        expect(mockLogout).toHaveBeenCalledTimes(1);
        expect(mockNavigate).toHaveBeenCalledWith("/");
    });

    it("navega para /home/meus-dependentes pelo header central e pelo menu esquerdo", () => {
        const { container } = renderHome("/home/vincular-dependentes");

        fireEvent.click(container.querySelector(".home-center"));
        expect(mockNavigate).toHaveBeenCalledWith("/home/meus-dependentes");

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu principal" }));
        fireEvent.click(screen.getByText("Página inicial"));
        expect(mockNavigate).toHaveBeenLastCalledWith("/home/meus-dependentes");
    });

    it("fecha menus laterais pelos botoes de fechar (✕)", () => {
        const { container } = renderHome("/home/meus-dependentes");
        const closeButtons = container.querySelectorAll(".closebtn");

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu principal" }));
        expect(container.querySelector(".sidenav.open")).toBeInTheDocument();
        fireEvent.click(closeButtons[0]);
        expect(container.querySelector(".sidenav.open")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu do perfil" }));
        expect(container.querySelector(".sidenav2.open")).toBeInTheDocument();
        fireEvent.click(closeButtons[1]);
        expect(container.querySelector(".sidenav2.open")).not.toBeInTheDocument();
    });

    it("navega para Meu Perfil e Alterar Senha pelo menu direito", () => {
        renderHome("/home/meus-dependentes");

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu do perfil" }));
        fireEvent.click(screen.getByText("Meu Perfil"));
        expect(mockNavigate).toHaveBeenCalledWith("/home/meu-perfil");

        fireEvent.click(screen.getByRole("button", { name: "Abrir menu do perfil" }));
        fireEvent.click(screen.getByText("Alterar Senha"));
        expect(mockNavigate).toHaveBeenCalledWith("/home/alterar-senha");
    });
});