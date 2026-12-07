package com.brain.help.service;

import com.brain.help.model.dto.vinculo.VinculoDTO;
import com.brain.help.model.dto.vinculo.VinculoResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface VinculoService {

    @POST("vinculos/cadastrar")
    Call<VinculoResponseDTO> cadastrarVinculo(@Body VinculoDTO vinculoDTO);

    @GET("vinculos/buscar/meus")
    Call<List<VinculoResponseDTO>> buscarMeusVinculos();

    @GET("vinculos/buscar/{id}")
    Call<VinculoResponseDTO> buscarVinculoPorId(@Path("id") Long id);

    @GET("vinculos/buscar/nome")
    Call<List<VinculoResponseDTO>> buscarPorNome(@Query("nome") String nome);

    @GET("vinculos/buscar/vinculo")
    Call<List<VinculoResponseDTO>> buscarPorVinculo(@Query("vinculo") String vinculo);

    @PUT("vinculos/editar/{id}")
    Call<VinculoResponseDTO> editarVinculo(@Path("id") Long id, @Body VinculoDTO vinculoDTO);

    @DELETE("vinculos/deletar/{id}")
    Call<Void> deletarVinculo(@Path("id") Long id);
}