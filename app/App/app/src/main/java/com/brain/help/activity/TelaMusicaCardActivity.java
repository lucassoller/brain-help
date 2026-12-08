package com.brain.help.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.brain.help.R;
import com.brain.help.model.dto.musica.MusicaDTO;
import com.brain.help.model.dto.musica.MusicaResponseDTO;
import com.brain.help.service.MusicaService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaMusicaCardActivity extends BaseActivity implements Validator.ValidationListener {

    private static final Pattern YOUTUBE_ID_PATTERN = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/|v/)|youtu\\.be/)([A-Za-z0-9_-]{11})"
    );

    private MusicaResponseDTO musicaResponse;
    private MusicaDTO musicaDTO;

    private TextView tvTituloTela;
    private LinearLayout llContainerPlayer;
    private YouTubePlayerView youTubePlayerView;
    private YouTubePlayer activeYouTubePlayer;
    private String videoIdPendente;
    private String videoIdAtual;

    @NotEmpty(message = "Nome da música é obrigatório")
    private EditText etNomeMusica;

    @NotEmpty(message = "Cantor é obrigatório")
    private EditText etCantor;

    @NotEmpty(message = "Link do YouTube é obrigatório")
    private EditText etLinkYoutube;

    private EditText etLembrancas;

    private Button btAbrirYoutube;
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
        setContentView(R.layout.activity_tela_musica_card);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarYouTubePlayer();
        this.configurarPreviewAutomaticoLink();

        long musicaId = getIntent().getLongExtra("musicaId", -1L);
        if (musicaId != -1L) {
            this.modoCadastro = false;
            this.ativarModoVisualizacao();
            this.carregarMusica(musicaId);
        } else {
            this.modoCadastro = true;
            this.ativarModoCadastro();
        }

        this.btAbrirYoutube.setOnClickListener(v -> {
            if (musicaResponse != null && musicaResponse.getMusica() != null && !musicaResponse.getMusica().isBlank()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(musicaResponse.getMusica().trim()));
                startActivity(intent);
            }
        });

        this.btCadastrar.setOnClickListener(v -> validator.validate());
        this.btHabilitarEdicao.setOnClickListener(v -> ativarModoEdicao());
        this.btSalvarEdicao.setOnClickListener(v -> validator.validate());
        this.btCancelarEdicao.setOnClickListener(v -> {
            if (this.musicaResponse != null) {
                this.preencherCampos();
            }
            this.ativarModoVisualizacao();
        });
        this.btExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    private void inicializaComponentes() {
        this.tvTituloTela = findViewById(R.id.tv_titulo_tela);
        this.llContainerPlayer = findViewById(R.id.ll_container_player);
        this.youTubePlayerView = findViewById(R.id.youtube_player_view);

        this.etNomeMusica = findViewById(R.id.et_nome_musica);
        this.etCantor = findViewById(R.id.et_cantor);
        this.etLinkYoutube = findViewById(R.id.et_link_youtube);
        this.etLembrancas = findViewById(R.id.et_lembrancas);

        this.btAbrirYoutube = findViewById(R.id.bt_abrir_youtube);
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

    private void configurarYouTubePlayer() {
        getLifecycle().addObserver(youTubePlayerView);

        IFramePlayerOptions options = new IFramePlayerOptions.Builder(this)
                .controls(1)
                .rel(0)
                .ivLoadPolicy(3)
                .ccLoadPolicy(0)
                .build();

        youTubePlayerView.initialize(new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                activeYouTubePlayer = youTubePlayer;
                if (videoIdPendente != null) {
                    activeYouTubePlayer.cueVideo(videoIdPendente, 0);
                    videoIdAtual = videoIdPendente;
                    videoIdPendente = null;
                }
            }

            @Override
            public void onError(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerError error) {
                if (error == PlayerConstants.PlayerError.VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER) {
                    Toast.makeText(
                            TelaMusicaCardActivity.this,
                            "Este vídeo bloqueia reprodução incorporada. Use o botão 'Abrir no YouTube'.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        }, options);
    }

    private void configurarPreviewAutomaticoLink() {
        etLinkYoutube.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                atualizarPreviewVideo(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void atualizarPreviewVideo(String url) {
        String videoId = extrairYoutubeVideoId(url);
        if (videoId == null) {
            llContainerPlayer.setVisibility(View.GONE);
            videoIdAtual = null;
            videoIdPendente = null;
            if (activeYouTubePlayer != null) {
                activeYouTubePlayer.pause();
            }
            return;
        }

        llContainerPlayer.setVisibility(View.VISIBLE);
        if (videoId.equals(videoIdAtual)) {
            return;
        }

        if (activeYouTubePlayer != null) {
            activeYouTubePlayer.cueVideo(videoId, 0);
            videoIdAtual = videoId;
        } else {
            videoIdPendente = videoId;
        }
    }

    private String extrairYoutubeVideoId(String url) {
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        Matcher matcher = YOUTUBE_ID_PATTERN.matcher(url.trim());
        return matcher.find() ? matcher.group(1) : null;
    }

    private void carregarMusica(Long id) {
        btHabilitarEdicao.setEnabled(false);
        btExcluir.setEnabled(false);

        MusicaService musicaService = RetrofitUtils.retrofit.create(MusicaService.class);
        musicaService.buscarMusicaPorId(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MusicaResponseDTO> call, Response<MusicaResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    musicaResponse = response.body();
                    preencherCampos();
                    btHabilitarEdicao.setEnabled(true);
                    btExcluir.setEnabled(true);
                } else {
                    AppUtils.exibirErroApi(TelaMusicaCardActivity.this, response, "Erro ao carregar música");
                    finish();
                }
            }

            @Override
            public void onFailure(Call<MusicaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void ativarModoCadastro() {
        this.tvTituloTela.setText("Nova música");
        this.setCamposEditaveis(true);

        this.btAbrirYoutube.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.VISIBLE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoVisualizacao() {
        this.tvTituloTela.setText("Detalhes da música");
        this.setCamposEditaveis(false);

        boolean temLink = musicaResponse != null
                && musicaResponse.getMusica() != null
                && !musicaResponse.getMusica().isBlank();
        this.btAbrirYoutube.setVisibility(temLink ? View.VISIBLE : View.GONE);

        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.VISIBLE);
        this.llAcoesEdicao.setVisibility(View.GONE);
    }

    private void ativarModoEdicao() {
        this.tvTituloTela.setText("Editar música");
        this.setCamposEditaveis(true);

        this.btAbrirYoutube.setVisibility(View.GONE);
        this.btCadastrar.setVisibility(View.GONE);
        this.llAcoesVisualizacao.setVisibility(View.GONE);
        this.llAcoesEdicao.setVisibility(View.VISIBLE);
    }

    private void setCamposEditaveis(boolean editavel) {
        this.etNomeMusica.setEnabled(editavel);
        this.etCantor.setEnabled(editavel);
        this.etLinkYoutube.setEnabled(editavel);
        this.etLembrancas.setEnabled(editavel);

        this.etNomeMusica.setError(null);
        this.etCantor.setError(null);
        this.etLinkYoutube.setError(null);
        this.etLembrancas.setError(null);
    }

    private void preencherCampos() {
        this.etNomeMusica.setText(musicaResponse.getNomeMusica());
        this.etCantor.setText(musicaResponse.getCantor());
        this.etLinkYoutube.setText(musicaResponse.getMusica());
        this.etLembrancas.setText(musicaResponse.getLembrancas() != null ? musicaResponse.getLembrancas() : "");

        boolean temLink = musicaResponse.getMusica() != null && !musicaResponse.getMusica().isBlank();
        this.btAbrirYoutube.setVisibility(temLink ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onValidationSucceeded() {
        String link = etLinkYoutube.getText().toString().trim();
        if (extrairYoutubeVideoId(link) == null) {
            etLinkYoutube.setError("Informe um link válido do YouTube");
            return;
        }

        musicaDTO = new MusicaDTO();
        musicaDTO.setNomeMusica(etNomeMusica.getText().toString().trim());
        musicaDTO.setCantor(etCantor.getText().toString().trim());
        musicaDTO.setMusica(link);

        String lembrancas = etLembrancas.getText().toString().trim();
        musicaDTO.setLembrancas(lembrancas.isEmpty() ? null : lembrancas);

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
        MusicaService musicaService = RetrofitUtils.retrofit.create(MusicaService.class);
        musicaService.cadastrarMusica(musicaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MusicaResponseDTO> call, Response<MusicaResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Música cadastrada!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaMusicaCardActivity.this, response, "Erro ao cadastrar música");
                }
            }

            @Override
            public void onFailure(Call<MusicaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar() {
        MusicaService musicaService = RetrofitUtils.retrofit.create(MusicaService.class);
        musicaService.editarMusica(musicaResponse.getId(), musicaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MusicaResponseDTO> call, Response<MusicaResponseDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Edição concluída!", Toast.LENGTH_SHORT).show();
                    if (response.body() != null) {
                        musicaResponse = response.body();
                    }
                    preencherCampos();
                    ativarModoVisualizacao();
                } else {
                    AppUtils.exibirErroApi(TelaMusicaCardActivity.this, response, "Erro ao editar música");
                }
            }

            @Override
            public void onFailure(Call<MusicaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir música")
                .setMessage("Tem certeza que deseja excluir esta música?")
                .setPositiveButton("Excluir", (dialog, which) -> excluir())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluir() {
        if (musicaResponse == null || musicaResponse.getId() == null) return;

        MusicaService musicaService = RetrofitUtils.retrofit.create(MusicaService.class);
        musicaService.deletarMusica(musicaResponse.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(TelaMusicaCardActivity.this, response, "Erro ao excluir música");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}