import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import RedefinirSenha from "../../pages/senha/RedefinirSenha.jsx";
import api from "../../api/api.js";

const mockNavigate = vi.fn();

vi.mock("react-router-dom", async () => {
    const actual = await vi.importActual("react-router-dom");
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

vi.mock("../../api/api.js", () => ({
    default: {
        post: vi.fn(),
    },
}));

function renderRedefinirSenha(route = "/redefinir-senha?token=token-valido") {
    return render(
        <MemoryRouter initialEntries={[route]}>
            <RedefinirSenha />
        </MemoryRouter>
    );
}

describe("RedefinirSenha", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    afterEach(() => {
        vi.useRealTimers();
    });

    it("exibe estado de link invalido e oculta formulario quando token esta ausente", () => {
        const { container } = renderRedefinirSenha("/redefinir-senha");

        expect(
            screen.getByText("Este link de redefinição está incompleto ou expirado.")
        ).toBeInTheDocument();
        expect(
            screen.getByRole("link", { name: "Solicitar novo link" })
        ).toHaveAttribute("href", "/esquecer-senha");
        expect(container.querySelector("form")).not.toBeInTheDocument();
        expect(
            screen.queryByRole("button", { name: "Salvar nova senha" })
        ).not.toBeInTheDocument();
        expect(api.post).not.toHaveBeenCalled();
    });

    it("valida campos vazios, tamanho minimo e divergencia de senhas", async () => {
        renderRedefinirSenha();

        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(
            await screen.findByText("A nova senha é obrigatória")
        ).toBeInTheDocument();
        expect(
            screen.getByText("A confirmação de senha é obrigatória")
        ).toBeInTheDocument();
        expect(
            screen.getByText("Verifique os campos destacados abaixo.")
        ).toBeInTheDocument();

        fireEvent.change(screen.getByLabelText("Nova senha *"), {
            target: { value: "123" },
        });
        fireEvent.change(screen.getByLabelText("Confirmar nova senha *"), {
            target: { value: "123" },
        });
        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(
            await screen.findByText("A senha deve ter no mínimo 6 caracteres")
        ).toBeInTheDocument();

        fireEvent.change(screen.getByLabelText("Nova senha *"), {
            target: { value: "Nova@123" },
        });
        fireEvent.change(screen.getByLabelText("Confirmar nova senha *"), {
            target: { value: "Outra@123" },
        });
        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(await screen.findByText("As senhas não coincidem")).toBeInTheDocument();
        expect(api.post).not.toHaveBeenCalled();
    });

    it("alterna visibilidade das senhas e oculta logo em erro", () => {
        renderRedefinirSenha();

        const nova = screen.getByLabelText("Nova senha *");
        const confirmar = screen.getByLabelText("Confirmar nova senha *");

        expect(nova).toHaveAttribute("type", "password");
        expect(confirmar).toHaveAttribute("type", "password");

        fireEvent.click(
            screen.getByRole("button", { name: "Mostrar ou ocultar nova senha" })
        );
        fireEvent.click(
            screen.getByRole("button", {
                name: "Mostrar ou ocultar confirmação de senha",
            })
        );

        expect(nova).toHaveAttribute("type", "text");
        expect(confirmar).toHaveAttribute("type", "text");

        const logo = screen.getByAltText("Logo Brain Help");
        fireEvent.error(logo);
        expect(logo).toHaveStyle({ display: "none" });
    });

    it("redefine senha com sucesso, limpa campos e redireciona para / apos timeout", async () => {
        vi.useFakeTimers({ shouldAdvanceTime: true });
        api.post.mockResolvedValueOnce({});

        renderRedefinirSenha();

        const nova = screen.getByLabelText("Nova senha *");
        const confirmar = screen.getByLabelText("Confirmar nova senha *");

        fireEvent.change(nova, { target: { value: "Nova@123" } });
        fireEvent.change(confirmar, { target: { value: "Nova@123" } });
        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));

        await waitFor(() => {
            expect(api.post).toHaveBeenCalledWith("/public/redefinir-senha", {
                token: "token-valido",
                novaSenha: "Nova@123",
                confirmarSenha: "Nova@123",
            });
            expect(
                screen.getByText(
                    "Senha redefinida com sucesso! Redirecionando para o login..."
                )
            ).toBeInTheDocument();
            expect(nova).toHaveValue("");
            expect(confirmar).toHaveValue("");
            expect(nova).toBeDisabled();
            expect(confirmar).toBeDisabled();
        });

        vi.advanceTimersByTime(2500);
        expect(mockNavigate).toHaveBeenCalledWith("/");
    });

    it("exibe erros de campo, fecha alerta e trata fallbacks quando API falha", async () => {
        api.post
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "Token inválido",
                        errors: { novaSenha: "Senha fraca" },
                    },
                },
            })
            .mockRejectedValueOnce({
                response: { data: { message: "Token expirado" } },
            })
            .mockRejectedValueOnce({});

        const { container } = renderRedefinirSenha();

        fireEvent.change(screen.getByLabelText("Nova senha *"), {
            target: { value: "Nova@123" },
        });
        fireEvent.change(screen.getByLabelText("Confirmar nova senha *"), {
            target: { value: "Nova@123" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(await screen.findByText("Senha fraca")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".redefinir-alert-close"));
        expect(container.querySelector(".redefinir-alert")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(await screen.findByText("Token expirado")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
        expect(
            await screen.findByText(
                "Link inválido ou expirado. Solicite uma nova redefinição."
            )
        ).toBeInTheDocument();
    });
});