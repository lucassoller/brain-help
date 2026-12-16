package com.brain.help.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;

import com.brain.help.R;
import com.brain.help.model.dto.vinculo.VinculoDTO;
import com.brain.help.model.dto.vinculo.VinculoResponseDTO;
import com.brain.help.model.enumerated.Sexo;
import com.brain.help.service.VinculoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Checked;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.io.File;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaContatoCardActivity extends BaseActivity implements Validator.ValidationListener {

    private VinculoResponseDTO vinculoResponse;
    private VinculoDTO vinculoDTO;

    private TextView tvTituloTela;
    private TextView tvDicaFoto;
    private SwitchCompat swEmergencia;

    @NotEmpty(message = "Nome é obrigatório")
    private EditText etNome;

    @NotEmpty(message = "Sobrenome é obrigatório")
    private EditText etSobrenome;

    @NotEmpty(message = "Vínculo é obrigatório")
    private EditText etVinculo;

    private EditText etTelefone;

    private EditText etDataNascimento;

    @NotEmpty(message = "Lembranças são obrigatórias")
    private EditText etLembrancas;

    @Checked(message = "Sexo é obrigatório")
    private RadioGroup rgSexo;

    private Button btLigarContato;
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
    private CircleImageView ivFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_contato_card);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        AppUtils.aplicarMascaraTelefone(this.etTelefone);
        AppUtils.aplicarMascaraData(this.etDataNascimento);

        long vinculoId = getIntent().getLongExtra("vinculoId", -1L);
        if (vinculoId != -1L) {
            this.modoCadastro = false;
            this.ativarModoVisualizacao();
            this.carregarVinculo(vinculoId);
        } else {
            this.modoCadastro = true;
            this.ativarModoCadastro();
        }

        this.btLigarContato.setOnClickListener(v -> {
            if (vinculoResponse != null && vinculoResponse.getTelefone() != null && !vinculoResponse.getTelefone().isBlank()) {
                String apenasDigitos = vinculoResponse.getTelefone().replaceAll("[^0-9+]", "");
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + apenasDigitos));
                startActivity(intent);
            }
        });

        this.btCadastrar.setOnClickListener(v -> validator.validate());
        this.btHabilitarEdicao.setOnClickListener(v -> ativarModoEdicao());
        this.btSalvarEdicao.setOnClickListener(v -> validator.validate());
        this.btCancelarEdicao.setOnClickListener(v -> {
            this.foto = null;
            if (this.vinculoResponse != null) {
                this.preencherCampos();
            }
            this.ativarModoVisualizacao();
        });
        this.btExcluir.setOnClickListener(v -> confirmarExclusao());

        this.ivFoto.setOnClickListener(view -> {
            if (modoCadastro || editando) {
                Intent i = ImagePickerUtils.getPickImageIntent(TelaContatoCardActivity.this);
                startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
            }
        });
    }

    private void inicializaComponentes() {
        this.tvTituloTela = findViewById(R.id.tv_titulo_tela);
        this.tvDicaFoto = findViewById(R.id.tv_dica_foto);
        this.swEmergencia = findViewById(R.id.sw_emergencia);

        this.etNome = findViewById(R.id.et_nome);
        this.etSobrenome = findViewById(R.id.et_sobrenome);
        this.etVinculo = findViewById(R.id.et_vinculo);
        this.etTelefone = findViewById(R.id.et_telefone);
        this.etDataNascimento = findViewById(R.id.et_data_nascimento);
        this.etLembrancas = findViewById(R.id.et_lembrancas);

        this.rgSexo = findViewById(R.id.rg_sexo);

        this.btLigarContato = findViewById(R.id.bt_ligar_contato);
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

    private void carregarVinculo(Long id) {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.buscarVinculoPorId(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<VinculoResponseDTO> call, Response<VinculoResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    vinculoResponse = response.body();
                    preencherCampos();
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaContatoCardActivity.this, response, "Erro ao carregar contato");
                    finish();
                }
            }

            @Override
            public void onFailure(Call<VinculoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void ativarModoCadastro() {
        this.editando = false;
        this.tvTituloTela.setText("Novo contato");
        this.tvDicaFoto.setVisibility(View.VISIBLE);
        this.ivFoto.setImageResource(R.drawable.add_photo);
        this.setCamposEditaveis(true);

        this.btLigarContato.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.VISIBLE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoVisualizacao() {
        this.editando = false;
        this.tvTituloTela.setText("Detalhes do contato");
        this.tvDicaFoto.setVisibility(View.GONE);
        this.setCamposEditaveis(false);

        boolean temTelefone = vinculoResponse != null
                && vinculoResponse.getTelefone() != null
                && !vinculoResponse.getTelefone().isBlank();
        this.btLigarContato.setVisibility(temTelefone ? View.VISIBLE : View.GONE);

        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.VISIBLE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoEdicao() {
        this.editando = true;
        this.tvTituloTela.setText("Editar contato");
        this.tvDicaFoto.setVisibility(View.VISIBLE);
        this.setCamposEditaveis(true);

        this.btLigarContato.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        this.swEmergencia.setEnabled(editavel);
        this.etNome.setEnabled(editavel);
        this.etSobrenome.setEnabled(editavel);
        this.etVinculo.setEnabled(editavel);
        this.etTelefone.setEnabled(editavel);
        this.etDataNascimento.setEnabled(editavel);
        this.etLembrancas.setEnabled(editavel);

        for (int i = 0; i < rgSexo.getChildCount(); i++) {
            rgSexo.getChildAt(i).setEnabled(editavel);
        }

        this.etNome.setError(null);
        this.etSobrenome.setError(null);
        this.etVinculo.setError(null);
        this.etTelefone.setError(null);
        this.etDataNascimento.setError(null);
        this.etLembrancas.setError(null);
    }

    private void preencherCampos() {
        AppUtils.carregarImagemBase64(ivFoto, vinculoResponse.getFoto(), R.drawable.user_blue);

        this.swEmergencia.setChecked(vinculoResponse.isContatoEmergencia());
        this.etNome.setText(vinculoResponse.getNome());
        this.etSobrenome.setText(vinculoResponse.getSobrenome());
        this.etVinculo.setText(vinculoResponse.getVinculo());
        this.etTelefone.setText(vinculoResponse.getTelefone());
        this.etDataNascimento.setText(AppUtils.converterDataIsoParaBr(vinculoResponse.getDataNascimento()));
        this.etLembrancas.setText(vinculoResponse.getLembrancas());

        boolean temTelefone = vinculoResponse.getTelefone() != null && !vinculoResponse.getTelefone().isBlank();
        this.btLigarContato.setVisibility(!editando && temTelefone ? View.VISIBLE : View.GONE);

        if (vinculoResponse.getSexo() != null) {
            if (vinculoResponse.getSexo() == Sexo.MASCULINO) {
                rgSexo.check(R.id.rb_masculino);
            } else if (vinculoResponse.getSexo() == Sexo.FEMININO) {
                rgSexo.check(R.id.rb_feminino);
            } else if (vinculoResponse.getSexo() == Sexo.OUTRO) {
                rgSexo.check(R.id.rb_outro);
            } else {
                rgSexo.check(R.id.rb_nao_informar);
            }
        }
    }

    @Override
    public void onValidationSucceeded() {
        String dataNascIso = null;
        String dataNascTexto = etDataNascimento.getText().toString().trim();
        if (!dataNascTexto.isEmpty()) {
            dataNascIso = AppUtils.converterDataBrParaIso(dataNascTexto);
            if (dataNascIso == null) {
                etDataNascimento.setError("Data inválida (dd/MM/yyyy)");
                return;
            }
        }

        vinculoDTO = new VinculoDTO();
        vinculoDTO.setNome(etNome.getText().toString().trim());
        vinculoDTO.setSobrenome(etSobrenome.getText().toString().trim());
        vinculoDTO.setVinculo(etVinculo.getText().toString().trim());
        vinculoDTO.setTelefone(etTelefone.getText().toString().trim());
        vinculoDTO.setDataNascimento(dataNascIso);
        vinculoDTO.setContatoEmergencia(swEmergencia.isChecked());
        vinculoDTO.setLembrancas(etLembrancas.getText().toString().trim());

        int sexoId = rgSexo.getCheckedRadioButtonId();
        if (sexoId == R.id.rb_masculino) {
            vinculoDTO.setSexo(Sexo.MASCULINO);
        } else if (sexoId == R.id.rb_feminino) {
            vinculoDTO.setSexo(Sexo.FEMININO);
        } else if (sexoId == R.id.rb_outro) {
            vinculoDTO.setSexo(Sexo.OUTRO);
        } else {
            vinculoDTO.setSexo(Sexo.NAO_INFORMADO);
        }

        if (foto != null) {
            vinculoDTO.setFoto(AppUtils.bitmapParaBase64(foto));
        } else if (!modoCadastro && vinculoResponse != null) {
            vinculoDTO.setFoto(vinculoResponse.getFoto());
        } else {
            vinculoDTO.setFoto(null);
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
            } else if (componente instanceof RadioGroup || componente instanceof Spinner) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cadastrar() {
        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.cadastrarVinculo(vinculoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<VinculoResponseDTO> call, Response<VinculoResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Cadastro concluído!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaContatoCardActivity.this, response, "Erro ao cadastrar contato");
                }
            }

            @Override
            public void onFailure(Call<VinculoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar() {
        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.editarVinculo(vinculoResponse.getId(), vinculoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<VinculoResponseDTO> call, Response<VinculoResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                    if (response.body() != null) {
                        vinculoResponse = response.body();
                    }
                    foto = null;
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaContatoCardActivity.this, response, "Erro ao editar contato");
                }
            }

            @Override
            public void onFailure(Call<VinculoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir contato")
                .setMessage("Tem certeza que deseja excluir este contato?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        if (vinculoResponse == null || vinculoResponse.getId() == null) return;

        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.deletarVinculo(vinculoResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaContatoCardActivity.this, response, "Erro ao excluir contato");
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