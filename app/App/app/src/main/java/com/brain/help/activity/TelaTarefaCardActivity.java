package com.brain.help.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.tarefa.TarefaDTO;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;
import com.brain.help.model.enumerated.StatusTarefa;
import com.brain.help.service.TarefaService;
import com.brain.help.util.AlarmSender;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaTarefaCardActivity extends BaseActivity implements Validator.ValidationListener {

    private TarefaResponseDTO tarefaResponse;
    private TarefaDTO tarefaDTO;

    private TextView tvTituloTela;
    private LinearLayout llInfoStatus;
    private TextView tvStatusTarefa;
    private LinearLayout llDatasTarefa;
    private LinearLayout llDataFinalizacao;
    private EditText etDataCriacao;
    private EditText etDataFinalizacao;

    @NotEmpty(message = "O título da tarefa é obrigatório")
    private EditText etTarefa;

    private EditText etDescricao;
    private EditText etDataPrevista;
    private EditText etHoraPrevista;

    private Button btConcluirTarefa;
    private Button btReabrirTarefa;
    private Button btCadastrar;
    private Button btHabilitarEdicao;
    private Button btExcluir;
    private Button btSalvarEdicao;
    private Button btCancelarEdicao;

    private LinearLayout llAcoesVisualizacao;
    private LinearLayout llAcoesEdicao;

    private boolean modoCadastro = false;
    private Validator validator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_tarefa_card);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        AppUtils.aplicarMascaraData(this.etDataPrevista);
        AppUtils.aplicarMascaraHora(this.etHoraPrevista);

        long tarefaId = getIntent().getLongExtra("tarefaId", -1L);
        if (tarefaId != -1L) {
            this.modoCadastro = false;
            this.ativarModoVisualizacao();
            this.carregarTarefa(tarefaId);
        } else {
            this.modoCadastro = true;
            this.ativarModoCadastro();
        }

        this.btConcluirTarefa.setOnClickListener(v -> confirmarConclusao());
        this.btReabrirTarefa.setOnClickListener(v -> confirmarReabertura());
        this.btCadastrar.setOnClickListener(v -> validator.validate());
        this.btHabilitarEdicao.setOnClickListener(v -> ativarModoEdicao());
        this.btSalvarEdicao.setOnClickListener(v -> validator.validate());
        this.btCancelarEdicao.setOnClickListener(v -> {
            if (this.tarefaResponse != null) {
                this.preencherCampos();
            }
            this.ativarModoVisualizacao();
        });
        this.btExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    private void inicializaComponentes() {
        this.tvTituloTela = findViewById(R.id.tv_titulo_tela);
        this.llInfoStatus = findViewById(R.id.ll_info_status);
        this.tvStatusTarefa = findViewById(R.id.tv_status_tarefa);
        this.llDatasTarefa = findViewById(R.id.ll_datas_tarefa);
        this.llDataFinalizacao = findViewById(R.id.ll_data_finalizacao);
        this.etDataCriacao = findViewById(R.id.et_data_criacao);
        this.etDataFinalizacao = findViewById(R.id.et_data_finalizacao);

        this.etTarefa = findViewById(R.id.et_tarefa);
        this.etDescricao = findViewById(R.id.et_descricao);
        this.etDataPrevista = findViewById(R.id.et_data_prevista);
        this.etHoraPrevista = findViewById(R.id.et_hora_prevista);

        this.btConcluirTarefa = findViewById(R.id.bt_concluir_tarefa);
        this.btReabrirTarefa = findViewById(R.id.bt_reabrir_tarefa);
        this.btCadastrar = findViewById(R.id.bt_cadastrar);
        this.btHabilitarEdicao = findViewById(R.id.bt_habilitar_edicao);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.btSalvarEdicao = findViewById(R.id.bt_salvar_edicao);
        this.btCancelarEdicao = findViewById(R.id.bt_cancelar_edicao);

        this.llAcoesVisualizacao = findViewById(R.id.ll_acoes_visualizacao);
        this.llAcoesEdicao = findViewById(R.id.ll_acoes_edicao);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void carregarTarefa(Long id) {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.buscarTarefaPorId(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tarefaResponse = response.body();
                    preencherCampos();
                    atualizarBotoesVisualizacao();
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao carregar tarefa");
                    finish();
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void ativarModoCadastro() {
        this.tvTituloTela.setText("Nova tarefa");
        this.llInfoStatus.setVisibility(View.GONE);
        this.llDatasTarefa.setVisibility(View.GONE);
        this.setCamposEditaveis(true);

        this.btConcluirTarefa.setVisibility(View.GONE);
        this.btReabrirTarefa.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.VISIBLE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoVisualizacao() {
        this.tvTituloTela.setText("Detalhes da tarefa");
        this.llInfoStatus.setVisibility(View.VISIBLE);
        this.llDatasTarefa.setVisibility(View.VISIBLE);
        this.setCamposEditaveis(false);

        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.VISIBLE);
        this.llAcoesEdicao.setVisibility(View.GONE);
        this.atualizarBotoesVisualizacao();
    }

    private void ativarModoEdicao() {
        this.tvTituloTela.setText("Editar tarefa");
        this.setCamposEditaveis(true);

        this.btConcluirTarefa.setVisibility(View.GONE);
        this.btReabrirTarefa.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void atualizarBotoesVisualizacao() {
        if (tarefaResponse == null) {
            this.btConcluirTarefa.setVisibility(View.GONE);
            this.btReabrirTarefa.setVisibility(View.GONE);
            this.btHabilitarEdicao.setVisibility(View.GONE);
            return;
        }

        boolean concluida = tarefaResponse.getStatusTarefa() == StatusTarefa.CONCLUIDA;
        this.btConcluirTarefa.setVisibility(concluida ? View.GONE : View.VISIBLE);
        this.btReabrirTarefa.setVisibility(concluida ? View.VISIBLE : View.GONE);
        this.btHabilitarEdicao.setVisibility(concluida ? View.GONE : View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        this.etTarefa.setEnabled(editavel);
        this.etDescricao.setEnabled(editavel);
        this.etDataPrevista.setEnabled(editavel);
        this.etHoraPrevista.setEnabled(editavel);

        this.etDataCriacao.setEnabled(false);
        this.etDataFinalizacao.setEnabled(false);

        this.etTarefa.setError(null);
        this.etDescricao.setError(null);
        this.etDataPrevista.setError(null);
        this.etHoraPrevista.setError(null);
    }

    private void preencherCampos() {
        this.etTarefa.setText(tarefaResponse.getTarefa());
        this.etDescricao.setText(tarefaResponse.getDescricao() != null ? tarefaResponse.getDescricao() : "");

        String dataPrev = AppUtils.extrairDataBrDeIso(tarefaResponse.getDataPrevista());
        String horaPrev = AppUtils.extrairHoraDeIso(tarefaResponse.getDataPrevista());
        this.etDataPrevista.setText(dataPrev);
        this.etHoraPrevista.setText(horaPrev);

        StatusTarefa status = tarefaResponse.getStatusTarefa();
        if (status == StatusTarefa.CONCLUIDA) {
            this.tvStatusTarefa.setText("Status: Concluída");
        } else if (status == StatusTarefa.ATRASADA) {
            this.tvStatusTarefa.setText("Status: Atrasada");
        } else {
            this.tvStatusTarefa.setText("Status: Pendente");
        }

        String dataCriacao = AppUtils.formatarDataHoraIso(tarefaResponse.getDataCriacao());
        this.etDataCriacao.setText(dataCriacao.isEmpty() ? "-" : dataCriacao);

        if (status == StatusTarefa.CONCLUIDA && tarefaResponse.getDataFinalizacao() != null) {
            this.llDataFinalizacao.setVisibility(View.VISIBLE);
            this.etDataFinalizacao.setText(AppUtils.formatarDataHoraIso(tarefaResponse.getDataFinalizacao()));
        } else {
            this.llDataFinalizacao.setVisibility(View.GONE);
            this.etDataFinalizacao.setText("");
        }
    }

    @Override
    public void onValidationSucceeded() {
        String dataTexto = etDataPrevista.getText().toString().trim();
        String horaTexto = etHoraPrevista.getText().toString().trim();
        String dataPrevistaIso = null;

        if (!dataTexto.isEmpty() || !horaTexto.isEmpty()) {
            if (dataTexto.isEmpty()) {
                etDataPrevista.setError("Informe a data prevista");
                return;
            }
            if (horaTexto.isEmpty()) {
                etHoraPrevista.setError("Informe a hora prevista");
                return;
            }
            dataPrevistaIso = AppUtils.converterDataHoraBrParaIso(dataTexto, horaTexto);
            if (dataPrevistaIso == null) {
                etDataPrevista.setError("Data ou hora inválida");
                return;
            }
        }

        tarefaDTO = new TarefaDTO();
        tarefaDTO.setTarefa(etTarefa.getText().toString().trim());
        tarefaDTO.setDataPrevista(dataPrevistaIso);

        String descricao = etDescricao.getText().toString().trim();
        tarefaDTO.setDescricao(descricao.isEmpty() ? null : descricao);

        if (modoCadastro) {
            this.cadastrar();
        } else {
            this.editar();
        }
    }

    @Override
    public void onValidationFailed(List<ValidationError> errors) {
        for (ValidationError erro : errors) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if (componente instanceof EditText) {
                ((EditText) componente).setError(mensagem);
            }
        }
    }

    private void cadastrar() {
        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.cadastrarTarefa(tarefaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        AlarmSender.agendarTarefa(TelaTarefaCardActivity.this, response.body());
                    }
                    Toast.makeText(getApplicationContext(), "Tarefa cadastrada!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao cadastrar tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar() {
        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.editarTarefa(tarefaResponse.getId(), tarefaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        tarefaResponse = response.body();
                        AlarmSender.agendarTarefa(TelaTarefaCardActivity.this, tarefaResponse);
                    }
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao editar tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarConclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Concluir tarefa")
                .setMessage("Deseja marcar esta tarefa como concluída?")
                .setPositiveButton("Concluir", (dialog, which) -> finalizarTarefa())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void finalizarTarefa() {
        if (tarefaResponse == null || tarefaResponse.getId() == null) return;

        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.finalizarTarefa(tarefaResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    AlarmSender.cancelarTarefa(TelaTarefaCardActivity.this, tarefaResponse.getId());
                    Toast.makeText(getApplicationContext(), "Tarefa concluída!", Toast.LENGTH_SHORT).show();
                    if (response.body() != null) {
                        tarefaResponse = response.body();
                    }
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao concluir tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarReabertura() {
        new AlertDialog.Builder(this)
                .setTitle("Reabrir tarefa")
                .setMessage("Deseja reabrir esta tarefa como pendente?")
                .setPositiveButton("Reabrir", (dialog, which) -> reabrirTarefa())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void reabrirTarefa() {
        if (tarefaResponse == null || tarefaResponse.getId() == null) return;

        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.reabrirTarefa(tarefaResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Tarefa reaberta!", Toast.LENGTH_SHORT).show();
                    if (response.body() != null) {
                        tarefaResponse = response.body();
                        AlarmSender.agendarTarefa(TelaTarefaCardActivity.this, tarefaResponse);
                    }
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao reabrir tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir tarefa")
                .setMessage("Tem certeza que deseja excluir esta tarefa?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        if (tarefaResponse == null || tarefaResponse.getId() == null) return;
        final Long idExcluido = tarefaResponse.getId();

        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.deletarTarefa(idExcluido).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    AlarmSender.cancelarTarefa(TelaTarefaCardActivity.this, idExcluido);
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaTarefaCardActivity.this, response, "Erro ao excluir tarefa");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}