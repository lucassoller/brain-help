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

        if (str.includes("viacep.com.br/ws/93220000/json")) {
            return Promise.resolve({
                json: () =>
                    Promise.resolve({
                        cep: "93220-000",
                        logradouro: "Av. Sapucaia",
                        bairro: "Centro",
                        localidade: "Sapucaia do Sul",
                        uf: "RS",
                    }),
            });
        }

        if (str.includes("viacep.com.br/ws/00000000/json")) {
            return Promise.resolve({
                json: () => Promise.resolve({ erro: true }),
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
    const view = renderCadastro();
    await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });
    return view;
}

function renderCadastro() {
    return render(
        <MemoryRouter>
            <Cadastro />
        </MemoryRouter>
    );
}

describe("Cadastro", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        useAuth.mockReturnValue({ login: mockLogin });
        mockFetchPadrao();
    });

    it("carrega estados do IBGE e habilita cidades ao selecionar o estado", async () => {
        renderCadastro();

        expect(await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" })).toBeInTheDocument();

        const selectEstado = screen.getAllByRole("combobox")[0];
        const selectCidade = screen.getAllByRole("combobox")[1];
        expect(selectCidade).toBeDisabled();

        fireEvent.change(selectEstado, { target: { value: "RS" } });

        await waitFor(() => {
            expect(selectCidade).not.toBeDisabled();
            expect(screen.getByRole("option", { name: "Sapucaia do Sul" })).toBeInTheDocument();
        });
    });

    it("bloqueia envio e exibe erro quando senhas nao coincidem", async () => {
        const { container } = renderCadastro();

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

    it("preenche endereco via ViaCEP e trata CEP inexistente", async () => {
        renderCadastro();

        const cepInput = screen.getByPlaceholderText("CEP");
        fireEvent.change(cepInput, { target: { value: "93220000" } });

        await waitFor(() => {
            expect(cepInput).toHaveValue("93220-000");
            expect(screen.getByPlaceholderText("Logradouro *")).toHaveValue("Av. Sapucaia");
            expect(screen.getByPlaceholderText("Bairro *")).toHaveValue("Centro");
        });

        fireEvent.change(cepInput, { target: { value: "00000000" } });
        expect(await screen.findByText("CEP não encontrado")).toBeInTheDocument();
    });

    it("permite enviar e remover foto de perfil", async () => {
        const originalFileReader = global.FileReader;

        class MockFileReader {
            readAsDataURL() {
                this.result = "data:image/png;base64,MOCK_IMG";
                this.onload?.();
            }
        }

        global.FileReader = MockFileReader;

        try {
            const { container } = renderCadastro();
            const inputFile = container.querySelector('input[type="file"]');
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

    it("cadastra medico, faz login automatico e navega para /home/meus-dependentes", async () => {
        api.post
            .mockResolvedValueOnce({ data: { ok: true } })
            .mockResolvedValueOnce({ data: { id: 15, nome: "Lucas", token: "jwt-cadastro" } });

        renderCadastro();
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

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

    it("exibe erros de campo retornados pelo backend", async () => {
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

        renderCadastro();
        preencherFormularioBase();
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("Email já cadastrado")).toBeInTheDocument();
        expect(screen.getByText("CEP inválido")).toBeInTheDocument();
        expect(screen.getAllByText("Verifique os campos destacados.").length).toBeGreaterThan(0);
    });

    it("navega para / ao clicar no logo e para /login ao clicar em Faça o login", async () => {
        const { container } = await renderCadastroPronto();

        fireEvent.click(container.querySelector(".info-logo"));
        fireEvent.click(screen.getByText("Faça o login"));

        expect(mockNavigate).toHaveBeenNthCalledWith(1, "/");
        expect(mockNavigate).toHaveBeenNthCalledWith(2, "/login");
    });

    it("limpa cidades se fetch de municipios falhar ao trocar de estado", async () => {
        const fetchOriginal = global.fetch;
        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({
                    json: () => Promise.resolve(estadosMock),
                });
            }
            if (str.includes("/localidades/estados/SP/municipios")) {
                return Promise.reject(new Error("falha ibge"));
            }
            return fetchOriginal(url);
        });

        renderCadastro();
        await screen.findByRole("option", { name: "São Paulo (SP)" });

        const [selectEstado, selectCidade] = screen.getAllByRole("combobox");
        fireEvent.change(selectEstado, { target: { value: "SP" } });

        await waitFor(() => {
            expect(selectCidade).toBeEnabled();
            expect(selectCidade.querySelectorAll("option")).toHaveLength(1);
            expect(screen.getByRole("option", { name: "Cidade *" })).toBeInTheDocument();
        });
    });

    it("exibe erro ao consultar CEP quando fetch do ViaCEP falha", async () => {
        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({
                    json: () => Promise.resolve(estadosMock),
                });
            }
            if (str.includes("viacep.com.br/ws/93220000/json")) {
                return Promise.reject(new Error("rede indisponivel"));
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });

        renderCadastro();
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        fireEvent.change(screen.getByPlaceholderText("CEP"), {
            target: { value: "93220000" },
        });

        expect(
            await screen.findByText("Erro ao consultar CEP")
        ).toBeInTheDocument();
    });

    it("exibe mensagem generica de erro quando backend falha sem errors", async () => {
        api.post.mockRejectedValueOnce({
            response: { data: { message: "Servidor indisponível" } },
        });

        renderCadastro();
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        preencherFormularioBase();
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("Servidor indisponível")).toBeInTheDocument();

        api.post.mockRejectedValueOnce({});
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(
            await screen.findByText("Erro ao realizar cadastro.")
        ).toBeInTheDocument();
    });

    it("dispara input de arquivo ao clicar em Enviar foto e alterna visibilidade das senhas", async () => {
        const { container } = renderCadastro();
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        const inputFile = container.querySelector('input[type="file"]');
        const clickSpy = vi.spyOn(inputFile, "click");

        fireEvent.click(screen.getByRole("button", { name: "Enviar foto" }));
        expect(clickSpy).toHaveBeenCalledTimes(1);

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

    it("bloqueia caracteres invalidos no campo Numero", async () => {
        renderCadastro();
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        const numeroInput = screen.getByPlaceholderText("Número *");

        for (const key of ["-", "+", "e", "E", ".", ","]) {
            const event = new KeyboardEvent("keydown", {
                key,
                bubbles: true,
                cancelable: true,
            });
            const notCancelled = numeroInput.dispatchEvent(event);
            expect(notCancelled).toBe(false);
        }
    });
});