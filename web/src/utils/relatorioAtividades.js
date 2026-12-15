import { formatarData } from "./mascaras.js";

function sanitizarParteNome(valor) {
    return (valor || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .replace(/[^a-zA-Z0-9_-]+/g, "_")
        .replace(/^_+|_+$/g, "");
}

function formatarDataHoraArquivo(data = new Date()) {
    const pad = (n) => String(n).padStart(2, "0");
    return `${data.getFullYear()}-${pad(data.getMonth() + 1)}-${pad(data.getDate())}_${pad(data.getHours())}-${pad(data.getMinutes())}-${pad(data.getSeconds())}`;
}

function escaparCsv(valor) {
    const texto = String(valor ?? "");
    return `"${texto.replace(/"/g, '""')}"`;
}

export function montarNomeArquivoRelatorioAtividades({
                                                         dependente,
                                                         dataInicio,
                                                         dataFim,
                                                         dataAtual = new Date(),
                                                     }) {
    const nomeParte = sanitizarParteNome(dependente?.nome) || "Dependente";
    const sobrenomeParte = sanitizarParteNome(dependente?.sobrenome);
    const nomeSobrenome = sobrenomeParte ? `${nomeParte}_${sobrenomeParte}` : nomeParte;

    const deParte = sanitizarParteNome(dataInicio) || "inicio";
    const ateParte = sanitizarParteNome(dataFim) || "fim";
    const intervalo = `${deParte}_a_${ateParte}`;
    const dataHora = formatarDataHoraArquivo(dataAtual);

    return `relatorio_atividades_${nomeSobrenome}_${intervalo}_${dataHora}.csv`;
}

export function baixarRelatorioAtividadesCsv({
                                                 dependente,
                                                 desempenhos = [],
                                                 dataInicio = "",
                                                 dataFim = "",
                                             }) {
    const nomeCompleto = dependente
        ? `${dependente.nome || ""} ${dependente.sobrenome || ""}`.trim()
        : "";

    const nomeArquivo = montarNomeArquivoRelatorioAtividades({
        dependente,
        dataInicio,
        dataFim,
    });

    const linhasCsv = [
        ["Dependente", nomeCompleto || "Não informado"].map(escaparCsv).join(";"),
        ["Intervalo requisitado", `de ${dataInicio || "início"} até ${dataFim || "fim"}`].map(escaparCsv).join(";"),
        ["Gerado em", new Date().toLocaleString("pt-BR")].map(escaparCsv).join(";"),
        "",
        ["Atividade", "Pontuação", "Tempo (s)", "Avaliação", "Data de realização"].map(escaparCsv).join(";"),
    ];

    desempenhos.forEach((item) => {
        const atividadeNome = item.atividade || item.nomeAtividade || item.nome || "";
        const pontuacao = item.pontuacao ?? "";
        const tempo = item.tempoSegundos ?? item.tempo ?? "";
        const avaliacao = item.avaliacaoDesempenho || item.avaliacao || "";
        const dataRealizacao = item.dataRealizacao || item.data
            ? formatarData(item.dataRealizacao || item.data)
            : "";

        linhasCsv.push(
            [atividadeNome, pontuacao, tempo, avaliacao, dataRealizacao]
                .map(escaparCsv)
                .join(";")
        );
    });

    const blob = new Blob(["\uFEFF" + linhasCsv.join("\r\n")], {
        type: "text/csv;charset=utf-8;",
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = nomeArquivo;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
}