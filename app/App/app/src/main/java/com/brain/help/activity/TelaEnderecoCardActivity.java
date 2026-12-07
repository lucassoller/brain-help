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
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.model.dto.endereco.EnderecoResponseDTO;
import com.brain.help.service.EnderecoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import com.mobsandgeeks.saripaar.annotation.Select;

import java.io.File;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaEnderecoCardActivity extends BaseActivity implements Validator.ValidationListener {

    private EnderecoResponseDTO enderecoResponse;
    private EnderecoDTO enderecoDTO;

    private final String[] strEstados = {
            "AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MT", "MS",
            "PA", "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RS", "RR", "SC", "SE", "SP", "TO"
    };

    private TextView tvTituloTela;
    private TextView tvBadgePrincipal;
    private TextView tvDicaFoto;

    @NotEmpty(message = "Título é obrigatório")
    private EditText etTitulo;

    @NotEmpty(message = "Logradouro é obrigatório")
    private EditText etLogradouro;

    @NotEmpty(message = "Número é obrigatório")
    private EditText etNumero;

    private EditText etComplemento;

    @NotEmpty(message = "Cidade é obrigatória")
    private EditText etCidade;

    @NotEmpty(message = "Bairro é obrigatório")
    private EditText etBairro;

    private EditText etCep;

    @Select(message = "Estado é obrigatório")
    private Spinner spEstados;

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
    private ImageView ivFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_endereco_card);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, strEstados);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.spEstados.setAdapter(adapter);

        AppUtils.aplicarMascaraCep(this.etCep);

        long enderecoId = getIntent().getLongExtra("enderecoId", -1L);
        if (enderecoId != -1L) {
            this.modoCadastro = false;
            this.ativarModoVisualizacao();
            this.carregarEndereco(enderecoId);
        } else {
            this.modoCadastro = true;
            this.ativarModoCadastro();
        }

        this.btCadastrar.setOnClickListener(v -> validator.validate());
        this.btHabilitarEdicao.setOnClickListener(v -> ativarModoEdicao());
        this.btSalvarEdicao.setOnClickListener(v -> validator.validate());
        this.btCancelarEdicao.setOnClickListener(v -> {
            this.foto = null;
            if (this.enderecoResponse != null) {
                this.preencherCampos();
            }
            this.ativarModoVisualizacao();
        });
        this.btExcluir.setOnClickListener(v -> confirmarExclusao());

        this.ivFoto.setOnClickListener(view -> {
            if (modoCadastro || editando) {
                Intent i = ImagePickerUtils.getPickImageIntent(TelaEnderecoCardActivity.this);
                startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
            }
        });
    }

    private void inicializaComponentes() {
        this.tvTituloTela = findViewById(R.id.tv_titulo_tela);
        this.tvBadgePrincipal = findViewById(R.id.tv_badge_principal);
        this.tvDicaFoto = findViewById(R.id.tv_dica_foto);

        this.etTitulo = findViewById(R.id.et_titulo);
        this.etLogradouro = findViewById(R.id.et_logradouro);
        this.etNumero = findViewById(R.id.et_numero);
        this.etComplemento = findViewById(R.id.et_complemento);
        this.etCidade = findViewById(R.id.et_cidade);
        this.etBairro = findViewById(R.id.et_bairro);
        this.etCep = findViewById(R.id.et_cep);
        this.spEstados = findViewById(R.id.sp_estados);

        this.btCadastrar = findViewById(R.id.bt_cadastrar);
        this.btHabilitarEdicao = findViewById(R.id.bt_habilitar_edicao);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.btSalvarEdicao = findViewById(R.id.bt_salvar_edicao);
        this.btCancelarEdicao = findViewById(R.id.bt_cancelar_edicao);

        this.llAcoesVisualizacao = findViewById(R.id.ll_acoes_visualizacao);
        this.llAcoesEdicao = findViewById(R.id.ll_acoes_edicao);
        this.ivFoto = findViewById(R.id.iv_foto);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void carregarEndereco(Long id) {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.buscarEnderecoPorId(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<EnderecoResponseDTO> call, Response<EnderecoResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    enderecoResponse = response.body();
                    preencherCampos();
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaEnderecoCardActivity.this, response, "Erro ao carregar endereço");
                    finish();
                }
            }

            @Override
            public void onFailure(Call<EnderecoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void ativarModoCadastro() {
        this.editando = false;
        this.tvTituloTela.setText("Novo endereço");
        this.tvBadgePrincipal.setVisibility(View.GONE);
        this.tvDicaFoto.setVisibility(View.VISIBLE);
        this.setCamposEditaveis(true);

        this.btCadastrar.setVisibility(View.VISIBLE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoVisualizacao() {
        this.editando = false;
        this.tvTituloTela.setText("Detalhes do endereço");
        this.tvDicaFoto.setVisibility(View.GONE);
        this.setCamposEditaveis(false);

        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.VISIBLE);
        this.llAcoesEdicao.setVisibility(View.GONE);

        boolean ehPrincipal = enderecoResponse != null && enderecoResponse.isPrincipal();
        this.tvBadgePrincipal.setVisibility(ehPrincipal ? View.VISIBLE : View.GONE);
        this.btExcluir.setVisibility(ehPrincipal ? View.GONE : View.VISIBLE);
    }

    private void ativarModoEdicao() {
        this.editando = true;
        this.tvTituloTela.setText("Editar endereço");
        this.tvDicaFoto.setVisibility(View.VISIBLE);
        this.setCamposEditaveis(true);

        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        this.etTitulo.setEnabled(editavel);
        this.etLogradouro.setEnabled(editavel);
        this.etNumero.setEnabled(editavel);
        this.etComplemento.setEnabled(editavel);
        this.spEstados.setEnabled(editavel);
        this.etCidade.setEnabled(editavel);
        this.etBairro.setEnabled(editavel);
        this.etCep.setEnabled(editavel);

        this.etTitulo.setError(null);
        this.etLogradouro.setError(null);
        this.etNumero.setError(null);
        this.etCidade.setError(null);
        this.etBairro.setError(null);
        this.etCep.setError(null);
    }

    private void preencherCampos() {
        AppUtils.carregarImagemBase64(ivFoto, enderecoResponse.getFoto());

        this.etTitulo.setText(enderecoResponse.getTitulo());
        this.etLogradouro.setText(enderecoResponse.getLogradouro());
        this.etNumero.setText(String.valueOf(enderecoResponse.getNumero()));
        this.etComplemento.setText(enderecoResponse.getComplemento() != null ? enderecoResponse.getComplemento() : "");
        this.etCidade.setText(enderecoResponse.getCidade());
        this.etBairro.setText(enderecoResponse.getBairro());
        this.etCep.setText(enderecoResponse.getCep());

        if (enderecoResponse.getEstado() != null) {
            for (int i = 0; i < strEstados.length; i++) {
                if (enderecoResponse.getEstado().equals(strEstados[i])) {
                    this.spEstados.setSelection(i);
                    break;
                }
            }
        }

        boolean ehPrincipal = enderecoResponse.isPrincipal();
        this.tvBadgePrincipal.setVisibility(ehPrincipal ? View.VISIBLE : View.GONE);
        this.btExcluir.setVisibility(ehPrincipal ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onValidationSucceeded() {
        int numeroEndereco;
        try {
            numeroEndereco = Integer.parseInt(etNumero.getText().toString().trim());
        } catch (NumberFormatException e) {
            etNumero.setError("Número inválido");
            return;
        }

        enderecoDTO = new EnderecoDTO();
        enderecoDTO.setTitulo(etTitulo.getText().toString().trim());
        enderecoDTO.setLogradouro(etLogradouro.getText().toString().trim());
        enderecoDTO.setNumero(numeroEndereco);

        String complemento = etComplemento.getText().toString().trim();
        enderecoDTO.setComplemento(complemento.isEmpty() ? null : complemento);

        enderecoDTO.setEstado(spEstados.getSelectedItem().toString());
        enderecoDTO.setCidade(etCidade.getText().toString().trim());
        enderecoDTO.setBairro(etBairro.getText().toString().trim());
        enderecoDTO.setCep(etCep.getText().toString().trim());

        if (foto != null) {
            enderecoDTO.setFoto(AppUtils.bitmapParaBase64(foto));
        } else if (!modoCadastro && enderecoResponse != null) {
            enderecoDTO.setFoto(enderecoResponse.getFoto());
        } else {
            enderecoDTO.setFoto(null);
        }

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
            } else if (componente instanceof Spinner) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cadastrar() {
        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.cadastrarEndereco(enderecoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<EnderecoResponseDTO> call, Response<EnderecoResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Cadastro concluído!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaEnderecoCardActivity.this, response, "Erro ao cadastrar endereço");
                }
            }

            @Override
            public void onFailure(Call<EnderecoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar() {
        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.editarEndereco(enderecoResponse.getId(), enderecoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<EnderecoResponseDTO> call, Response<EnderecoResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                    if (response.body() != null) {
                        enderecoResponse = response.body();
                    }
                    foto = null;
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaEnderecoCardActivity.this, response, "Erro ao editar endereço");
                }
            }

            @Override
            public void onFailure(Call<EnderecoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir endereço")
                .setMessage("Tem certeza que deseja excluir este endereço?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        if (enderecoResponse == null || enderecoResponse.getId() == null) return;

        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.deletarEndereco(enderecoResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaEnderecoCardActivity.this, response, "Erro ao excluir endereço");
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