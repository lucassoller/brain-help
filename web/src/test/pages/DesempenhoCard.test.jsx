import { describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import DesempenhoCard from "../../components/card/DesempenhoCard.jsx";
import { formatarDataHora, formatarTempo } from "../../utils/mascaras.js";
import { DESEMPENHO_LABEL } from "../../utils/utils.js";

vi.mock("../../utils/mascaras.js", () => ({
    formatarTempo: vi.fn((seg) => `${seg}s-fmt`),
    formatarDataHora: vi.fn((data) => `dt:${data}`),
}));

describe("DesempenhoCard", () => {
    it("renderiza atividade, label mapeado, classe de badge e valores formatados", () => {
        const chaveLabel = Object.keys(DESEMPENHO_LABEL)[0];
        const valorLabel = DESEMPENHO_LABEL[chaveLabel];

        const { container } = render(
            <DesempenhoCard
                atividade="Memória de cores"
                pontuacao={95}
                tempoSegundos={62}
                dataRealizacao="2026-12-10T14:30:00"
                avaliacaoDesempenho={chaveLabel}
            />
        );

        expect(screen.getByText("Memória de cores")).toBeInTheDocument();
        expect(screen.getByText(valorLabel)).toBeInTheDocument();
        expect(screen.getByText(/95\s*pts/)).toBeInTheDocument();

        expect(formatarTempo).toHaveBeenCalledWith(62);
        expect(formatarDataHora).toHaveBeenCalledWith("2026-12-10T14:30:00");
        expect(screen.getByText("62s-fmt")).toBeInTheDocument();
        expect(screen.getByText("dt:2026-12-10T14:30:00")).toBeInTheDocument();

        const badge = container.querySelector(".desempenho-badge");
        expect(badge).toHaveClass(`badge-${chaveLabel.toLowerCase()}`);
    });

    it("usa fallback da avaliacao quando nao existe em DESEMPENHO_LABEL e trata ausencia de valor", () => {
        const { container, rerender } = render(
            <DesempenhoCard
                atividade="Associação"
                pontuacao={50}
                tempoSegundos={30}
                dataRealizacao="2026-12-11T09:00:00"
                avaliacaoDesempenho="OUTRO_NIVEL"
            />
        );

        const badge = container.querySelector(".desempenho-badge");
        expect(badge).toHaveTextContent("OUTRO_NIVEL");
        expect(badge).toHaveClass("badge-outro_nivel");

        rerender(
            <DesempenhoCard
                atividade="Associação"
                pontuacao={0}
                tempoSegundos={0}
                dataRealizacao={null}
                avaliacaoDesempenho={undefined}
            />
        );

        expect(container.querySelector(".desempenho-badge")).toHaveClass("badge-");
    });
});