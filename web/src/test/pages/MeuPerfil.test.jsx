import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import MeuPerfil from "../../pages/meu-perfil/MeuPerfil.jsx";
import api from "../../api/api.js";

vi.mock("../../api/api.js", () => ({
    default: {
        get: vi.fn(),
        put: vi.fn(),
    },
}));

const estadosMock = [
    { id: 43, sigla: "RS", nome: "Rio Grande do Sul" },
    { id: 35, sigla: "SP", nome: "São Paulo" },
];

const cidadesRsMock = [
    { id: 1, nome: "Porto Alegre" },
    { id: 2, nome: "Sapucaia do Sul" },
];

const cidadesSpMock = [
    { id: 3, nome: "São Paulo" },
];

const medicoMock = {
    id: 10,
    nome: "Lucas",
    sobrenome: "Soller",
    email: "lucas@brainhelp.com",
    telefone: "51999998888",
    especializacao: "Neurologia",
    foto: "https://cdn.exemplo.com/lucas.png",
    enderecoConsultorio: {
        cep: "93220-000",
        estado: "RS",
        cidade: "Sapucaia do Sul",
        bairro: "Centro",
        logradouro: "Av. Sapucaia",
        numero: 120,
        complemento: "Sala 2",
    },
};

function mockFetchPadrao() {
    global.fetch = vi.fn((url) => {
        const str = String(url);

        if (str.includes("/localidades/estados?orderBy=nome")) {
            return Promise.resolve({ json: () => Promise.resolve(estadosMock) });
        }
        if (str.includes("/localidades/estados/RS/municipios")) {
            return Promise.resolve({ json: () => Promise.resolve(cidadesRsMock) });
        }
        if (str.includes("/localidades/estados/SP/municipios")) {
            return Promise.resolve({ json: () => Promise.resolve(cidadesSpMock) });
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
        return Promise.resolve({ json: () => Promise.resolve([]) });
    });
}

describe("MeuPerfil", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        mockFetchPadrao();
    });

    it("carrega dados do medico, preenche endereco e exibe erro ao falhar GET", async () => {
        api.get.mockResolvedValueOnce({ data: medicoMock });

        render(<MeuPerfil />);

        expect(await screen.findByDisplayValue("Lucas")).toBeInTheDocument();
        expect(screen.getByDisplayValue("Soller")).toBeInTheDocument();
        expect(screen.getByDisplayValue("lucas@brainhelp.com")).toBeDisabled();
        expect(screen.getByDisplayValue("93220-000")).toBeDisabled();
        expect(screen.getByAltText("Foto de perfil")).toHaveAttribute(
            "src",
            "https://cdn.exemplo.com/lucas.png"
        );

        api.get.mockRejectedValueOnce({
            response: { data: { message: "Sessão expirada" } },
        });

        const { container } = render(<MeuPerfil />);
        expect(await screen.findByText("Sessão expirada")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".perfil-alert-close"));
        expect(screen.queryByText("Sessão expirada")).not.toBeInTheDocument();
    });

    it("permite editar, cancelar restaurando dados originais e salvar com resposta do backend", async () => {
        api.get.mockResolvedValueOnce({ data: medicoMock });
        api.put.mockResolvedValueOnce({
            data: {
                ...medicoMock,
                nome: "Lucas Atualizado",
                especializacao: "Psiquiatria",
            },
        });

        render(<MeuPerfil />);
        await screen.findByDisplayValue("Lucas");

        fireEvent.click(screen.getByRole("button", { name: "Editar" }));
        const nomeInput = screen.getByPlaceholderText("Nome *");
        expect(nomeInput).toBeEnabled();

        fireEvent.change(nomeInput, { target: { value: "Temporário" } });
        fireEvent.click(screen.getByRole("button", { name: "Cancelar" }));

        await waitFor(() => {
            expect(screen.getByPlaceholderText("Nome *")).toHaveValue("Lucas");
            expect(screen.getByPlaceholderText("Nome *")).toBeDisabled();
        });

        fireEvent.click(screen.getByRole("button", { name: "Editar" }));
        fireEvent.change(screen.getByPlaceholderText("Nome *"), {
            target: { value: "Lucas Atualizado" },
        });
        fireEvent.change(screen.getByPlaceholderText("Especialização *"), {
            target: { value: "Psiquiatria" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        await waitFor(() => {
            expect(api.put).toHaveBeenCalledWith(
                "/medicos/editar/logado",
                expect.objectContaining({
                    nome: "Lucas Atualizado",
                    email: "lucas@brainhelp.com",
                    especializacao: "Psiquiatria",
                    enderecoConsultorio: expect.objectContaining({
                        numero: 120,
                    }),
                })
            );
            expect(screen.getByText("Perfil atualizado com sucesso!")).toBeInTheDocument();
        });
    });

    it("envia e remove foto de perfil e usa fallback quando PUT nao retorna id", async () => {
        const originalFileReader = global.FileReader;
        class MockFileReader {
            readAsDataURL() {
                this.result = "data:image/png;base64,NOVA_FOTO";
                this.onload?.();
            }
        }
        global.FileReader = MockFileReader;

        api.get.mockResolvedValueOnce({ data: { ...medicoMock, foto: "" } });
        api.put.mockResolvedValueOnce({ data: {} });

        try {
            const { container } = render(<MeuPerfil />);
            await screen.findByDisplayValue("Lucas");

            fireEvent.click(screen.getByRole("button", { name: "Editar" }));

            const inputFile = container.querySelector('input[type="file"]');
            const clickSpy = vi.spyOn(inputFile, "click");
            fireEvent.click(screen.getByRole("button", { name: "Enviar foto" }));
            expect(clickSpy).toHaveBeenCalledTimes(1);

            fireEvent.change(inputFile, {
                target: { files: [new File(["img"], "foto.png", { type: "image/png" })] },
            });
            expect(await screen.findByAltText("Foto de perfil")).toHaveAttribute(
                "src",
                "data:image/png;base64,NOVA_FOTO"
            );

            fireEvent.click(screen.getByRole("button", { name: "Remover foto" }));
            expect(screen.queryByAltText("Foto de perfil")).not.toBeInTheDocument();

            fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

            await waitFor(() => {
                expect(api.put).toHaveBeenCalledWith(
                    "/medicos/editar/logado",
                    expect.objectContaining({ foto: "" })
                );
                expect(screen.getByText("Perfil atualizado com sucesso!")).toBeInTheDocument();
            });
        } finally {
            global.FileReader = originalFileReader;
        }
    });

    it("exibe erros de campo, limpa erro de CEP ao consultar CEP valido e trata fallback de erro", async () => {
        api.get.mockResolvedValueOnce({ data: medicoMock });
        api.put
            .mockRejectedValueOnce({
                response: {
                    data: {
                        message: "Verifique os campos destacados.",
                        errors: {
                            nome: "Nome obrigatório",
                            "enderecoConsultorio.cep": "CEP inválido",
                        },
                    },
                },
            })
            .mockRejectedValueOnce({
                response: { data: { message: "Erro interno" } },
            });

        render(<MeuPerfil />);
        await screen.findByDisplayValue("Lucas");

        fireEvent.click(screen.getByRole("button", { name: "Editar" }));
        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));

        expect(await screen.findByText("Nome obrigatório")).toBeInTheDocument();
        expect(screen.getByText("CEP inválido")).toBeInTheDocument();

        fireEvent.change(screen.getByPlaceholderText("CEP"), {
            target: { value: "93220000" },
        });

        await waitFor(() => {
            expect(screen.queryByText("CEP inválido")).not.toBeInTheDocument();
        });

        fireEvent.click(screen.getByRole("button", { name: "Salvar" }));
        expect(await screen.findByText("Erro interno")).toBeInTheDocument();
    });

    it("trata falha ao carregar cidades por UF no perfil", async () => {
        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({ json: () => Promise.resolve(estadosMock) });
            }
            if (str.includes("/localidades/estados/RS/municipios")) {
                return Promise.reject(new Error("falha ibge"));
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });

        api.get.mockResolvedValueOnce({ data: medicoMock });

        render(<MeuPerfil />);
        expect(await screen.findByDisplayValue("Lucas")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Editar" }));

        await waitFor(() => {
            const [, selectCidade] = screen.getAllByRole("combobox");
            expect(selectCidade.querySelectorAll("option")).toHaveLength(1);
            expect(global.fetch).toHaveBeenCalledWith(
                "https://servicodados.ibge.gov.br/api/v1/localidades/estados/RS/municipios?orderBy=nome"
            );
        });
    });

    it("limpa cidades ao carregar perfil sem estado e aciona setErroCampo em CEP inexistente", async () => {
        const medicoSemUf = {
            ...medicoMock,
            enderecoConsultorio: {
                ...medicoMock.enderecoConsultorio,
                estado: "",
                cidade: "",
                cep: "",
            },
        };

        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({ json: () => Promise.resolve(estadosMock) });
            }
            if (str.includes("viacep.com.br/ws/00000000/json")) {
                return Promise.resolve({ json: () => Promise.resolve({ erro: true }) });
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });

        api.get.mockResolvedValueOnce({ data: medicoSemUf });

        render(<MeuPerfil />);
        await screen.findByDisplayValue("Lucas");

        fireEvent.click(screen.getByRole("button", { name: "Editar" }));
        fireEvent.change(screen.getByPlaceholderText("CEP"), {
            target: { value: "00000000" },
        });

        expect(await screen.findByText("CEP não encontrado")).toBeInTheDocument();

        await waitFor(() => {
            expect(global.fetch).toHaveBeenCalledWith(
                "https://viacep.com.br/ws/00000000/json/"
            );
        });
    });
});