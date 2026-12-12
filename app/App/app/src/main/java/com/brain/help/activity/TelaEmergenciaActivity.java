package com.brain.help.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.brain.help.R;
import com.brain.help.model.dto.TelefoneResponseDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Length;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaEmergenciaActivity extends BaseActivity implements Validator.ValidationListener {

    private static final String TAG = "TelaEmergencia";
    private static final int REQUEST_CALL_PHONE = 101;
    private static final String TELEFONE_EMERGENCIA_192 = "192";
    private static final long TEMPO_MINIMO_FORA_MS = 600L;
    private static final long DELAY_PROXIMA_CHAMADA_MS = 1200L;

    @Length(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
    private EditText etDescricaoEmergencia;

    private Button btnAcionarEmergencia;
    private Button btnLigarEmergencia;
    private Button btnVoltarEmergencia;
    private ProgressBar progressEmergencia;

    private Validator validator;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable acionarRunnable;
    private Runnable proximoDaFilaRunnable;

    private final Queue<DestinoChamada> filaLigacoes = new LinkedList<>();
    private boolean aguardandoRetornoChamada = false;
    private boolean ultimaChamadaIniciada = false;
    private boolean chamadaFoiParaSegundoPlano = false;
    private long timestampUltimoOnPauseMs = 0L;
    private Call<List<TelefoneResponseDTO>> chamadaAtual;

    private static class DestinoChamada {
        final String telefone;
        final String descricaoToast;

        DestinoChamada(String telefone, String descricaoToast) {
            this.telefone = telefone;
            this.descricaoToast = descricaoToast;
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_emergencia);
        RetrofitUtils.init(this);

        inicializarViews();
        configurarValidacao();
        configurarListeners();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (aguardandoRetornoChamada || ultimaChamadaIniciada) {
            if (!chamadaFoiParaSegundoPlano) {
                timestampUltimoOnPauseMs = SystemClock.elapsedRealtime();
            }
            chamadaFoiParaSegundoPlano = true;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (aguardandoRetornoChamada || ultimaChamadaIniciada) {
            chamadaFoiParaSegundoPlano = true;
        }
        if (proximoDaFilaRunnable != null) {
            handler.removeCallbacks(proximoDaFilaRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        long tempoForaMs = timestampUltimoOnPauseMs > 0L
                ? SystemClock.elapsedRealtime() - timestampUltimoOnPauseMs
                : 0L;

        if (chamadaFoiParaSegundoPlano && tempoForaMs >= TEMPO_MINIMO_FORA_MS) {
            if (aguardandoRetornoChamada && !filaLigacoes.isEmpty()) {
                aguardandoRetornoChamada = false;
                chamadaFoiParaSegundoPlano = false;
                timestampUltimoOnPauseMs = 0L;
                agendarProximoDaFila(DELAY_PROXIMA_CHAMADA_MS);
            } else if (ultimaChamadaIniciada && filaLigacoes.isEmpty()) {
                ultimaChamadaIniciada = false;
                chamadaFoiParaSegundoPlano = false;
                timestampUltimoOnPauseMs = 0L;
                Toast.makeText(
                        getApplicationContext(),
                        "Nenhum contato atendeu. Tente ligar para o 192.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelarRunnables();
        if (chamadaAtual != null) {
            chamadaAtual.cancel();
        }
    }

    private void cancelarRunnables() {
        if (acionarRunnable != null) {
            handler.removeCallbacks(acionarRunnable);
        }
        if (proximoDaFilaRunnable != null) {
            handler.removeCallbacks(proximoDaFilaRunnable);
        }
    }

    private void agendarProximoDaFila(long delayMs) {
        if (proximoDaFilaRunnable != null) {
            handler.removeCallbacks(proximoDaFilaRunnable);
        }
        proximoDaFilaRunnable = () -> {
            if (!isFinishing() && !isDestroyed() && !filaLigacoes.isEmpty()) {
                chamarProximoDaFila();
            } else {
                resetarEstadoFila();
            }
        };
        handler.postDelayed(proximoDaFilaRunnable, delayMs);
    }

    private void resetarEstadoFila() {
        aguardandoRetornoChamada = false;
        ultimaChamadaIniciada = false;
        chamadaFoiParaSegundoPlano = false;
        timestampUltimoOnPauseMs = 0L;
    }

    private void inicializarViews() {
        etDescricaoEmergencia = findViewById(R.id.etDescricaoEmergencia);
        btnAcionarEmergencia = findViewById(R.id.btnAcionarEmergencia);
        btnLigarEmergencia = findViewById(R.id.btnLigarEmergencia);
        btnVoltarEmergencia = findViewById(R.id.btnVoltarEmergencia);
        progressEmergencia = findViewById(R.id.progressEmergencia);
    }

    private void configurarValidacao() {
        validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void configurarListeners() {
        btnAcionarEmergencia.setOnClickListener(v -> validator.validate());
        btnLigarEmergencia.setOnClickListener(v -> abrirDiscador192());
        btnVoltarEmergencia.setOnClickListener(v -> finish());
    }

    private void abrirDiscador192() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + TELEFONE_EMERGENCIA_192));
        startActivity(intent);
    }

    @Override
    public void onValidationSucceeded() {
        String descricao = etDescricaoEmergencia.getText() != null
                ? etDescricaoEmergencia.getText().toString().trim()
                : "";

        if (!descricao.isEmpty()) {
            Toast.makeText(this, "Emergência: " + descricao, Toast.LENGTH_SHORT).show();
        }

        cancelarRunnables();
        filaLigacoes.clear();
        resetarEstadoFila();

        setCarregando(true);
        acionarRunnable = this::buscarTelefonesEIniciarFila;
        handler.postDelayed(acionarRunnable, 150);
    }

    private void buscarTelefonesEIniciarFila() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        chamadaAtual = dependenteService.listarTelefonesEmergencia();

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(
                    @NonNull Call<List<TelefoneResponseDTO>> call,
                    @NonNull Response<List<TelefoneResponseDTO>> response
            ) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) {
                    return;
                }
                setCarregando(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<DestinoChamada> destinos = extrairDestinosValidos(response.body());
                    if (destinos.isEmpty()) {
                        Toast.makeText(
                                getApplicationContext(),
                                "Nenhum contato cadastrado. Tente ligar para o 192.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    filaLigacoes.clear();
                    filaLigacoes.addAll(destinos);
                    solicitarOuIniciarChamadaDaFila();
                } else {
                    AppUtils.exibirErroApi(
                            TelaEmergenciaActivity.this,
                            response,
                            "Erro ao carregar telefones de emergência"
                    );
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TelefoneResponseDTO>> call, @NonNull Throwable t) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) {
                    return;
                }
                setCarregando(false);
                Toast.makeText(
                        getApplicationContext(),
                        "Falha na conexão: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private List<DestinoChamada> extrairDestinosValidos(List<TelefoneResponseDTO> lista) {
        List<DestinoChamada> destinos = new ArrayList<>();
        Set<String> telefonesAdicionados = new HashSet<>();

        for (TelefoneResponseDTO item : lista) {
            if (item == null || TextUtils.isEmpty(item.getTelefone())) {
                continue;
            }
            String limpo = item.getTelefone().replaceAll("[^0-9+]", "");
            if (!limpo.isEmpty() && telefonesAdicionados.add(limpo)) {
                String descricao = formatarDescricaoDestino(item, limpo);
                destinos.add(new DestinoChamada(limpo, descricao));
            }
        }
        return destinos;
    }

    private String formatarDescricaoDestino(TelefoneResponseDTO item, String telefoneFallback) {
        String nome = item.getNome() != null ? item.getNome().trim() : "";
        String sobrenome = item.getSobrenome() != null ? item.getSobrenome().trim() : "";
        String nomeCompleto = (nome + " " + sobrenome).trim();

        if (nomeCompleto.isEmpty()) {
            nomeCompleto = telefoneFallback;
        }

        String vinculo = item.getVinculo() != null ? item.getVinculo().trim() : "";
        if ("medico".equalsIgnoreCase(vinculo)) {
            return nomeCompleto + " (medico)";
        }
        if (!vinculo.isEmpty()) {
            return nomeCompleto + " (" + vinculo + ")";
        }
        return nomeCompleto;
    }

    private void solicitarOuIniciarChamadaDaFila() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    REQUEST_CALL_PHONE
            );
            return;
        }
        chamarProximoDaFila();
    }

    private void chamarProximoDaFila() {
        DestinoChamada proximoDestino = filaLigacoes.poll();
        if (proximoDestino == null || TextUtils.isEmpty(proximoDestino.telefone)) {
            resetarEstadoFila();
            Toast.makeText(
                    getApplicationContext(),
                    "Nenhum contato atendeu. Tente ligar para o 192.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        try {
            boolean temProximo = !filaLigacoes.isEmpty();
            aguardandoRetornoChamada = temProximo;
            ultimaChamadaIniciada = !temProximo;
            chamadaFoiParaSegundoPlano = false;
            timestampUltimoOnPauseMs = 0L;

            Toast.makeText(this, "Ligando para " + proximoDestino.descricaoToast + "...", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + proximoDestino.telefone));
            startActivity(intent);
        } catch (SecurityException e) {
            resetarEstadoFila();
            filaLigacoes.clear();
            Toast.makeText(this, "Sem permissão para ligação direta.", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Falha ao ligar para " + proximoDestino.descricaoToast + ". Tentando próximo...",
                    Toast.LENGTH_SHORT
            ).show();
            if (!filaLigacoes.isEmpty()) {
                resetarEstadoFila();
                agendarProximoDaFila(300L);
            } else {
                resetarEstadoFila();
                Toast.makeText(
                        getApplicationContext(),
                        "Não foi possível completar as ligações. Tente ligar para o 192.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PHONE) {
            boolean concedida = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (concedida) {
                chamarProximoDaFila();
            } else {
                filaLigacoes.clear();
                resetarEstadoFila();
                Toast.makeText(
                        this,
                        "Permissão de chamada negada.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    @Override
    public void onValidationFailed(List<ValidationError> errors) {
        for (ValidationError error : errors) {
            View view = error.getView();
            String message = error.getCollatedErrorMessage(this);

            if (view instanceof EditText) {
                ((EditText) view).setError(message);
            } else {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setCarregando(boolean carregando) {
        progressEmergencia.setVisibility(carregando ? View.VISIBLE : View.GONE);
        btnAcionarEmergencia.setEnabled(!carregando);
        btnLigarEmergencia.setEnabled(!carregando);
        btnVoltarEmergencia.setEnabled(!carregando);
        etDescricaoEmergencia.setEnabled(!carregando);
    }
}