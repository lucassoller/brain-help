package com.brain.help.service;

import com.brain.help.model.dto.TelefoneResponseDTO;
import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.dependente.DependenteResponseDTO;
import com.brain.help.model.dto.senha.MudancaSenhaDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PUT;

import java.util.List;

public interface DependenteService {
    @GET("dependentes/buscar/logado")
    Call<DependenteResponseDTO> buscarLogado();

    @GET("dependentes/buscar/telefones")
    Call<List<TelefoneResponseDTO>> listarTelefonesEmergencia();

    @PUT("dependentes/editar")
    Call<Void> editar(@Body DependenteDTO dependenteDTO);

    @PUT("dependentes/editar/senha")
    Call<Void> editarSenha(@Body MudancaSenhaDTO mudancaSenhaDTO);

    @DELETE("dependentes/deletar")
    Call<Void> deletarLogado();
}