import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
    baixarRelatorioAtividadesCsv,
    montarNomeArquivoRelatorioAtividades,
} from "../../utils/relatorioAtividades.js";
import { formatarData } from "../../utils/mascaras.js";

vi.mock("../../utils/mascaras.js", () => ({
    formatarData: vi.fn((data) => `fmt:${data}`),
}));

function configurarMocksDownload() {
    let conteudoCapturado = "";
    const OriginalBlob = global.Blob;

    class MockBlob extends OriginalBlob {
        constructor(parts, options) {
            super(parts, options);
            conteudoCapturado = parts.join("");
        }
    }

    vi.spyOn(global, "Blob").mockImplementation(MockBlob);

    const createObjectURLSpy = vi
        .spyOn(URL, "createObjectURL")
        .mockReturnValue("blob:http://localhost/relatorio");
    const revokeObjectURLSpy = vi
        .spyOn(URL, "revokeObjectURL")
        .mockImplementation(() => {});

    const anchorMock = {
        href: "",
        download: "",
        click: vi.fn(),
    };

    const originalCreateElement = document.createElement.bind(document);
    vi.spyOn(document, "createElement").mockImplementation((tag) => {
        if (tag === "a") return anchorMock;
        return originalCreateElement(tag);
    });

    const appendSpy = vi
        .spyOn(document.body, "appendChild")
        .mockImplementation(() => {});
    const removeSpy = vi
        .spyOn(document.body, "removeChild")
        .mockImplementation(() => {});

    return {
        getConteudo: () => conteudoCapturado,
        createObjectURLSpy,
        revokeObjectURLSpy,
        anchorMock,
        appendSpy,
        removeSpy,
    };
}

describe("relatorioAtividades", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    afterEach(() => {
        vi.useRealTimers();
        vi.restoreAllMocks();
    });

    describe("montarNomeArquivoRelatorioAtividades", () => {
        it("sanitiza acentos, caracteres especiais e formata data/hora padrao", () => {
            const dataAtual = new Date(2026, 11, 21, 8, 5, 9);

            const nome = montarNomeArquivoRelatorioAtividades({
                dependente: { nome: "José Álvaro", sobrenome: "da Silva Jr." },
                dataInicio: "2026-12-01",
                dataFim: "2026-12-21",
                dataAtual,
            });

            expect(nome).toBe(
                "relatorio_atividades_Jose_Alvaro_da_Silva_Jr_2026-12-01_a_2026-12-21_2026-12-21_08-05-09.csv"
            );
        });

        it("usa fallbacks quando dependente, sobrenome ou datas estao ausentes", () => {
            const dataAtual = new Date(2026, 0, 2, 3, 4, 5);

            const nome = montarNomeArquivoRelatorioAtividades({
                dependente: null,
                dataInicio: "",
                dataFim: undefined,
                dataAtual,
            });

            expect(nome).toBe(
                "relatorio_atividades_Dependente_inicio_a_fim_2026-01-02_03-04-05.csv"
            );
        });

        it("omite sobrenome quando vazio e usa new Date() padrao quando dataAtual nao e informada", () => {
            vi.useFakeTimers();
            vi.setSystemTime(new Date(2026, 5, 15, 14, 30, 0));

            const nome = montarNomeArquivoRelatorioAtividades({
                dependente: { nome: "Ana", sobrenome: "" },
                dataInicio: "2026-06-01",
                dataFim: "2026-06-15",
            });

            expect(nome).toBe(
                "relatorio_atividades_Ana_2026-06-01_a_2026-06-15_2026-06-15_14-30-00.csv"
            );
        });
    });

    describe("baixarRelatorioAtividadesCsv", () => {
        it("gera CSV com BOM, escapa aspas, formata datas e dispara download limpando URL", () => {
            vi.useFakeTimers();
            vi.setSystemTime(new Date(2026, 11, 21, 20, 38, 0));

            const mocks = configurarMocksDownload();

            baixarRelatorioAtividadesCsv({
                dependente: { nome: "Maria", sobrenome: 'Souza "Jr"' },
                dataInicio: "2026-12-01",
                dataFim: "2026-12-20",
                desempenhos: [
                    {
                        atividade: 'Jogo da "Memória"',
                        pontuacao: 90,
                        tempoSegundos: 45,
                        avaliacaoDesempenho: "OTIMO",
                        dataRealizacao: "2026-12-10",
                    },
                    {
                        nomeAtividade: "Atenção",
                        tempo: 30,
                        avaliacao: "BOM",
                        data: "2026-12-11",
                    },
                    {
                        nome: "Foco",
                        pontuacao: 0,
                    },
                ],
            });

            const conteudo = mocks.getConteudo();

            expect(mocks.createObjectURLSpy).toHaveBeenCalledTimes(1);
            expect(mocks.anchorMock.href).toBe("blob:http://localhost/relatorio");
            expect(mocks.anchorMock.download).toBe(
                "relatorio_atividades_Maria_Souza_Jr_2026-12-01_a_2026-12-20_2026-12-21_20-38-00.csv"
            );
            expect(mocks.appendSpy).toHaveBeenCalledWith(mocks.anchorMock);
            expect(mocks.anchorMock.click).toHaveBeenCalledTimes(1);
            expect(mocks.removeSpy).toHaveBeenCalledWith(mocks.anchorMock);
            expect(mocks.revokeObjectURLSpy).toHaveBeenCalledWith(
                "blob:http://localhost/relatorio"
            );

            expect(conteudo.startsWith("\uFEFF")).toBe(true);
            expect(conteudo).toContain('"Dependente";"Maria Souza ""Jr"""');
            expect(conteudo).toContain(
                '"Intervalo requisitado";"de 2026-12-01 até 2026-12-20"'
            );
            expect(conteudo).toContain(
                '"Jogo da ""Memória""";"90";"45";"OTIMO";"fmt:2026-12-10"'
            );
            expect(conteudo).toContain('"Atenção";"";"30";"BOM";"fmt:2026-12-11"');
            expect(conteudo).toContain('"Foco";"0";"";"";""');
            expect(formatarData).toHaveBeenCalledTimes(2);
        });

        it("usa fallbacks de dependente, intervalo e campos nulos quando nao informados", () => {
            const mocks = configurarMocksDownload();

            baixarRelatorioAtividadesCsv({
                dependente: { nome: "Lucas" },
                desempenhos: [{}],
            });

            const conteudo = mocks.getConteudo();

            expect(conteudo).toContain('"Dependente";"Lucas"');
            expect(conteudo).toContain(
                '"Intervalo requisitado";"de início até fim"'
            );
            expect(conteudo).toContain('"";"";"";"";""');
            expect(mocks.anchorMock.click).toHaveBeenCalledTimes(1);
        });
    });
});