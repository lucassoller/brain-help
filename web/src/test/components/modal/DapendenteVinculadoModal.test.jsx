import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import DependenteVinculadoModal from "../../../components/modal/DependenteVinculadoModal";

const dependente = {
    id: 10,
    nome: "Carlos",
    sobrenome: "Pereira",
};

describe("DependenteVinculadoModal", () => {
    it("nao renderiza quando dependente e nulo", () => {
        const { container } = render(
            <DependenteVinculadoModal
                dependente={null}
                onClose={vi.fn()}
                onConfirmarDesvincular={vi.fn()}
                processandoVinculo={null}
            />
        );

        expect(container).toBeEmptyDOMElement();
    });

    it("exibe nome do dependente e dispara onConfirmarDesvincular", () => {
        const onConfirmar = vi.fn();
        render(
            <DependenteVinculadoModal
                dependente={dependente}
                onClose={vi.fn()}
                onConfirmarDesvincular={onConfirmar}
                processandoVinculo={null}
            />
        );

        expect(screen.getByText("Confirmar desvínculo")).toBeInTheDocument();
        expect(screen.getByText("Carlos Pereira")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "Sim, desvincular" }));
        expect(onConfirmar).toHaveBeenCalledWith(dependente);
    });

    it("fecha ao clicar em Cancelar, no botao ✕ ou no overlay", () => {
        const onClose = vi.fn();
        const { container } = render(
            <DependenteVinculadoModal
                dependente={dependente}
                onClose={onClose}
                onConfirmarDesvincular={vi.fn()}
                processandoVinculo={null}
            />
        );

        fireEvent.click(screen.getByRole("button", { name: "Cancelar" }));
        fireEvent.click(screen.getByRole("button", { name: "✕" }));
        fireEvent.click(container.querySelector(".dependente-modal-overlay"));

        expect(onClose).toHaveBeenCalledTimes(3);
    });

    it("bloqueia acoes e overlay durante desvinculo do dependente atual", () => {
        const onClose = vi.fn();
        const onConfirmar = vi.fn();
        const { container } = render(
            <DependenteVinculadoModal
                dependente={dependente}
                onClose={onClose}
                onConfirmarDesvincular={onConfirmar}
                processandoVinculo={10}
            />
        );

        expect(screen.getByRole("button", { name: "Desvinculando..." })).toBeDisabled();
        expect(screen.getByRole("button", { name: "Cancelar" })).toBeDisabled();
        expect(screen.getByRole("button", { name: "✕" })).toBeDisabled();

        fireEvent.click(container.querySelector(".dependente-modal-overlay"));
        fireEvent.click(screen.getByRole("button", { name: "Desvinculando..." }));

        expect(onClose).not.toHaveBeenCalled();
        expect(onConfirmar).not.toHaveBeenCalled();
    });
});