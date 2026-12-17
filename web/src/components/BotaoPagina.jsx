import "./BotaoPagina.css";

const MAX_NUMEROS_VISIVEIS = 3;

function obterJanelaPaginas(paginaAtual, totalPaginas) {
    if (totalPaginas <= 0) {
        return [];
    }

    const quantidade = Math.min(MAX_NUMEROS_VISIVEIS, totalPaginas);
    const metadeEsquerda = Math.floor((quantidade - 1) / 2);

    let inicio = paginaAtual - metadeEsquerda;
    let fim = inicio + quantidade - 1;

    if (inicio < 0) {
        inicio = 0;
        fim = quantidade - 1;
    }

    if (fim >= totalPaginas) {
        fim = totalPaginas - 1;
        inicio = Math.max(0, fim - quantidade + 1);
    }

    const paginas = [];
    for (let i = inicio; i <= fim; i++) {
        paginas.push(i);
    }
    return paginas;
}

function BotaoPagina({ paginaAtual, totalPaginas, onMudarPagina }) {
    if (!totalPaginas || totalPaginas <= 1) {
        return null;
    }

    function irParaPagina(novaPagina) {
        if (novaPagina < 0 || novaPagina >= totalPaginas || novaPagina === paginaAtual) {
            return;
        }
        onMudarPagina(novaPagina);
    }

    const paginasVisiveis = obterJanelaPaginas(paginaAtual, totalPaginas);
    const ultimaPagina = totalPaginas - 1;
    const mostrarPrimeiro = paginasVisiveis.length > 0 && paginasVisiveis[0] > 0;
    const mostrarUltimo =
        paginasVisiveis.length > 0 &&
        paginasVisiveis[paginasVisiveis.length - 1] < ultimaPagina;

    return (
        <div className="paginacao-container">
            <span className="paginacao-info">
                Página {paginaAtual + 1} de {totalPaginas}
            </span>

            <div className="paginacao-botoes">
                <button
                    type="button"
                    className="paginacao-btn"
                    disabled={paginaAtual === 0}
                    onClick={() => irParaPagina(paginaAtual - 1)}
                >
                    ← Anterior
                </button>

                {mostrarPrimeiro && (
                    <>
                        <button
                            type="button"
                            className={`paginacao-btn ${
                                paginaAtual === 0 ? "active" : ""
                            }`}
                            onClick={() => irParaPagina(0)}
                        >
                            1
                        </button>
                        {paginasVisiveis[0] > 1 && (
                            <span className="paginacao-ellipsis">...</span>
                        )}
                    </>
                )}

                {paginasVisiveis.map((numPagina) => (
                    <button
                        key={numPagina}
                        type="button"
                        className={`paginacao-btn ${
                            numPagina === paginaAtual ? "active" : ""
                        }`}
                        onClick={() => irParaPagina(numPagina)}
                    >
                        {numPagina + 1}
                    </button>
                ))}

                {mostrarUltimo && (
                    <>
                        {paginasVisiveis[paginasVisiveis.length - 1] <
                            ultimaPagina - 1 && (
                                <span className="paginacao-ellipsis">...</span>
                            )}
                        <button
                            type="button"
                            className={`paginacao-btn ${
                                paginaAtual === ultimaPagina ? "active" : ""
                            }`}
                            onClick={() => irParaPagina(ultimaPagina)}
                        >
                            {totalPaginas}
                        </button>
                    </>
                )}

                <button
                    type="button"
                    className="paginacao-btn"
                    disabled={paginaAtual >= ultimaPagina}
                    onClick={() => irParaPagina(paginaAtual + 1)}
                >
                    Próxima →
                </button>
            </div>
        </div>
    );
}

export default BotaoPagina;