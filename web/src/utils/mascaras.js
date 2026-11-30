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