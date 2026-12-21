import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import Login from "../../pages/login/Login";
import api from "../../api/api";
import { useAuth } from "../../context/AuthContext.jsx";

const mockNavigate = vi.fn();
const mockLogin = vi.fn();
const mockLogout = vi.fn();

vi.mock("react-router-dom", async () => {
    const actual = await vi.importActual("react-router-dom");
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

vi.mock("../../api/api", () => ({
    default: {
        post: vi.fn(),
    },
}));

vi.mock("../../context/AuthContext.jsx", () => ({
    useAuth: vi.fn(),
}));

function renderLogin() {
    return render(
        <MemoryRouter>
            <Login />
        </MemoryRouter>
    );
}

describe("Login", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        useAuth.mockReturnValue({
            login: mockLogin,
            logout: mockLogout,
        });
    });

    it("limpa sessao anterior ao montar e renderiza campos principais", () => {
        renderLogin();

        expect(mockLogout).toHaveBeenCalledTimes(1);
        expect(screen.getByPlaceholderText("Email")).toBeInTheDocument();
        expect(screen.getByPlaceholderText("Senha")).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Entrar" })).toBeInTheDocument();
    });

    it("alterna visibilidade da senha e o icone correspondente", () => {
        const { container } = renderLogin();
        const senhaInput = screen.getByPlaceholderText("Senha");
        const img = screen.getByAltText("mostrar senha");
        const toggle = container.querySelector(".eye");

        expect(senhaInput).toHaveAttribute("type", "password");
        expect(img).toHaveAttribute("src", "/eye.svg");

        fireEvent.click(toggle);
        expect(senhaInput).toHaveAttribute("type", "text");
        expect(img).toHaveAttribute("src", "/eye2.svg");
    });

    it("realiza login com sucesso, salva sessao e navega para /home/meus-dependentes", async () => {
        const medicoPayload = { id: 9, nome: "Dra. Marina", token: "jwt-ok" };
        api.post.mockResolvedValueOnce({ data: medicoPayload });

        renderLogin();

        fireEvent.change(screen.getByPlaceholderText("Email"), {
            target: { value: "marina@brainhelp.com" },
        });
        fireEvent.change(screen.getByPlaceholderText("Senha"), {
            target: { value: "senha123" },
        });
        fireEvent.click(screen.getByRole("button", { name: "Entrar" }));

        await waitFor(() => {
            expect(api.post).toHaveBeenCalledWith("/public/login/medico", {
                email: "marina@brainhelp.com",
                senha: "senha123",
            });
            expect(mockLogin).toHaveBeenCalledWith(medicoPayload, "jwt-ok");
            expect(mockNavigate).toHaveBeenCalledWith("/home/meus-dependentes");
        });

        expect(screen.getByRole("button", { name: "Entrar" })).toBeEnabled();
    });

    it("exibe 'Entrando...' e desabilita o botao enquanto a requisicao esta pendente", async () => {
        let resolvePost;
        api.post.mockReturnValueOnce(
            new Promise((resolve) => {
                resolvePost = resolve;
            })
        );

        renderLogin();
        fireEvent.click(screen.getByRole("button", { name: "Entrar" }));

        const botao = screen.getByRole("button", { name: "Entrando..." });
        expect(botao).toBeDisabled();

        resolvePost({ data: { id: 1, token: "jwt-1" } });

        await waitFor(() => {
            expect(screen.getByRole("button", { name: "Entrar" })).toBeEnabled();
        });
    });

    it("prioriza erro de campo, depois message e por fim fallback padrao", async () => {
        api.post
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "Falha geral",
                        errors: { email: "Email invalido", senha: "Senha curta" },
                    },
                },
            })
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "Credenciais incorretas",
                    },
                },
            })
            .mockRejectedValueOnce({});

        const { container } = renderLogin();
        const submit = screen.getByRole("button", { name: "Entrar" });

        fireEvent.click(submit);
        expect(await screen.findByText("Email invalido")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".close-erro"));
        expect(screen.queryByText("Email invalido")).not.toBeInTheDocument();

        fireEvent.click(submit);
        expect(await screen.findByText("Credenciais incorretas")).toBeInTheDocument();

        fireEvent.click(submit);
        expect(await screen.findByText("Erro ao realizar login")).toBeInTheDocument();
    });

    it("navega para /recuperar-senha e /cadastro", () => {
        renderLogin();

        fireEvent.click(screen.getByText("Esqueceu sua senha?"));
        fireEvent.click(screen.getByText("Cadastre-se"));

        expect(mockNavigate).toHaveBeenNthCalledWith(1, "/recuperar-senha");
        expect(mockNavigate).toHaveBeenNthCalledWith(2, "/cadastro");
    });
});