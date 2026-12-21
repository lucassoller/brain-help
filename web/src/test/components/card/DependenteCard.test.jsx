import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import DependenteCard from "../../../components/card/DependenteCard.jsx";

const dependenteBase = {
    id: 42,
    nome: "Maria",
    sobrenome: "Silva",
    email: "maria@exemplo.com",
    telefone: "51999998888",
    sexo: "F",
    dataNascimento: "1955-03-10",
    estagioAlzheimer: "LEVE",
    foto: null,
};

describe("DependenteCard", () => {
    it("renderiza avatar padrao e dados formatados do dependente", () => {
        render(
            <DependenteCard
                dependente={dependenteBase}
                tipoDependente="disponiveis"
                processandoVinculo={null}
                onVincular={vi.fn()}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );

        const img = screen.getByRole("img", { name: "Maria" });
        expect(img).toHaveAttribute("src", "/user-blue.png");
        expect(screen.getByText("Maria Silva")).toBeInTheDocument();
        expect(screen.getByText("maria@exemplo.com")).toBeInTheDocument();
        expect(screen.getByText(/Leve/i)).toBeInTheDocument();
    });

    it("aceita foto em URL http e em base64 puro", () => {
        const { rerender } = render(
            <DependenteCard
                dependente={{ ...dependenteBase, foto: "https://cdn.exemplo.com/foto.png" }}
                tipoDependente="disponiveis"
                processandoVinculo={null}
                onVincular={vi.fn()}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );
        expect(screen.getByRole("img", { name: "Maria" })).toHaveAttribute(
            "src",
            "https://cdn.exemplo.com/foto.png"
        );

        rerender(
            <DependenteCard
                dependente={{ ...dependenteBase, foto: "aGVsbG8=" }}
                tipoDependente="disponiveis"
                processandoVinculo={null}
                onVincular={vi.fn()}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );
        expect(screen.getByRole("img", { name: "Maria" })).toHaveAttribute(
            "src",
            "data:image/jpeg;base64,aGVsbG8="
        );
    });

    it("exibe fallback de estagio quando nao mapeado", () => {
        render(
            <DependenteCard
                dependente={{ ...dependenteBase, estagioAlzheimer: "CUSTOMIZADO" }}
                tipoDependente="disponiveis"
                processandoVinculo={null}
                onVincular={vi.fn()}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );

        expect(screen.getByText("CUSTOMIZADO")).toHaveClass("estagio-customizado");
    });

    it("no modo disponiveis chama onVincular e mostra estado processando", () => {
        const onVincular = vi.fn();
        const { rerender } = render(
            <DependenteCard
                dependente={dependenteBase}
                tipoDependente="disponiveis"
                processandoVinculo={null}
                onVincular={onVincular}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );

        fireEvent.click(screen.getByRole("button", { name: "+ Vincular" }));
        expect(onVincular).toHaveBeenCalledWith(dependenteBase);

        rerender(
            <DependenteCard
                dependente={dependenteBase}
                tipoDependente="disponiveis"
                processandoVinculo={42}
                onVincular={onVincular}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );

        const btn = screen.getByRole("button", { name: "Vinculando..." });
        expect(btn).toBeDisabled();
    });

    it("no modo meus-dependentes dispara Historico e Desvincular", () => {
        const onVerHistorico = vi.fn();
        const onSolicitarDesvincular = vi.fn();

        render(
            <DependenteCard
                dependente={dependenteBase}
                tipoDependente="meus-dependentes"
                processandoVinculo={null}
                onVincular={vi.fn()}
                onSolicitarDesvincular={onSolicitarDesvincular}
                onVerHistorico={onVerHistorico}
            />
        );

        fireEvent.click(screen.getByRole("button", { name: "Histórico" }));
        fireEvent.click(screen.getByRole("button", { name: "Desvincular" }));

        expect(onVerHistorico).toHaveBeenCalledWith(42);
        expect(onSolicitarDesvincular).toHaveBeenCalledWith(dependenteBase);
    });

    it("desabilita Desvincular quando processandoVinculo corresponde ao id", () => {
        render(
            <DependenteCard
                dependente={dependenteBase}
                tipoDependente="meus-dependentes"
                processandoVinculo={42}
                onVincular={vi.fn()}
                onSolicitarDesvincular={vi.fn()}
                onVerHistorico={vi.fn()}
            />
        );

        expect(screen.getByRole("button", { name: "Desvincular" })).toBeDisabled();
    });
});