import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import DependenteVinculadoSucessoModal from "../../../components/modal/DependenteVinculadoSucessoModal";

describe("DependenteVinculadoSucessoModal", () => {
    it("nao renderiza quando dependente e nulo", () => {
        const { container } = render(
            <DependenteVinculadoSucessoModal
                dependente={null}
                onClose={vi.fn()}
            />
        );

        expect(container).toBeEmptyDOMElement();
    });

    it("exibe nome completo e fallback quando ausente", () => {
        const { rerender } = render(
            <DependenteVinculadoSucessoModal
                dependente={{ id: 1, nome: "Helena", sobrenome: "Souza" }}
                onClose={vi.fn()}
            />
        );
        expect(screen.getByText("Helena Souza")).toBeInTheDocument();

        rerender(
            <DependenteVinculadoSucessoModal
                dependente={{ id: 2 }}
                onClose={vi.fn()}
            />
        );
        expect(screen.getByText("O dependente")).toBeInTheDocument();
    });

    it("renderiza e aciona 'Ver meus dependentes' quando callback e informado", () => {
        const onIrParaMeusDependentes = vi.fn();
        render(
            <DependenteVinculadoSucessoModal
                dependente={{ id: 1, nome: "Helena", sobrenome: "Souza" }}
                onClose={vi.fn()}
                onIrParaMeusDependentes={onIrParaMeusDependentes}
            />
        );

        fireEvent.click(screen.getByRole("button", { name: "Ver meus dependentes" }));
        expect(onIrParaMeusDependentes).toHaveBeenCalledTimes(1);
    });

    it("fecha ao clicar em Continuar, ✕, backdrop ou pressionar Escape", () => {
        const onClose = vi.fn();
        const { container } = render(
            <DependenteVinculadoSucessoModal
                dependente={{ id: 1, nome: "Helena", sobrenome: "Souza" }}
                onClose={onClose}
            />
        );

        fireEvent.click(screen.getByRole("button", { name: "Continuar" }));
        fireEvent.click(screen.getByRole("button", { name: "Fechar modal" }));
        fireEvent.click(container.querySelector(".vinculo-modal-backdrop"));
        fireEvent.keyDown(window, { key: "Escape" });

        expect(onClose).toHaveBeenCalledTimes(4);
    });
});