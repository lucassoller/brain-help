import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import TelaInicial from "../../pages/tela-inicial/TelaInicial";

const mockNavigate = vi.fn();

vi.mock("react-router-dom", async () => {
    const actual = await vi.importActual("react-router-dom");
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

describe("TelaInicial", () => {
    beforeEach(() => {
        mockNavigate.mockClear();
    });

    it("renderiza titulo, botoes e estrutura visual principal", () => {
        const { container } = render(
            <MemoryRouter>
                <TelaInicial />
            </MemoryRouter>
        );

        expect(
            screen.getByRole("heading", { name: "Seja Bem-Vindo ao Brain Help!" })
        ).toBeInTheDocument();
        expect(screen.getByText("Entrar")).toBeInTheDocument();
        expect(screen.getByText("Cadastrar")).toBeInTheDocument();

        expect(container.querySelector(".container")).toBeInTheDocument();
        expect(container.querySelector(".imagem")).toBeInTheDocument();
        expect(container.querySelector(".logo")).toBeInTheDocument();
    });

    it("navega para /login ao clicar em Entrar", () => {
        render(
            <MemoryRouter>
                <TelaInicial />
            </MemoryRouter>
        );

        fireEvent.click(screen.getByText("Entrar"));
        expect(mockNavigate).toHaveBeenCalledTimes(1);
        expect(mockNavigate).toHaveBeenCalledWith("/login");
    });

    it("navega para /cadastro ao clicar em Cadastrar", () => {
        render(
            <MemoryRouter>
                <TelaInicial />
            </MemoryRouter>
        );

        fireEvent.click(screen.getByText("Cadastrar"));
        expect(mockNavigate).toHaveBeenCalledTimes(1);
        expect(mockNavigate).toHaveBeenCalledWith("/cadastro");
    });
});