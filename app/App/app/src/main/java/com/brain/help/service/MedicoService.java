package com.brain.help.service;

import com.brain.help.model.dto.medico.MedicoResponseDTO;
import retrofit2.Call;
import retrofit2.http.GET;

public interface MedicoService {
    @GET("medicos/buscar/meu-medico")
    Call<MedicoResponseDTO> buscarMeuMedico();
}