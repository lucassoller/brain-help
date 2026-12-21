import { useEffect, useState } from "react";

function EnderecoCard({
                          register,
                          setValue,
                          watch,
                          erros = {},
                          disabled = false,
                          prefixo = "enderecoConsultorio",
                          cidadesExternas = null,
                          onCidadesChange,
                          labelGrupo = "Local de trabalho",
                          cepPlaceholderInativo = "Sem CEP",
                          complementoPlaceholderInativo = "Sem complemento",
                          layout = "cadastro", // "cadastro" | "perfil"
                      }) {
    const [estados, setEstados] = useState([]);
    const [cidadesLocais, setCidadesLocais] = useState([]);
    const [buscandoCep, setBuscandoCep] = useState(false);

    const campoEstado = `${prefixo}.estado`;
    const campoCidade = `${prefixo}.cidade`;
    const campoCep = `${prefixo}.cep`;
    const campoBairro = `${prefixo}.bairro`;
    const campoLogradouro = `${prefixo}.logradouro`;
    const campoNumero = `${prefixo}.numero`;
    const campoComplemento = `${prefixo}.complemento`;

    const estadoSelecionado = watch(campoEstado);
    const cidades = cidadesExternas ?? cidadesLocais;

    function atualizarCidades(lista) {
        if (onCidadesChange) {
            onCidadesChange(lista);
        } else {
            setCidadesLocais(lista);
        }
    }

    function setErroCampo(campo, msg) {
        if (typeof erros === "object" && erros.__setErroCampo) {
            erros.__setErroCampo(campo, msg);
        }
    }

    useEffect(() => {
        let ativo = true;

        async function carregarEstados() {
            try {
                const res = await fetch(
                    "https://servicodados.ibge.gov.br/api/v1/localidades/estados?orderBy=nome"
                );
                const data = await res.json();
                if (ativo) {
                    setEstados(data);
                }
            } catch {
                // ignora falha silenciosa
            }
        }

        carregarEstados();
        return () => {
            ativo = false;
        };
    }, []);

    useEffect(() => {
        if (cidadesExternas !== null) return;
        if (disabled) return;

        if (!estadoSelecionado) {
            setCidadesLocais([]);
            return;
        }

        let ativo = true;

        async function carregarCidades() {
            try {
                const res = await fetch(
                    `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${estadoSelecionado}/municipios?orderBy=nome`
                );
                const data = await res.json();
                if (ativo) {
                    setCidadesLocais(data);
                }
            } catch {
                if (ativo) {
                    setCidadesLocais([]);
                }
            }
        }

        carregarCidades();
        return () => {
            ativo = false;
        };
    }, [estadoSelecionado, disabled, cidadesExternas]);

    async function handleCepChange(e) {
        const apenasNumeros = e.target.value.replace(/\D/g, "").slice(0, 8);
        const cepFormatado =
            apenasNumeros.length > 5
                ? `${apenasNumeros.slice(0, 5)}-${apenasNumeros.slice(5)}`
                : apenasNumeros;

        setValue(campoCep, cepFormatado);

        if (apenasNumeros.length !== 8) return;

        setBuscandoCep(true);
        try {
            const res = await fetch(`https://viacep.com.br/ws/${apenasNumeros}/json/`);
            const data = await res.json();

            if (data.erro) {
                setErroCampo(campoCep, "CEP não encontrado");
                return;
            }

            if (erros.__limparErroCampo) {
                erros.__limparErroCampo(campoCep);
            }

            setValue(campoLogradouro, data.logradouro || "");
            setValue(campoBairro, data.bairro || "");
            setValue(campoEstado, data.uf || "");

            if (data.uf) {
                const resCidades = await fetch(
                    `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${data.uf}/municipios?orderBy=nome`
                );
                const listaCidades = await resCidades.json();
                atualizarCidades(listaCidades);
                setValue(campoCidade, data.localidade || "");
            }
        } catch {
            setErroCampo(campoCep, "Erro ao consultar CEP");
        } finally {
            setBuscandoCep(false);
        }
    }

    const isPerfil = layout === "perfil";

    const labelClass = isPerfil ? "perfil-group-label" : "info-label";
    const rowClass = isPerfil ? "perfil-row" : "info-combo";
    const fieldClass = isPerfil ? "perfil-field" : "field-wrapper";
    const inputBaseClass = isPerfil ? "perfil-input" : "info-input";
    const selectClass = isPerfil ? "perfil-input" : "info-input info-select";
    const erroClass = isPerfil ? "perfil-field-error" : "field-error";

    const cepPlaceholder = disabled
        ? cepPlaceholderInativo
        : buscandoCep
            ? "Buscando CEP..."
            : "CEP";

    const complementoPlaceholder = disabled
        ? complementoPlaceholderInativo
        : "Complemento";

    return (
        <>
            <div className={labelClass}>{labelGrupo}</div>

            <div className={rowClass}>
                <div className={fieldClass}>
                    <input
                        type="text"
                        inputMode="numeric"
                        maxLength={9}
                        disabled={disabled}
                        placeholder={cepPlaceholder}
                        className={`${inputBaseClass} ${erros[campoCep] ? "input-error" : ""}`}
                        {...register(campoCep, {
                            onChange: handleCepChange,
                        })}
                    />
                    {erros[campoCep] && (
                        <small className={erroClass}>{erros[campoCep]}</small>
                    )}
                </div>

                <div className={fieldClass}>
                    <select
                        disabled={disabled}
                        className={`${selectClass} ${erros[campoEstado] ? "input-error" : ""}`}
                        {...register(campoEstado, {
                            onChange: () => {
                                setValue(campoCidade, "");
                            },
                        })}
                    >
                        <option value="">Estado *</option>
                        {estados.map((uf) => (
                            <option key={uf.id} value={uf.sigla}>
                                {uf.nome} ({uf.sigla})
                            </option>
                        ))}
                    </select>
                    {erros[campoEstado] && (
                        <small className={erroClass}>{erros[campoEstado]}</small>
                    )}
                </div>
            </div>

            <div className={rowClass}>
                <div className={fieldClass}>
                    <select
                        disabled={disabled || !estadoSelecionado}
                        className={`${selectClass} ${erros[campoCidade] ? "input-error" : ""}`}
                        {...register(campoCidade)}
                    >
                        <option value="">
                            {estadoSelecionado ? "Cidade *" : "Selecione o estado primeiro"}
                        </option>
                        {cidades.map((cidade) => (
                            <option key={cidade.id} value={cidade.nome}>
                                {cidade.nome}
                            </option>
                        ))}
                    </select>
                    {erros[campoCidade] && (
                        <small className={erroClass}>{erros[campoCidade]}</small>
                    )}
                </div>

                <div className={fieldClass}>
                    <input
                        type="text"
                        placeholder="Bairro *"
                        disabled={disabled}
                        className={`${inputBaseClass} ${erros[campoBairro] ? "input-error" : ""}`}
                        {...register(campoBairro)}
                    />
                    {erros[campoBairro] && (
                        <small className={erroClass}>{erros[campoBairro]}</small>
                    )}
                </div>
            </div>

            <div className={isPerfil ? `${rowClass} perfil-row-endereco` : rowClass}>
                <div className={isPerfil ? fieldClass : `${fieldClass} logradouro-wrap`}>
                    <input
                        type="text"
                        placeholder="Logradouro *"
                        disabled={disabled}
                        className={`${isPerfil ? "" : "info-logradouro "}${inputBaseClass} ${
                            erros[campoLogradouro] ? "input-error" : ""
                        }`}
                        {...register(campoLogradouro)}
                    />
                    {erros[campoLogradouro] && (
                        <small className={erroClass}>{erros[campoLogradouro]}</small>
                    )}
                </div>

                <div className={isPerfil ? fieldClass : `${fieldClass} numero-wrap`}>
                    <input
                        type="number"
                        min={1}
                        placeholder="Número *"
                        disabled={disabled}
                        className={`${isPerfil ? "" : "info-numero "}${inputBaseClass} ${
                            erros[campoNumero] ? "input-error" : ""
                        }`}
                        onKeyDown={(e) => {
                            if (["-", "+", "e", "E", ".", ","].includes(e.key)) {
                                e.preventDefault();
                            }
                        }}
                        {...register(campoNumero, {
                            onChange: (e) => {
                                e.target.value = e.target.value
                                    .replace(/\D/g, "")
                                    .slice(0, 6);
                            },
                        })}
                    />
                    {erros[campoNumero] && (
                        <small className={erroClass}>{erros[campoNumero]}</small>
                    )}
                </div>
            </div>

            <div className={isPerfil ? rowClass : rowClass}>
                <div className={fieldClass}>
                    <input
                        type="text"
                        placeholder={complementoPlaceholder}
                        disabled={disabled}
                        className={`${inputBaseClass} ${
                            erros[campoComplemento] ? "input-error" : ""
                        }`}
                        {...register(campoComplemento)}
                    />
                    {erros[campoComplemento] && (
                        <small className={erroClass}>{erros[campoComplemento]}</small>
                    )}
                </div>
            </div>
        </>
    );
}

export default EnderecoCard;