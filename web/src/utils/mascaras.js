

export function formatarTelefone(telefone) {
    if (!telefone) return "-";
    const nums = telefone.replace(/\D/g, "");
    if (nums.length === 11) {
        return nums.replace(/(\d{2})(\d{5})(\d{4})/, "($1) $2-$3");
    }
    if (nums.length === 10) {
        return nums.replace(/(\d{2})(\d{4})(\d{4})/, "($1) $2-$3");
    }
    return telefone;
}

export function formatarData(dataStr) {
    if (!dataStr) return "-";

    const partes = dataStr.split("T")[0].split("-");
    if (partes.length === 3) {
        const [ano, mes, dia] = partes;
        return `${dia}/${mes}/${ano}`;
    }
    return dataStr;
}

export function formatarDataHora(dataStr) {
    if (!dataStr) return "-";

    const [dataParte, horaParte] = dataStr.split(/[T ]/);
    const partesData = dataParte ? dataParte.split("-") : [];

    if (partesData.length === 3) {
        const [ano, mes, dia] = partesData;
        const dataFormatada = `${dia}/${mes}/${ano}`;

        if (horaParte) {
            const [hora, minuto] = horaParte.split(":");
            if (hora && minuto) {
                return `${dataFormatada} ${hora}:${minuto}`;
            }
        }

        return dataFormatada;
    }

    return dataStr;
}

export function formatarTempo(tempoSegundos) {
    if (tempoSegundos === null || tempoSegundos === undefined) {
        return "-";
    }
    const min = Math.floor(tempoSegundos / 60);
    const seg = tempoSegundos % 60;

    const textoMin = `${min} ${min === 1 ? "minuto" : "minutos"}`;
    const textoSeg = `${seg} ${seg === 1 ? "segundo" : "segundos"}`;

    if (min > 0 && seg > 0) {
        return `${textoMin} e ${textoSeg}`;
    }
    if (min > 0) {
        return textoMin;
    }
    return textoSeg;
}

export function calcularIdade(dataNascimento) {
    if (!dataNascimento) return "-";
    const partes = dataNascimento.split("T")[0].split("-");
    if (partes.length !== 3) return "-";

    const [ano, mes, dia] = partes.map(Number);
    const hoje = new Date();
    let idade = hoje.getFullYear() - ano;

    const mesAtual = hoje.getMonth() + 1;
    const diaAtual = hoje.getDate();

    if (mesAtual < mes || (mesAtual === mes && diaAtual < dia)) {
        idade--;
    }

    return idade >= 0 ? `${idade} anos` : "-";
}

export function formatarSrcFoto(foto) {
    if (!foto) return "";
    if (foto.startsWith("http") || foto.startsWith("data:")) {
        return foto;
    }
    return `data:image/jpeg;base64,${foto}`;
}
export function formatarEndereco(endereco) {
    if (!endereco) return "Não informado";
    if (typeof endereco === "string") return endereco;

    const { logradouro, numero, bairro, cidade, estado } = endereco;
    const partes = [
        logradouro,
        numero ? `${numero}` : null,
        bairro,
        cidade && estado ? `${cidade} - ${estado}` : cidade || estado,
    ].filter(Boolean);

    return partes.length > 0 ? partes.join(", ") : "Não informado";
}