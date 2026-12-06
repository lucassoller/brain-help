package com.brain.help.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.dependente.DependenteResponseDTO;
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.model.enumerated.EstagioAlzheimer;
import com.brain.help.model.enumerated.Sexo;
import com.brain.help.service.DependenteService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Checked;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.io.File;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaPerfilActivity extends BaseActivity implements Validator.ValidationListener {

    private TextView tvTituloPerfil;
    private TextView tvDicaFoto;

    @NotEmpty(message = "Nome é obrigatório")
    private EditText etNome;

    @NotEmpty(message = "Sobrenome é obrigatório")
    private EditText etSobrenome;

    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;

    @NotEmpty(message = "Data de nascimento é obrigatória")
    private EditText etDataNascimento;

    @NotEmpty(message = "Telefone é obrigatório")
    private EditText etTelefone;

    @NotEmpty(message = "Data do diagnóstico é obrigatória")
    private EditText etDataDiagnostico;

    private EditText etChaveSeguranca;

    @Checked(message = "Estágio Alzheimer é obrigatório")
    private RadioGroup rgEstagio;

    @Checked(message = "Sexo é obrigatório")
    private RadioGroup rgSexo;

    private RadioButton rbEstagioSelecionado;
    private RadioButton rbSexoSelecionado;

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

    private Button btHabilitarEdicao;
    private Button btExcluir;
    private Button btSalvarEdicao;
    private Button btCancelarEdicao;

    private LinearLayout llAcoesVisualizacao;
    private LinearLayout llAcoesEdicao;

    private boolean editando = false;
    private DependenteResponseDTO dependenteResponseAtual;
    private DependenteDTO dependenteDto;
    private Validator validator;

    private final String[] strEstados = {
            "AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MT", "MS",
            "PA", "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RS", "RR", "SC", "SE", "SP", "TO"
    };
    private Spinner spEstados;
    private CircleImageView ivFoto;
    private Bitmap foto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_edicao);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, strEstados);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.spEstados.setAdapter(adapter);

        AppUtils.aplicarMascaraData(this.etDataNascimento);
        AppUtils.aplicarMascaraData(this.etDataDiagnostico);
        AppUtils.aplicarMascaraTelefone(this.etTelefone);
        AppUtils.aplicarMascaraCep(this.etCep);

        this.ativarModoVisualizacao();

        this.btHabilitarEdicao.setOnClickListener(view -> ativarModoEdicao());
        this.btSalvarEdicao.setOnClickListener(view -> validator.validate());
        this.btCancelarEdicao.setOnClickListener(view -> {
            this.foto = null;
            if (this.dependenteResponseAtual != null) {
                this.preencherCampos(this.dependenteResponseAtual);
            }
            this.ativarModoVisualizacao();
        });
        this.btExcluir.setOnClickListener(view -> confirmarExclusao());

        this.rgEstagio.setOnCheckedChangeListener((radioGroup, i) -> rbEstagioSelecionado = findViewById(i));
        this.rgSexo.setOnCheckedChangeListener((radioGroup, i) -> rbSexoSelecionado = findViewById(i));

        this.ivFoto.setOnClickListener(view -> {
            if (editando) {
                Intent i = ImagePickerUtils.getPickImageIntent(TelaPerfilActivity.this);
                startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
            }
        });

        getDependente();
    }

    private void inicializaComponentes() {
        this.tvTituloPerfil = findViewById(R.id.tv_titulo_perfil);
        this.tvDicaFoto = findViewById(R.id.tv_dica_foto);

        this.etNome = findViewById(R.id.et_nome);
        this.etSobrenome = findViewById(R.id.et_sobrenome);
        this.etEmail = findViewById(R.id.et_email);
        this.etDataNascimento = findViewById(R.id.et_data_nascimento);
        this.etTelefone = findViewById(R.id.et_telefone);
        this.etDataDiagnostico = findViewById(R.id.et_data_diagnostico);
        this.etChaveSeguranca = findViewById(R.id.et_chave_seguranca);
        this.rgEstagio = findViewById(R.id.rg_estagio);
        this.rgSexo = findViewById(R.id.rg_sexo);
        this.etLogradouro = findViewById(R.id.et_logradouro);
        this.etNumero = findViewById(R.id.et_numero);
        this.etComplemento = findViewById(R.id.et_complemento);
        this.etCidade = findViewById(R.id.et_cidade);
        this.etBairro = findViewById(R.id.et_bairro);
        this.etCep = findViewById(R.id.et_cep);

        this.btHabilitarEdicao = findViewById(R.id.bt_habilitar_edicao);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.btSalvarEdicao = findViewById(R.id.bt_salvar_edicao);
        this.btCancelarEdicao = findViewById(R.id.bt_cancelar_edicao);

        this.llAcoesVisualizacao = findViewById(R.id.ll_acoes_visualizacao);
        this.llAcoesEdicao = findViewById(R.id.ll_acoes_edicao);

        this.spEstados = findViewById(R.id.sp_estados);
        this.ivFoto = findViewById(R.id.iv_foto);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void ativarModoVisualizacao() {
        this.editando = false;
        this.tvTituloPerfil.setText("Meu Perfil");
        this.tvDicaFoto.setVisibility(View.GONE);
        this.setCamposEditaveis(false);

        this.llAcoesVisualizacao.setVisibility(View.VISIBLE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoEdicao() {
        this.editando = true;
        this.tvTituloPerfil.setText("Editar Perfil");
        this.tvDicaFoto.setVisibility(View.VISIBLE);
        this.setCamposEditaveis(true);

        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        this.etNome.setEnabled(editavel);
        this.etSobrenome.setEnabled(editavel);
        this.etEmail.setEnabled(false); // Email não é alterado na edição de perfil
        this.etDataNascimento.setEnabled(editavel);
        this.etTelefone.setEnabled(editavel);
        this.etDataDiagnostico.setEnabled(editavel);
        this.etChaveSeguranca.setEnabled(editavel);

        this.etLogradouro.setEnabled(editavel);
        this.etNumero.setEnabled(editavel);
        if (this.etComplemento != null) {
            this.etComplemento.setEnabled(editavel);
        }
        this.etCidade.setEnabled(editavel);
        this.etBairro.setEnabled(editavel);
        this.etCep.setEnabled(editavel);
        this.spEstados.setEnabled(editavel);

        for (int i = 0; i < rgEstagio.getChildCount(); i++) {
            rgEstagio.getChildAt(i).setEnabled(editavel);
        }
        for (int i = 0; i < rgSexo.getChildCount(); i++) {
            rgSexo.getChildAt(i).setEnabled(editavel);
        }

        this.etNome.setError(null);
        this.etSobrenome.setError(null);
        this.etDataNascimento.setError(null);
        this.etTelefone.setError(null);
        this.etDataDiagnostico.setError(null);
        this.etLogradouro.setError(null);
        this.etNumero.setError(null);
        this.etCidade.setError(null);
        this.etBairro.setError(null);
        this.etCep.setError(null);
    }

    private void preencherCampos(DependenteResponseDTO responseDto) {
        this.dependenteResponseAtual = responseDto;

        dependenteDto = new DependenteDTO();
        dependenteDto.setId(responseDto.getId());
        dependenteDto.setNome(responseDto.getNome());
        dependenteDto.setSobrenome(responseDto.getSobrenome());
        dependenteDto.setEmail(responseDto.getEmail());
        dependenteDto.setTelefone(responseDto.getTelefone());
        dependenteDto.setDataNascimento(responseDto.getDataNascimento());
        dependenteDto.setDataDiagnostico(responseDto.getDataDiagnostico());
        dependenteDto.setSexo(responseDto.getSexo());
        dependenteDto.setEstagioAlzheimer(responseDto.getEstagioAlzheimer());
        dependenteDto.setChaveSeguranca(responseDto.getChaveSeguranca());

        AppUtils.carregarImagemBase64(ivFoto, responseDto.getFoto(), R.drawable.add_photo);

        this.etNome.setText(responseDto.getNome());
        this.etSobrenome.setText(responseDto.getSobrenome());
        this.etEmail.setText(responseDto.getEmail());
        this.etTelefone.setText(responseDto.getTelefone());
        this.etDataNascimento.setText(AppUtils.converterDataIsoParaBr(responseDto.getDataNascimento()));
        this.etDataDiagnostico.setText(AppUtils.converterDataIsoParaBr(responseDto.getDataDiagnostico()));
        this.etChaveSeguranca.setText(responseDto.getChaveSeguranca() != null ? responseDto.getChaveSeguranca() : "");

        if (responseDto.getSexo() != null) {
            if (responseDto.getSexo() == Sexo.MASCULINO) {
                rbSexoSelecionado = findViewById(R.id.rb_masculino);
            } else if (responseDto.getSexo() == Sexo.FEMININO) {
                rbSexoSelecionado = findViewById(R.id.rb_feminino);
            } else if (responseDto.getSexo() == Sexo.OUTRO && findViewById(R.id.rb_outro) != null) {
                rbSexoSelecionado = findViewById(R.id.rb_outro);
            } else if (findViewById(R.id.rb_nao_informar) != null) {
                rbSexoSelecionado = findViewById(R.id.rb_nao_informar);
            }
            if (rbSexoSelecionado != null) {
                rbSexoSelecionado.setChecked(true);
            }
        }

        if (responseDto.getEstagioAlzheimer() != null) {
            if (responseDto.getEstagioAlzheimer() == EstagioAlzheimer.INICIAL) {
                rbEstagioSelecionado = findViewById(R.id.rb_inicial);
            } else if (responseDto.getEstagioAlzheimer() == EstagioAlzheimer.INTERMEDIARIO) {
                rbEstagioSelecionado = findViewById(R.id.rb_intermediario);
            } else {
                rbEstagioSelecionado = findViewById(R.id.rb_avancado);
            }
            if (rbEstagioSelecionado != null) {
                rbEstagioSelecionado.setChecked(true);
            }
        }

        if (responseDto.getEndereco() != null) {
            EnderecoDTO enderecoDto = new EnderecoDTO();
            enderecoDto.setLogradouro(responseDto.getEndereco().getLogradouro());
            enderecoDto.setNumero(responseDto.getEndereco().getNumero());
            enderecoDto.setComplemento(responseDto.getEndereco().getComplemento());
            enderecoDto.setBairro(responseDto.getEndereco().getBairro());
            enderecoDto.setCidade(responseDto.getEndereco().getCidade());
            enderecoDto.setEstado(responseDto.getEndereco().getEstado());
            enderecoDto.setCep(responseDto.getEndereco().getCep());
            dependenteDto.setEnderecoDTO(enderecoDto);

            this.etLogradouro.setText(enderecoDto.getLogradouro());
            if (enderecoDto.getNumero() != null) {
                this.etNumero.setText(String.valueOf(enderecoDto.getNumero()));
            }
            if (this.etComplemento != null) {
                this.etComplemento.setText(enderecoDto.getComplemento() != null ? enderecoDto.getComplemento() : "");
            }
            this.etCidade.setText(enderecoDto.getCidade());
            this.etBairro.setText(enderecoDto.getBairro());
            this.etCep.setText(enderecoDto.getCep());

            if (enderecoDto.getEstado() != null) {
                for (int i = 0; i < strEstados.length; i++) {
                    if (enderecoDto.getEstado().equals(strEstados[i])) {
                        this.spEstados.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void onValidationSucceeded() {
        String dataNascIso = AppUtils.converterDataBrParaIso(etDataNascimento.getText().toString().trim());
        if (dataNascIso == null) {
            etDataNascimento.setError("Data inválida. Use dd/MM/aaaa");
            return;
        }

        String dataDiagIso = AppUtils.converterDataBrParaIso(etDataDiagnostico.getText().toString().trim());
        if (dataDiagIso == null) {
            etDataDiagnostico.setError("Data inválida. Use dd/MM/aaaa");
            return;
        }

        int numeroEndereco;
        try {
            numeroEndereco = Integer.parseInt(etNumero.getText().toString().trim());
        } catch (NumberFormatException e) {
            etNumero.setError("Número inválido");
            return;
        }

        if (dependenteDto == null) {
            dependenteDto = new DependenteDTO();
        }

        dependenteDto.setNome(etNome.getText().toString().trim());
        dependenteDto.setSobrenome(etSobrenome.getText().toString().trim());
        dependenteDto.setEmail(etEmail.getText().toString().trim());
        dependenteDto.setTelefone(etTelefone.getText().toString().trim());
        dependenteDto.setDataNascimento(dataNascIso);
        dependenteDto.setDataDiagnostico(dataDiagIso);

        String chave = etChaveSeguranca.getText().toString().trim();
        dependenteDto.setChaveSeguranca(chave.isEmpty() ? null : chave);

        String sexoTexto = rbSexoSelecionado.getText().toString();
        switch (sexoTexto) {
            case "Masculino":
                dependenteDto.setSexo(Sexo.MASCULINO);
                break;
            case "Feminino":
                dependenteDto.setSexo(Sexo.FEMININO);
                break;
            case "Outro":
                dependenteDto.setSexo(Sexo.OUTRO);
                break;
            default:
                dependenteDto.setSexo(Sexo.NAO_INFORMADO);
                break;
        }

        String estagioTexto = rbEstagioSelecionado.getText().toString();
        if (estagioTexto.equals("Inicial")) {
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.INICIAL);
        } else if (estagioTexto.equals("Intermediário")) {
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.INTERMEDIARIO);
        } else {
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.AVANCADO);
        }

        if (dependenteDto.getEnderecoDTO() == null) {
            dependenteDto.setEnderecoDTO(new EnderecoDTO());
        }
        dependenteDto.getEnderecoDTO().setLogradouro(etLogradouro.getText().toString().trim());
        dependenteDto.getEnderecoDTO().setNumero(numeroEndereco);
        dependenteDto.getEnderecoDTO().setEstado(spEstados.getSelectedItem().toString());
        dependenteDto.getEnderecoDTO().setCidade(etCidade.getText().toString().trim());
        dependenteDto.getEnderecoDTO().setBairro(etBairro.getText().toString().trim());
        dependenteDto.getEnderecoDTO().setCep(etCep.getText().toString().trim());

        if (etComplemento != null) {
            String complemento = etComplemento.getText().toString().trim();
            dependenteDto.getEnderecoDTO().setComplemento(complemento.isEmpty() ? null : complemento);
        }

        if (foto != null) {
            dependenteDto.setFoto(AppUtils.bitmapParaBase64(foto));
        } else {
            dependenteDto.setFoto(null);
        }

        editar();
    }

    @Override
    public void onValidationFailed(List<ValidationError> listaErros) {
        for (ValidationError erro : listaErros) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if (componente instanceof EditText) {
                ((EditText) componente).setError(mensagem);
            } else if (componente instanceof RadioGroup) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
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

    private void editar() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.editar(dependenteDto).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TelaPerfilActivity.this, "Edição concluída!", Toast.LENGTH_SHORT).show();
                    foto = null;
                    ativarModoVisualizacao();
                    getDependente();
                } else {
                    AppUtils.exibirErroApi(TelaPerfilActivity.this, response, "Erro ao editar perfil");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir conta")
                .setMessage("Tem certeza que deseja excluir sua conta permanentemente?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.deletarLogado().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TelaPerfilActivity.this, "Conta excluída com sucesso!", Toast.LENGTH_SHORT).show();
                    limparSessaoESair();
                } else {
                    AppUtils.exibirErroApi(TelaPerfilActivity.this, response, "Erro ao excluir conta");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getDependente() {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.buscarLogado().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<DependenteResponseDTO> call, Response<DependenteResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    preencherCampos(response.body());
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaPerfilActivity.this, response, "Erro ao carregar perfil");
                }
            }

            @Override
            public void onFailure(Call<DependenteResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Erro ao carregar perfil: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void limparSessaoESair() {
        RetrofitUtils.limparSessao();
        Intent itTelaInicial = new Intent(TelaPerfilActivity.this, TelaInicialActivity.class);
        itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(itTelaInicial);
        finish();
    }
}