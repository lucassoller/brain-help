import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { useForm } from "react-hook-form";
import EnderecoCard from "../../../components/card/EnderecoCard.jsx";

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
    { id: 4, nome: "Campinas" },
];

function Wrapper({
                     erros = {},
                     defaultValues,
                     ...props
                 }) {
    const { register, setValue, watch } = useForm({
        defaultValues: defaultValues ?? {
            enderecoConsultorio: {
                logradouro: "",
                numero: "",
                complemento: "",
                bairro: "",
                cidade: "",
                estado: "",
                cep: "",
            },
        },
    });

    return (
        <EnderecoCard
            register={register}
            setValue={setValue}
            watch={watch}
            erros={erros}
            {...props}
        />
    );
}

describe("EnderecoCard", () => {
    beforeEach(() => {
        vi.clearAllMocks();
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
            if (str.includes("viacep.com.br/ws/00000000/json")) {
                return Promise.resolve({ json: () => Promise.resolve({ erro: true }) });
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });
    });

    it("carrega estados do IBGE, habilita cidades e limpa ao voltar para vazio", async () => {
        render(<Wrapper />);

        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });
        const [selectEstado, selectCidade] = screen.getAllByRole("combobox");
        expect(selectCidade).toBeDisabled();

        fireEvent.change(selectEstado, { target: { value: "RS" } });

        await waitFor(() => {
            expect(selectCidade).toBeEnabled();
            expect(screen.getByRole("option", { name: "Sapucaia do Sul" })).toBeInTheDocument();
        });

        fireEvent.change(selectEstado, { target: { value: "" } });

        await waitFor(() => {
            expect(selectCidade).toBeDisabled();
            expect(screen.queryByRole("option", { name: "Sapucaia do Sul" })).not.toBeInTheDocument();
        });
    });

    it("limpa cidades locais se fetch de municipios falhar", async () => {
        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({ json: () => Promise.resolve(estadosMock) });
            }
            if (str.includes("/localidades/estados/SP/municipios")) {
                return Promise.reject(new Error("falha ibge"));
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });

        render(<Wrapper />);
        await screen.findByRole("option", { name: "São Paulo (SP)" });

        const [selectEstado, selectCidade] = screen.getAllByRole("combobox");
        fireEvent.change(selectEstado, { target: { value: "SP" } });

        await waitFor(() => {
            expect(selectCidade).toBeEnabled();
            expect(selectCidade.querySelectorAll("option")).toHaveLength(1);
        });
    });

    it("ignora falha silenciosa ao carregar estados do IBGE", async () => {
        global.fetch = vi.fn(() => Promise.reject(new Error("sem rede")));

        render(<Wrapper />);

        await waitFor(() => {
            expect(screen.getByRole("option", { name: "Estado *" })).toBeInTheDocument();
        });
    });

    it("formata CEP parcial, preenche via ViaCEP e chama onLimparErroCampo / onErroCampo", async () => {
        const onErroCampo = vi.fn();
        const onLimparErroCampo = vi.fn();
        const onCidadesChange = vi.fn();

        render(
            <Wrapper
                erros={{ "enderecoConsultorio.cep": "CEP inválido" }}
                onErroCampo={onErroCampo}
                onLimparErroCampo={onLimparErroCampo}
                cidadesExternas={[]}
                onCidadesChange={onCidadesChange}
            />
        );

        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });
        expect(screen.getByText("CEP inválido")).toBeInTheDocument();

        const cepInput = screen.getByPlaceholderText("CEP");
        fireEvent.change(cepInput, { target: { value: "93220" } });
        expect(cepInput).toHaveValue("93220");

        fireEvent.change(cepInput, { target: { value: "93220000" } });

        await waitFor(() => {
            expect(cepInput).toHaveValue("93220-000");
            expect(onLimparErroCampo).toHaveBeenCalledWith("enderecoConsultorio.cep");
            expect(screen.getByPlaceholderText("Logradouro *")).toHaveValue("Av. Sapucaia");
            expect(screen.getByPlaceholderText("Bairro *")).toHaveValue("Centro");
            expect(onCidadesChange).toHaveBeenCalledWith(cidadesRsMock);
        });

        fireEvent.change(cepInput, { target: { value: "00000000" } });

        await waitFor(() => {
            expect(onErroCampo).toHaveBeenCalledWith(
                "enderecoConsultorio.cep",
                "CEP não encontrado"
            );
        });
    });

    it("notifica erro ao falhar fetch do ViaCEP", async () => {
        const onErroCampo = vi.fn();

        global.fetch = vi.fn((url) => {
            const str = String(url);
            if (str.includes("/localidades/estados?orderBy=nome")) {
                return Promise.resolve({ json: () => Promise.resolve(estadosMock) });
            }
            if (str.includes("viacep.com.br/ws/93220000/json")) {
                return Promise.reject(new Error("timeout"));
            }
            return Promise.resolve({ json: () => Promise.resolve([]) });
        });

        render(<Wrapper onErroCampo={onErroCampo} />);
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        fireEvent.change(screen.getByPlaceholderText("CEP"), {
            target: { value: "93220000" },
        });

        await waitFor(() => {
            expect(onErroCampo).toHaveBeenCalledWith(
                "enderecoConsultorio.cep",
                "Erro ao consultar CEP"
            );
        });
    });

    it("aplica layout perfil, placeholders inativos e erros por campo", async () => {
        const { container } = render(
            <Wrapper
                layout="perfil"
                disabled
                cepPlaceholderInativo="Sem CEP"
                complementoPlaceholderInativo="Sem complemento"
                erros={{
                    "enderecoConsultorio.estado": "UF obrigatória",
                    "enderecoConsultorio.cidade": "Cidade obrigatória",
                    "enderecoConsultorio.bairro": "Bairro obrigatório",
                    "enderecoConsultorio.logradouro": "Logradouro obrigatório",
                    "enderecoConsultorio.numero": "Número obrigatório",
                    "enderecoConsultorio.complemento": "Complemento inválido",
                }}
            />
        );

        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        expect(container.querySelector(".perfil-group-label")).toHaveTextContent("Local de trabalho");
        expect(container.querySelector(".perfil-row-endereco")).toBeInTheDocument();
        expect(screen.getByPlaceholderText("Sem CEP")).toBeDisabled();
        expect(screen.getByPlaceholderText("Sem complemento")).toBeDisabled();

        expect(screen.getByText("UF obrigatória")).toBeInTheDocument();
        expect(screen.getByText("Cidade obrigatória")).toBeInTheDocument();
        expect(screen.getByText("Bairro obrigatório")).toBeInTheDocument();
        expect(screen.getByText("Logradouro obrigatório")).toBeInTheDocument();
        expect(screen.getByText("Número obrigatório")).toBeInTheDocument();
        expect(screen.getByText("Complemento inválido")).toBeInTheDocument();
    });

    it("bloqueia caracteres invalidos e sanitiza numero para ate 6 digitos", async () => {
        render(<Wrapper />);
        await screen.findByRole("option", { name: "Rio Grande do Sul (RS)" });

        const numeroInput = screen.getByPlaceholderText("Número *");

        for (const key of ["-", "+", "e", "E", ".", ","]) {
            const event = new KeyboardEvent("keydown", {
                key,
                bubbles: true,
                cancelable: true,
            });
            expect(numeroInput.dispatchEvent(event)).toBe(false);
        }

        fireEvent.change(numeroInput, { target: { value: "123456789" } });
        expect(numeroInput).toHaveValue(123456);
    });
});