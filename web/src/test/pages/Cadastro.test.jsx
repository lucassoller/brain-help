import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import Cadastro from "../../pages/cadastro/Cadastro";
import api from "../../api/api.js";
import { useAuth } from "../../context/AuthContext.jsx";

const mockNavigate = vi.fn();
const mockLogin = vi.fn();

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

vi.mock("../../context/AuthContext.jsx", () => ({
    useAuth: vi.fn(),
}));

const estadosMock = [
    { id: 43, sigla: "RS", nome: "Rio Grande do Sul" },
    { id: 35, sigla: "SP", nome: "São Paulo" },
];

const cidadesRsMock = [
    { id: 1, nome: "Porto Alegre" },
    { id: 2, nome: "Sapucaia do Sul" },
];

function mockFetchPadrao() {
    global.fetch = vi.fn((url) => {
        const str = String(url);

        if (str.includes("/localidades/estados?orderBy=nome")) {
            return Promise.resolve({
                json: () => Promise.resolve(estadosMock),
            });
        }

        if (str.includes("/localidades/estados/RS/municipios")) {
            return Promise.resolve({
                json: () => Promise.resolve(cidadesRsMock),
            });
        }

        return Promise.resolve({
            json: () => Promise.resolve([]),
        });
    });
}

function preencherFormularioBase() {
    fireEvent.change(screen.getByPlaceholderText("Nome *"), {
        target: { value: "Lucas" },
    });
    fireEvent.change(screen.getByPlaceholderText("Sobrenome *"), {
        target: { value: "Soller" },
    });
    fireEvent.change(screen.getByPlaceholderText("Email *"), {
        target: { value: "lucas@brainhelp.com" },
    });
    fireEvent.change(screen.getByPlaceholderText("Senha *"), {
        target: { value: "Senha@123" },
    });
    fireEvent.change(screen.getByPlaceholderText("Confirmar senha *"), {
        target: { value: "Senha@123" },
    });
    fireEvent.change(screen.getByPlaceholderText("Telefone *"), {
        target: { value: "51999998888" },
    });
    fireEvent.change(screen.getByPlaceholderText("Especialização *"), {
        target: { value: "Neurologia" },
    });
    fireEvent.change(screen.getByPlaceholderText("Bairro *"), {
        target: { value: "Centro" },
    });
    fireEvent.change(screen.getByPlaceholderText("Logradouro *"), {
        target: { value: "Rua Borges" },
    });
    fireEvent.change(screen.getByPlaceholderText("Número *"), {
        target: { value: "120" },
    });
}

async function renderCadastroPronto() {
    const view = render(
        <MemoryRouter>
            <Cadastro />
        </MemoryRouter>
    );
    await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });
    return view;
}

describe("Cadastro", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        useAuth.mockReturnValue({ login: mockLogin });
        mockFetchPadrao();
    });

    it("bloqueia envio e exibe erro quando senhas nao coincidem", async () => {
        const { container } = await renderCadastroPronto();

        preencherFormularioBase();
        fireEvent.change(screen.getByPlaceholderText("Confirmar senha *"), {
            target: { value: "OutraSenha@123" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("As senhas não coincidem")).toBeInTheDocument();
        expect(api.post).not.toHaveBeenCalled();

        fireEvent.click(container.querySelector(".close-alert"));
        expect(container.querySelector(".alert-card")).not.toBeInTheDocument();
        expect(screen.getByText("As senhas não coincidem")).toBeInTheDocument();
    });

    it("permite enviar, trocar e remover foto de perfil", async () => {
        const originalFileReader = global.FileReader;

        class MockFileReader {
            readAsDataURL() {
                this.result = "data:image/png;base64,MOCK_IMG";
                this.onload?.();
            }
        }

        global.FileReader = MockFileReader;

        try {
            const { container } = await renderCadastroPronto();
            const inputFile = container.querySelector('input[type="file"]');
            const clickSpy = vi.spyOn(inputFile, "click");

            fireEvent.click(screen.getByRole("button", { name: "Enviar foto" }));
            expect(clickSpy).toHaveBeenCalledTimes(1);

            const file = new File(["img"], "foto.png", { type: "image/png" });
            fireEvent.change(inputFile, { target: { files: [file] } });

            const img = await screen.findByAltText("Foto de perfil");
            expect(img).toHaveAttribute("src", "data:image/png;base64,MOCK_IMG");

            fireEvent.click(screen.getByRole("button", { name: "Remover foto" }));
            expect(screen.queryByAltText("Foto de perfil")).not.toBeInTheDocument();
        } finally {
            global.FileReader = originalFileReader;
        }
    });

    it("alterna visibilidade das senhas", async () => {
        const { container } = await renderCadastroPronto();

        const senhaInput = screen.getByPlaceholderText("Senha *");
        const confirmarSenhaInput = screen.getByPlaceholderText("Confirmar senha *");
        const toggles = container.querySelectorAll(".info-eye");

        expect(senhaInput).toHaveAttribute("type", "password");
        expect(confirmarSenhaInput).toHaveAttribute("type", "password");

        fireEvent.click(toggles[0]);
        fireEvent.click(toggles[1]);

        expect(senhaInput).toHaveAttribute("type", "text");
        expect(confirmarSenhaInput).toHaveAttribute("type", "text");
    });

    it("cadastra medico, faz login automatico e navega para /home/meus-dependentes", async () => {
        api.post
            .mockResolvedValueOnce({ data: { ok: true } })
            .mockResolvedValueOnce({ data: { id: 15, nome: "Lucas", token: "jwt-cadastro" } });

        await renderCadastroPronto();

        preencherFormularioBase();
        fireEvent.change(screen.getAllByRole("combobox")[0], { target: { value: "RS" } });
        await screen.findByRole("option", { name: "Sapucaia do Sul" });
        fireEvent.change(screen.getAllByRole("combobox")[1], {
            target: { value: "Sapucaia do Sul" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        await waitFor(() => {
            expect(api.post).toHaveBeenNthCalledWith(
                1,
                "/public/cadastrar/medico",
                expect.objectContaining({
                    nome: "Lucas",
                    email: "lucas@brainhelp.com",
                    enderecoConsultorio: expect.objectContaining({
                        numero: 120,
                        estado: "RS",
                        cidade: "Sapucaia do Sul",
                    }),
                })
            );
            expect(api.post).toHaveBeenNthCalledWith(2, "/public/login/medico", {
                email: "lucas@brainhelp.com",
                senha: "Senha@123",
            });
            expect(mockLogin).toHaveBeenCalledWith(
                { id: 15, nome: "Lucas", token: "jwt-cadastro" },
                "jwt-cadastro"
            );
            expect(mockNavigate).toHaveBeenCalledWith("/home/meus-dependentes");
        });
    });

    it("exibe erros de campo retornados pelo backend e fallback generico", async () => {
        api.post.mockRejectedValueOnce({
            response: {
                data: {
                    message: "Verifique os campos destacados.",
                    errors: {
                        email: "Email já cadastrado",
                        "enderecoConsultorio.cep": "CEP inválido",
                    },
                },
            },
        });

        await renderCadastroPronto();
        preencherFormularioBase();
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("Email já cadastrado")).toBeInTheDocument();
        expect(screen.getByText("CEP inválido")).toBeInTheDocument();
        expect(screen.getAllByText("Verifique os campos destacados.").length).toBeGreaterThan(0);

        api.post.mockRejectedValueOnce({});
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));
        expect(await screen.findByText("Erro ao realizar cadastro.")).toBeInTheDocument();
    });

    it("navega para / ao clicar no logo e para /login ao clicar em Faça o login", async () => {
        const { container } = await renderCadastroPronto();

        fireEvent.click(container.querySelector(".info-logo"));
        fireEvent.click(screen.getByText("Faça o login"));

        expect(mockNavigate).toHaveBeenNthCalledWith(1, "/");
        expect(mockNavigate).toHaveBeenNthCalledWith(2, "/login");
    });

    it("limpa erro de CEP retornado pelo backend ao consultar CEP valido", async () => {
        api.post.mockRejectedValueOnce({
            response: {
                data: {
                    message: "Verifique os campos destacados.",
                    errors: {
                        "enderecoConsultorio.cep": "CEP inválido",
                    },
                },
            },
        });

        global.fetch = vi.fn((url) => {
            const str = String(url);

            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({
                    json: () => Promise.resolve(estadosMock),
                });
            }

            if (str.includes("viacep.com.br/ws/93220000/json")) {
                return Promise.resolve({
                    json: () =>
                        Promise.resolve({
                            logradouro: "Av. Sapucaia",
                            bairro: "Centro",
                            localidade: "Sapucaia do Sul",
                            uf: "RS",
                        }),
                });
            }

            if (str.includes("/localidades/estados/RS/municipios")) {
                return Promise.resolve({
                    json: () => Promise.resolve(cidadesRsMock),
                });
            }

            return Promise.resolve({
                json: () => Promise.resolve([]),
            });
        });

        await renderCadastroPronto();
        preencherFormularioBase();
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("CEP inválido")).toBeInTheDocument();

        const cepInput = screen.getByPlaceholderText("CEP");
        fireEvent.change(cepInput, { target: { value: "93220000" } });

        await waitFor(() => {
            expect(screen.queryByText("CEP inválido")).not.toBeInTheDocument();
            expect(screen.getByPlaceholderText("Logradouro *")).toHaveValue("Av. Sapucaia");
        });
    });
});