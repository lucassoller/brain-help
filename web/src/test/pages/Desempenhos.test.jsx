import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import Desempenhos from "../../pages/desempenho/Desempenhos.jsx";
import api from "../../api/api.js";
import { baixarRelatorioAtividadesCsv } from "../../utils/relatorioAtividades.js";

vi.mock("../../api/api.js", () => ({
    default: {
        get: vi.fn(),
    },
}));

vi.mock("../../utils/relatorioAtividades.js", () => ({
    baixarRelatorioAtividadesCsv: vi.fn(),
}));

const dependenteMock = {
    id: 7,
    nome: "Carlos",
    sobrenome: "Almeida",
};

const desempenhosMock = [
    {
        id: 1,
        atividade: "Memória de cores",
        pontuacao: 90,
        tempoSegundos: 45,
        dataRealizacao: "2026-12-10",
        avaliacaoDesempenho: "BOM",
    },
    {
        id: 2,
        atividade: "Associação de palavras",
        pontuacao: 70,
        tempoSegundos: 80,
        dataRealizacao: "2026-12-12",
        avaliacaoDesempenho: "REGULAR",
    },
];

function renderDesempenhos(props = {}) {
    return render(
        <Desempenhos
            dependenteId="7"
            dependente={dependenteMock}
            onErro={vi.fn()}
            {...props}
        />
    );
}

describe("Desempenhos", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("valida intervalo de datas e notifica onErro sem chamar a API", async () => {
        const onErro = vi.fn();
        const { container } = renderDesempenhos({ onErro });

        const inputsData = container.querySelectorAll('input[type="date"]');
        fireEvent.change(inputsData[0], { target: { value: "2026-12-20" } });
        fireEvent.change(inputsData[1], { target: { value: "2026-12-10" } });

        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        expect(onErro).toHaveBeenNthCalledWith(1, "");
        expect(onErro).toHaveBeenNthCalledWith(
            2,
            "A data inicial do relatório não pode ser maior que a data final."
        );
        expect(api.get).not.toHaveBeenCalled();
        expect(
            screen.queryByRole("button", { name: "Baixar relatório" })
        ).not.toBeInTheDocument();
    });

    it("exibe estado vazio quando nao ha atividades no periodo", async () => {
        const onErro = vi.fn();
        api.get.mockResolvedValueOnce({ data: [] });

        renderDesempenhos({ onErro });

        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        expect(
            await screen.findByText("Nenhuma atividade registrada nesse período.")
        ).toBeInTheDocument();
        expect(api.get).toHaveBeenCalledWith("/desempenhos/buscar/dependente/7", {
            params: { dataInicio: null, dataFim: null },
        });
        expect(onErro).toHaveBeenCalledWith("");
    });

    it("renderiza cards de desempenho, envia filtros de data e baixa o CSV", async () => {
        api.get.mockResolvedValueOnce({ data: desempenhosMock });

        const { container } = renderDesempenhos();

        const inputsData = container.querySelectorAll('input[type="date"]');
        fireEvent.change(inputsData[0], { target: { value: "2026-12-01" } });
        fireEvent.change(inputsData[1], { target: { value: "2026-12-20" } });

        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        expect(await screen.findByText("Memória de cores")).toBeInTheDocument();
        expect(screen.getByText("Associação de palavras")).toBeInTheDocument();
        expect(api.get).toHaveBeenCalledWith("/desempenhos/buscar/dependente/7", {
            params: { dataInicio: "2026-12-01", dataFim: "2026-12-20" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Baixar relatório" }));

        expect(baixarRelatorioAtividadesCsv).toHaveBeenCalledTimes(1);
        expect(baixarRelatorioAtividadesCsv).toHaveBeenCalledWith({
            dependente: dependenteMock,
            desempenhos: desempenhosMock,
            dataInicio: "2026-12-01",
            dataFim: "2026-12-20",
        });
    });

    it("exibe estado de carregamento e trata erro da API com mensagem e fallback", async () => {
        const onErro = vi.fn();
        let resolveRequest;

        api.get.mockReturnValueOnce(
            new Promise((resolve) => {
                resolveRequest = resolve;
            })
        );

        renderDesempenhos({ onErro });
        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        const botao = screen.getByRole("button", { name: "Gerando..." });
        expect(botao).toBeDisabled();

        resolveRequest({ data: desempenhosMock });
        await screen.findByText("Memória de cores");

        api.get.mockRejectedValueOnce({
            response: { data: { message: "Falha ao consultar desempenhos" } },
        });
        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        await waitFor(() => {
            expect(onErro).toHaveBeenLastCalledWith("Falha ao consultar desempenhos");
        });

        api.get.mockRejectedValueOnce({});
        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        await waitFor(() => {
            expect(onErro).toHaveBeenLastCalledWith(
                "Erro ao gerar o relatório de atividades."
            );
        });
    });

    it("funciona sem callback onErro opcional", async () => {
        api.get.mockRejectedValueOnce(new Error("boom"));

        renderDesempenhos({ onErro: undefined });
        fireEvent.click(screen.getByRole("button", { name: "Gerar relatório" }));

        await waitFor(() => {
            expect(api.get).toHaveBeenCalledTimes(1);
        });
    });
});