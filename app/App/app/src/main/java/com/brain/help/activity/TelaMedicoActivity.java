package com.brain.help.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.brain.help.R;
import com.brain.help.model.dto.endereco.EnderecoConsultorioDTO;
import com.brain.help.model.dto.medico.MedicoResponseDTO;
import com.brain.help.service.MedicoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaMedicoActivity extends BaseActivity {

    private LinearLayout llSemMedico;
    private ScrollView svDadosMedico;
    private LinearLayout llCardConsultorio;

    private CircleImageView ivFotoMedico;
    private TextView tvNomeMedico;
    private TextView tvEspecializacaoMedico;
    private TextView tvTelefoneMedico;
    private TextView tvEmailMedico;
    private Button btLigarMedico;

    private TextView tvEnderecoLinha1;
    private TextView tvEnderecoLinha2;
    private TextView tvEnderecoCep;

    private String telefoneMedico;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_medico);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        this.btLigarMedico.setOnClickListener(v -> {
            if (telefoneMedico != null && !telefoneMedico.isBlank()) {
                String apenasDigitos = telefoneMedico.replaceAll("[^0-9+]", "");
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + apenasDigitos));
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.carregarMeuMedico();
    }

    private void inicializaComponentes() {
        this.llSemMedico = findViewById(R.id.ll_sem_medico);
        this.svDadosMedico = findViewById(R.id.sv_dados_medico);
        this.llCardConsultorio = findViewById(R.id.ll_card_consultorio);

        this.ivFotoMedico = findViewById(R.id.iv_foto_medico);
        this.tvNomeMedico = findViewById(R.id.tv_nome_medico);
        this.tvEspecializacaoMedico = findViewById(R.id.tv_especializacao_medico);
        this.tvTelefoneMedico = findViewById(R.id.tv_telefone_medico);
        this.tvEmailMedico = findViewById(R.id.tv_email_medico);
        this.btLigarMedico = findViewById(R.id.bt_ligar_medico);

        this.tvEnderecoLinha1 = findViewById(R.id.tv_endereco_linha1);
        this.tvEnderecoLinha2 = findViewById(R.id.tv_endereco_linha2);
        this.tvEnderecoCep = findViewById(R.id.tv_endereco_cep);
    }

    private void carregarMeuMedico() {
        MedicoService medicoService = RetrofitUtils.retrofit.create(MedicoService.class);
        medicoService.buscarMeuMedico().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<MedicoResponseDTO> call, Response<MedicoResponseDTO> response) {
                if (response.isSuccessful()) {
                    MedicoResponseDTO medico = response.body();
                    if (medico == null || medico.getId() == null) {
                        exibirSemMedico();
                    } else {
                        exibirDadosMedico(medico);
                    }
                } else if (response.code() == 404) {
                    exibirSemMedico();
                } else {
                    AppUtils.exibirErroApi(TelaMedicoActivity.this, response, "Erro ao carregar dados do médico");
                }
            }

            @Override
            public void onFailure(Call<MedicoResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void exibirSemMedico() {
        svDadosMedico.setVisibility(View.GONE);
        llSemMedico.setVisibility(View.VISIBLE);
    }

    private void exibirDadosMedico(MedicoResponseDTO medico) {
        llSemMedico.setVisibility(View.GONE);
        svDadosMedico.setVisibility(View.VISIBLE);

        AppUtils.carregarImagemBase64(ivFotoMedico, medico.getFoto(), R.drawable.staff);

        String nomeCompleto = (medico.getNome() != null ? medico.getNome() : "")
                + (medico.getSobrenome() != null ? " " + medico.getSobrenome() : "");
        tvNomeMedico.setText(nomeCompleto.trim());

        tvEspecializacaoMedico.setText(
                medico.getEspecializacao() != null && !medico.getEspecializacao().isBlank()
                        ? medico.getEspecializacao()
                        : "Especialidade não informada"
        );

        this.telefoneMedico = medico.getTelefone();
        if (telefoneMedico != null && !telefoneMedico.isBlank()) {
            tvTelefoneMedico.setText(AppUtils.formatarTelefone(telefoneMedico));
            btLigarMedico.setVisibility(View.VISIBLE);
        } else {
            tvTelefoneMedico.setText("Não informado");
            btLigarMedico.setVisibility(View.GONE);
        }

        tvEmailMedico.setText(
                medico.getEmail() != null && !medico.getEmail().isBlank()
                        ? medico.getEmail()
                        : "Não informado"
        );

        EnderecoConsultorioDTO end = medico.getEnderecoConsultorio();
        if (end != null && end.getLogradouro() != null && !end.getLogradouro().isBlank()) {
            llCardConsultorio.setVisibility(View.VISIBLE);

            String linha1 = end.getLogradouro() + ", " + end.getNumero();
            if (end.getComplemento() != null && !end.getComplemento().isBlank()) {
                linha1 += " - " + end.getComplemento();
            }
            tvEnderecoLinha1.setText(linha1);

            String linha2 = "";
            if (end.getBairro() != null && !end.getBairro().isBlank()) {
                linha2 += end.getBairro() + " - ";
            }
            linha2 += (end.getCidade() != null ? end.getCidade() : "")
                    + (end.getEstado() != null ? "/" + end.getEstado() : "");
            tvEnderecoLinha2.setText(linha2);

            if (end.getCep() != null && !end.getCep().isBlank()) {
                tvEnderecoCep.setVisibility(View.VISIBLE);
                tvEnderecoCep.setText("CEP: " + end.getCep());
            } else {
                tvEnderecoCep.setVisibility(View.GONE);
            }
        } else {
            llCardConsultorio.setVisibility(View.GONE);
        }
    }
}