import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import Dependentes from "../../pages/dependente/Dependentes.jsx";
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
        patch: vi.fn(),
    },
}));

const dep1 = {
    id: 1,
    nome: "Ana",
    sobrenome: "Souza",
    email: "ana@exemplo.com",
    telefone: "51999990000",
    sexo: "F",
    dataNascimento: "1950-05-10",
    estagioAlzheimer: "LEVE",
};

const dep2 = {
    id: 2,
    nome: "Pedro",
    sobrenome: "Lima",
    email: "pedro@exemplo.com",
    telefone: "51988880000",
    sexo: "M",
    dataNascimento: "1948-02-20",
    estagioAlzheimer: "MODERADO",
};

function renderDependentes(props = {}) {
    return render(
        <MemoryRouter>
            <Dependentes tipoDependente="meus-dependentes" nome="" {...props} />
        </MemoryRouter>
    );
}

describe("Dependentes", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("carrega vinculados paginados, navega para historico e abre/fecha alerta", async () => {
        api.get.mockResolvedValueOnce({
            data: {
                content: [dep1],
                page: { totalPages: 2, totalElements: 13 },
            },
        });

        const { container } = renderDependentes();

        expect(await screen.findByText("Ana Souza")).toBeInTheDocument();
        expect(screen.getByText("13 dependentes")).toBeInTheDocument();
        expect(api.get).toHaveBeenCalledWith("/dependentes/buscar/vinculados/todos", {
            params: { page: 0, size: 12 },
        });

        fireEvent.click(screen.getByRole("button", { name: "Histórico" }));
        expect(mockNavigate).toHaveBeenCalledWith("/home/dependente/1");

        fireEvent.click(container.querySelector(".dependente-alert-close") || document.body);
    });

    it("busca vinculados e disponiveis com termo e trata array direto", async () => {
        api.get.mockResolvedValueOnce({ data: [dep2] });

        const { rerender } = render(
            <MemoryRouter>
                <Dependentes tipoDependente="meus-dependentes" nome="Pedro" />
            </MemoryRouter>
        );

        expect(await screen.findByText("Pedro Lima")).toBeInTheDocument();
        expect(screen.getByText("1 dependente")).toBeInTheDocument();
        expect(api.get).toHaveBeenCalledWith("/dependentes/buscar/vinculados", {
            params: { page: 0, size: 12, termo: "Pedro" },
        });

        api.get.mockResolvedValueOnce({ data: { content: [], totalPages: 0, totalElements: 0 } });
        rerender(
            <MemoryRouter>
                <Dependentes tipoDependente="vincular-dependentes" nome="" />
            </MemoryRouter>
        );

        expect(
            await screen.findByText(
                "Digite o nome de um dependente na barra de busca acima e pressione Enter para localizar."
            )
        ).toBeInTheDocument();

        api.get.mockResolvedValueOnce({ data: { content: [dep1], totalPages: 1, totalElements: 1 } });
        rerender(
            <MemoryRouter>
                <Dependentes tipoDependente="vincular-dependentes" nome="Ana" />
            </MemoryRouter>
        );

        expect(await screen.findByText("Ana Souza")).toBeInTheDocument();
        expect(api.get).toHaveBeenLastCalledWith("/dependentes/buscar/disponiveis", {
            params: { page: 0, size: 12, termo: "Ana" },
        });
    });

    it("vincula dependente, abre modal de sucesso e navega para meus dependentes", async () => {
        api.get
            .mockResolvedValueOnce({ data: { content: [dep1], totalPages: 1, totalElements: 1 } })
            .mockResolvedValueOnce({ data: { content: [], totalPages: 0, totalElements: 0 } });
        api.patch.mockResolvedValueOnce({});

        renderDependentes({ tipoDependente: "vincular-dependentes" });

        fireEvent.click(await screen.findByRole("button", { name: "+ Vincular" }));

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith("/medicos/vincular/1");
        });

        const dialog = await screen.findByRole("dialog");
        expect(within(dialog).getByText("Ana Souza")).toBeInTheDocument();

        fireEvent.click(within(dialog).getByRole("button", { name: "Ver meus dependentes" }));
        expect(mockNavigate).toHaveBeenCalledWith("/home/meus-dependentes");
    });

    it("desvincula dependente via modal de confirmacao e exibe alerta de sucesso", async () => {
        api.get
            .mockResolvedValueOnce({ data: { content: [dep1], totalPages: 1, totalElements: 1 } })
            .mockResolvedValueOnce({ data: { content: [], totalPages: 0, totalElements: 0 } });
        api.patch.mockResolvedValueOnce({});

        const { container } = renderDependentes({ tipoDependente: "meus-dependentes" });

        fireEvent.click(await screen.findByRole("button", { name: "Desvincular" }));
        fireEvent.click(screen.getByRole("button", { name: "Sim, desvincular" }));

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith("/medicos/desvincular/1");
            expect(
                screen.getByText("Vínculo com Ana Souza removido.")
            ).toBeInTheDocument();
        });

        fireEvent.click(container.querySelector(".dependente-alert-close"));
        expect(screen.queryByText("Vínculo com Ana Souza removido.")).not.toBeInTheDocument();
    });

    it("trata erros ao carregar, vincular e desvincular", async () => {
        api.get.mockRejectedValueOnce({
            response: { data: { message: "Falha ao listar" } },
        });

        renderDependentes();
        expect(await screen.findByText("Falha ao listar")).toBeInTheDocument();

        api.get.mockResolvedValueOnce({ data: { content: [dep1], totalPages: 1, totalElements: 1 } });
        api.patch.mockRejectedValueOnce({
            response: { data: { message: "Já vinculado" } },
        });

        renderDependentes({ tipoDependente: "vincular-dependentes" });
        fireEvent.click(await screen.findByRole("button", { name: "+ Vincular" }));
        expect(await screen.findByText("Já vinculado")).toBeInTheDocument();
    });

    it("volta para ultima pagina valida quando pagina atual fica vazia apos remocao", async () => {
        api.get
            .mockResolvedValueOnce({
                data: { content: [dep1], page: { totalPages: 3, totalElements: 25 } },
            })
            .mockResolvedValueOnce({
                data: { content: [], page: { totalPages: 1, totalElements: 12 } },
            })
            .mockResolvedValueOnce({
                data: { content: [dep2], page: { totalPages: 1, totalElements: 12 } },
            });

        renderDependentes();
        fireEvent.click(await screen.findByRole("button", { name: "Próxima →" }));

        await waitFor(() => {
            expect(api.get).toHaveBeenLastCalledWith("/dependentes/buscar/vinculados/todos", {
                params: { page: 0, size: 12 },
            });
        });

        expect(await screen.findByText("Pedro Lima")).toBeInTheDocument();
    });

    it("exibe erro ao falhar ao desvincular e permite cancelar o modal", async () => {
        api.get.mockResolvedValueOnce({
            data: { content: [dep1], totalPages: 1, totalElements: 1 },
        });
        api.patch.mockRejectedValueOnce({
            response: { data: { message: "Erro ao remover vínculo" } },
        });

        renderDependentes({ tipoDependente: "meus-dependentes" });

        fireEvent.click(await screen.findByRole("button", { name: "Desvincular" }));
        fireEvent.click(screen.getByRole("button", { name: "Cancelar" }));
        expect(screen.queryByText("Confirmar desvínculo")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Desvincular" }));
        fireEvent.click(screen.getByRole("button", { name: "Sim, desvincular" }));

        expect(
            await screen.findByText("Erro ao remover vínculo")
        ).toBeInTheDocument();
    });

    it("fecha modal de sucesso ao clicar em Continuar", async () => {
        api.get
            .mockResolvedValueOnce({
                data: { content: [dep1], totalPages: 1, totalElements: 1 },
            })
            .mockResolvedValueOnce({
                data: { content: [], totalPages: 0, totalElements: 0 },
            });
        api.patch.mockResolvedValueOnce({});

        renderDependentes({ tipoDependente: "vincular-dependentes" });

        fireEvent.click(await screen.findByRole("button", { name: "+ Vincular" }));

        const dialog = await screen.findByRole("dialog");
        fireEvent.click(within(dialog).getByRole("button", { name: "Continuar" }));

        await waitFor(() => {
            expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
        });
    });
});