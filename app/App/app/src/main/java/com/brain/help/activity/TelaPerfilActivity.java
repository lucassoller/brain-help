package com.brain.help.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.dependente.DependenteResponseDTO;
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.model.enumerated.EstagioAlzheimer;
import com.brain.help.model.enumerated.Sexo;
import com.brain.help.service.DependenteService;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Checked;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaPerfilActivity extends BaseActivity implements Validator.ValidationListener {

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

    private Button btEditar;
    private Button btExcluir;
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

        this.aplicarMascaraData(this.etDataNascimento);
        this.aplicarMascaraData(this.etDataDiagnostico);
        this.aplicarMascaraTelefone(this.etTelefone);
        this.aplicarMascaraCep(this.etCep);

        this.btEditar.setOnClickListener(view -> validator.validate());
        this.btExcluir.setOnClickListener(view -> excluir());

        this.rgEstagio.setOnCheckedChangeListener((radioGroup, i) -> rbEstagioSelecionado = findViewById(i));
        this.rgSexo.setOnCheckedChangeListener((radioGroup, i) -> rbSexoSelecionado = findViewById(i));

        this.ivFoto.setOnClickListener(view -> {
            Intent i = ImagePickerUtils.getPickImageIntent(TelaPerfilActivity.this);
            startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
        });

        getDependente();
    }

    private void inicializaComponentes() {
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
        this.btEditar = findViewById(R.id.bt_editar);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.spEstados = findViewById(R.id.sp_estados);
        this.ivFoto = findViewById(R.id.iv_foto);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void aplicarMascaraData(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 8) {
                    digits = digits.substring(0, 8);
                }

                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i == 2 || i == 4) {
                        formatted.append('/');
                    }
                    formatted.append(digits.charAt(i));
                }

                isUpdating = true;
                editText.setText(formatted.toString());
                editText.setSelection(formatted.length());
                isUpdating = false;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void aplicarMascaraTelefone(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 11) {
                    digits = digits.substring(0, 11);
                }

                StringBuilder formatted = new StringBuilder();
                int len = digits.length();

                if (len > 0) {
                    formatted.append('(');
                    formatted.append(digits.substring(0, Math.min(2, len)));
                }
                if (len > 2) {
                    formatted.append(") ");
                    int splitIndex = (len <= 10) ? 6 : 7;
                    formatted.append(digits.substring(2, Math.min(splitIndex, len)));
                    if (len > splitIndex) {
                        formatted.append('-');
                        formatted.append(digits.substring(splitIndex));
                    }
                }

                isUpdating = true;
                editText.setText(formatted.toString());
                editText.setSelection(formatted.length());
                isUpdating = false;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void aplicarMascaraCep(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 8) {
                    digits = digits.substring(0, 8);
                }

                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i == 5) {
                        formatted.append('-');
                    }
                    formatted.append(digits.charAt(i));
                }

                isUpdating = true;
                editText.setText(formatted.toString());
                editText.setSelection(formatted.length());
                isUpdating = false;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void preencherCampos(DependenteResponseDTO responseDto) {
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

        if (responseDto.getFoto() != null && !responseDto.getFoto().isEmpty()) {
            try {
                ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(responseDto.getFoto()));
            } catch (Exception ignored) {
            }
        }

        this.etNome.setText(responseDto.getNome());
        this.etSobrenome.setText(responseDto.getSobrenome());
        this.etEmail.setText(responseDto.getEmail());
        this.etTelefone.setText(responseDto.getTelefone());
        this.etDataNascimento.setText(converterIsoParaBr(responseDto.getDataNascimento()));
        this.etDataDiagnostico.setText(converterIsoParaBr(responseDto.getDataDiagnostico()));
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
            if (this.etComplemento != null && enderecoDto.getComplemento() != null) {
                this.etComplemento.setText(enderecoDto.getComplemento());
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
        String dataNascIso = converterBrParaIso(etDataNascimento.getText().toString().trim());
        if (dataNascIso == null) {
            etDataNascimento.setError("Data inválida. Use dd/MM/aaaa");
            return;
        }

        String dataDiagIso = converterBrParaIso(etDataDiagnostico.getText().toString().trim());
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
            dependenteDto.setFoto(BitmapUtils.bitmapToBase64(foto));
        } else {
            dependenteDto.setFoto(null);
        }

        editar();
    }

    private String converterBrParaIso(String dataBr) {
        SimpleDateFormat formatoEntrada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        formatoEntrada.setLenient(false);
        SimpleDateFormat formatoSaida = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date data = formatoEntrada.parse(dataBr);
            return data != null ? formatoSaida.format(data) : null;
        } catch (ParseException e) {
            return null;
        }
    }

    private String converterIsoParaBr(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) {
            return "";
        }
        SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat formatoSaida = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date data = formatoEntrada.parse(dataIso);
            return data != null ? formatoSaida.format(data) : dataIso;
        } catch (ParseException e) {
            return dataIso;
        }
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
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void excluir() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.deletarLogado().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TelaPerfilActivity.this, "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    limparSessaoESair();
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getDependente() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.buscarLogado().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<DependenteResponseDTO> call, Response<DependenteResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    preencherCampos(response.body());
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<DependenteResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Erro ao carregar perfil: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void exibirErroApi(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null) {
                    Toast.makeText(TelaPerfilActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(TelaPerfilActivity.this, "Erro na requisição (" + response.code() + ")", Toast.LENGTH_SHORT).show();
    }

    private void limparSessaoESair() {
        RetrofitUtils.limparSessao();
        Intent itTelaInicial = new Intent(TelaPerfilActivity.this, TelaInicialActivity.class);
        itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(itTelaInicial);
        finish();
    }
}