package com.brain.help.service;

import com.brain.help.model.DependenteDTO;
import com.brain.help.model.DependenteResponseDTO;
import com.brain.help.model.MudancaSenhaDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface DependenteService {

    @POST("public/cadastrar/dependente")
    Call<Void> cadastrar(@Body DependenteDTO dependenteDto);

    @GET("dependentes/buscar/logado")
    Call<DependenteResponseDTO> buscarLogado();

    @PUT("dependentes/editar")
    Call<Void> editar(@Body DependenteDTO dependenteDto);

    @PUT("dependentes/editar/senha")
    Call<Void> editarSenha(@Body MudancaSenhaDTO mudancaSenhaDTO);

    @DELETE("dependentes/deletar")
    Call<Void> deletarLogado();
}