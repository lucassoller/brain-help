import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import AlterarSenha from "../../pages/alterar-senha/AlterarSenha.jsx";
import api from "../../api/api.js";

vi.mock("../../api/api.js", () => ({
    default: {
        put: vi.fn(),
    },
}));

describe("AlterarSenha", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("bloqueia envio e exibe erro quando nova senha e confirmacao nao coincidem", async () => {
        const { container } = render(<AlterarSenha />);

        fireEvent.change(screen.getByPlaceholderText("Digite sua senha atual"), {
            target: { value: "Atual@123" },
        });
        fireEvent.change(screen.getByPlaceholderText("Digite a nova senha"), {
            target: { value: "Nova@123" },
        });
        fireEvent.change(screen.getByPlaceholderText("Confirme a nova senha"), {
            target: { value: "Diferente@123" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Alterar senha" }));

        expect(await screen.findByText("As senhas não coincidem")).toBeInTheDocument();
        expect(api.put).not.toHaveBeenCalled();

        fireEvent.click(container.querySelector(".senha-alert-close"));
        expect(container.querySelector(".senha-alert")).not.toBeInTheDocument();
    });

    it("alterna visibilidade dos tres campos de senha", () => {
        render(<AlterarSenha />);

        const atual = screen.getByPlaceholderText("Digite sua senha atual");
        const nova = screen.getByPlaceholderText("Digite a nova senha");
        const confirmar = screen.getByPlaceholderText("Confirme a nova senha");

        expect(atual).toHaveAttribute("type", "password");
        expect(nova).toHaveAttribute("type", "password");
        expect(confirmar).toHaveAttribute("type", "password");

        fireEvent.click(
            screen.getByRole("button", { name: "Mostrar ou ocultar senha atual" })
        );
        fireEvent.click(
            screen.getByRole("button", { name: "Mostrar ou ocultar nova senha" })
        );
        fireEvent.click(
            screen.getByRole("button", {
                name: "Mostrar ou ocultar confirmação de senha",
            })
        );

        expect(atual).toHaveAttribute("type", "text");
        expect(nova).toHaveAttribute("type", "text");
        expect(confirmar).toHaveAttribute("type", "text");
    });

    it("altera senha com sucesso, limpa campos e reseta visibilidade", async () => {
        api.put.mockResolvedValueOnce({});

        render(<AlterarSenha />);

        const atual = screen.getByPlaceholderText("Digite sua senha atual");
        const nova = screen.getByPlaceholderText("Digite a nova senha");
        const confirmar = screen.getByPlaceholderText("Confirme a nova senha");

        fireEvent.change(atual, { target: { value: "Atual@123" } });
        fireEvent.change(nova, { target: { value: "Nova@123" } });
        fireEvent.change(confirmar, { target: { value: "Nova@123" } });

        fireEvent.click(
            screen.getByRole("button", { name: "Mostrar ou ocultar senha atual" })
        );
        fireEvent.click(screen.getByRole("button", { name: "Alterar senha" }));

        await waitFor(() => {
            expect(api.put).toHaveBeenCalledWith("/medicos/editar/senha", {
                senhaAtual: "Atual@123",
                novaSenha: "Nova@123",
                confirmarSenha: "Nova@123",
            });
            expect(screen.getByText("Senha alterada com sucesso!")).toBeInTheDocument();
            expect(atual).toHaveValue("");
            expect(nova).toHaveValue("");
            expect(confirmar).toHaveValue("");
            expect(atual).toHaveAttribute("type", "password");
        });
    });

    it("exibe erros de campo retornados pelo backend e fallbacks de erro", async () => {
        api.put
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "Verifique os campos destacados.",
                        errors: {
                            senhaAtual: "Senha atual incorreta",
                        },
                    },
                },
            })
            .mockRejectedValueOnce({
                response: { data: { message: "Erro no servidor" } },
            })
            .mockRejectedValueOnce({});

        render(<AlterarSenha />);

        fireEvent.click(screen.getByRole("button", { name: "Alterar senha" }));
        expect(await screen.findByText("Senha atual incorreta")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Alterar senha" }));
        expect(await screen.findByText("Erro no servidor")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Alterar senha" }));
        expect(
            await screen.findByText("Erro ao alterar a senha.")
        ).toBeInTheDocument();
    });
});