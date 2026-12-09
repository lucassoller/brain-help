package com.brain.help.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.medicamento.MedicamentoDTO;
import com.brain.help.model.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.model.enumerated.Frequencia;
import com.brain.help.model.enumerated.Medida;
import com.brain.help.model.enumerated.StatusMedicamento;
import com.brain.help.service.MedicamentoService;
import com.brain.help.util.AlarmSender;
import com.brain.help.util.AppUtils;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaMedicamentoCardActivity extends BaseActivity implements Validator.ValidationListener {

    private MedicamentoResponseDTO medicamentoResponse;
    private MedicamentoDTO medicamentoDTO;

    private final String[] strMedidas = {"mL", "L", "mg", "g", "Gotas", "Comprimidos", "Cápsulas"};
    private final String[] strFrequencias = {
            "4 em 4 horas",
            "6 em 6 horas",
            "8 em 8 horas",
            "12 em 12 horas",
            "Diária",
            "Semanal",
            "Mensal"
    };

    private TextView tvTituloTela;
    private LinearLayout llInfoStatus;
    private TextView tvStatusTratamento;
    private TextView tvProximaDose;
    private TextView tvDicaFoto;
    private ImageView ivFoto;

    @NotEmpty(message = "Nome do medicamento é obrigatório")
    private EditText etNomeMedicamento;
    @NotEmpty(message = "Função é obrigatória")
    private EditText etFuncao;
    private EditText etContraindicacoes;
    private EditText etEfeitosColaterais;
    @NotEmpty(message = "Quantidade é obrigatória")
    private EditText etQuantidade;
    @NotEmpty(message = "Data inicial é obrigatória")
    private EditText etDataInicial;
    @NotEmpty(message = "Hora inicial é obrigatória")
    private EditText etHoraInicial;
    private EditText etDataFinal;
    private EditText etHoraFinal;

    private Spinner spMedidas;
    private Spinner spFrequencias;

    private Button btCadastrar;
    private Button btHabilitarEdicao;
    private Button btExcluir;
    private Button btSalvarEdicao;
    private Button btCancelarEdicao;

    private LinearLayout llAcoesVisualizacao;
    private LinearLayout llAcoesEdicao;

    private boolean modoCadastro = false;
    private boolean editando = false;

    private Validator validator;
    private Bitmap foto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_medicamento_card);
        RetrofitUtils.init(this);
        inicializaComponentes();

        ArrayAdapter<String> adapterMedidas = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, strMedidas);
        spMedidas.setAdapter(adapterMedidas);

        ArrayAdapter<String> adapterFrequencias = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, strFrequencias);
        spFrequencias.setAdapter(adapterFrequencias);

        AppUtils.aplicarMascaraData(etDataInicial);
        AppUtils.aplicarMascaraHora(etHoraInicial);
        AppUtils.aplicarMascaraData(etDataFinal);
        AppUtils.aplicarMascaraHora(etHoraFinal);

        long medicamentoId = getIntent().getLongExtra("medicamentoId", -1L);
        if (medicamentoId != -1L) {
            modoCadastro = false;
            ativarModoVisualizacao();
            carregarMedicamento(medicamentoId);
        } else {
            modoCadastro = true;
            ativarModoCadastro();
        }

        btCadastrar.setOnClickListener(v -> validator.validate());
        btHabilitarEdicao.setOnClickListener(v -> ativarModoEdicao());
        btSalvarEdicao.setOnClickListener(v -> validator.validate());
        btCancelarEdicao.setOnClickListener(v -> {
            foto = null;
            if (medicamentoResponse != null) {
                preencherCampos();
            }
            ativarModoVisualizacao();
        });
        btExcluir.setOnClickListener(v -> confirmarExclusao());

        ivFoto.setOnClickListener(view -> {
            if (modoCadastro || editando) {
                Intent i = ImagePickerUtils.getPickImageIntent(TelaMedicamentoCardActivity.this);
                startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
            }
        });
    }

    private void inicializaComponentes() {
        tvTituloTela = findViewById(R.id.tv_titulo_tela);
        llInfoStatus = findViewById(R.id.ll_info_status);
        tvStatusTratamento = findViewById(R.id.tv_status_tratamento);
        tvProximaDose = findViewById(R.id.tv_proxima_dose);
        tvDicaFoto = findViewById(R.id.tv_dica_foto);
        ivFoto = findViewById(R.id.iv_foto);

        etNomeMedicamento = findViewById(R.id.et_nome_medicamento);
        etFuncao = findViewById(R.id.et_funcao);
        etContraindicacoes = findViewById(R.id.et_contraindicacoes);
        etEfeitosColaterais = findViewById(R.id.et_efeitos_colaterais);
        etQuantidade = findViewById(R.id.et_quantidade);
        etDataInicial = findViewById(R.id.et_data_inicial);
        etHoraInicial = findViewById(R.id.et_hora_inicial);
        etDataFinal = findViewById(R.id.et_data_final);
        etHoraFinal = findViewById(R.id.et_hora_final);

        spMedidas = findViewById(R.id.sp_medidas);
        spFrequencias = findViewById(R.id.sp_frequencias);

        btCadastrar = findViewById(R.id.bt_cadastrar);
        btHabilitarEdicao = findViewById(R.id.bt_habilitar_edicao);
        btExcluir = findViewById(R.id.bt_excluir);
        btSalvarEdicao = findViewById(R.id.bt_salvar_edicao);
        btCancelarEdicao = findViewById(R.id.bt_cancelar_edicao);

        llAcoesVisualizacao = findViewById(R.id.ll_acoes_visualizacao);
        llAcoesEdicao = findViewById(R.id.ll_acoes_edicao);

        validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void carregarMedicamento(Long id) {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        MedicamentoService service = RetrofitUtils.retrofit.create(MedicamentoService.class);
        service.buscarMedicamentoPorId(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MedicamentoResponseDTO> call, Response<MedicamentoResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    medicamentoResponse = response.body();
                    preencherCampos();
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaMedicamentoCardActivity.this, response, "Erro ao carregar medicamento");
                    finish();
                }
            }

            @Override
            public void onFailure(Call<MedicamentoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void ativarModoCadastro() {
        editando = false;
        tvTituloTela.setText("Novo medicamento");
        llInfoStatus.setVisibility(View.GONE);
        tvDicaFoto.setVisibility(View.VISIBLE);
        setCamposEditaveis(true);

        btCadastrar.setVisibility(View.VISIBLE);
        llAcoesVisualizacao.setVisibility(View.GONE);
        llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoVisualizacao() {
        editando = false;
        tvTituloTela.setText("Detalhes do medicamento");
        llInfoStatus.setVisibility(View.VISIBLE);
        tvDicaFoto.setVisibility(View.GONE);
        setCamposEditaveis(false);

        btCadastrar.setVisibility(View.GONE);
        llAcoesVisualizacao.setVisibility(View.VISIBLE);
        llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoEdicao() {
        editando = true;
        tvTituloTela.setText("Editar medicamento");
        llInfoStatus.setVisibility(View.VISIBLE);
        tvDicaFoto.setVisibility(View.VISIBLE);
        setCamposEditaveis(true);

        btCadastrar.setVisibility(View.GONE);
        llAcoesVisualizacao.setVisibility(View.GONE);
        llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        etNomeMedicamento.setEnabled(editavel);
        etFuncao.setEnabled(editavel);
        etContraindicacoes.setEnabled(editavel);
        etEfeitosColaterais.setEnabled(editavel);
        etQuantidade.setEnabled(editavel);
        etDataInicial.setEnabled(editavel);
        etHoraInicial.setEnabled(editavel);
        etDataFinal.setEnabled(editavel);
        etHoraFinal.setEnabled(editavel);
        spMedidas.setEnabled(editavel);
        spFrequencias.setEnabled(editavel);

        etNomeMedicamento.setError(null);
        etFuncao.setError(null);
        etQuantidade.setError(null);
        etDataInicial.setError(null);
        etHoraInicial.setError(null);
        etDataFinal.setError(null);
        etHoraFinal.setError(null);
    }

    private void preencherCampos() {
        AppUtils.carregarImagemBase64(ivFoto, medicamentoResponse.getFoto());

        atualizarCardStatus(medicamentoResponse);

        etNomeMedicamento.setText(medicamentoResponse.getNomeMedicamento());
        etFuncao.setText(medicamentoResponse.getFuncao());
        etContraindicacoes.setText(medicamentoResponse.getContraIndicacoes() != null ? medicamentoResponse.getContraIndicacoes() : "");
        etEfeitosColaterais.setText(medicamentoResponse.getEfeitosColaterais() != null ? medicamentoResponse.getEfeitosColaterais() : "");
        etQuantidade.setText(String.valueOf(medicamentoResponse.getQuantidade()));

        etDataInicial.setText(AppUtils.extrairDataBrDeIso(medicamentoResponse.getDataHoraInicial()));
        etHoraInicial.setText(AppUtils.extrairHoraDeIso(medicamentoResponse.getDataHoraInicial()));

        etDataFinal.setText(AppUtils.extrairDataBrDeIso(medicamentoResponse.getDataHoraFinal()));
        etHoraFinal.setText(AppUtils.extrairHoraDeIso(medicamentoResponse.getDataHoraFinal()));

        if (medicamentoResponse.getMedida() != null) {
            switch (medicamentoResponse.getMedida()) {
                case ML: spMedidas.setSelection(0); break;
                case L: spMedidas.setSelection(1); break;
                case MG: spMedidas.setSelection(2); break;
                case G: spMedidas.setSelection(3); break;
                case GOTAS: spMedidas.setSelection(4); break;
                case COMPRIMIDOS: spMedidas.setSelection(5); break;
                case CAPSULAS: spMedidas.setSelection(6); break;
            }
        }

        if (medicamentoResponse.getFrequencia() != null) {
            switch (medicamentoResponse.getFrequencia()) {
                case A_CADA_4_HORAS: spFrequencias.setSelection(0); break;
                case A_CADA_6_HORAS: spFrequencias.setSelection(1); break;
                case A_CADA_8_HORAS: spFrequencias.setSelection(2); break;
                case A_CADA_12_HORAS: spFrequencias.setSelection(3); break;
                case DIARIA: spFrequencias.setSelection(4); break;
                case SEMANAL: spFrequencias.setSelection(5); break;
                case MENSAL: spFrequencias.setSelection(6); break;
            }
        }
    }

    private void atualizarCardStatus(MedicamentoResponseDTO med) {
        boolean encerrado = med.getStatusMedicamento() == StatusMedicamento.ENCERRADO;
        long proximoMillis = encerrado ? 0L : AlarmSender.calcularProximoDisparoMedicamento(med);

        if (!encerrado && proximoMillis > 0L) {
            tvStatusTratamento.setText("Status: Em andamento");
            SimpleDateFormat sdfBr = new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", new Locale("pt", "BR"));
            tvProximaDose.setVisibility(View.VISIBLE);
            tvProximaDose.setText("Próxima dose: " + sdfBr.format(new Date(proximoMillis)));
        } else {
            tvStatusTratamento.setText("Status: Tratamento encerrado");
            tvProximaDose.setVisibility(View.GONE);
        }
    }

    private String montarIso(EditText etData, EditText etHora, boolean obrigatorio) {
        String dataStr = etData.getText().toString().trim();
        String horaStr = etHora.getText().toString().trim();

        if (!obrigatorio && dataStr.isEmpty()) {
            etHora.setText("");
            return null;
        }

        if (dataStr.isEmpty() && horaStr.isEmpty()) {
            if (obrigatorio) {
                etData.setError("Data obrigatória");
            }
            return null;
        }

        if (dataStr.length() != 10) {
            etData.setError("Data inválida. Use dd/MM/aaaa");
            return "ERRO";
        }

        if (horaStr.isEmpty()) {
            horaStr = obrigatorio ? "08:00" : "23:59";
        } else if (horaStr.length() != 5) {
            etHora.setError("Hora inválida. Use HH:mm");
            return "ERRO";
        }

        String iso = AppUtils.converterDataHoraBrParaIso(dataStr, horaStr);
        if (iso == null) {
            etData.setError("Data ou hora inválida");
            return "ERRO";
        }
        return iso;
    }

    @Override
    public void onValidationSucceeded() {
        int quantidade;
        try {
            quantidade = Integer.parseInt(etQuantidade.getText().toString().trim());
            if (quantidade <= 0) {
                etQuantidade.setError("Quantidade deve ser maior que zero");
                return;
            }
        } catch (NumberFormatException e) {
            etQuantidade.setError("Quantidade inválida");
            return;
        }

        String dataHoraInicialIso = montarIso(etDataInicial, etHoraInicial, true);
        if (dataHoraInicialIso == null || "ERRO".equals(dataHoraInicialIso)) return;

        String dataHoraFinalIso = montarIso(etDataFinal, etHoraFinal, false);
        if ("ERRO".equals(dataHoraFinalIso)) return;

        if (dataHoraFinalIso == null) {
            dataHoraFinalIso = dataHoraInicialIso;
        } else {
            try {
                SimpleDateFormat sdfIso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date ini = sdfIso.parse(dataHoraInicialIso);
                Date fim = sdfIso.parse(dataHoraFinalIso);
                if (ini != null && fim != null && fim.before(ini)) {
                    Toast.makeText(this, "A data final não pode ser anterior à data inicial", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (ParseException ignored) {
            }
        }

        medicamentoDTO = new MedicamentoDTO();
        medicamentoDTO.setNomeMedicamento(etNomeMedicamento.getText().toString().trim());
        medicamentoDTO.setFuncao(etFuncao.getText().toString().trim());

        String contra = etContraindicacoes.getText().toString().trim();
        medicamentoDTO.setContraIndicacoes(contra.isEmpty() ? null : contra);

        String efeitos = etEfeitosColaterais.getText().toString().trim();
        medicamentoDTO.setEfeitosColaterais(efeitos.isEmpty() ? null : efeitos);

        medicamentoDTO.setQuantidade(quantidade);
        medicamentoDTO.setDataHoraInicial(dataHoraInicialIso);
        medicamentoDTO.setDataHoraFinal(dataHoraFinalIso);
        medicamentoDTO.setMedida(obterMedidaSelecionada());
        medicamentoDTO.setFrequencia(obterFrequenciaSelecionada());

        if (foto != null) {
            medicamentoDTO.setFoto(AppUtils.bitmapParaBase64(foto));
        } else if (!modoCadastro && medicamentoResponse != null) {
            medicamentoDTO.setFoto(medicamentoResponse.getFoto());
        } else {
            medicamentoDTO.setFoto(null);
        }

        if (modoCadastro) {
            cadastrar();
        } else {
            editar();
        }
    }

    private Medida obterMedidaSelecionada() {
        switch (spMedidas.getSelectedItemPosition()) {
            case 0: return Medida.ML;
            case 1: return Medida.L;
            case 2: return Medida.MG;
            case 3: return Medida.G;
            case 4: return Medida.GOTAS;
            case 5: return Medida.COMPRIMIDOS;
            case 6: return Medida.CAPSULAS;
            default: return Medida.COMPRIMIDOS;
        }
    }

    private Frequencia obterFrequenciaSelecionada() {
        switch (spFrequencias.getSelectedItemPosition()) {
            case 0: return Frequencia.A_CADA_4_HORAS;
            case 1: return Frequencia.A_CADA_6_HORAS;
            case 2: return Frequencia.A_CADA_8_HORAS;
            case 3: return Frequencia.A_CADA_12_HORAS;
            case 4: return Frequencia.DIARIA;
            case 5: return Frequencia.SEMANAL;
            case 6: return Frequencia.MENSAL;
            default: return Frequencia.DIARIA;
        }
    }

    @Override
    public void onValidationFailed(List<ValidationError> errors) {
        for (ValidationError erro : errors) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if (componente instanceof EditText) {
                ((EditText) componente).setError(mensagem);
            } else {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cadastrar() {
        MedicamentoService service = RetrofitUtils.retrofit.create(MedicamentoService.class);
        service.cadastrarMedicamento(medicamentoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MedicamentoResponseDTO> call, Response<MedicamentoResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AlarmSender.agendarMedicamento(TelaMedicamentoCardActivity.this, response.body());
                    Toast.makeText(getApplicationContext(), "Cadastro concluído!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaMedicamentoCardActivity.this, response, "Erro ao cadastrar medicamento");
                }
            }

            @Override
            public void onFailure(Call<MedicamentoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar() {
        if (medicamentoResponse == null || medicamentoResponse.getId() == null) return;

        MedicamentoService service = RetrofitUtils.retrofit.create(MedicamentoService.class);
        service.editarMedicamento(medicamentoResponse.getId(), medicamentoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MedicamentoResponseDTO> call, Response<MedicamentoResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    medicamentoResponse = response.body();
                    foto = null;
                    AlarmSender.agendarMedicamento(TelaMedicamentoCardActivity.this, medicamentoResponse);
                    preencherCampos();
                    ativarModoVisualizacao();
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                } else {
                    AppUtils.exibirErroApi(TelaMedicamentoCardActivity.this, response, "Erro ao editar medicamento");
                }
            }

            @Override
            public void onFailure(Call<MedicamentoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir medicamento")
                .setMessage("Tem certeza que deseja excluir este medicamento?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        if (medicamentoResponse == null || medicamentoResponse.getId() == null) return;

        Long id = medicamentoResponse.getId();
        MedicamentoService service = RetrofitUtils.retrofit.create(MedicamentoService.class);
        service.deletarMedicamento(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    AlarmSender.cancelarMedicamento(TelaMedicamentoCardActivity.this, id);
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaMedicamentoCardActivity.this, response, "Erro ao excluir medicamento");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ImagePickerUtils.PICK_FOTO_FROM_AVATAR && resultCode == RESULT_OK) {
            try {
                File f = ImagePickerUtils.parseReturningDataToFile(data, this);
                Bitmap bmp = BitmapUtils.getCompressor(this).compressToBitmap(f);
                foto = bmp;
                ivFoto.setImageBitmap(bmp);
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
}