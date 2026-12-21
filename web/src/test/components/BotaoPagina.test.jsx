import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import BotaoPagina from "../../components/BotaoPagina.jsx";

describe("BotaoPagina", () => {
    it("nao renderiza quando totalPaginas e menor ou igual a 1", () => {
        const { container, rerender } = render(
            <BotaoPagina paginaAtual={0} totalPaginas={0} onMudarPagina={vi.fn()} />
        );
        expect(container).toBeEmptyDOMElement();

        rerender(<BotaoPagina paginaAtual={0} totalPaginas={1} onMudarPagina={vi.fn()} />);
        expect(container).toBeEmptyDOMElement();
    });

    it("desabilita Anterior na primeira pagina e chama onMudarPagina ao avancar", () => {
        const onMudarPagina = vi.fn();
        render(
            <BotaoPagina paginaAtual={0} totalPaginas={3} onMudarPagina={onMudarPagina} />
        );

        expect(screen.getByText("Página 1 de 3")).toBeInTheDocument();
        expect(screen.getByRole("button", { name: /Anterior/i })).toBeDisabled();

        fireEvent.click(screen.getByRole("button", { name: /Próxima/i }));
        expect(onMudarPagina).toHaveBeenCalledWith(1);
    });

    it("exibe atalhos de primeira e ultima pagina com reticencias no meio", () => {
        const onMudarPagina = vi.fn();
        render(
            <BotaoPagina paginaAtual={4} totalPaginas={10} onMudarPagina={onMudarPagina} />
        );

        expect(screen.getByText("Página 5 de 10")).toBeInTheDocument();
        expect(screen.getAllByText("...")).toHaveLength(2);

        fireEvent.click(screen.getByRole("button", { name: "1" }));
        fireEvent.click(screen.getByRole("button", { name: "10" }));

        expect(onMudarPagina).toHaveBeenNthCalledWith(1, 0);
        expect(onMudarPagina).toHaveBeenNthCalledWith(2, 9);
    });

    it("desabilita Proxima na ultima pagina e nao dispara callback ao clicar na pagina ativa", () => {
        const onMudarPagina = vi.fn();
        render(
            <BotaoPagina paginaAtual={2} totalPaginas={3} onMudarPagina={onMudarPagina} />
        );

        expect(screen.getByRole("button", { name: /Próxima/i })).toBeDisabled();

        fireEvent.click(screen.getByRole("button", { name: "3" }));
        expect(onMudarPagina).not.toHaveBeenCalled();
    });

    it("chama onMudarPagina ao clicar em Anterior quando nao esta na primeira pagina", () => {
        const onMudarPagina = vi.fn();
        render(
            <BotaoPagina paginaAtual={2} totalPaginas={5} onMudarPagina={onMudarPagina} />
        );

        fireEvent.click(screen.getByRole("button", { name: /Anterior/i }));
        expect(onMudarPagina).toHaveBeenCalledWith(1);
    });
});