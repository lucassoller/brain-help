import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
    calcularIdade,
    formatarData,
    formatarDataHora,
    formatarEndereco,
    formatarSrcFoto,
    formatarTelefone,
    formatarTempo,
} from "../../utils/mascaras.js";

describe("utils/mascaras", () => {
    describe("formatarTelefone", () => {
        it("retorna '-' quando vazio ou nulo", () => {
            expect(formatarTelefone("")).toBe("-");
            expect(formatarTelefone(null)).toBe("-");
            expect(formatarTelefone(undefined)).toBe("-");
        });

        it("formata celular com 11 digitos (com ou sem mascara)", () => {
            expect(formatarTelefone("51999998888")).toBe("(51) 99999-8888");
            expect(formatarTelefone("(51) 99999-8888")).toBe("(51) 99999-8888");
        });

        it("formata fixo com 10 digitos", () => {
            expect(formatarTelefone("5133334444")).toBe("(51) 3333-4444");
        });

        it("retorna valor original quando nao tem 10 nem 11 digitos", () => {
            expect(formatarTelefone("12345")).toBe("12345");
        });
    });

    describe("formatarData", () => {
        it("retorna '-' quando vazio ou nulo", () => {
            expect(formatarData("")).toBe("-");
            expect(formatarData(null)).toBe("-");
        });

        it("formata data ISO ou com timestamp", () => {
            expect(formatarData("2026-03-15")).toBe("15/03/2026");
            expect(formatarData("2026-03-15T14:30:00Z")).toBe("15/03/2026");
        });

        it("retorna string original se nao tiver 3 partes no formato esperado", () => {
            expect(formatarData("15/03/2026")).toBe("15/03/2026");
        });
    });

    describe("formatarDataHora", () => {
        it("retorna '-' quando vazio ou nulo", () => {
            expect(formatarDataHora("")).toBe("-");
            expect(formatarDataHora(null)).toBe("-");
        });

        it("formata data e hora com 'T' ou espaco", () => {
            expect(formatarDataHora("2026-12-21T08:05:30")).toBe("21/12/2026 08:05");
            expect(formatarDataHora("2026-12-21 08:05")).toBe("21/12/2026 08:05");
        });

        it("retorna apenas a data formatada quando nao ha hora valida", () => {
            expect(formatarDataHora("2026-12-21")).toBe("21/12/2026");
            expect(formatarDataHora("2026-12-21T08")).toBe("21/12/2026");
        });

        it("retorna string original quando data nao esta em AAAA-MM-DD", () => {
            expect(formatarDataHora("invalida")).toBe("invalida");
        });
    });

    describe("formatarTempo", () => {
        it("retorna '-' para null ou undefined", () => {
            expect(formatarTempo(null)).toBe("-");
            expect(formatarTempo(undefined)).toBe("-");
        });

        it("formata segundos isolados no singular e plural", () => {
            expect(formatarTempo(0)).toBe("0 segundos");
            expect(formatarTempo(1)).toBe("1 segundo");
            expect(formatarTempo(45)).toBe("45 segundos");
        });

        it("formata minutos exatos no singular e plural", () => {
            expect(formatarTempo(60)).toBe("1 minuto");
            expect(formatarTempo(180)).toBe("3 minutos");
        });

        it("formata combinacao de minutos e segundos", () => {
            expect(formatarTempo(61)).toBe("1 minuto e 1 segundo");
            expect(formatarTempo(125)).toBe("2 minutos e 5 segundos");
        });
    });

    describe("calcularIdade", () => {
        beforeEach(() => {
            vi.useFakeTimers();
            vi.setSystemTime(new Date("2026-12-21T12:00:00Z"));
        });

        afterEach(() => {
            vi.useRealTimers();
        });

        it("retorna '-' para entrada vazia ou invalida", () => {
            expect(calcularIdade("")).toBe("-");
            expect(calcularIdade(null)).toBe("-");
            expect(calcularIdade("2026-12")).toBe("-");
        });

        it("calcula idade considerando se ja fez aniversario no ano", () => {
            expect(calcularIdade("2000-09-15")).toBe("26 anos");
            expect(calcularIdade("2000-12-25")).toBe("25 anos");
            expect(calcularIdade("2000-12-21T00:00:00")).toBe("26 anos");
        });

        it("retorna '-' para data futura (idade negativa)", () => {
            expect(calcularIdade("2027-01-01")).toBe("-");
        });
    });

    describe("formatarSrcFoto", () => {
        it("retorna string vazia quando nao ha foto", () => {
            expect(formatarSrcFoto("")).toBe("");
            expect(formatarSrcFoto(null)).toBe("");
        });

        it("mantem URL http e data URI intactos", () => {
            expect(formatarSrcFoto("https://exemplo.com/a.png")).toBe(
                "https://exemplo.com/a.png"
            );
            expect(formatarSrcFoto("data:image/png;base64,ABC")).toBe(
                "data:image/png;base64,ABC"
            );
        });

        it("prefixa base64 como data URI jpeg", () => {
            expect(formatarSrcFoto("iVBORw0KGgo=")).toBe(
                "data:image/jpeg;base64,iVBORw0KGgo="
            );
        });
    });

    describe("formatarEndereco", () => {
        it("retorna 'Não informado' quando vazio ou objeto sem campos uteis", () => {
            expect(formatarEndereco(null)).toBe("Não informado");
            expect(formatarEndereco({})).toBe("Não informado");
        });

        it("retorna string diretamente se ja for texto", () => {
            expect(formatarEndereco("Av. Borges de Medeiros, 100")).toBe(
                "Av. Borges de Medeiros, 100"
            );
        });

        it("monta endereco completo e lida com cidade/estado parciais", () => {
            expect(
                formatarEndereco({
                    logradouro: "Rua das Flores",
                    numero: "123",
                    bairro: "Centro",
                    cidade: "Sapucaia do Sul",
                    estado: "RS",
                })
            ).toBe("Rua das Flores, 123, Centro, Sapucaia do Sul - RS");

            expect(formatarEndereco({ cidade: "Porto Alegre" })).toBe("Porto Alegre");
            expect(formatarEndereco({ estado: "RS" })).toBe("RS");
        });
    });
});