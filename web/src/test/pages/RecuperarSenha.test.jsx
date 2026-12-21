import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import RecuperarSenha from "../../pages/senha/RecuperarSenha.jsx";
import api from "../../api/api.js";

vi.mock("../../api/api.js", () => ({
    default: {
        post: vi.fn(),
    },
}));

function renderRecuperarSenha() {
    return render(
        <MemoryRouter>
            <RecuperarSenha />
        </MemoryRouter>
    );
}

describe("RecuperarSenha", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("envia email trimado, exibe mensagem de sucesso e limpa o formulario", async () => {
        api.post.mockResolvedValueOnce({});

        renderRecuperarSenha();

        const input = screen.getByLabelText("E-mail *");
        fireEvent.change(input, { target: { value: "  medico@brainhelp.com  " } });
        fireEvent.click(screen.getByRole("button", { name: "Enviar" }));

        await waitFor(() => {
            expect(api.post).toHaveBeenCalledWith("/public/recuperar-senha/medico", {
                email: "medico@brainhelp.com",
            });
            expect(
                screen.getByText(
                    "Uma mensagem foi enviada para o seu e-mail com as instruções para redefinir sua senha."
                )
            ).toBeInTheDocument();
            expect(input).toHaveValue("");
        });
    });

    it("exibe erro de campo, mensagem da API, fallback e permite fechar alerta", async () => {
        api.post
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "E-mail inválido.",
                        errors: { email: "E-mail não cadastrado" },
                    },
                },
            })
            .mockRejectedValueOnce({
                response: { data: { message: "Limite de tentativas excedido" } },
            })
            .mockRejectedValueOnce({});

        const { container } = renderRecuperarSenha();

        fireEvent.click(screen.getByRole("button", { name: "Enviar" }));
        expect(await screen.findByText("E-mail não cadastrado")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".esquecer-alert-close"));
        expect(container.querySelector(".esquecer-alert")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Enviar" }));
        expect(
            await screen.findByText("Limite de tentativas excedido")
        ).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Enviar" }));
        expect(
            await screen.findByText("Não foi possível enviar o e-mail de recuperação.")
        ).toBeInTheDocument();
    });

    it("oculta logotipo ao disparar onError e renderiza link de voltar", () => {
        renderRecuperarSenha();

        const logo = screen.getByAltText("Logo Brain Help");
        fireEvent.error(logo);
        expect(logo).toHaveStyle({ display: "none" });

        expect(
            screen.getByRole("link", { name: "← Voltar à página de login" })
        ).toHaveAttribute("href", "/");
    });
});