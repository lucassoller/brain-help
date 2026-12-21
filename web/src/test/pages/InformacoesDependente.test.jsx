import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import InformacoesDependente from "../../pages/dependente/InformacoesDependente.jsx";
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
        get: vi.fn(),
    },
}));

vi.mock("../../pages/desempenho/Desempenhos.jsx", () => ({
    default: ({ dependenteId, onErro }) => (
        <div data-testid="desempenhos-mock">
            Desempenhos:{dependenteId}
            <button type="button" onClick={() => onErro("")}>
                Disparar erro vazio
            </button>
        </div>
    ),
}));

const dependenteMock = {
    id: 7,
    nome: "Carlos",
    sobrenome: "Almeida",
    email: "carlos@exemplo.com",
    telefone: "51999997777",
    sexo: "M",
    dataNascimento: "1952-01-15",
    dataDiagnostico: "2023-06-01",
    estagioAlzheimer: "LEVE",
    foto: "https://cdn.exemplo.com/carlos.png",
    endereco: {
        logradouro: "Rua das Flores",
        numero: 50,
        bairro: "Centro",
        cidade: "Sapucaia do Sul",
        estado: "RS",
    },
};

function renderPagina(id = "7") {
    return render(
        <MemoryRouter initialEntries={[`/home/dependente/${id}`]}>
            <Routes>
                <Route path="/home/dependente/:id" element={<InformacoesDependente />} />
            </Routes>
        </MemoryRouter>
    );
}

describe("InformacoesDependente", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("carrega dados do dependente, renderiza Desempenhos e volta para meus-dependentes", async () => {
        api.get.mockResolvedValueOnce({ data: dependenteMock });

        renderPagina("7");

        expect(await screen.findByDisplayValue("Carlos Almeida")).toBeInTheDocument();
        expect(screen.getByDisplayValue("carlos@exemplo.com")).toBeInTheDocument();
        expect(screen.getByDisplayValue("(51) 99999-7777")).toBeInTheDocument();
        expect(
            screen.getByDisplayValue("Rua das Flores, 50, Centro, Sapucaia do Sul - RS")
        ).toBeInTheDocument();
        expect(screen.getByAltText("Foto de Carlos Almeida")).toHaveAttribute(
            "src",
            "https://cdn.exemplo.com/carlos.png"
        );
        expect(screen.getByTestId("desempenhos-mock")).toHaveTextContent("Desempenhos:7");

        fireEvent.click(screen.getByRole("button", { name: "← Voltar" }));
        expect(mockNavigate).toHaveBeenCalledWith("/home/meus-dependentes");
    });

    it("exibe erro ao falhar no carregamento inicial", async () => {
        api.get.mockRejectedValueOnce({
            response: { data: { message: "Dependente não encontrado" } },
        });

        const { container } = renderPagina("99");

        expect(await screen.findByText("Dependente não encontrado")).toBeInTheDocument();

        fireEvent.click(container.querySelector(".dep-info-alert-close"));
        expect(screen.queryByText("Dependente não encontrado")).not.toBeInTheDocument();
    });

    it("valida intervalo de datas no historico do chatbot", async () => {
        api.get.mockResolvedValueOnce({ data: dependenteMock });

        const { container } = renderPagina("7");
        await screen.findByDisplayValue("Carlos Almeida");

        const dateInputs = container.querySelectorAll('input[type="date"]');
        fireEvent.change(dateInputs[0], { target: { value: "2026-12-20" } });
        fireEvent.change(dateInputs[1], { target: { value: "2026-12-10" } });

        fireEvent.click(screen.getByRole("button", { name: "Gerar histórico" }));

        expect(
            await screen.findByText(
                "A data inicial do histórico não pode ser maior que a data final."
            )
        ).toBeInTheDocument();
        expect(api.get).toHaveBeenCalledTimes(1);
    });

    it("busca historico do chatbot (vazio e preenchido) e trata erro", async () => {
        api.get
            .mockResolvedValueOnce({ data: dependenteMock })
            .mockResolvedValueOnce({ data: [] })
            .mockResolvedValueOnce({
                data: [
                    { id: 1, conteudo: "Lembrete de medicação", data: "2026-12-15" },
                    { id: 2, mensagem: "Caminhada matinal", data: "2026-12-16" },
                ],
            })
            .mockRejectedValueOnce({
                response: { data: { message: "Erro no chatbot" } },
            });

        const { container } = renderPagina("7");
        await screen.findByDisplayValue("Carlos Almeida");

        const dateInputs = container.querySelectorAll('input[type="date"]');
        fireEvent.change(dateInputs[0], { target: { value: "2026-12-01" } });
        fireEvent.change(dateInputs[1], { target: { value: "2026-12-20" } });

        fireEvent.click(screen.getByRole("button", { name: "Gerar histórico" }));
        expect(
            await screen.findByText("Nenhuma conversa encontrada nesse período.")
        ).toBeInTheDocument();
        expect(api.get).toHaveBeenLastCalledWith("/chatbot/historico/7", {
            params: { dataInicio: "2026-12-01", dataFim: "2026-12-20" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Gerar histórico" }));
        expect(await screen.findByText("Lembrete de medicação")).toBeInTheDocument();
        expect(screen.getByText("Caminhada matinal")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Gerar histórico" }));
        expect(await screen.findByText("Erro no chatbot")).toBeInTheDocument();
    });

    it("limpa mensagem quando exibirErro recebe texto vazio via Desempenhos", async () => {
        api.get.mockResolvedValueOnce({ data: dependenteMock });

        renderPagina("7");
        await screen.findByDisplayValue("Carlos Almeida");

        fireEvent.click(screen.getByRole("button", { name: "Disparar erro vazio" }));

        expect(document.querySelector(".dep-info-alert")).not.toBeInTheDocument();
    });
});