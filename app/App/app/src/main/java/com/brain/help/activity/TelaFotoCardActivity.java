package com.brain.help.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.fotografia.FotografiaDTO;
import com.brain.help.model.dto.fotografia.FotografiaResponseDTO;
import com.brain.help.service.FotografiaService;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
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

public class TelaFotoCardActivity extends BaseActivity implements Validator.ValidationListener {

    private FotografiaResponseDTO fotografiaResponse;
    private FotografiaDTO fotografiaDTO;

    @NotEmpty(message = "Lugar é obrigatório")
    private EditText etLugar;

    @NotEmpty(message = "Data é obrigatória")
    private EditText etData;

    @NotEmpty(message = "Lembranças é obrigatório")
    private EditText etLembrancas;

    private Button btCadastrar;
    private Button btExcluir;
    private Button btEditar;
    private LinearLayout llAcoesEdicao;

    private boolean modoEdicao = false;
    private Validator validator;
    private Bitmap foto;
    private ImageView ivFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_foto_card);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.aplicarMascaraData(this.etData);

        if (fotografiaResponse != null) {
            this.modoEdicao = true;
            this.btCadastrar.setVisibility(View.GONE);
            this.llAcoesEdicao.setVisibility(View.VISIBLE);
            this.preencherCampos();
        } else {
            this.modoEdicao = false;
            this.btCadastrar.setVisibility(View.VISIBLE);
            this.llAcoesEdicao.setVisibility(View.GONE);
        }

        this.btCadastrar.setOnClickListener(v -> validator.validate());
        this.btEditar.setOnClickListener(v -> validator.validate());
        this.btExcluir.setOnClickListener(v -> excluir());

        this.ivFoto.setOnClickListener(view -> {
            Intent i = ImagePickerUtils.getPickImageIntent(TelaFotoCardActivity.this);
            startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
        });
    }

    private void inicializaComponentes() {
        this.fotografiaResponse = (FotografiaResponseDTO) getIntent().getSerializableExtra("fotografia");
        this.etLugar = findViewById(R.id.et_lugar);
        this.etData = findViewById(R.id.et_data);
        this.etLembrancas = findViewById(R.id.et_lembrancas);
        this.btCadastrar = findViewById(R.id.bt_cadastrar);
        this.btEditar = findViewById(R.id.bt_editar);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.llAcoesEdicao = findViewById(R.id.ll_acoes_edicao);
        this.ivFoto = findViewById(R.id.iv_foto);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void preencherCampos() {
        if (fotografiaResponse.getFoto() != null && !fotografiaResponse.getFoto().isEmpty()) {
            try {
                ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(fotografiaResponse.getFoto()));
            } catch (Exception ignored) {
            }
        }
        this.etLugar.setText(fotografiaResponse.getLugar());
        this.etData.setText(converterIsoParaBr(fotografiaResponse.getData()));
        this.etLembrancas.setText(fotografiaResponse.getLembrancas());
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

    @Override
    public void onValidationSucceeded() {
        String dataIso = converterBrParaIso(etData.getText().toString().trim());
        if (dataIso == null) {
            etData.setError("Data inválida. Use dd/MM/aaaa");
            return;
        }

        fotografiaDTO = new FotografiaDTO();
        fotografiaDTO.setLugar(etLugar.getText().toString().trim());
        fotografiaDTO.setData(dataIso);
        fotografiaDTO.setLembrancas(etLembrancas.getText().toString().trim());

        if (foto != null) {
            fotografiaDTO.setFoto(BitmapUtils.bitmapToBase64(foto));
        } else if (modoEdicao && fotografiaResponse != null) {
            fotografiaDTO.setFoto(fotografiaResponse.getFoto());
        }

        if (modoEdicao) {
            this.editar();
        } else {
            this.cadastrar();
        }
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
        String apenasData = dataIso.length() >= 10 ? dataIso.substring(0, 10) : dataIso;
        SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat formatoSaida = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date data = formatoEntrada.parse(apenasData);
            return data != null ? formatoSaida.format(data) : dataIso;
        } catch (ParseException e) {
            return dataIso;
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
        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        fotografiaService.cadastrarFotografia(fotografiaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Cadastro concluído!", Toast.LENGTH_SHORT).show();
                    finish();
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

    private void editar() {
        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        fotografiaService.editarFotografia(fotografiaResponse.getId(), fotografiaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                    finish();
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
        if (fotografiaResponse == null || fotografiaResponse.getId() == null) return;

        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        fotografiaService.deletarFotografia(fotografiaResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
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

    private void exibirErroApi(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null) {
                    Toast.makeText(TelaFotoCardActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(TelaFotoCardActivity.this, "Erro na requisição (" + response.code() + ")", Toast.LENGTH_SHORT).show();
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